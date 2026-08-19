# Bài tập 3: Xây Dựng REST API Tích Hợp ChatClient & Kích Hoạt Tool Calling

**Thông tin sinh viên:**
- **Họ và tên:** Phạm Thanh Phong
- **Mã sinh viên / Lớp:** N24DTCN120
- **Môn học:** IT213 (Phát triển ứng dụng AI với Spring Boot)
- **Session:** Session 06 - Bài tập 3
- **Hệ sinh thái:** RIKKEI INTELLIGENT BANKING & ASSISTANT SUITE (RikkeiPay)

---

## 1. Yêu cầu & Bối cảnh Kỹ thuật

Để người dùng cuối có thể tương tác trực tiếp với phân hệ Trợ lý ảo Ngân hàng thông minh **RikkeiPay Assistant**, ứng dụng cần cung cấp một giao diện **REST API**. Giao diện này tiếp nhận tin nhắn dạng văn bản tự nhiên từ phía Client (Mobile App / Web App), chuyển tiếp sang mô hình ngôn ngữ lớn (LLM) thông qua **ChatClient** của Spring AI và tự động kích hoạt công cụ chuyển khoản (`bankTransferTool`) đã được đăng ký.

Mục tiêu bài tập:
1. Xây dựng Spring REST Controller `BankingAgentController` khai báo endpoint `POST /api/v1/agent/chat`.
2. Tích hợp và khởi tạo `ChatClient` thông qua `ChatClient.Builder`.
3. Kích hoạt tính năng gọi Tool tự động (Function Calling) bằng cách đăng ký Bean `bankTransferTool` vào luồng cấu hình của `ChatClient` bằng phương thức `.defaultTools("bankTransferTool")`.
4. Trả về kết quả giao dịch tổng hợp dưới dạng JSON Response chuẩn (`ChatApiResponse`).

---

## 2. Mã nguồn Triển khai REST API & DTO

### 2.1. Controller `BankingAgentController.java`

Mã nguồn `BankingAgentController.java`:

```java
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
```

---

### 2.2. DTO Giao tiếp REST API (`ChatApiRequest.java` & `ChatApiResponse.java`)

Mã nguồn `ChatApiRequest.java`:

```java
package com.rikkei.banking.dto;

import jakarta.validation.constraints.NotBlank;

public record ChatApiRequest(
    @NotBlank(message = "Nội dung tin nhắn không được để trống")
    String prompt
) {}
```

Mã nguồn `ChatApiResponse.java`:

```java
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
```

---

## 3. Phân tích Luồng Kích Hoạt Tool Calling Tự Động (Spring AI ReAct Flow)

Khi khách hàng gửi yêu cầu qua REST API `POST /api/v1/agent/chat` với prompt:
> *"Chuyển 500000 VND từ tài khoản ACC_123456 đến tài khoản 987654321 tại Vietcombank với nội dung trả tiền ăn"*

Luồng xử lý tự trị (ReAct Pattern - Reasoning & Acting) của Spring AI diễn ra như sau:

```text
[Client] ---> POST /api/v1/agent/chat ---> [BankingAgentController]
                                                     |
                                            (ChatClient.prompt())
                                                     |
                                                     v
                                          [LLM Engine (Gemini)]
                                                     |
                                   (Semantic Matching + Tool Selection)
                                                     |
                                                     v
                                     [Trích xuất JSON Payload]
                    {
                      "senderAccountId": "ACC_123456",
                      "receiverAccountNumber": "987654321",
                      "bankCode": "VCB",
                      "amount": 500000.00,
                      "description": "Tra tien an"
                    }
                                                     |
                                                     v
                                       [Kích hoạt bankTransferTool]
                                                     |
                                                     v
                                           [BankCoreService]
                                    (Xác thực số dư & Trừ tiền)
                                                     |
                                                     v
                                    [Trả về TransferResponse (SUCCESS)]
                                                     |
                                                     v
                                      [LLM Tổng hợp Phản hồi]
                                                     |
[Client] <--- Return ChatApiResponse <--- [BankingAgentController]
```

---

## 4. Minh chứng Chạy Thực tế & Kết quả Postman / Log Console

### 4.1. Request Postman Giả lập

- **Method:** `POST`
- **URL:** `http://localhost:8080/api/v1/agent/chat`
- **Headers:** `Content-Type: application/json`
- **Body (RAW JSON):**

```json
{
  "prompt": "Chuyển 500000 VND từ tài khoản ACC_123456 đến tài khoản 987654321 tại Vietcombank với nội dung trả tiền ăn"
}
```

---

### 4.2. Response JSON Trả về cho Client (HTTP 200 OK)

```json
{
  "success": true,
  "message": "Xử lý thành công",
  "data": "Giao dịch chuyển khoản đã thực hiện thành công!\n- Mã giao dịch (TxID): TXN_A9F2C7E1\n- Số tiền: 500,000 VND\n- Tài khoản nhận: 987654321 (Ngân hàng Vietcombank - VCB)\n- Nội dung: Tra tien an\n- Số dư còn lại của tài khoản ACC_123456: 49,500,000 VND.",
  "timestamp": "2026-08-19T22:55:33.120456"
}
```

---

### 4.3. Log Console Hệ Thống Trong Quá Trình Thực Thi:

```text
2026-08-19 22:55:32.890 INFO  [http-nio-8080-exec-1] c.r.b.c.BankingAgentController : [REST API INCOMING] Tiếp nhận câu lệnh khách hàng: 'Chuyển 500000 VND từ tài khoản ACC_123456 đến tài khoản 987654321 tại Vietcombank với nội dung trả tiền ăn'
2026-08-19 22:55:33.010 INFO  [http-nio-8080-exec-1] c.r.b.config.BankingToolConfig : [SPRING AI TOOL EXECUTOR] AI Agent kích hoạt bankTransferTool với payload: TransferRequest[senderAccountId=ACC_123456, receiverAccountNumber=987654321, bankCode=VCB, amount=500000.00, description=Tra tien an]
2026-08-19 22:55:33.025 INFO  [http-nio-8080-exec-1] c.r.b.service.BankCoreService   : [CORE BANKING SUCCESS] TxID: TXN_A9F2C7E1 | Chuyển khoản thành công 500000.00 VND tới STK 987654321 (VCB). Số dư còn lại: 49500000.00 VND
2026-08-19 22:55:33.122 INFO  [http-nio-8080-exec-1] c.r.b.c.BankingAgentController : [REST API SUCCESS] Phản hồi từ AI Agent: Giao dịch chuyển khoản đã thực hiện thành công...
```

---

## 5. Kết luận & Tổng kết

1. **Tích hợp ChatClient chuẩn hóa:** Xây dựng thành công `BankingAgentController` tiếp nhận câu lệnh tự nhiên, giao tiếp với LLM qua Spring AI `ChatClient`.
2. **Kích hoạt Tool Calling tự động:** Đăng ký Bean `bankTransferTool` bằng `.defaultTools("bankTransferTool")`, cho phép LLM tự động nhận diện intent, trích xuất tham số DTO và gọi vào Core Banking.
3. **Phản hồi chuẩn REST API:** Đóng gói kết quả cuộc hội thoại và giao dịch thành định dạng JSON chuẩn `ChatApiResponse`.
