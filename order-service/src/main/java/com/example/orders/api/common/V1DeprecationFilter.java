package com.example.orders.api.common;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class V1DeprecationFilter extends OncePerRequestFilter {

    public static final String DEPRECATION = "@1796601600";
    public static final String SUNSET = "Mon, 07 Jun 2027 00:00:00 GMT";

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String uri = request.getRequestURI();
        return !(uri.equals("/api/v1") || uri.startsWith("/api/v1/"));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String successor = request.getRequestURI().replaceFirst("^/api/v1", "/api/v2");
        response.setHeader("Deprecation", DEPRECATION);
        response.setHeader("Sunset", SUNSET);
        response.setHeader(HttpHeaders.LINK, "<" + successor + ">; rel=\"successor-version\"");
        chain.doFilter(request, response);
    }
}
