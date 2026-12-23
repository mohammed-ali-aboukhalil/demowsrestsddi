package ma.estem.demowsrestsddi.security;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;
    private final JwtAuthenticationEntryPoint authenticationEntryPoint;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String authorizationHeader = request.getHeader("Authorization");

        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String jwt = authorizationHeader.substring(7);
        try {
            if (jwt.isBlank()) {
                throw new BadCredentialsException("Token JWT manquant.");
            }

            String username = jwtService.extractUsername(jwt);
            if (username == null || username.isBlank()) {
                throw new BadCredentialsException("Token JWT invalide.");
            }

            UserDetails userDetails = userDetailsService.loadUserByUsername(username);
            if (!(userDetails instanceof AuthenticatedUserDetails authenticatedUser)) {
                throw new BadCredentialsException("Identité utilisateur invalide.");
            }

            boolean valid = jwtService.isTokenValid(
                    jwt,
                    authenticatedUser.getUsername(),
                    authenticatedUser.getUserId(),
                    authenticatedUser.getRole()
            );
            if (!valid) {
                throw new BadCredentialsException("Token JWT invalide, expiré ou révoqué.");
            }

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );
            authentication.setDetails(
                    new WebAuthenticationDetailsSource().buildDetails(request)
            );
            SecurityContextHolder.getContext().setAuthentication(authentication);
        } catch (JwtException | IllegalArgumentException
                 | UsernameNotFoundException | BadCredentialsException exception) {
            SecurityContextHolder.clearContext();
            authenticationEntryPoint.commence(
                    request,
                    response,
                    new BadCredentialsException("Token JWT invalide ou expiré.")
            );
            return;
        }

        filterChain.doFilter(request, response);
    }
}
