package com.lab.reservation.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lab.reservation.common.ErrorCode;
import com.lab.reservation.common.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;
    private final ObjectMapper objectMapper;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String token = resolveToken(request);

        if (token != null) {
            try {
                if (jwtUtil.validateToken(token)) {
                    String tokenType = jwtUtil.getTokenType(token);
                    if (!"access".equals(tokenType)) {
                        filterChain.doFilter(request, response);
                        return;
                    }

                    String username = jwtUtil.getUsernameFromToken(token);
                    UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                    if (!userDetails.isEnabled()) {
                        sendNonActiveError(response, userDetails);
                        return;
                    }

                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            } catch (Exception e) {
                // Token invalid or expired, continue without authentication
            }
        }

        filterChain.doFilter(request, response);
    }

    private String resolveToken(HttpServletRequest request) {
        String bearer = request.getHeader("Authorization");
        if (StringUtils.hasText(bearer) && bearer.startsWith("Bearer ")) {
            return bearer.substring(7);
        }
        // SSE/EventSource and browser WS handshake cannot reliably carry Authorization headers.
        // Allow token via query param for notification realtime endpoints.
        String requestUri = request.getRequestURI();
        if (requestUri.endsWith("/notifications/stream") || requestUri.endsWith("/notifications/ws")) {
            String queryToken = request.getParameter("token");
            if (StringUtils.hasText(queryToken)) {
                return queryToken;
            }
        }
        return null;
    }

    private void sendError(HttpServletResponse response, int code, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(Result.error(code, message)));
    }

    private void sendNonActiveError(HttpServletResponse response, UserDetails userDetails) throws IOException {
        if (userDetails instanceof LoginUser) {
            String status = ((LoginUser) userDetails).getUser().getStatus();
            if ("pending".equals(status)) {
                sendError(response, ErrorCode.USER_PENDING_APPROVAL.getCode(),
                        ErrorCode.USER_PENDING_APPROVAL.getMessage());
                return;
            }
        }
        sendError(response, ErrorCode.USER_DISABLED.getCode(), ErrorCode.USER_DISABLED.getMessage());
    }
}
