package com.movieticket.api;

public record ApiError(ErrorBody error) {
    public record ErrorBody(String code, String message) {}
}
