package ee.naidu;

import java.time.*;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.support.TransactionTemplate;

@Configuration
class Demo {
    @Bean ApplicationRunner seed(JdbcTemplate db, PasswordEncoder encoder, TransactionTemplate tx,
        @Value("${app.demo}") boolean demo, @Value("${app.manager-password}") String manager, @Value("${app.resident-password}") String resident) {
        return args -> {
            if (!demo) return;
            if (manager.length()<12 || resident.length()<12 || manager.length()>70 || resident.length()>70 || manager.equals(resident)) throw new IllegalStateException("Set two different demo passwords of 12 to 70 characters");
            tx.executeWithoutResult(s -> {
                if (db.queryForObject("select count(*) from company",Long.class)!=0) {
                    // Synchronize only the fictional demo accounts, never real customer accounts.
                    String sql = "update account set password_hash=? where email=? and role=? and company_id in (select id from company where name=?)";
                    int managers = db.update(sql,encoder.encode(manager),"manager@example.test","MANAGER","Demo property management");
                    int residents = db.update(sql,encoder.encode(resident),"resident@example.test","RESIDENT","Demo property management");
                    if (managers != 1 || residents != 1) {
                        throw new IllegalStateException("Expected demo accounts not found. Check demo database configuration.");
                    }
                    return;
                }
                long co = id(db,"insert into company(name) values (?) returning id","Demo property management");
                long b = id(db,"insert into building(company_id,address) values (?,?) returning id",co,"Näidismaja 1, Tartu");
                long b2 = id(db,"insert into building(company_id,address) values (?,?) returning id",co,"Näidismaja 2, Tartu");
                long a = id(db,"insert into apartment(building_id,number) values (?,?) returning id",b,"12");
                long a2 = id(db,"insert into apartment(building_id,number) values (?,?) returning id",b,"14");
                long a3 = id(db,"insert into apartment(building_id,number) values (?,?) returning id",b2,"3");
                db.update("insert into account values (?,?,?,?,?)","manager@example.test",encoder.encode(manager),"MANAGER",co,null);
                db.update("insert into account values (?,?,?,?,?)","resident@example.test",encoder.encode(resident),"RESIDENT",co,a);
                long m1 = meter(db,a,"COLD_WATER","m³",true,"CW12");
                long m2 = meter(db,a,"HOT_WATER","m³",true,"HW12");
                long m3 = meter(db,a2,"COLD_WATER","m³",true,"CW14");
                long m4 = meter(db,a2,"ELECTRICITY","kWh",true,"E14");
                meter(db,a3,"ELECTRICITY","kWh",false,"E3");
                long m5 = meter(db,a3,"COLD_WATER","m³",true,"CW3");
                var prev=YearMonth.now(ZoneId.of("Europe/Tallinn")).minusMonths(1).atDay(1);
                for(long[] pair : new long[][]{{m1,124},{m2,86},{m3,210},{m4,1800},{m5,95}}) db.update("insert into reading(meter_id,period,value,source,status) values (?,?,?,'PAPER','APPROVED')",pair[0],prev,pair[1]);
            });
        };
    }
    private long id(JdbcTemplate db,String sql,Object... args){return db.queryForObject(sql,Long.class,args);}
    private long meter(JdbcTemplate db,long a,String kind,String unit,boolean manual,String ref){return id(db,"insert into meter(apartment_id,kind,unit,manual,reference) values (?,?,?,?,?) returning id",a,kind,unit,manual,ref);}
}
