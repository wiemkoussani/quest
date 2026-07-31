package com.africinvest.app;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
@Order(4)
public class RestSecurityConfig {

  private static final String[] AUTH_LIST = { //
      "/rest/v2/api-docs", //
      "/rest/configuration/ui", //
      "/rest/swagger-resources", //
      "/rest/configuration/security", //
      "/rest/swagger-ui.html", //
      "/rest/webjars/**" //
  };

  @Bean
  SecurityFilterChain restFilterChain(HttpSecurity http) throws Exception {
    http
        .securityMatcher("/rest/**")
        .csrf(AbstractHttpConfigurer::disable)
        .authorizeHttpRequests(requests -> requests
            .requestMatchers(AUTH_LIST).denyAll()
            .anyRequest().permitAll()
        );
    return http.build();
  }
}
