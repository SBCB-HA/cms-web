package com.hanhbao.cms.service;

import com.hanhbao.cms.dto.UserPrincipal;
import com.hanhbao.cms.entity.User;
import com.hanhbao.cms.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;



    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        String path = request.getServletPath();
        String method = request.getMethod();

        // ✅ Bỏ qua filter cho OPTIONS requests
        if (method.equalsIgnoreCase("OPTIONS")) {
            return true;
        }

        // ✅ Bỏ qua filter cho các public paths
        return path.startsWith("/api/auth/") ||
                path.startsWith("/api/products/") ||
                path.startsWith("/api/categories/") ||
                path.startsWith("/api/brands/") ||
                path.startsWith("/api/coupons/validate") ||
                path.startsWith("/api/payments/callback/");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String path = request.getServletPath();

        // ✅ Bỏ qua filter cho các public endpoint
        if (path.startsWith("/api/auth/") ||
                path.startsWith("/api/products/") ||
                path.startsWith("/api/categories/") ||
                path.startsWith("/api/brands/") ||
                request.getMethod().equals("OPTIONS")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = extractTokenFromCookie(request);

        if (token != null && jwtUtil.isTokenValid(token)) {
            String email = jwtUtil.extractUserId(token);

            userRepository.findByUserEmail(email)
                    .filter(User::getIsActive)
                    .ifPresent(user -> {
                        UserPrincipal principal = UserPrincipal.from(user);
                        UsernamePasswordAuthenticationToken auth =
                                new UsernamePasswordAuthenticationToken(
                                        principal,
                                        null,
                                        principal.getAuthorities()
                                );
                        SecurityContextHolder.getContext().setAuthentication(auth);
                        log.debug("Authenticated user: {}", email);
                    });
        }

        filterChain.doFilter(request, response);
    }

    private String extractTokenFromCookie(HttpServletRequest request) {
        if (request.getCookies() == null) return null;

        for (Cookie cookie : request.getCookies()) {
            if ("access_token".equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }
}