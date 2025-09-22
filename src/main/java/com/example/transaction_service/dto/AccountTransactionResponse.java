package com.example.transaction_service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountTransactionResponse {
  private String accountId;
  private String accountType;
  private BigDecimal newBalance;
  private BigDecimal previousBalance;
  private Map<String, Integer> currentTransactions;
  private BigDecimal commission;
  private String status;
  private String displayAmount;
  private String message;
  private String transactionId;
  private String executedAt;
  private TransactionLimitInfo transactionLimitInfo;

  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  public static class TransactionLimitInfo {
    private Map<String, Integer> maxFreeTransactions;
    private Map<String, Integer> remainingFreeTransactions;
    private boolean isFreeTransaction;
  }
}
