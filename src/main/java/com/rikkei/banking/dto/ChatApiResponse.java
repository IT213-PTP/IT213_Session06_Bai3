package com.rikkei.banking.dto;

import java.time.LocalDateTime;

public record ChatApiResponse<T>(
    boolean success,
    String message,
    T data,
    LocalDateTime timestamp
) {
    public static <T> ChatApiResponse<T> ok(T data) {
        return new ChatApiResponse<>(true, "Xử lý thành công", data, LocalDateTime.now());
    }

    public static <T> ChatApiResponse<T> error(String message) {
        return new ChatApiResponse<>(false, message, null, LocalDateTime.now());
    }
}
