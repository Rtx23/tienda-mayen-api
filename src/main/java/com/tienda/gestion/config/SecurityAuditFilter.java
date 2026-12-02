package com.tienda.gestion.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.regex.Pattern;

/** Auditoría de señales; no sustituye consultas parametrizadas, un WAF ni limitación de intentos. */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 20)
public class SecurityAuditFilter extends OncePerRequestFilter {
    private static final Logger AUDIT = LoggerFactory.getLogger("SECURITY_AUDIT");
    private static final Pattern SQL_HINT = Pattern.compile(
            "(?i)(union\\s+(?:all\\s+)?select|(?:or|and)\\s+['\"]?\\d+['\"]?\\s*=\\s*['\"]?\\d+|;\\s*(?:drop|delete|update|insert)\\b|/\\*|--)");

    public static boolean suspicious(String input) {
        if (input == null) return false;
        String limited = input.substring(0, Math.min(input.length(), 4096));
        try { limited = URLDecoder.decode(limited, StandardCharsets.UTF_8); } catch (IllegalArgumentException ignored) { }
        return SQL_HINT.matcher(limited).find();
    }

    @Override protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String eventId = UUID.randomUUID().toString();
        request.setAttribute("security.eventId", eventId);
        response.setHeader("X-Request-Id", eventId);
        // No se registran URL, query, cuerpo, usuario, contraseña, token ni cabeceras proporcionadas por el cliente.
        boolean suspect = suspicious(request.getRequestURI()) || suspicious(request.getQueryString());
        boolean failed = false;
        try { chain.doFilter(request, response); }
        catch (ServletException | IOException | RuntimeException ex) { failed = true; throw ex; }
        finally {
            int status = failed ? 500 : response.getStatus();
            boolean login = "/api/auth/login".equals(request.getRequestURI());
            if (suspect || Boolean.TRUE.equals(request.getAttribute("security.suspiciousInput")))
                AUDIT.warn("event=POSSIBLE_INJECTION requestId={} status={}", eventId, status);
            if (status == 401 || status == 403 || status >= 500)
                AUDIT.warn("event={} requestId={} status={}",
                        status >= 500 ? "SERVER_ERROR" : login && status == 401 ? "LOGIN_REJECTED" : status == 403 ? "ACCESS_DENIED" : "AUTH_REQUIRED", eventId, status);
        }
    }
}
