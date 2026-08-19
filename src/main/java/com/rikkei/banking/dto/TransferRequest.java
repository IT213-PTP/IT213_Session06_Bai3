package com.rikkei.banking.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record TransferRequest(
    @NotBlank(message = "ID tài khoản nguồn không được để trống")
    String senderAccountId,

    @NotBlank(message = "Số tài khoản nhận không được để trống")
    @Pattern(regexp = "^[0-9]{8,16}$", message = "Số tài khoản nhận phải từ 8 đến 16 chữ số")
    String receiverAccountNumber,

    @NotBlank(message = "Mã ngân hàng không được để trống")
    @Pattern(regexp = "^(VCB|TCB|MB|BIDV|CTG|ACB|VPB|TPB|STB|VIB)$", message = "Mã ngân hàng nhận không hợp lệ")
    String bankCode,

    @NotNull(message = "Số tiền không được để trống")
    @DecimalMin(value = "10000.00", message = "Số tiền tối thiểu từ 10,000 VND")
    BigDecimal amount,

    @Size(max = 140, message = "Nội dung không vượt quá 140 ký tự")
    String description
) {}
