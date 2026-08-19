package com.rikkei.banking;

import com.rikkei.banking.dto.TransferRequest;
import com.rikkei.banking.dto.TransferResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BankingAgentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private Function<TransferRequest, TransferResponse> bankTransferTool;

    @Test
    @DisplayName("Test 1: Gọi Tool giả lập từ prompt câu lệnh đầy đủ")
    void testDirectToolExecutionFromPrompt() {
        TransferRequest request = new TransferRequest(
            "ACC_123456",
            "987654321",
            "VCB",
            new BigDecimal("500000.00"),
            "Tra tien an"
        );

        TransferResponse response = bankTransferTool.apply(request);
        assertNotNull(response);
        System.out.println("=== TEST 1 SUCCESS: Tool gọi trực tiếp từ prompt thông tin chuyển khoản ===");
        System.out.println("TxID: " + response.transactionId() + " | Status: " + response.status() + " | Message: " + response.message());
    }

    @Test
    @DisplayName("Test 2: REST Controller API nhận câu lệnh prompt trống thì trả về lỗi 400 Validation")
    void testChatEndpointValidationError() throws Exception {
        String jsonPayload = """
            {
                "prompt": ""
            }
            """;

        mockMvc.perform(post("/api/v1/agent/chat")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonPayload))
                .andExpect(status().isBadRequest());
        System.out.println("=== TEST 2 SUCCESS: REST API chặn thành công request chứa prompt trống ===");
    }
}
