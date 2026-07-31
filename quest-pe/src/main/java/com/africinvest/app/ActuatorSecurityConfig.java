package com.africinvest.app;


import static org.springframework.security.config.Customizer.withDefaults;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;


@Configuration
@Order(-1)
public class ActuatorSecurityConfig {

  @Value("${spring.boot.admin.client.instance.metadata.user.name}")
  private String actuatorUsername;

  @Value("${spring.boot.admin.client.instance.metadata.user.password}")
  private String actuatorPassword;


  @Bean
  SecurityFilterChain actuatorFilterChain(HttpSecurity http) throws Exception {
    http.csrf(AbstractHttpConfigurer::disable);
    http.securityMatcher("/v2/actuator/**").authorizeHttpRequests(requests -> requests.anyRequest().hasRole("ACTUATOR"))
        .httpBasic(withDefaults());
    return http.build();
  }

  @Bean
  InMemoryUserDetailsManager inMemoryAuthManager() throws Exception {
    return new InMemoryUserDetailsManager(User.builder().username(actuatorUsername).build());
  }

  @Bean
  @Primary
  public BCryptPasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }
}
