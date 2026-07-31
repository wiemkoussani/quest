package com.africinvest.app;

import com.africinvest.erp.service.impl.authentication.CompanyAuthProvider;
import com.africinvest.erp.service.impl.authentication.CompanyAuthenticationFailureHandler;
import com.africinvest.erp.service.impl.authentication.CompanyAuthenticationSuccessHandler;
import com.africinvest.erp.service.impl.authentication.CompanyLogoutHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.channel.ChannelProcessingFilter;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@Order(0)
@RequiredArgsConstructor
@SuppressWarnings("deprecation")
public class CompanyPortalSecurityConfig {

  private static final String[] SWAGGER_PATTERNS = {
      "/company-portal/v2/api-docs",
      "/company-portal/configuration/ui",
      "/company-portal/swagger-resources",
      "/company-portal/configuration/security",
      "/company-portal/swagger-ui.html",
      "/company-portal/webjars/**"
  };

  private final CorsFilter corsFilter;
  private final CompanyAuthenticationFailureHandler companyAuthFailureHandler;
  private final CompanyAuthenticationSuccessHandler companyAuthSuccessHandler;
  private final CompanyAuthProvider companyAuthProvider;
  private final CompanyLogoutHandler logoutHandler;
  private final JwtFilter jwtFilter;

  @Bean
  public AuthenticationManager companyAuthenticationManager() {
    return new ProviderManager(companyAuthProvider);
  }

  @Bean
  public SecurityFilterChain companyPortalSecurityFilterChain(HttpSecurity http) throws Exception {

    http.addFilterBefore(corsFilter, ChannelProcessingFilter.class);

    http
        .securityMatcher(
            new OrRequestMatcher(
                new AntPathRequestMatcher("/company-portal/**"),
                new AntPathRequestMatcher("/auth-company/**")
            )
        )
        .csrf(AbstractHttpConfigurer::disable)
        .sessionManagement(session -> session
            .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authenticationManager(companyAuthenticationManager())
        .authorizeHttpRequests(authorize -> authorize
            // Logout endpoint
            .requestMatchers(
                new AntPathRequestMatcher("/company-portal/auth-company/logout-ws"),
                new AntPathRequestMatcher("/company-portal/auth-company/logout-ws/**")
            ).permitAll()
            // Auth pages and assets
            .requestMatchers(new AntPathRequestMatcher("/company-portal/auth-company/**")).permitAll()
            // Static resources
            .requestMatchers(
                new AntPathRequestMatcher("/company-portal/static/**"),
                new AntPathRequestMatcher("/company-portal/css/**"),
                new AntPathRequestMatcher("/company-portal/js/**"),
                new AntPathRequestMatcher("/company-portal/images/**"),
                new AntPathRequestMatcher("/company-portal/assets/**"),
                new AntPathRequestMatcher("/company-portal/*.js"),
                new AntPathRequestMatcher("/company-portal/*.css"),
                new AntPathRequestMatcher("/company-portal/*.html")
            ).permitAll()
            // Authenticated endpoints
            .requestMatchers(new AntPathRequestMatcher("/company-portal/erp/**")).authenticated()
            // Deny swagger
            .requestMatchers(
                java.util.Arrays.stream(SWAGGER_PATTERNS)
                    .map(AntPathRequestMatcher::new)
                    .toArray(AntPathRequestMatcher[]::new)
            ).denyAll()
            .anyRequest().authenticated())
        .formLogin(form -> form
            .loginPage("/company-portal/auth-company/login.html")
            .loginProcessingUrl("/company-portal/auth-company/company-login-ws")
            .usernameParameter("username")
            .passwordParameter("password")
            .failureHandler(companyAuthFailureHandler)
            .successHandler(companyAuthSuccessHandler)
            .permitAll())
        .httpBasic(basic -> basic
            .authenticationEntryPoint((request, response, authException) ->
                response.sendError(HttpStatus.FORBIDDEN.value(),
                    HttpStatus.FORBIDDEN.getReasonPhrase())))
        .logout(logout -> logout
            .logoutRequestMatcher(
                new OrRequestMatcher(
                    new AntPathRequestMatcher("/company-portal/auth-company/logout-ws", "POST"),
                    new AntPathRequestMatcher("/company-portal/auth-company/logout-ws", "GET")
                )
            )
            .logoutSuccessUrl("/company-portal/auth-company/login.html")
            .addLogoutHandler(logoutHandler)
            .deleteCookies("JSESSIONID", "companyPortal_Authorization")
            .invalidateHttpSession(true)
            .clearAuthentication(true)
            .permitAll());

    http.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

    return http.build();
  }
}