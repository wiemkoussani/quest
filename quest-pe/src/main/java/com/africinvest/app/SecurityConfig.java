package com.africinvest.app;

import com.africinvest.erp.service.impl.authentication.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.channel.ChannelProcessingFilter;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.servlet.util.matcher.MvcRequestMatcher;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import org.springframework.web.servlet.handler.HandlerMappingIntrospector;


@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
@Order(2)
@SuppressWarnings("deprecation")
public class SecurityConfig {

    public static final String SWAGGER_REALM_NAME = "swagger.com";

    private final CorsFilter corsFilter;
    private final CustomAuthFailureHandler customAuthFailureHandler;
    private final CustomAuthSuccessHandler customAuthSuccessHandler;
    private final CustomLogoutSuccessHandler logoutSuccessHandler;
    private final CustomAuthProvider customAuthProvider;
    private final CustomLogoutHandler logoutHandler;
    private final InvestorAuthenticationDetailsSource authenticationDetailsSource;
    private final JwtFilter jwtFilter;
    private final OAuth2AuthenticationSuccessHandler oauth2AuthSuccessHandler;
    private final OAuth2AuthenticationFailureHandler oauth2AuthFailureHandler;
    private final CustomOidcUserService customOidcUserService;

    @Bean
    @Primary
    public AuthenticationManager authenticationManager() {
        return new ProviderManager(customAuthProvider);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    MvcRequestMatcher.Builder mvc(HandlerMappingIntrospector introspector) {
        return new MvcRequestMatcher.Builder(introspector).servletPath("/v2");
    }

    @Bean
    public SecurityFilterChain erpSecurityFilterChain(HttpSecurity http, MvcRequestMatcher.Builder mvc) throws Exception {

        http.addFilterBefore(corsFilter, ChannelProcessingFilter.class);

        http
                .securityMatcher(
                        new OrRequestMatcher(
                                new AntPathRequestMatcher("/v2/**"),
                                new AntPathRequestMatcher("/auth/**"),
                                new AntPathRequestMatcher("/erp-v2/**")
                        )
                )
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                .authorizeHttpRequests(authorize -> authorize
                        // Auth endpoints
                        .requestMatchers(new AntPathRequestMatcher("/auth/**")).permitAll()
                        .requestMatchers(mvc.pattern("/auth/**")).permitAll()
                        .requestMatchers(new AntPathRequestMatcher("/auth/login.html")).permitAll()
                        .requestMatchers(mvc.pattern("/auth/login.html")).permitAll()
                        .requestMatchers(new AntPathRequestMatcher("/v2/auth/logout-ws", "POST")).permitAll()
                        // WebSocket endpoints
                        .requestMatchers(mvc.pattern("/ws/**")).permitAll()
                        .requestMatchers(mvc.pattern("/topic/**"), mvc.pattern("/queue/**"), mvc.pattern("/app/**")).permitAll()
                        // OAuth2 endpoints
                        .requestMatchers(new AntPathRequestMatcher("/oauth2/**")).permitAll()
                        .requestMatchers(new AntPathRequestMatcher("/login/oauth2/**")).permitAll()
                        .requestMatchers(mvc.pattern("/oauth2/**")).permitAll()
                        .requestMatchers(mvc.pattern("/login/oauth2/**")).permitAll()
                        // Static resources (not behind /v2)
                        .requestMatchers(new AntPathRequestMatcher("/privacy.html")).permitAll()
                        .requestMatchers(new AntPathRequestMatcher("/static/**")).permitAll()
                        .requestMatchers(new AntPathRequestMatcher("/css/**")).permitAll()
                        .requestMatchers(new AntPathRequestMatcher("/js/**")).permitAll()
                        .requestMatchers(new AntPathRequestMatcher("/images/**")).permitAll()
                        .requestMatchers(new AntPathRequestMatcher("/*.js")).permitAll()
                        .requestMatchers(new AntPathRequestMatcher("/*.css")).permitAll()
                        .requestMatchers(new AntPathRequestMatcher("/*.html")).permitAll()
                        .requestMatchers(new AntPathRequestMatcher("/error")).permitAll()
                        .requestMatchers(new AntPathRequestMatcher("/error/**")).permitAll()
                        // Authenticated endpoints under /v2
                        .requestMatchers(mvc.pattern("/erp/**")).authenticated()
                        .requestMatchers(mvc.pattern("/mobile/**")).authenticated()
                        .requestMatchers(mvc.pattern("/erp-v2/**")).authenticated()
                        // Deny swagger
                        .requestMatchers(
                                mvc.pattern("/v2/api-docs"),
                                mvc.pattern("/configuration/ui"),
                                mvc.pattern("/swagger-resources"),
                                mvc.pattern("/configuration/security"),
                                mvc.pattern("/swagger-ui.html"),
                                mvc.pattern("/webjars/**")
                        ).denyAll()
                        // Admin endpoints
                        .requestMatchers(mvc.pattern("/administration/**")).hasAuthority("ADMIN_USER_ROLE")
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/v2/auth/login.html")
                        .authenticationDetailsSource(authenticationDetailsSource)
                        .loginProcessingUrl("/v2/auth/login-ws")
                        .usernameParameter("username")
                        .passwordParameter("password")
                        .failureHandler(customAuthFailureHandler)
                        .successHandler(customAuthSuccessHandler)
                        .permitAll())
                .oauth2Login(oauth2 -> oauth2
                        .loginPage("/v2/auth/login.html#/")
                        .authorizationEndpoint(authorization -> authorization
                                .baseUri("/v2/oauth2/authorization"))
                        .redirectionEndpoint(redirection -> redirection
                                .baseUri("/v2/login/oauth2/code/*"))
                        .userInfoEndpoint(userInfo -> userInfo
                                .oidcUserService(customOidcUserService))
                        .successHandler(oauth2AuthSuccessHandler)
                        .failureHandler(oauth2AuthFailureHandler))
                .httpBasic(basic -> basic
                        .authenticationEntryPoint(new LoginUrlAuthenticationEntryPoint("/v2/auth/login.html")))
                .logout(logout -> logout
                        .logoutRequestMatcher(new AntPathRequestMatcher("/v2/auth/logout-ws", "POST"))
                        .logoutSuccessHandler(logoutSuccessHandler)
                        .addLogoutHandler(logoutHandler)
                        .deleteCookies("JSESSIONID", "Authorization")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .permitAll());
//        .requiresChannel(channel -> channel
//            .anyRequest().requiresSecure());

        http.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationEntryPoint loginUrlAuthenticationEntryPoint() {
        return new LoginUrlAuthenticationEntryPoint("/v2/auth/");
    }
}