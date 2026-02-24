package com.Admin_UI.service;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class GatewayRequest<T> {
    private T data;
    private String requestId;

    public GatewayRequest() {}

    public GatewayRequest(T data) {
        this.data = data;
    }

    public GatewayRequest(T data, String requestId) {
        this.data = data;
        this.requestId = requestId;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }
}