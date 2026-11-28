package ee.naidu;

import java.math.BigDecimal;
import java.net.*;
import java.net.http.*;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT,properties={"app.demo=true","app.manager-password=test-manager-12345","app.resident-password=test-resident-12345","server.servlet.session.cookie.secure=false"})
class WorkflowTest {
    @LocalServerPort int port;
    @Autowired JdbcTemplate db;
    private String base(){return "http://localhost:"+port;}
    private HttpClient client(){return HttpClient.newBuilder().cookieHandler(new CookieManager(null,CookiePolicy.ACCEPT_ALL)).build();}
    private HttpResponse<String> get(HttpClient c,String path)throws Exception{return c.send(HttpRequest.newBuilder(URI.create(base()+path)).GET().build(),HttpResponse.BodyHandlers.ofString());}
    private String token(HttpClient c)throws Exception{
        var r=get(c,"/api/csrf");assertEquals(200,r.statusCode());var m=Pattern.compile("\"token\"\\s*:\\s*\"([^\"]+)\"").matcher(r.body());assertTrue(m.find());return m.group(1);
    }
    private void login(HttpClient c,String email,String password)throws Exception{
        var r=c.send(HttpRequest.newBuilder(URI.create(base()+"/login")).header("Content-Type","application/x-www-form-urlencoded").POST(HttpRequest.BodyPublishers.ofString("username="+URLEncoder.encode(email,java.nio.charset.StandardCharsets.UTF_8)+"&password="+password+"&_csrf="+token(c))).build(),HttpResponse.BodyHandlers.ofString());assertEquals(204,r.statusCode());
    }
    private int post(HttpClient c,String path,String data,boolean withToken)throws Exception{
        var b=HttpRequest.newBuilder(URI.create(base()+path)).header("Content-Type","application/json");if(withToken)b.header("X-CSRF-TOKEN",token(c));return c.send(b.POST(HttpRequest.BodyPublishers.ofString(data)).build(),HttpResponse.BodyHandlers.ofString()).statusCode();
    }
    @Test void monthlyWorkflow()throws Exception{
        var resident=client();var manager=client();
        assertEquals(401,get(resident,"/api/meters").statusCode());
        login(resident,"resident@example.test","test-resident-12345");login(manager,"manager@example.test","test-manager-12345");
        long cold=db.queryForObject("select id from meter where reference='CW12'",Long.class);
        long other=db.queryForObject("select id from meter where reference='CW14'",Long.class);
        long remote=db.queryForObject("select id from meter where reference='E3'",Long.class);
        var list=get(resident,"/api/meters").body();assertTrue(list.contains("CW12"));assertFalse(list.contains("CW14"));assertFalse(get(manager,"/api/meters").body().contains("E3"));
        String path="/api/meters/"+cold;String submit=path+"/reading";
        assertEquals(403,post(resident,submit,"{\"value\":125}",false));
        assertEquals(404,post(resident,"/api/meters/"+other+"/reading","{\"value\":215}",true));
        assertEquals(404,post(manager,"/api/meters/"+remote+"/reading","{\"value\":2,\"source\":\"PHONE\"}",true));
        assertEquals(400,post(resident,submit,"{\"value\":-1}",true));
        assertEquals(400,post(resident,submit,"{\"value\":125.1234}",true));
        assertEquals(204,post(resident,submit,"{\"value\":100,\"source\":\"SMS\"}",true));
        assertEquals("WEB",db.queryForObject("select source from reading where meter_id=? and period=?",String.class,cold,Readings.period()));
        assertEquals(409,post(resident,submit,"{\"value\":125}",true));
        assertEquals(403,post(resident,path+"/approve","{}",true));
        assertEquals(409,post(manager,path+"/approve","{}",true));
        assertEquals(204,post(resident,path+"/correct","{\"value\":126}",true));
        assertEquals(204,post(resident,path+"/withdraw","{}",true));
        assertEquals("VOID",db.queryForObject("select status from reading where meter_id=? and period=?",String.class,cold,Readings.period()));
        assertTrue(get(resident,"/api/meters").body().contains("MISSING"));
        assertEquals(204,post(resident,submit,"{\"value\":125}",true));
        assertEquals(404,post(resident,"/api/meters/"+other+"/withdraw","{}",true));
        String previous=java.time.YearMonth.from(Readings.period()).minusMonths(1).toString();
        assertEquals(200,get(resident,"/api/meters?month="+previous).statusCode());
        assertEquals(409,post(resident,path+"/correct?month="+previous,"{\"value\":127}",true));
        assertEquals(400,get(resident,"/api/meters?month=2099-01").statusCode());
        assertEquals(400,post(manager,path+"/correct","{\"value\":125,\"reason\":\"\"}",true));
        assertEquals(204,post(manager,path+"/correct","{\"value\":125,\"reason\":\"Confirmed with resident\"}",true));
        assertEquals(204,post(manager,path+"/approve","{}",true));assertEquals(204,post(manager,path+"/approve","{}",true));
        assertTrue(get(manager,path+"/history").body().contains("Confirmed with resident"));
        assertEquals(409,post(resident,path+"/correct","{\"value\":130}",true));
        assertEquals(409,post(resident,path+"/withdraw","{}",true));
        assertEquals(400,post(manager,path+"/withdraw","{}",true));
        assertEquals(204,post(manager,path+"/withdraw","{\"reason\":\"Wrong apartment\"}",true));
        assertEquals(204,post(manager,submit,"{\"value\":125,\"source\":\"PHONE\"}",true));
        assertEquals(204,post(manager,path+"/approve","{}",true));
        assertEquals(403,get(resident,"/api/sms").statusCode());
        assertEquals(403,post(resident,"/api/sms","{\"sender\":\"demo\",\"text\":\"CW14 215\"}",true));
        assertEquals(403,post(manager,"/hooks/sms","{\"messageId\":\"1\",\"sender\":\"demo\",\"text\":\"CW14 215\"}",false));
        assertEquals(204,post(manager,"/api/sms","{\"sender\":\"demo\",\"text\":\"CW14 215\"}",true));
        long smsId=db.queryForObject("select id from sms_message where status='NEW'",Long.class);
        assertEquals(204,post(manager,"/api/sms/"+smsId+"/record","{\"meterId\":"+other+",\"value\":215}",true));
        assertEquals(404,post(manager,"/api/sms/"+smsId+"/record","{\"meterId\":"+other+",\"value\":215}",true));
        assertEquals("SMS",db.queryForObject("select source from reading where meter_id=? and period=?",String.class,other,Readings.period()));
        assertEquals(204,post(manager,"/api/meters/"+other+"/approve","{}",true));
        assertEquals(403,get(resident,"/api/export").statusCode());assertEquals(409,get(manager,"/api/export").statusCode());
        var ids=db.queryForList("select id from meter where manual and id not in (?,?)",Long.class,cold,other);
        for(long id:ids){String p="/api/meters/"+id;assertEquals(204,post(manager,p+"/reading","{\"value\":2000,\"source\":\"PHONE\"}",true));assertEquals(204,post(manager,p+"/approve","{}",true));}
        var export=get(manager,"/api/export");assertEquals(200,export.statusCode());assertTrue(export.body().contains("CW12"));assertTrue(export.body().contains("125.000"));
        String registration="{\"address\":\"New demo house\",\"apartment\":\"7\",\"kind\":\"GAS\",\"unit\":\"m³\",\"reference\":\"NEW7\",\"manual\":true}";
        assertEquals(403,post(resident,"/api/meters",registration,true));
        assertEquals(204,post(manager,"/api/meters",registration,true));
        assertEquals(409,post(manager,"/api/meters",registration,true));
        assertTrue(get(manager,"/api/meters").body().contains("NEW7"));
        assertFalse(get(resident,"/api/meters").body().contains("NEW7"));
        assertEquals(9L,db.queryForObject("select count(*) from event e join reading r on r.id=e.reading_id where r.meter_id=? and r.period=?",Long.class,cold,Readings.period()));
    }
    @Test void validationAndCsv(){assertThrows(RuntimeException.class,()->Readings.validate(new BigDecimal("1.1234")));assertEquals("\"'=1+1\"",Readings.csv("=1+1"));}
}
