package com.example.backend.auth.config;

import com.example.backend.auth.service.JwtService;
import java.util.Arrays;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
public class SecurityConfig {

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http, JwtService jwtService,
	                                        CorsConfigurationSource corsConfigurationSource) throws Exception {
	    http
	            .csrf(csrf -> csrf.disable())
	            .cors(cors -> cors.configurationSource(corsConfigurationSource))
	            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
	            .httpBasic(basic -> basic.disable())
	            .formLogin(form -> form.disable())
	            .addFilterBefore(new JwtAuthenticationFilter(jwtService), UsernamePasswordAuthenticationFilter.class)
	            .exceptionHandling(ex -> ex.authenticationEntryPoint((request, response, e) -> {
	                response.setStatus(401);
	                response.setContentType("application/json");
	                response.getWriter().write("{\"status\":401,\"error\":\"Unauthorized\"}");
	            }))
	            .authorizeHttpRequests(auth -> auth
	                    .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

	                    .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()

	                    .requestMatchers(
	                            "/actuator/health",
	                            "/actuator/health/**",
	                            "/actuator/info"
	                    ).permitAll()

	                    .requestMatchers(
	                            "/",
	                            "/index.html",
	                            "/login",
	                            "/claims",
	                            "/assets/**",
	                            "/favicon.svg",
	                            "/icons.svg",
	                            "/vite.svg"
	                    ).permitAll()

	                    .requestMatchers("/api/**").authenticated()

	                    .anyRequest().denyAll());
	    return http.build();
	}

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

   
    @Bean
    UserDetailsService noDefaultUserDetailsService() {
        return username -> {
            throw new UsernameNotFoundException("Not used");
        };
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource(@Value("${app.cors.allowed-origins}") String allowedOrigins) {
        List<String> origins = Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(origins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
        config.setAllowCredentials(false);
        config.setMaxAge(3600L);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}