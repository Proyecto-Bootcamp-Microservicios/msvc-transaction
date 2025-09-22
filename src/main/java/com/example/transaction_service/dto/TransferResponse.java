package com.example.transaction_service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransferResponse {

  private String transferId;
  private String sourceTransactionId;
  private String destinationTransactionId;
  private String sourceAccountNumber;
  private String destinationAccountNumber;
  private List<TransactionResponse> transactions;
  private String status;
  private String message;
  private LocalDateTime createdAt;
}
