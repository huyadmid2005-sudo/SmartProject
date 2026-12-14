package com.smartproject;
import java.util.*;import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;import org.springframework.context.annotation.*;import org.springframework.security.config.annotation.web.builders.HttpSecurity;import org.springframework.security.config.http.SessionCreationPolicy;import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;import org.springframework.security.oauth2.jwt.*;import org.springframework.security.oauth2.jose.jws.MacAlgorithm;import org.springframework.security.web.SecurityFilterChain;import org.springframework.web.cors.*;
@Configuration class SecurityConfig {
 @Bean BCryptPasswordEncoder encoder(){return new BCryptPasswordEncoder(12);}
 @Bean SecretKeySpec key(@Value("${app.jwt.secret}") String s){byte[] b=Base64.getDecoder().decode(s);if(b.length<32)throw new IllegalArgumentException("JWT secret too short");return new SecretKeySpec(b,"HmacSHA256");}
 @Bean JwtEncoder jwtEncoder(SecretKeySpec key){return new NimbusJwtEncoder(new com.nimbusds.jose.jwk.source.ImmutableSecret<>(key));}
 @Bean JwtDecoder jwtDecoder(SecretKeySpec key){var d=NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();d.setJwtValidator(JwtValidators.createDefaultWithIssuer("smartproject"));return d;}
 @Bean UrlBasedCorsConfigurationSource cors(@Value("${app.web.url}") String url){var c=new CorsConfiguration();c.setAllowedOrigins(List.of(url));c.setAllowedMethods(List.of("GET","POST","PATCH","PUT","DELETE","OPTIONS"));c.setAllowedHeaders(List.of("Authorization","Content-Type"));var s=new UrlBasedCorsConfigurationSource();s.registerCorsConfiguration("/**",c);return s;}
 @Bean SecurityFilterChain chain(HttpSecurity h,UrlBasedCorsConfigurationSource cors)throws Exception{return h.cors(c->c.configurationSource(cors)).csrf(c->c.disable()).sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS)).authorizeHttpRequests(a->a.requestMatchers("/actuator/health","/api/v1/auth/login").permitAll().anyRequest().authenticated()).oauth2ResourceServer(o->o.jwt(j->{})).build();}
}
