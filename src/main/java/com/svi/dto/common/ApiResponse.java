package com.svi.dto.common;

public class ApiResponse<T> {
    private T data;
    private Metadata metadata;

    public ApiResponse(T data, Metadata metadata) {
        this.data = data;
        this.metadata = metadata;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public Metadata getMetadata() {
        return metadata;
    }

    public void setMetadata(Metadata metadata) {
        this.metadata = metadata;
    }
}
