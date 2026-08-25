package ra;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BankingApiResponse {
    private TransactionDetails transaction;
    private String traceId;
    private long latencyMs;
    private BigDecimal cost;
    private String modelUsed;
    private String status;
}
