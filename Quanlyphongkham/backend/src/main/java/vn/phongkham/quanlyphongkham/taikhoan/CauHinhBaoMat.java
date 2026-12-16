package vn.phongkham.quanlyphongkham.taikhoan;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class CauHinhBaoMat {

    @Bean
    PasswordEncoder boMaHoaMatKhau() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    SecurityFilterChain boLocBaoMat(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(quyen -> quyen
                    .dispatcherTypeMatchers(DispatcherType.ERROR, DispatcherType.FORWARD).permitAll()
                    .requestMatchers(HttpMethod.GET, "/", "/index.html", "/phong-kham.css", "/phong-kham.js",
                            "/health", "/doctors", "/doctors/*/slots", "/api/xac-thuc/csrf").permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/xac-thuc/dang-ky").permitAll()
                    .requestMatchers("/api/benh-nhan/**").hasRole("BENH_NHAN")
                    .requestMatchers("/api/bac-si/**").hasRole("BAC_SI")
                    .requestMatchers("/api/quan-tri/**").hasRole("QUAN_TRI")
                    .requestMatchers("/api/lich-kham/*/ho-so").hasAnyRole("BENH_NHAN", "BAC_SI")
                    .anyRequest().authenticated())
                .requestCache(cache -> cache.disable())
                .formLogin(login -> login
                    .loginProcessingUrl("/api/xac-thuc/dang-nhap")
                    .usernameParameter("email")
                    .passwordParameter("matKhau")
                    .successHandler((req, res, auth) -> res.setStatus(HttpServletResponse.SC_NO_CONTENT))
                    .failureHandler((req, res, error) -> res.sendError(HttpServletResponse.SC_UNAUTHORIZED))
                    .permitAll())
                .logout(logout -> logout.logoutUrl("/api/xac-thuc/dang-xuat")
                    .deleteCookies("JSESSIONID")
                    .logoutSuccessHandler((req, res, auth) -> res.setStatus(HttpServletResponse.SC_NO_CONTENT)))
                .exceptionHandling(loi -> loi
                    .authenticationEntryPoint((req, res, ex) -> res.sendError(HttpServletResponse.SC_UNAUTHORIZED))
                    .accessDeniedHandler((req, res, ex) -> res.sendError(HttpServletResponse.SC_FORBIDDEN)));
        return http.build();
    }
}
