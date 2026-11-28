package ee.naidu;
import java.security.Principal;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
class SmsApi {
    private final SmsInbox sms;
    private final Readings readings;
    SmsApi(SmsInbox sms,Readings readings){this.sms=sms;this.readings=readings;}
    @PostMapping("/hooks/sms") @ResponseStatus(HttpStatus.NO_CONTENT) void receive(@RequestHeader(value="X-SMS-Secret",required=false) String key,@RequestBody SmsInbox.Incoming in){sms.receive(key,in);}
    @GetMapping("/api/sms") List<Map<String,Object>> list(Principal p){return sms.list(readings.account(p.getName()));}
    @PostMapping("/api/sms") @ResponseStatus(HttpStatus.NO_CONTENT) void sample(Principal p,@RequestBody SmsInbox.Incoming in){sms.sample(readings.account(p.getName()),in);}
    @PostMapping("/api/sms/{id}/record") @ResponseStatus(HttpStatus.NO_CONTENT) void record(Principal p,@PathVariable long id,@RequestBody SmsInbox.Resolution in){sms.record(readings.account(p.getName()),id,in);}
    @PostMapping("/api/sms/{id}/dismiss") @ResponseStatus(HttpStatus.NO_CONTENT) void dismiss(Principal p,@PathVariable long id){sms.dismiss(readings.account(p.getName()),id);}
}
