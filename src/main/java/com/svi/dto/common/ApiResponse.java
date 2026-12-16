package com.svi.dto.common;

public class ApiResponse<T> {
    private T list;
    private String msg;

    public ApiResponse() {
    }

    public ApiResponse(T list, String msg) {
        this.list = list;
        this.msg = msg;
    }

    public T getList() {
        return list;
    }

    public void setList(T list) {
        this.list = list;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }
}
