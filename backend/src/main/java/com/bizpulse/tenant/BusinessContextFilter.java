
package com.bizpulse.tenant;

import java.io.IOException;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.bizpulse.membership.BusinessMembership;
import com.bizpulse.membership.repository.BusinessMembershipRepository;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class BusinessContextFilter extends OncePerRequestFilter {

    private static final String BUSINESS_HEADER = "X-Business-Id";

    private final BusinessMembershipRepository membershipRepository;

    public BusinessContextFilter(BusinessMembershipRepository membershipRepository) {
        this.membershipRepository = membershipRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        try {
            // Las rutas de autenticación y selección de empresas no requieren empresa
            // activa.
            if (isExcludedPath(request)) {
                filterChain.doFilter(request, response);
                return;
            }

            Authentication authentication = SecurityContextHolder
                    .getContext()
                    .getAuthentication();

            // Si no hay JWT autenticado, Spring Security gestionará el acceso.
            if (!(authentication instanceof JwtAuthenticationToken jwtAuthentication)) {
                filterChain.doFilter(request, response);
                return;
            }

            String businessIdHeader = request.getHeader(BUSINESS_HEADER);

            if (businessIdHeader == null || businessIdHeader.isBlank()) {
                response.sendError(HttpStatus.BAD_REQUEST.value(),
                        "Missing X-Business-Id header");
                return;
            }

            Long businessId;
            Long userId;

            try {
                businessId = Long.valueOf(businessIdHeader);
                userId = Long.valueOf(jwtAuthentication.getToken().getSubject());

                if (businessId <= 0) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException exception) {
                response.sendError(HttpStatus.BAD_REQUEST.value(),
                        "Invalid business or user identifier");
                return;
            }

            BusinessMembership membership = membershipRepository
                    .findByUserIdAndBusinessId(userId, businessId)
                    .orElse(null);

            if (membership == null) {
                response.sendError(HttpStatus.FORBIDDEN.value(),
                        "User does not belong to this business");
                return;
            }

            BusinessContext.set(
                    businessId,
                    userId,
                    membership.getRole());

            filterChain.doFilter(request, response);

        } finally {
            // Evita que el contexto sobreviva y contamine otra petición del mismo hilo.
            BusinessContext.clear();
        }
    }

    private boolean isExcludedPath(HttpServletRequest request) {
        String path = request.getRequestURI();

        return path.equals("/api/v1/auth/register")
                || path.equals("/api/v1/auth/login")
                || path.equals("/api/v1/auth/me")
                || path.equals("/api/v1/auth/me/businesses");
    }

}
