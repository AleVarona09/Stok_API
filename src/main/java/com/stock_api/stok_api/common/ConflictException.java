package com.stock_api.stok_api.common;

public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}