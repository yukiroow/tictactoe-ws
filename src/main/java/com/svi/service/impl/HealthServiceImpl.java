package com.svi.service.impl;

import com.svi.dto.response.HealthResponse;
import com.svi.service.HealthService;

import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class HealthServiceImpl implements HealthService {
    private static final String HEALTHY = "OK";

    @Override
    public HealthResponse getHealth() {
        return new HealthResponse(HEALTHY);
    }
}
