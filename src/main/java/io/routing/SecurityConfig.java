package io.routing;
import org.springframework.context.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;
@Configuration
public class SecurityConfig {
 @Bean SecurityFilterChain security(HttpSecurity http,@Value("${ROUTING_JWT_SECRET:}") String secret) throws Exception {
 http.csrf(c->c.disable()).sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
 if(secret.isBlank()) http.authorizeHttpRequests(a->a.anyRequest().permitAll());
 else {
 byte[] key=Base64.getDecoder().decode(secret);
 if(key.length<32) throw new IllegalArgumentException("JWT secret must be at least 32 bytes");
 JwtDecoder decoder=NimbusJwtDecoder.withSecretKey(new SecretKeySpec(key,"HmacSHA256")).macAlgorithm(MacAlgorithm.HS256).build();
 http.authorizeHttpRequests(a->a.requestMatchers("/actuator/health","/actuator/prometheus").permitAll().anyRequest().authenticated()).oauth2ResourceServer(o->o.jwt(j->j.decoder(decoder)));
 }
 return http.build();
 }
}