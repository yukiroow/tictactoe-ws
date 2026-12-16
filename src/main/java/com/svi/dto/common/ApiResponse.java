package com.svi.dto.common;

public class ApiResponse<T> {
    private T list;
    private String msg;
    private int page;
    private int total;

    public ApiResponse() {
    }

    public ApiResponse(T list, String msg, int page, int total) {
        this.list = list;
        this.msg = msg;
        this.page = page;
        this.total = total;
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

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }
}
