package com.example.transaction_service.dto;

import com.example.transaction_service.enums.OperationDirection;
import com.example.transaction_service.enums.OperationType;
import com.example.transaction_service.enums.TransactionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionResponse {

  private String id;
  private String transactionId;
  private String accountNumber;
  private OperationType operationType;
  private OperationDirection operationDirection;
  private BigDecimal amount;
  private BigDecimal commission;
  private BigDecimal totalAmount;
  private String description;
  private String destinationAccountNumber;
  private String customerDocumentType;
  private String customerDocumentNumber;
  private TransactionStatus status;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
  private String errorMessage;

  // Para transferencias
  private String sourceTransactionId;
  private String destinationTransactionId;
}
