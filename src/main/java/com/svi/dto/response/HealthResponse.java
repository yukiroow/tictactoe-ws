package com.svi.dto.response;

public class HealthResponse {
    private String msg;

    public HealthResponse() {
    }

    public HealthResponse(String msg) {
        this.msg = msg;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }
}
