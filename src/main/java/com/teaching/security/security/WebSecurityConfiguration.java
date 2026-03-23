package com.teaching.security.security;

import com.teaching.security.security.dto.enums.UserPermission;
import com.teaching.security.security.dto.enums.UserRoles;
import com.teaching.security.security.filters.VerifyToken;
import com.teaching.security.security.service.SecurityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;

@Configuration
@EnableWebSecurity
public class WebSecurityConfiguration {

  @Autowired
  SecurityService securityService;

  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http) {

    return http.cors(cors -> cors.configurationSource(request -> {
      CorsConfiguration config = new CorsConfiguration();
      return config;
    }))
        .authorizeHttpRequests(authorize -> authorize.requestMatchers("/auth/login").permitAll()
            .requestMatchers("/backoffice/*").hasRole(UserRoles.ADMINISTRATOR.name())
            .anyRequest().authenticated())
        .csrf(csrf -> csrf.disable())
        .addFilterAfter(new VerifyToken(securityService), UsernamePasswordAuthenticationFilter.class)
        .build();
  }

  @Bean
  public UserDetailsService userDetailsService() {
    return new InMemoryUserDetailsManager(
        User.withUsername("zibug")
            .password("pass")
            .roles("ADMIN")
            .build());
  }
}
