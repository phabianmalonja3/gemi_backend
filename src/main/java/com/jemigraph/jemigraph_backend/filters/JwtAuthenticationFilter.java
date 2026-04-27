package com.jemigraph.jemigraph_backend.filters;

import com.jemigraph.jemigraph_backend.services.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String userEmail;

        // 1. Kama hakuna Header ya Authorization au haianzi na "Bearer ", pita tu uende filter inayofuata
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 2. Toa Token (kata herufi 7 za mwanzo "Bearer ")
        jwt = authHeader.substring(7);

        // 3. Toa Email kutoka kwenye Token
        userEmail = jwtService.extractUsername(jwt);

        // 4. Kama tuna email na huyu user hajaingia kwenye mfumo (SecurityContext) bado
        if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            // Pakia user details kutoka kwenye database
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(userEmail);

            // 5. Hakiki kama Token ni halali na ni ya huyu user
            if (jwtService.isTokenValid(jwt, userDetails)) {
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                );

                // Ongeza maelezo zaidi ya request (mfano IP address)
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // 6. Weka user kwenye SecurityContext (Hapa sasa anakuwa "Authenticated")
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        filterChain.doFilter(request, response);
    }
}