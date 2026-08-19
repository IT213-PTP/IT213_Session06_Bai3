package com.rikkei.banking.controller;

import com.rikkei.banking.dto.ChatApiRequest;
import com.rikkei.banking.dto.ChatApiResponse;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Spring REST Controller tiếp nhận yêu cầu từ người dùng, tích hợp ChatClient
 * và tự động kích hoạt AI Tool Calling ('bankTransferTool').
 */
@RestController
@RequestMapping("/api/v1/agent")
public class BankingAgentController {

    private static final Logger log = LoggerFactory.getLogger(BankingAgentController.class);
    private final ChatClient chatClient;

    public BankingAgentController(ChatClient.Builder chatClientBuilder) {
        // Cấu hình ChatClient mặc định với System Prompt và đăng ký AI Tool 'bankTransferTool'
        this.chatClient = chatClientBuilder
            .defaultSystem(
                "Bạn là RikkeiPay Assistant - Trợ lý ảo ngân hàng thông minh của Rikkei Group. " +
                "Nhiệm vụ của bạn là hỗ trợ khách hàng thực hiện các giao dịch chuyển tiền. " +
                "Hãy phân tích câu lệnh của khách hàng, trích xuất đầy đủ tham số và tự động kích hoạt công cụ 'bankTransferTool' " +
                "để thực thi giao dịch chuyển khoản khi có đủ thông tin."
            )
            .defaultTools("bankTransferTool") // Đăng ký Bean bankTransferTool cho ChatClient
            .build();
    }

    /**
     * Endpoint xử lý câu lệnh thoại / tin nhắn tự nhiên qua POST JSON payload.
     * Endpoint: POST /api/v1/agent/chat
     */
    @PostMapping("/chat")
    public ResponseEntity<ChatApiResponse<String>> processChat(@Valid @RequestBody ChatApiRequest request) {
        log.info("[REST API INCOMING] Tiếp nhận câu lệnh khách hàng: '{}'", request.prompt());

        try {
            // Gọi ChatClient gửi prompt sang LLM, LLM tự kích hoạt bankTransferTool và trả về câu trả lời cuối
            String aiResponse = chatClient.prompt()
                .user(request.prompt())
                .call()
                .content();

            log.info("[REST API SUCCESS] Phản hồi từ AI Agent: {}", aiResponse);
            return ResponseEntity.ok(ChatApiResponse.ok(aiResponse));

        } catch (Exception e) {
            log.error("[REST API ERROR] Lỗi trong quá trình tương tác với AI Agent: ", e);
            return ResponseEntity.internalServerError()
                .body(ChatApiResponse.error("Lỗi xử lý giao dịch từ Trợ lý AI: " + e.getMessage()));
        }
    }
}
