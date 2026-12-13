package com.beautyzone.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        // Customers return to the page they wanted; admins always land on the dashboard.
        SavedRequestAwareAuthenticationSuccessHandler customerHandler = new SavedRequestAwareAuthenticationSuccessHandler();
        customerHandler.setDefaultTargetUrl("/customer/bookings");

        AuthenticationSuccessHandler success = (request, response, auth) -> {
            boolean admin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
            if (admin) {
                response.sendRedirect(request.getContextPath() + "/admin/dashboard");
            } else {
                customerHandler.onAuthenticationSuccess(request, response, auth);
            }
        };

        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/services", "/services/**", "/login", "/register", "/error",
                        "/css/**", "/js/**", "/images/**", "/uploads/**",
                        "/api/services/**", "/api/slots/**").permitAll()
                .requestMatchers("/admin/**", "/api/admin/**").hasRole("ADMIN")
                .requestMatchers("/customer/**").hasRole("CUSTOMER")
                .anyRequest().authenticated())
            .formLogin(form -> form
                .loginPage("/login")
                .successHandler(success)
                .failureUrl("/login?error")
                .permitAll())
            .logout(logout -> logout
                .logoutSuccessUrl("/login?logout")
                .permitAll());
        return http.build();
    }
}
