package com.example.library.auth.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
            // 微服务 API 一般关闭 csrf（否则 POST 可能被拦）
            .csrf(csrf -> csrf.disable())
            // 允许跨域（可选，但建议先开着排障）
            .cors(Customizer.withDefaults())
            // 关闭默认表单登录/Basic 弹窗（避免 401/302 奇怪行为）
            .formLogin(form -> form.disable())
            .httpBasic(basic -> basic.disable())
            // 放行登录/注册，其余接口需要认证（你后面可以再加 JWT 过滤器）
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/api/v1/auth/register",
                    "/api/v1/auth/login",
                    "/actuator/**"
                ).permitAll()
                .anyRequest().authenticated()
            );

        return http.build();
    }
}
