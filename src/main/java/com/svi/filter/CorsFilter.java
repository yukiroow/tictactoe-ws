package com.svi.filter;

import com.svi.config.AppConfig;
import com.svi.constant.ErrorMessage;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebFilter("/*")
public class CorsFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        httpResponse.setHeader("Vary", "Origin");

        String origin = httpRequest.getHeader("Origin");
        Object attribute = httpRequest.getServletContext().getAttribute(AppConfig.CONTEXT_ATTRIBUTE_NAME);
        boolean allowed = attribute instanceof AppConfig
                && ((AppConfig) attribute).isOriginAllowed(origin);

        if (allowed) {
            httpResponse.setHeader("Access-Control-Allow-Origin", origin);
            httpResponse.setHeader("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
            httpResponse.setHeader("Access-Control-Allow-Headers", "Content-Type, Accept");
            httpResponse.setHeader("Access-Control-Max-Age", "3600");
        }

        boolean preflight = origin != null
                && "OPTIONS".equalsIgnoreCase(httpRequest.getMethod())
                && httpRequest.getHeader("Access-Control-Request-Method") != null;
        if (preflight) {
            if (allowed) {
                httpResponse.setStatus(HttpServletResponse.SC_OK);
            } else {
                httpResponse.setStatus(HttpServletResponse.SC_FORBIDDEN);
                httpResponse.setContentType("application/json");
                httpResponse.getWriter().write("{\"msg\":\"" + ErrorMessage.CORS_ORIGIN_NOT_ALLOWED + "\"}");
            }
            return;
        }

        chain.doFilter(request, response);
    }
}
