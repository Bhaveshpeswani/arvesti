package ee.naidu;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
class Readings {
    record Account(String email,String role,long company,Long apartment) { boolean manager(){return role.equals("MANAGER");} }
    record Meter(long id,String address,String apartment,String kind,String unit,String reference,BigDecimal previous,BigDecimal value,String status,String source) {}
    record Entry(BigDecimal value,String source) {}
    record Correction(BigDecimal value,String reason) {}
    record Withdrawal(String reason) {}
    private final JdbcTemplate db;
    Readings(JdbcTemplate db){this.db=db;}
    static LocalDate period(){return YearMonth.now(ZoneId.of("Europe/Tallinn")).atDay(1);}
    static LocalDate selected(String month){
        if(month==null||month.isBlank())return period();
        try {var date=YearMonth.parse(month).atDay(1);if(date.isAfter(period())||date.isBefore(period().minusMonths(11)))throw new IllegalArgumentException();return date;}
        catch(RuntimeException ex){throw error(HttpStatus.BAD_REQUEST,"INVALID_PERIOD");}
    }
    static void writable(String month){if(!selected(month).equals(period()))throw error(HttpStatus.CONFLICT,"PERIOD_LOCKED");}
    Account account(String email){return db.queryForObject("select * from account where email=?",(rs,n)->new Account(email,rs.getString("role"),rs.getLong("company_id"),rs.getObject("apartment_id",Long.class)),email);}
    List<Meter> meters(Account a,LocalDate period){
        return db.query("""
            select m.id,b.address,ap.number,m.kind,m.unit,m.reference,
              (select value from reading p where p.meter_id=m.id and p.period<? and p.status='APPROVED' order by p.period desc limit 1) previous,
              r.value,coalesce(r.status,'MISSING') status,r.source
            from meter m join apartment ap on ap.id=m.apartment_id join building b on b.id=ap.building_id
            left join reading r on r.meter_id=m.id and r.period=? and r.status<>'VOID'
            where m.manual and b.company_id=? and (? or ap.id=?) order by b.address,ap.number,m.kind,m.reference,m.id
            """,(rs,n)->new Meter(rs.getLong("id"),rs.getString("address"),rs.getString("number"),rs.getString("kind"),rs.getString("unit"),rs.getString("reference"),rs.getBigDecimal("previous"),rs.getBigDecimal("value"),rs.getString("status"),rs.getString("source")),period,period,a.company(),a.manager(),a.apartment());
    }
    private void lock(Account a,long meter){
        if(db.query("""
            select m.id from meter m join apartment ap on ap.id=m.apartment_id join building b on b.id=ap.building_id
            where m.id=? and m.manual and b.company_id=? and (? or ap.id=?) for update of m
            """,(rs,n)->rs.getLong(1),meter,a.company(),a.manager(),a.apartment()).isEmpty()) throw error(HttpStatus.NOT_FOUND,"METER_NOT_FOUND");
    }
    private BigDecimal previous(long meter){return db.query("select value from reading where meter_id=? and period<? and status='APPROVED' order by period desc limit 1",(rs,n)->rs.getBigDecimal(1),meter,period()).stream().findFirst().orElse(null);}
    private String status(long meter,BigDecimal value){BigDecimal prev=previous(meter);return prev!=null&&value.compareTo(prev)<0?"REVIEW":"PENDING";}
    static void validate(BigDecimal value){if(value==null||value.signum()<0||value.scale()>3||value.compareTo(new BigDecimal("999999999999.999"))>0)throw error(HttpStatus.BAD_REQUEST,"INVALID_VALUE");}
    private void manager(Account a){if(!a.manager())throw error(HttpStatus.FORBIDDEN,"FORBIDDEN");}
    @Transactional public void submit(Account a,long meter,Entry entry){
        validate(entry.value()); lock(a,meter);
        String source=a.manager()?entry.source():"WEB";
        if(source==null||!Set.of("WEB","PHONE","PAPER","SMS").contains(source))throw error(HttpStatus.BAD_REQUEST,"INVALID_SOURCE");
        var existing=db.query("select id,value,status from reading where meter_id=? and period=?",(rs,n)->new Current(rs.getLong(1),rs.getBigDecimal(2),rs.getString(3)),meter,period());
        if(!existing.isEmpty()) {
            Current r=existing.getFirst();
            if(!r.status().equals("VOID"))throw error(HttpStatus.CONFLICT,"ALREADY_SUBMITTED");
            db.update("update reading set value=?,source=?,status=?,submitted_at=now() where id=?",entry.value(),source,status(meter,entry.value()),r.id());
            event(r.id(),a,"RESUBMIT",r.value(),entry.value(),null);
            return;
        }
        long id=db.queryForObject("insert into reading(meter_id,period,value,source,status) values (?,?,?,?,?) returning id",Long.class,meter,period(),entry.value(),source,status(meter,entry.value()));
        event(id,a,"SUBMIT",null,entry.value(),null);
    }

