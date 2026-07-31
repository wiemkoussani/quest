package com.africinvest.app;

import com.africinvest.erp.service.UserManagement.IInvestorUserService;
import com.africinvest.erp.service.impl.authentication.InvestorAuthProvider;
import com.africinvest.erp.service.impl.authentication.InvestorAuthenticationDetailsSource;
import com.africinvest.erp.service.impl.authentication.InvestorAuthenticationFailureHandler;
import com.africinvest.erp.service.impl.authentication.InvestorAuthenticationSuccessHandler;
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
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.channel.ChannelProcessingFilter;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;

@RequiredArgsConstructor
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@Order(1)
@SuppressWarnings("deprecation")
public class InvestorPortalSecurityConfig {

  private static final int TOKEN_VALIDITY_SECONDS = 300;
  private final CorsFilter corsFilter;
  private final InvestorAuthenticationFailureHandler investorAuthFailureHandler;
  private final InvestorAuthenticationSuccessHandler investorAuthSuccessHandler;
  private final InvestorAuthProvider investorAuthProvider;
  private final InvestorAuthenticationDetailsSource authenticationDetailsSource;
  private final IInvestorUserService investorUserService;

  @Bean
  public AuthenticationManager investorAuthenticationManager() {
    return new ProviderManager(investorAuthProvider);
  }

  @Bean
  public SecurityFilterChain investorPortalSecurityFilterChain(HttpSecurity http) throws Exception {

    http.addFilterBefore(corsFilter, ChannelProcessingFilter.class);

    http
        .securityMatcher(
            new OrRequestMatcher(
                new AntPathRequestMatcher("/portals/**"),
                new AntPathRequestMatcher("/auth-investor/**")
            )
        )
        .csrf(AbstractHttpConfigurer::disable)
        .authenticationManager(investorAuthenticationManager())
        .authorizeHttpRequests(authorize -> authorize
            // Logout endpoint
            .requestMatchers(
                new AntPathRequestMatcher("/portals/auth-investor/logout-ws"),
                new AntPathRequestMatcher("/portals/auth-investor/logout-ws/**"),
                new AntPathRequestMatcher("/auth-investor/logout-ws"),
                new AntPathRequestMatcher("/auth-investor/logout-ws/**")
            ).permitAll()
            // Auth pages and assets
            .requestMatchers(
                new AntPathRequestMatcher("/portals/auth-investor/**"),
                new AntPathRequestMatcher("/auth-investor/**")
            ).permitAll()
            // Static resources
            .requestMatchers(
                new AntPathRequestMatcher("/portals/static/**"),
                new AntPathRequestMatcher("/portals/css/**"),
                new AntPathRequestMatcher("/portals/js/**"),
                new AntPathRequestMatcher("/portals/images/**"),
                new AntPathRequestMatcher("/portals/assets/**"),
                new AntPathRequestMatcher("/portals/*.js"),
                new AntPathRequestMatcher("/portals/*.css"),
                new AntPathRequestMatcher("/portals/*.html")
            ).permitAll()
            // Authenticated endpoints
            .requestMatchers(new AntPathRequestMatcher("/portals/erp/**")).authenticated()
            .requestMatchers(new AntPathRequestMatcher("/portals/investor-portal/**")).authenticated()
            .anyRequest().authenticated())
        .formLogin(form -> form
            .loginPage("/portals/auth-investor/login.html")
            .authenticationDetailsSource(authenticationDetailsSource)
            .defaultSuccessUrl("/portals/investor-portal/index.html", false)
            .loginProcessingUrl("/portals/auth-investor/inv-login-ws")
            .usernameParameter("username")
            .passwordParameter("password")
            .failureHandler(investorAuthFailureHandler)
            .successHandler(investorAuthSuccessHandler)
            .permitAll())
        .httpBasic(basic -> basic
            .authenticationEntryPoint((request, response, authException) ->
                response.sendError(HttpStatus.FORBIDDEN.value(),
                    HttpStatus.FORBIDDEN.getReasonPhrase())))
        .logout(logout -> logout
            .logoutRequestMatcher(
                new OrRequestMatcher(
                    new AntPathRequestMatcher("/portals/auth-investor/logout-ws", "POST"),
                    new AntPathRequestMatcher("/portals/auth-investor/logout-ws", "GET")
                )
            )
            .invalidateHttpSession(true)
            .logoutSuccessUrl("/portals/auth-investor/login.html")
            .deleteCookies("JSESSIONID")
            .clearAuthentication(true)
            .permitAll())
        .rememberMe(remember -> remember
            .rememberMeParameter("remember-me")
            .tokenValiditySeconds(TOKEN_VALIDITY_SECONDS)
            .userDetailsService(investorUserService)
        );

    return http.build();
  }

  @Bean
  public AuthenticationEntryPoint invPortalLoginUrlAuthenticationEntryPoint() {
    return new LoginUrlAuthenticationEntryPoint("/portals/auth-investor/");
  }
}