package com.example.datvexemphim.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.Collections;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity // Cho phép sử dụng @PreAuthorize trong Controller
public class SecurityConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 1. Cấu hình CORS xử lý Pre-flight requests từ React
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                // 2. Vô hiệu hóa CSRF vì dùng JWT (Stateless) - Cực kỳ quan trọng để POST không bị 403
                .csrf(AbstractHttpConfigurer::disable)

                // 3. Thiết lập Session là STATELESS
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // 4. Cấu hình phân quyền
                .authorizeHttpRequests(auth -> auth
                        // --- ENDPOINTS CÔNG KHAI ---
                        .requestMatchers(
                                "/api/public/**",
                                "/api/auth/**",
                                "/api/payment/**",
                                "/api/movies/**",
                                "/api/cinemas/**",
                                "/api/show_times/**",
                                "/api/promotions/**",
                                "/api/rooms/**",
                                "/api/chair/**",
                                "/api/chair-rooms/**",
                                "/api/accounts/public/**",
                                "/api/customers/public/**",
                                "/api/admin/employees/**"
                        ).permitAll()

                        // --- NHÓM BOOKING ---
                        // Sử dụng hasAnyRole để tự động khớp với "ROLE_" đã cấu hình trong CustomUserDetails
                        .requestMatchers("/api/bookings/hold", "/api/bookings/confirm", "/api/bookings/history/**")
                        .hasAnyRole("CUSTOMER", "ADMIN")

                        // --- NHÓM QUẢN TRỊ (ADMIN) ---
                        .requestMatchers("/api/bookings/admin/**", "/api/admin/**")
                        .hasRole("ADMIN")

                        // --- NHÓM NHÂN VIÊN (STAFF) ---
                        .requestMatchers("/api/staff/**")
                        .hasAnyRole("STAFF", "ADMIN")

                        // --- CÁC REQUEST CÒN LẠI ---
                        .anyRequest().authenticated()
                );

        // 5. Thêm Filter JWT trước filter xác thực mặc định
        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        // Cấu hình URL cụ thể của React để an toàn hơn thay vì "*"
        configuration.setAllowedOrigins(Collections.singletonList("http://localhost:5173"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "Cache-Control"));
        configuration.setAllowCredentials(true);
        configuration.setExposedHeaders(Collections.singletonList("Authorization"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}