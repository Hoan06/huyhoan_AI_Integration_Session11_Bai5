//package ra;
//
//import com.example.dto.TransactionDetails;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import lombok.extern.slf4j.Slf4j;
//import org.slf4j.MDC;
//import org.springframework.ai.chat.messages.UserMessage;
//import org.springframework.ai.chat.model.ChatModel;
//import org.springframework.ai.chat.prompt.Prompt;
//import org.springframework.ai.openai.OpenAiChatModel;
//import org.springframework.stereotype.Service;
//
//import java.math.BigDecimal;
//import java.util.Map;
//
//@Slf4j
//@Service
//public class BankingAgentService {
//
//    private final PromptRegistryService promptRegistryService;
//    private final OpenAiChatModel primaryCloudChatModel; // Cấu hình trỏ tới OpenRouter / Gemini
//    private final OpenAiChatModel localOllamaChatModel;    // Cấu hình trỏ tới Local Ollama (Qwen/Llama)
//    private final LlmCostCalculator llmCostCalculator;       // Service tính chi phí từ Bài 2
//    private final ObjectMapper objectMapper;
//
//    public BankingAgentService(PromptRegistryService promptRegistryService,
//                               OpenAiChatModel primaryCloudChatModel,
//                               OpenAiChatModel localOllamaChatModel,
//                               LlmCostCalculator llmCostCalculator,
//                               ObjectMapper objectMapper) {
//        this.promptRegistryService = promptRegistryService;
//        this.primaryCloudChatModel = primaryCloudChatModel;
//        this.localOllamaChatModel = localOllamaChatModel;
//        this.llmCostCalculator = llmCostCalculator;
//        this.objectMapper = objectMapper;
//    }
//
//    public ExecutionResult processBankingRequest(String userMessageContent, String userId) {
//        long startTime = System.currentTimeMillis();
//        String traceId = MDC.get("traceId");
//
//        // Nạp System Prompt từ Prompt Registry (Bài 4)
//        String systemPromptTemplate = promptRegistryService.getPrompt("banking_agent_system", Map.of(
//                "user_id", userId,
//                "bank_policy", "Standard Transfer Policy 2026"
//        ));
//
//        org.springframework.ai.chat.model.ChatResponse chatResponse = null;
//        String modelUsed = "primary-cloud-gemini-2.5-flash";
//        int maxRetries = 3;
//        int attempt = 0;
//        boolean success = false;
//
//        // Thử gọi Cloud LLM trước với cơ chế Retry
//        while (attempt < maxRetries && !success) {
//            attempt++;
//            try {
//                log.info("[Cloud LLM] Thử gọi Primary Cloud Model (Lần {}/{})...", attempt, maxRetries);
//                Prompt prompt = new Prompt(java.util.List.of(
//                        new org.springframework.ai.chat.messages.SystemMessage(systemPromptTemplate),
//                        new UserMessage(userMessageContent)
//                ));
//                chatResponse = primaryCloudChatModel.call(prompt);
//                success = true;
//            } catch (Exception e) {
//                log.warn("[Cloud LLM Error] Lỗi ở lần gọi thứ {}: {}", attempt, e.getMessage());
//                if (attempt >= maxRetries) {
//                    log.error("[Failover Triggered] Đã vượt quá số lần retry. Chuyển hướng sang Local Ollama LLM!");
//                }
//            }
//        }
//
//        // Nếu Cloud LLM thất bại hoàn toàn sau 3 lần -> Failover sang Local Ollama
//        if (!success) {
//            try {
//                modelUsed = "local-ollama-qwen2.5";
//                log.info("[Local Ollama] Đang thực hiện xử lý bằng mô hình dự phòng Local...");
//                Prompt prompt = new Prompt(java.util.List.of(
//                        new org.springframework.ai.chat.messages.SystemMessage(systemPromptTemplate),
//                        new UserMessage(userMessageContent)
//                ));
//                chatResponse = localOllamaChatModel.call(prompt);
//            } catch (Exception localEx) {
//                log.error("[Fatal Error] Cả Cloud LLM và Local Ollama đều gặp sự cố: {}", localEx.getMessage());
//                throw new RuntimeException("Hệ thống AI hiện không khả dụng, vui lòng thử lại sau.", localEx);
//            }
//        }
//
//        long latencyMs = System.currentTimeMillis() - startTime;
//
//        // Trích xuất kết quả trả về từ LLM
//        String aiOutputJson = chatResponse.getResult().getOutput().getContent();
//        TransactionDetails transactionDetails;
//        try {
//            transactionDetails = objectMapper.readValue(aiOutputJson, TransactionDetails.class);
//        } catch (Exception e) {
//            // Fallback object nếu LLM trả về định dạng chưa chuẩn JSON thuần
//            transactionDetails = TransactionDetails.builder()
//                    .sender(userId)
//                    .receiver("Unknown")
//                    .bankCode("N/A")
//                    .amount(BigDecimal.ZERO)
//                    .description(userMessageContent)
//                    .status("FAILED_PARSING")
//                    .build();
//        }
//
//        // Tính chi phí dựa trên số token thực tế tiêu thụ
//        long promptTokens = chatResponse.getMetadata().getUsage().getPromptTokens();
//        long generationTokens = chatResponse.getMetadata().getUsage().getGenerationTokens();
//        BigDecimal cost = llmCostCalculator.calculateCost(modelUsed, promptTokens, generationTokens);
//
//        log.info("[AI Telemetry] Model: {}, Tokens(In/Out): {}/{}, Cost: ${}, Latency: {}ms, TraceId: {}",
//                modelUsed, promptTokens, generationTokens, cost, latencyMs, traceId);
//
//        return new ExecutionResult(transactionDetails, latencyMs, cost, modelUsed);
//    }
//
//    @lombok.Data
//    @lombok.AllArgsConstructor
//    public static class ExecutionResult {
//        private TransactionDetails transaction;
//        private long latencyMs;
//        private BigDecimal cost;
//        private String modelUsed;
//    }
//}