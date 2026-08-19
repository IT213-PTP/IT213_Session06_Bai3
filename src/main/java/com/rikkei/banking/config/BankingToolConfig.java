package com.rikkei.banking.config;

import com.rikkei.banking.dto.TransferRequest;
import com.rikkei.banking.dto.TransferResponse;
import com.rikkei.banking.service.BankCoreService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;

import java.util.function.Function;

@Configuration
public class BankingToolConfig {

    private static final Logger log = LoggerFactory.getLogger(BankingToolConfig.class);

    @Bean(name = "bankTransferTool")
    @Description(
        "Thực hiện giao dịch chuyển khoản ngân hàng trong hệ thống RikkeiPay. " +
        "Công cụ này tiếp nhận các tham số chuyển tiền đã xác thực bao gồm: " +
        "senderAccountId (ID tài khoản người gửi), receiverAccountNumber (Số tài khoản nhận: 8-16 chữ số), " +
        "bankCode (Mã ngân hàng nhận hợp lệ: VCB, TCB, MB, BIDV, CTG, ACB, VPB, TPB, STB, VIB), " +
        "amount (Số tiền chuyển khoản kiểu BigDecimal, tối thiểu 10000 VND), " +
        "description (Nội dung chuyển tiền). " +
        "Chỉ gọi công cụ này khi đã thu thập đủ các thông tin cần thiết và số dư tài khoản đủ điều kiện."
    )
    public Function<TransferRequest, TransferResponse> bankTransferTool(BankCoreService bankCoreService) {
        log.info("[SPRING AI TOOL REGISTRY] Đăng ký thành công AI Tool Bean: 'bankTransferTool'");
        return request -> {
            log.info("[SPRING AI TOOL EXECUTOR] AI Agent kích hoạt bankTransferTool với payload: {}", request);
            return bankCoreService.executeTransfer(request);
        };
    }
}
