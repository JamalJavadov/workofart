package org.example.attproject.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * Spring Security konfiqurasiyası - JWT əsaslı autentifikasiya və avtorizasiya
 * Bu class aplikasiyanın təhlükəsizlik siyasətini müəyyən edir:
 * - JWT token yoxlaması
 * - CORS siyasəti
 * - Session idarəetməsi (stateless)
 * - Exception handling
 */
@Slf4j
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
@EnableMethodSecurity(prePostEnabled = true, securedEnabled = true)
public class SecurityConfiguration {

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final AuthenticationManager authenticationManager;

    // CORS origins-ləri application.properties faylından oxuyuruq
    @Value("${spring.app.cors.allowed-origins}")
    private List<String> allowedOrigins;

    // Public endpoint-lər (autentifikasiya tələb olunmur)
    private static final String[] PUBLIC_ENDPOINTS = {
            "/api/v1/auth/**",
            "/api/v1/user/**",
            "/api/v1/exam/**",
            "/api/v1/answer/**",
            "/api/v1/exam-result/**",
            "/api/v1/user/login",
            "/actuator/health",  // Health check
            "/swagger-ui/**",    // Swagger (dev environment üçün)
            "/v3/api-docs/**"
    };

    /**
     * Əsas Security Filter Chain konfiqurasiyası
     *
     * Niyə bu konfiqurasiya vacibdir?
     * 1. STATELESS session - JWT token istifadə etdiyimiz üçün server tərəfdə session saxlamırıq
     * 2. CSRF disabled - REST API üçün lazım deyil (JWT öz-özünü qoruyur)
     * 3. JWT Filter - hər sorğunu yoxlamaq üçün custom filter əlavə edirik
     * 4. Exception Handling - 401/403 xətaları üçün düzgün JSON cavablar göndəririk
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // CORS aktivləşdirmə - frontend-dən gələn sorğuları qəbul etmək üçün
                .cors(Customizer.withDefaults())

                // CSRF qorumasını söndürürük - REST API üçün lazım deyil
                // Səbəb: JWT token özü CSRF hücumlarından qoruyur
                .csrf(AbstractHttpConfigurer::disable)

                // URL-ə əsaslı icazə qaydaları
                .authorizeHttpRequests(auth -> auth
                        // Public endpoint-lər - hamı daxil ola bilər
                        .requestMatchers(PUBLIC_ENDPOINTS).permitAll()

                        // OPTIONS metoduna icazə (CORS preflight üçün)
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // Qalan bütün endpoint-lər autentifikasiya tələb edir
                        .anyRequest().authenticated()
                )

                // Session idarəetməsi - STATELESS (JWT ilə işləyirik)
                // Səbəb: Server tərəfdə session saxlamırıq, hər sorğuda JWT göndərilir
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                // AuthenticationManager qoşuluşu
                .authenticationManager(authenticationManager)

                // JWT filterini əlavə edirik - UsernamePasswordAuthenticationFilter-dən əvvəl
                // Səbəb: Hər sorğuda JWT tokeni yoxlamalıyıq
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)

                // Exception handling - autentifikasiya və avtorizasiya xətaları üçün
                .exceptionHandling(exception -> exception
                        // 401 Unauthorized - token yoxdur və ya etibarsızdır
                        .authenticationEntryPoint((request, response, authException) -> {
                            log.warn("Autentifikasiya xətası: {} - {}",
                                    request.getRequestURI(), authException.getMessage());

                            response.setStatus(HttpStatus.UNAUTHORIZED.value());
                            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                            response.setCharacterEncoding("UTF-8");

                            String jsonResponse = String.format(
                                    "{\"error\":\"Unauthorized\",\"message\":\"%s\",\"path\":\"%s\"}",
                                    authException.getMessage(),
                                    request.getRequestURI()
                            );
                            response.getWriter().write(jsonResponse);
                        })

                        // 403 Forbidden - token düzgündür, amma icazə yoxdur
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            log.warn("Giriş rədd edildi: {} - {}",
                                    request.getRequestURI(), accessDeniedException.getMessage());

                            response.setStatus(HttpStatus.FORBIDDEN.value());
                            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                            response.setCharacterEncoding("UTF-8");

                            String jsonResponse = String.format(
                                    "{\"error\":\"Forbidden\",\"message\":\"Bu əməliyyat üçün icazəniz yoxdur\",\"path\":\"%s\"}",
                                    request.getRequestURI()
                            );
                            response.getWriter().write(jsonResponse);
                        })
                );

        return http.build();
    }

    /**
     * CORS konfiqurasiyası - Cross-Origin Resource Sharing
     *
     * Niyə lazımdır?
     * Frontend (məs. React, Angular) fərqli portda və ya domeində işləyir
     * Browser təhlükəsizlik səbəbi ilə fərqli origin-dən gələn sorğuları bloklayır
     * CORS konfiqurasiyası hansı domain-lərin API-yə müraciət edə biləcəyini müəyyən edir
     *
     * Təhlükəsizlik nöqteyi-nəzərindən:
     * - Allowed origins-i məhdudlaşdırırıq (bütün domainlərə yox!)
     * - Credentials: true - cookie və authorization header göndərməyə icazə
     * - Müəyyən HTTP metodlarına icazə veririk
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        // İcazə verilən origin-lər (application.properties-dən)
        // Production-da yalnız real frontend URL-i olmalıdır
        config.setAllowedOrigins(allowedOrigins);

        // İcazə verilən HTTP metodları
        config.setAllowedMethods(Arrays.asList(
                HttpMethod.GET.name(),
                HttpMethod.POST.name(),
                HttpMethod.PUT.name(),
                HttpMethod.PATCH.name(),
                HttpMethod.DELETE.name(),
                HttpMethod.OPTIONS.name()
        ));

        // İcazə verilən header-lər
        // "*" istifadə edirik, amma production-da daha spesifik ola bilər:
        // Authorization, Content-Type, Accept, X-Requested-With
        config.setAllowedHeaders(List.of("*"));

        // Frontend-in header-ləri oxuya bilməsi üçün
        config.setExposedHeaders(Arrays.asList(
                "Authorization",
                "Content-Type",
                "X-Total-Count"  // Pagination üçün
        ));

        // Cookie və Authorization header göndərməyə icazə
        // JWT Bearer token göndərmək üçün vacibdir
        config.setAllowCredentials(true);

        // Preflight sorğuların keş müddəti (saniyə ilə)
        // Browser bu müddət ərzində OPTIONS sorğusunu təkrar göndərməyəcək
        config.setMaxAge(3600L);

        // Bütün URL-lərə bu konfiqurasiyanı tətbiq edirik
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        return source;
    }
}