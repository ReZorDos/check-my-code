package com.technokratos.agona.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Slf4j
public class MdcLoggingFilter extends OncePerRequestFilter {

    public static final String MDC_REQUEST_ID   = "requestId";
    public static final String MDC_SERVICE_NAME = "serviceName";
    public static final String MDC_USER_ID      = "userId";
    public static final String HEADER_REQUEST_ID = "X-Request-ID";

    private final String serviceName;

    public MdcLoggingFilter(String serviceName) {
        this.serviceName = serviceName;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String incomingId = request.getHeader(HEADER_REQUEST_ID);
        String requestId = (incomingId != null && !incomingId.isBlank())
                ? incomingId
                : UUID.randomUUID().toString();

        MDC.put(MDC_REQUEST_ID, requestId);
        MDC.put(MDC_SERVICE_NAME, serviceName);
        response.setHeader(HEADER_REQUEST_ID, requestId);

        try {
            tryPopulateUserId();
            filterChain.doFilter(request, response);
        } finally {
            MDC.clear();
        }
    }

    @SuppressWarnings("squid:S1166")
    private void tryPopulateUserId() {
        try {
            var holderClass = Class.forName(
                    "org.springframework.security.core.context.SecurityContextHolder");
            var context = holderClass.getMethod("getContext").invoke(null);
            var auth    = context.getClass().getMethod("getAuthentication").invoke(context);

            if (auth == null) return;

            boolean isAuthenticated = (boolean) auth.getClass()
                    .getMethod("isAuthenticated").invoke(auth);
            Object principal = auth.getClass().getMethod("getPrincipal").invoke(auth);

            if (isAuthenticated && !"anonymousUser".equals(principal)) {
                String name = (String) auth.getClass().getMethod("getName").invoke(auth);
                MDC.put(MDC_USER_ID, name);
            }
        } catch (Throwable ignored) {
        }
    }
}
