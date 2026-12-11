package com.shopbear.infrastructure.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.Collections;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtTokenService jwtTokenService; // Dùng service chung để validate và đọc JWT.
    public JwtAuthenticationFilter(JwtTokenService jwtTokenService) {
        this.jwtTokenService = jwtTokenService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authorization = request.getHeader("Authorization");
        System.out.println("JWT FILTER: Authorization header exists = "
                + (authorization != null));

        if (authorization == null || !authorization.startsWith("Bearer ")) {
            System.out.println("JWT FILTER: No Bearer token");
            filterChain.doFilter(request, response);
            return;
        }

        String token = authorization.substring(7);
        boolean valid = jwtTokenService.isValid(token);
        System.out.println("JWT FILTER: token valid = " + valid);

        if (!valid) {
            filterChain.doFilter(request, response);
            return;
        }
        if (jwtTokenService.extractTokenType(token) != TokenType.ACCESS) {
            filterChain.doFilter(request, response);
            return;
        }

        Long identityId = jwtTokenService.extractIdentityId(token);
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        identityId,
                        null,
                        Collections.emptyList()
                );
        SecurityContextHolder.getContext().setAuthentication(authentication);
        filterChain.doFilter(request, response);
    }

}
