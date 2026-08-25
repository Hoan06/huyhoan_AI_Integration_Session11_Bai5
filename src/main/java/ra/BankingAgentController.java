//package ra;
//
//
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.slf4j.MDC;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.UUID;
//
//@Slf4j
//@RestController
//@RequestMapping("/api/v1/banking")
//@RequiredArgsConstructor
//public class BankingAgentController {
//
//    private final BankingAgentService bankingAgentService;
//
//    @PostMapping("/process")
//    public ResponseEntity<BankingApiResponse> processBankingRequest(@RequestBody BankingTransferRequest request) {
//        // Đảm bảo traceId được lấy từ MDC (đã được cấu hình ở Bài 3) hoặc tự sinh nếu chưa có
//        String traceId = MDC.get("traceId");
//        if (traceId == null) {
//            traceId = UUID.randomUUID().toString();
//            MDC.put("traceId", traceId);
//        }
//
//        log.info("Nhận yêu cầu giao dịch mới từ User: {} - Nội dung: '{}'", request.getUserId(), request.getMessage());
//
//        // Gọi Service xử lý AI Agent (gồm Cloud LLM, Retry, Failover và Cost Tracking)
//        BankingAgentService.ExecutionResult result = bankingAgentService.processBankingRequest(
//                request.getMessage(), request.getUserId()
//        );
//
//        BankingApiResponse response = BankingApiResponse.builder()
//                .transaction(result.getTransaction())
//                .traceId(traceId)
//                .latencyMs(result.getLatencyMs())
//                .cost(result.getCost())
//                .modelUsed(result.getModelUsed())
//                .status("SUCCESS")
//                .build();
//
//        return ResponseEntity.ok(response);
//    }
//}