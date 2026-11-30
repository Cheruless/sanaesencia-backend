package cl.sanaesencia.auth.config;

import cl.sanaesencia.common.seguridad.JwtAuthFilter;
import cl.sanaesencia.common.seguridad.JwtUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Seguridad del servicio: JWT sin estado y rutas públicas de autenticación.
 */
@Configuration
public class SecurityConfig {

    /** Utilidad JWT construida con el secreto y la expiración de la configuración. */
    @Bean
    public JwtUtil jwtUtil(@Value("${jwt.secret}") String secreto,
                           @Value("${jwt.expiration-min}") long expiracionMinutos) {
        return new JwtUtil(secreto, expiracionMinutos);
    }

    /** Codificador de contraseñas (fuerza 10). */
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10);
    }

    /** Cadena de filtros: sin CSRF, sin sesión, JWT en cada petición. */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtUtil jwtUtil) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST,
                                "/auth/register", "/auth/login", "/auth/refresh", "/auth/logout").permitAll()
                        .anyRequest().authenticated())
                .addFilterBefore(new JwtAuthFilter(jwtUtil), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
