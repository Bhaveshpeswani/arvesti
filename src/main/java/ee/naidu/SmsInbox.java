package ee.naidu;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class SmsInbox {
    record Incoming(String messageId,String sender,String text) {}
    record Resolution(long meterId,BigDecimal value,String month) {}
    private final JdbcTemplate db;
    private final Readings readings;
    private final String secret;
    private final long company;
    SmsInbox(JdbcTemplate db,Readings readings,@Value("${app.sms-secret}") String secret,@Value("${app.sms-company}") long company){this.db=db;this.readings=readings;this.secret=secret;this.company=company;}
    private void manager(Readings.Account a){if(!a.manager())throw Readings.error(HttpStatus.FORBIDDEN,"FORBIDDEN");}
    private String bounded(String s,int max){if(s==null||s.isBlank()||s.length()>max)throw Readings.error(HttpStatus.BAD_REQUEST,"INVALID_SMS");return s.strip();}
    @Transactional public void receive(String key,Incoming in){
        if(secret.length()<32||company<=0||key==null||!MessageDigest.isEqual(secret.getBytes(StandardCharsets.UTF_8),key.getBytes(StandardCharsets.UTF_8)))throw Readings.error(HttpStatus.FORBIDDEN,"FORBIDDEN");
        insert(company,bounded(in.messageId(),120),bounded(in.sender(),40),bounded(in.text(),1000));
    }
    private void insert(long tenant,String id,String sender,String text){db.update("insert into sms_message(company_id,external_id,sender,body) values (?,?,?,?) on conflict(company_id,external_id) do nothing",tenant,id,sender,text);}
    @Transactional public void sample(Readings.Account a,Incoming in){manager(a);insert(a.company(),UUID.randomUUID().toString(),bounded(in.sender(),40),bounded(in.text(),1000));}
    List<Map<String,Object>> list(Readings.Account a){manager(a);return db.queryForList("select id,sender,body,received_at,status from sms_message where company_id=? and status='NEW' order by id desc limit 100",a.company());}
    private void lock(Readings.Account a,long id){manager(a);if(db.query("select id from sms_message where id=? and company_id=? and status='NEW' for update",(r,n)->r.getLong(1),id,a.company()).isEmpty())throw Readings.error(HttpStatus.NOT_FOUND,"SMS_NOT_FOUND");}
    @Transactional public void record(Readings.Account a,long id,Resolution in){lock(a,id);Readings.writable(in.month());readings.submit(a,in.meterId(),new Readings.Entry(in.value(),"SMS"));db.update("update sms_message set status='RECORDED',resolved_by=?,resolved_at=now(),meter_id=? where id=?",a.email(),in.meterId(),id);}
    @Transactional public void dismiss(Readings.Account a,long id){lock(a,id);db.update("update sms_message set status='DISMISSED',resolved_by=?,resolved_at=now() where id=?",a.email(),id);}
}
