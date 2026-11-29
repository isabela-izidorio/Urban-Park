package br.com.urbanpark.api.security;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseToken;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Component
public class FirebaseAuthFilter extends OncePerRequestFilter {
    public static final String UID_ATTRIBUTE = "firebaseUid";
    public static final String EMAIL_ATTRIBUTE = "firebaseEmail";

    private final FirebaseApp firebaseApp;

    public FirebaseAuthFilter(FirebaseApp firebaseApp) {
        this.firebaseApp = firebaseApp;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return request.getRequestURI().equals("/api/health")
                || request.getMethod().equalsIgnoreCase("OPTIONS");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (authorization == null || !authorization.startsWith("Bearer ")) {
            writeUnauthorized(response, "Token de autenticação não informado.");
            return;
        }

        String token = authorization.substring("Bearer ".length()).trim();
        try {
            FirebaseToken decoded = FirebaseAuth.getInstance(firebaseApp).verifyIdToken(token);
            request.setAttribute(UID_ATTRIBUTE, decoded.getUid());
            request.setAttribute(EMAIL_ATTRIBUTE, decoded.getEmail());
            filterChain.doFilter(request, response);
        } catch (Exception exception) {
            writeUnauthorized(response, "Token inválido ou expirado. Faça login novamente.");
        }
    }

    private void writeUnauthorized(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("application/json");
        response.getWriter().write("{\"message\":\"" + message + "\"}");
    }
}
