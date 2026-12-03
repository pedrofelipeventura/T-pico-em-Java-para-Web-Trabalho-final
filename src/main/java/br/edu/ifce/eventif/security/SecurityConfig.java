package br.edu.ifce.eventif.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // RS04: a ordem importa, a primeira regra que casar vence
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/eventos/**", "/cadastro", "/login", "/css/**", "/error").permitAll()
                .requestMatchers("/organizador/**").hasRole("ORGANIZADOR")
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/inscricoes/**", "/certificados/**").hasRole("PARTICIPANTE")
                .anyRequest().authenticated())
            // RS01: login por formulario proprio
            .formLogin(form -> form
                .loginPage("/login")
                .usernameParameter("email")
                .passwordParameter("senha")
                .defaultSuccessUrl("/")
                .permitAll())
            .logout(logout -> logout
                .logoutSuccessUrl("/login?logout")
                .permitAll());
        // A protecao CSRF fica ligada (padrao do Spring Security)
        return http.build();
    }

    // RS03
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
