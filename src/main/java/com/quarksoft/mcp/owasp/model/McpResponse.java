package com.quarksoft.mcp.owasp.model;

public class McpResponse {
    private boolean success;
    private Object data;
    private String message;

    public McpResponse() {
    }

    public McpResponse(boolean success, Object data, String message) {
        this.success = success;
        this.data = data;
        this.message = message;
    }

    public static McpResponse success(Object data) {
        return new McpResponse(true, data, "Operación exitosa");
    }

    public static McpResponse error(String message) {
        return new McpResponse(false, null, message);
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
