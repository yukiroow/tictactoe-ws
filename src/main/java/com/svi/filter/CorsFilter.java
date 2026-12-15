package com.svi.filter;

import com.svi.config.AppConfig;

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

        String origin = httpRequest.getHeader("Origin");
        Object attribute = httpRequest.getServletContext().getAttribute(AppConfig.CONTEXT_ATTRIBUTE_NAME);
        boolean allowed = origin != null
                && attribute instanceof AppConfig
                && ((AppConfig) attribute).isOriginAllowed(origin);

        if (allowed) {
            httpResponse.setHeader("Access-Control-Allow-Origin", origin);
            httpResponse.setHeader("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
            httpResponse.setHeader("Access-Control-Allow-Headers", "Content-Type, Accept");
        }

        boolean preflight = "OPTIONS".equalsIgnoreCase(httpRequest.getMethod())
                && httpRequest.getHeader("Access-Control-Request-Method") != null;
        if (preflight) {
            httpResponse.setStatus(HttpServletResponse.SC_OK);
            return;
        }

        chain.doFilter(request, response);
    }
}
