package com.africinvest.app;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
@Order(3)
public class SwaggerSecurityConfig {

  public static final String SWAGGER_REALM_NAME = "swagger.com";
  private static final String[] AUTH_LIST = {
      "/documentation/v2/api-docs/**",
      "/documentation/v3/api-docs/**",
      "/documentation/configuration/ui",
      "/documentation/swagger-resources",
      "/documentation/configuration/security",
      "/documentation/swagger-ui/**",
      "/documentation/webjars/**"
  };

  private final String swaggerUsername;
  private final String swaggerPassword;

  public SwaggerSecurityConfig(
      @Value("${swagger.username:admin}") String swaggerUsername,
      @Value("${swagger.password:admin}") String swaggerPassword
  ) {
    this.swaggerUsername = swaggerUsername;
    this.swaggerPassword = swaggerPassword;
  }

  @Bean
  public InMemoryUserDetailsManager inMemoryAuthManager(BCryptPasswordEncoder passwordEncoder) {
    String username = (swaggerUsername != null && !swaggerUsername.isEmpty()) ? swaggerUsername : "admin";
    String password = (swaggerPassword != null && !swaggerPassword.isEmpty()) ? swaggerPassword : "admin";

    UserDetails user = User.builder()
        .username(username)
        .password(passwordEncoder.encode(password))
        .roles("SWAGGER")
        .build();
    return new InMemoryUserDetailsManager(user);
  }

  @Bean
  SecurityFilterChain swaggerFilterChain(HttpSecurity http) throws Exception {
    http
        .securityMatcher("/documentation/**")
        .csrf(AbstractHttpConfigurer::disable)
        .authorizeHttpRequests(requests -> requests
            .requestMatchers(AUTH_LIST)
            .authenticated())
        .httpBasic(basic -> basic
            .realmName(SWAGGER_REALM_NAME)
            .authenticationEntryPoint(new CustomAuthenticationEntryPoint()));
    return http.build();
  }

  @Bean
  @Primary
  public BCryptPasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }
}
