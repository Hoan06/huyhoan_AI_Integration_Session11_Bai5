package ra;

import lombok.Data;

@Data
public class BankingTransferRequest {
    private String message;
    private String userId;
    private String department;
}