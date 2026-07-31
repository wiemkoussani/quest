//package com.africinvest.app;
//
//import com.africinvest.erp.service.impl.authentication.CustomLogoutHandler;
//import com.africinvest.erp.service.impl.authentication.CustomLogoutSuccessHandler;
//import java.io.IOException;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.core.annotation.Order;
//import org.springframework.http.HttpStatus;
//import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
//import org.springframework.security.config.http.SessionCreationPolicy;
//import org.springframework.security.core.AuthenticationException;
//import org.springframework.security.oauth2.client.web.HttpSessionOAuth2AuthorizationRequestRepository;
//import org.springframework.security.web.AuthenticationEntryPoint;
//import org.springframework.security.web.access.channel.ChannelProcessingFilter;
//import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
//import lombok.AllArgsConstructor;
//
//
//@Configuration

//@AllArgsConstructor
//@EnableGlobalMethodSecurity(prePostEnabled = true)
//@Order(2)
//public class Oauth2SecurityConfig extends WebSecurityConfigurerAdapter {
//
//  private CorsFilter corsFilter;
//
//  private OAuth2AuthenticationSuccessHandler oauth2AuthSuccessHandler;
//
//  private OAuth2AuthenticationFailureHandler oauth2AuthFailureHandler;
//
//  private CustomOidcUserService customOidcUserService;
//
//  private CustomLogoutHandler logoutHandler;
//
//  private CustomLogoutSuccessHandler logoutSuccessHandler;
//
//  @Override
//  protected void configure(HttpSecurity http) throws Exception {
//    http.addFilterBefore(corsFilter, ChannelProcessingFilter.class)
//        .antMatcher("/v2/**").csrf().disable()
//        .sessionManagement()
//        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
//        .and()
//        .authorizeRequests()
//        .antMatchers("/oauth2/**", "/auth/**", "/login/oauth2/**").permitAll()
//        .antMatchers("/v2/oauth2/**", "/v2/login/oauth2/**").permitAll()
//        .and()
//        .oauth2Client()
//        .and()
//        .oauth2Login()
//        .loginPage("/v2/auth/login.html#/")
//        .successHandler(oauth2AuthSuccessHandler)
//        .failureHandler(oauth2AuthFailureHandler)
//        .authorizationEndpoint()
//        .baseUri("/v2/oauth2/authorization")
//        .authorizationRequestRepository(new HttpSessionOAuth2AuthorizationRequestRepository()) // Add this
//        .and()
//        .redirectionEndpoint()
//        .baseUri("/v2/login/oauth2/code/*")
//        .and()
//        .userInfoEndpoint()
//        .oidcUserService(customOidcUserService)
//        .and()
//        .and().httpBasic()
//        .authenticationEntryPoint(new AuthenticationEntryPoint() {
//          @Override
//          public void commence(HttpServletRequest request, HttpServletResponse response,
//              AuthenticationException authException) throws IOException {
//            response.sendError(HttpStatus.FORBIDDEN.value(),
//                HttpStatus.FORBIDDEN.getReasonPhrase());
//          }
//        })
//        .and()
//        .logout()
//        .logoutUrl("/v2/auth/logout-ws")
//        .logoutSuccessHandler(logoutSuccessHandler)
//        .addLogoutHandler(logoutHandler)
//        .deleteCookies("Authorization")
//        .and()
//        .requiresChannel()
//        .antMatchers()
//        .requiresSecure();
//
//  }
//
//  @Bean
//  public AuthenticationEntryPoint loginUrlauthenticationEntryPoint() {
//    return new LoginUrlAuthenticationEntryPoint("/v2/auth/");
//  }
//}