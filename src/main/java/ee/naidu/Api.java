package ee.naidu;

import java.security.Principal;
import java.time.*;
import java.util.*;
import org.springframework.http.*;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
class Api {
    private final Readings readings;
    private final Registry registry;
    private final org.springframework.jdbc.core.JdbcTemplate db;
    Api(Readings readings,Registry registry,org.springframework.jdbc.core.JdbcTemplate db){this.readings=readings;this.registry=registry;this.db=db;}
    @GetMapping("/health") Map<String,String> health(){db.queryForObject("select 1",Integer.class);return Map.of("status","up");}
    @GetMapping("/api/csrf") Map<String,String> csrf(CsrfToken token){return Map.of("token",token.getToken());}
    @GetMapping("/api/me") Map<String,Object> me(Principal p){var a=readings.account(p.getName());return Map.of("email",a.email(),"role",a.role(),"period",Readings.period().toString());}
    @PostMapping("/api/meters") @ResponseStatus(HttpStatus.NO_CONTENT) void add(Principal p,@RequestBody Registry.NewMeter meter){registry.add(readings.account(p.getName()),meter);}
    @GetMapping("/api/meters") List<Readings.Meter> meters(Principal p,@RequestParam(required=false) String month){return readings.meters(readings.account(p.getName()),Readings.selected(month));}
    @PostMapping("/api/meters/{id}/reading") @ResponseStatus(HttpStatus.NO_CONTENT) void submit(Principal p,@PathVariable long id,@RequestBody Readings.Entry entry,@RequestParam(required=false) String month){Readings.writable(month);readings.submit(readings.account(p.getName()),id,entry);}
    @PostMapping("/api/meters/{id}/correct") @ResponseStatus(HttpStatus.NO_CONTENT) void correct(Principal p,@PathVariable long id,@RequestBody Readings.Correction change,@RequestParam(required=false) String month){Readings.writable(month);readings.correct(readings.account(p.getName()),id,change);}
    @PostMapping("/api/meters/{id}/approve") @ResponseStatus(HttpStatus.NO_CONTENT) void approve(Principal p,@PathVariable long id,@RequestParam(required=false) String month){Readings.writable(month);readings.approve(readings.account(p.getName()),id);}
    @PostMapping("/api/meters/{id}/withdraw") @ResponseStatus(HttpStatus.NO_CONTENT) void withdraw(Principal p,@PathVariable long id,@RequestBody Readings.Withdrawal change,@RequestParam(required=false) String month){Readings.writable(month);readings.withdraw(readings.account(p.getName()),id,change);}
    @GetMapping("/api/meters/{id}/history") List<Map<String,Object>> history(Principal p,@PathVariable long id){return readings.history(readings.account(p.getName()),id);}
    @GetMapping("/api/export") ResponseEntity<String> export(Principal p,@RequestParam(required=false) String month){var selected=Readings.selected(month);return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=readings-"+selected+".csv").contentType(MediaType.parseMediaType("text/csv;charset=UTF-8")).body(readings.export(readings.account(p.getName()),selected));}
}

@RestControllerAdvice
class ApiErrors {
    @ExceptionHandler(ResponseStatusException.class) ResponseEntity<Map<String,String>> failure(ResponseStatusException e){return ResponseEntity.status(e.getStatusCode()).body(Map.of("code",Objects.requireNonNullElse(e.getReason(),"ERROR")));}
}
