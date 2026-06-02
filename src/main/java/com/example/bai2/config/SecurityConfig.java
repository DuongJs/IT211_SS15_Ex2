package com.example.bai2.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Vô hiệu hóa CSRF cho ứng dụng REST API phi trạng thái (stateless / token-based).
            // Do client (ví dụ: mobile app) sẽ gửi token trong header (Authorization) thay vì dùng cookie như trình duyệt,
            // nên không còn lỗ hổng lợi dụng session cookie mặc định, từ đó có thể tắt CSRF an toàn.
            .csrf(AbstractHttpConfigurer::disable)

            // Xóa bỏ tính năng Form Login mặc định (bởi nó chỉ phù hợp với web truyền thống dùng MVC và redirect)
            .formLogin(AbstractHttpConfigurer::disable)

            // Vô hiệu hóa http basic mặc định
            .httpBasic(AbstractHttpConfigurer::disable)

            // Đảm bảo không tạo session (stateless) cho việc lưu SecurityContext
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            // Cấu hình phân quyền (Authorization)
            .authorizeHttpRequests(auth -> auth
                // Cho phép truy cập công khai đến các endpoint đăng ký, đăng nhập
                .requestMatchers("/api/auth/register", "/api/auth/login").permitAll()
                // Yêu cầu xác thực với tất cả các request khác nằm trong /api/**
                .requestMatchers("/api/**").authenticated()
                // Với các đường dẫn khác (nếu có, ví dụ Swagger, Actuator), cho phép qua, hoặc cấu hình theo nhu cầu thực tế
                .anyRequest().permitAll()
            );

        return http.build();
    }
}