    record Current(long id,BigDecimal value,String status){}
    private Current current(long meter){return db.query("select id,value,status from reading where meter_id=? and period=? and status<>'VOID'",(rs,n)->new Current(rs.getLong(1),rs.getBigDecimal(2),rs.getString(3)),meter,period()).stream().findFirst().orElseThrow(()->error(HttpStatus.NOT_FOUND,"READING_NOT_FOUND"));}
    @Transactional public void correct(Account a,long meter,Correction change){
        validate(change.value());
        if(a.manager() && (change.reason()==null||change.reason().isBlank()||change.reason().length()>300))throw error(HttpStatus.BAD_REQUEST,"REASON_REQUIRED");
        lock(a,meter);Current r=current(meter);
        if(!a.manager()&&r.status().equals("APPROVED"))throw error(HttpStatus.CONFLICT,"APPROVED_LOCKED");
        db.update("update reading set value=?,status=?,submitted_at=now() where id=?",change.value(),status(meter,change.value()),r.id());
        event(r.id(),a,"CORRECT",r.value(),change.value(),a.manager()?change.reason().strip():"Resident updated reading");
    }
    @Transactional public void withdraw(Account a,long meter,Withdrawal change){
        lock(a,meter);Current r=current(meter);
        if(!a.manager()&&r.status().equals("APPROVED"))throw error(HttpStatus.CONFLICT,"APPROVED_LOCKED");
        if(a.manager()&&(change.reason()==null||change.reason().isBlank()||change.reason().length()>300))throw error(HttpStatus.BAD_REQUEST,"REASON_REQUIRED");
        db.update("update reading set status='VOID' where id=?",r.id());
        event(r.id(),a,"WITHDRAW",r.value(),null,a.manager()?change.reason().strip():"Resident withdrew reading");
    }
    @Transactional public void approve(Account a,long meter){
        manager(a);lock(a,meter);Current r=current(meter);
        if(r.status().equals("APPROVED"))return;
        if(status(meter,r.value()).equals("REVIEW"))throw error(HttpStatus.CONFLICT,"LOW_READING");
        db.update("update reading set status='APPROVED' where id=?",r.id());event(r.id(),a,"APPROVE",r.value(),r.value(),null);
    }
    private void event(long id,Account a,String action,BigDecimal old,BigDecimal value,String reason){db.update("insert into event(reading_id,actor,action,old_value,new_value,reason) values (?,?,?,?,?,?)",id,a.email(),action,old,value,reason);}
    List<Map<String,Object>> history(Account a,long meter){manager(a);return db.queryForList("""
        select e.action,e.old_value,e.new_value,e.reason,e.actor,e.created_at from event e join reading r on r.id=e.reading_id
        join meter m on m.id=r.meter_id join apartment ap on ap.id=m.apartment_id join building b on b.id=ap.building_id
        where m.id=? and b.company_id=? order by e.id desc
        """,meter,a.company());}
    String export(Account account, LocalDate month) {
        manager(account);
        return exportApproved(meters(account, month), month);
    }

    static String exportApproved(List<Meter> meters, LocalDate month) {
        if (meters.isEmpty()) throw error(HttpStatus.CONFLICT, "NOT_COMPLETE");

        var out = new StringBuilder("\uFEFFBuilding,Apartment,Meter,Type,Unit,Period,Reading\r\n");
        for (var meter : meters) {
            if (!"APPROVED".equals(meter.status()) || meter.value() == null) {
                throw error(HttpStatus.CONFLICT, "NOT_COMPLETE");
            }
            out.append(String.join(",",
                    csv(meter.address()), csv(meter.apartment()), csv(meter.reference()),
                    csv(meter.kind()), csv(meter.unit()), month.toString(),
                    meter.value().toPlainString())).append("\r\n");
        }
        return out.toString();
    }

    static String csv(String text) {
        String trimmed = text.stripLeading();
        if (!trimmed.isEmpty() && "=+-@".indexOf(trimmed.charAt(0)) >= 0) {
            text = "'" + text;
        }
        return "\"" + text.replace("\"", "\"\"") + "\"";
    }

    static ResponseStatusException error(HttpStatus status,String code){return new ResponseStatusException(status,code);}
}
