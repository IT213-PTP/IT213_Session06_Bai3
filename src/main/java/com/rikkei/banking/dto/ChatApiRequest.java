package com.rikkei.banking.dto;

import jakarta.validation.constraints.NotBlank;

public record ChatApiRequest(
    @NotBlank(message = "Nội dung tin nhắn không được để trống")
    String prompt
) {}
