package com.tradeapi.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ErrorResponse {
    private String detail;
    private String errorCode;

    public ErrorResponse(String detail) {
        this.detail = detail;
        this.errorCode = null;
    }
}
