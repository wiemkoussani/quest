package com.africinvest.app;

import com.africinvest.erp.domain.userManagement.LockScreenAware;
import com.africinvest.erp.service.UserManagement.AIUserService;
import com.africinvest.erp.service.UserManagement.ICompanyUserService;
import com.africinvest.erp.service.UserManagement.IUserSessionService;
import com.africinvest.erp.service.impl.authentication.JwtService;
import com.africinvest.utils.constants.PrefixConstants;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;

@Component
@AllArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

    private final HttpServletResponse httpServletResponse;
    private JwtService jwtService;
    private ICompanyUserService companyUserService;
    private AIUserService userService;
    private IUserSessionService userSessionService;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.endsWith(".js") ||
                path.endsWith(".css") ||
                path.endsWith(".html") ||
                path.endsWith(".ico") ||
                path.endsWith(".png") ||
                path.endsWith(".jpg") ||
                path.endsWith(".gif") ||
                path.endsWith(".woff") ||
                path.endsWith(".woff2") ||
                path.endsWith(".ttf") ||
                path.endsWith(".map") ||
                path.contains("/auth/") ||
                path.contains("/auth-company/") ||
                path.contains("/auth-investor/") ||
                path.contains("/v2/auth/") ||
                path.contains("/company-portal/auth-company/") ||
                path.contains("/portals/auth-investor/") ||
                path.contains("/assets/") ||
                path.contains("/error") ||
                path.contains("/login/oauth2/code/") ||
                path.contains("/oauth2/authorization/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest httpServletRequest,
                                    HttpServletResponse httpServletResponse, FilterChain filterChain)
            throws ServletException, IOException {
        String requestPath = httpServletRequest.getRequestURI();
        httpServletResponse.setHeader("Access-Control-Expose-Headers", "X-Screenlocked");

        if (requestPath.startsWith("/quest-pe/company-portal")) {
            handleLogin(httpServletRequest, httpServletResponse, "companyPortal_Authorization", companyUserService);
        } else {
            handleLogin(httpServletRequest, httpServletResponse, "Authorization", userService);
        }

        filterChain.doFilter(httpServletRequest, httpServletResponse);
    }


    private void handleLogin(HttpServletRequest httpServletRequest, HttpServletResponse response, String authHeaderName,
                             UserDetailsService userDetailsService) {
        Cookie[] cookies = httpServletRequest.getCookies();
        Cookie authorizationCookie = cookies == null ? null : Arrays.stream(cookies)
                                                              .filter(cookie -> cookie.getName().equals(authHeaderName))
                                                              .findFirst().orElse(null);

        String authorizationHeader =
                authorizationCookie == null ? null : authorizationCookie.getValue();
        if (authorizationHeader == null) {
            authorizationHeader = httpServletRequest.getHeader(authHeaderName);
        }

        String token = null;
        String userName = null;

        if (authorizationHeader != null && authorizationHeader.startsWith(PrefixConstants.BEARER_TOKEN_PREFIX)) {
            token = authorizationHeader.substring(PrefixConstants.BEARER_TOKEN_PREFIX.length());
            userName = jwtService.extractUsername(token);
        }

        if (userName != null) {

            UserDetails userDetails = userDetailsService.loadUserByUsername(userName);
            if (Boolean.TRUE.equals(jwtService.validateToken(token, userDetails))) {

                UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken =
                        new UsernamePasswordAuthenticationToken(
                                userName,
                                null,
                                userDetails.getAuthorities()
                        );
                usernamePasswordAuthenticationToken
                        .setDetails(new WebAuthenticationDetailsSource().buildDetails(httpServletRequest));
                SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);

                Boolean screenLocked = jwtService.extractScreenLocked(token);
                if (userDetails instanceof LockScreenAware aware) {
                    if (aware.isLockScreenEnabled() && Boolean.TRUE.equals(screenLocked)) {
                        response.addHeader("X-Screenlocked", "true");
                    }
                }
            } else {
                userSessionService.deleteSessionByToken(token);
            }
        } else {
            userSessionService.deleteSessionByToken(token);
        }
    }
}