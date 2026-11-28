package ee.naidu;

import org.springframework.context.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
class Security {
    @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(12); }
    @Bean UserDetailsService users(JdbcTemplate db) {
        return email -> db.query("select email,password_hash,role from account where email=?", (rs,n) ->
            User.withUsername(rs.getString(1)).password(rs.getString(2)).roles(rs.getString(3)).build(), email)
            .stream().findFirst().orElseThrow(() -> new UsernameNotFoundException("Account not found"));
    }
    @Bean SecurityFilterChain filter(HttpSecurity http) throws Exception {
        return http.csrf(c -> c.ignoringRequestMatchers("/hooks/sms")).authorizeHttpRequests(a -> a.requestMatchers("/", "/index.html", "/app.js", "/styles.css", "/api/csrf", "/health", "/error", "/hooks/sms").permitAll().anyRequest().authenticated())
            .formLogin(f -> f.loginPage("/").loginProcessingUrl("/login").successHandler((req,res,auth) -> res.setStatus(204)).failureHandler((req,res,e) -> res.setStatus(401)))
            .logout(l -> l.logoutSuccessHandler((req,res,auth) -> res.setStatus(204)).deleteCookies("JSESSIONID"))
            .exceptionHandling(e -> e.authenticationEntryPoint((req,res,ex) -> res.setStatus(401)))
            .headers(h -> h.contentSecurityPolicy(c -> c.policyDirectives("default-src 'self'; script-src 'self'; style-src 'self'; img-src 'self'; object-src 'none'; base-uri 'none'; frame-ancestors 'none'; form-action 'self'")))
            .build();
    }
}
