package com.example.transaction_service.dto;

import com.example.transaction_service.enums.OperationDirection;
import com.example.transaction_service.enums.OperationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionRequest {

  @NotBlank(message = "Transaction ID is required")
  private String transactionId;

  @NotBlank(message = "Account number is required")
  private String accountNumber;

  @NotNull(message = "Operation type is required")
  private OperationType operationType;

  @NotNull(message = "Operation direction is required")
  private OperationDirection operationDirection;

  @NotNull(message = "Amount is required")
  @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
  private BigDecimal amount;

  private String description;

  // Para transferencias
  private String destinationAccountNumber;
  private String customerDocumentType;
  private String customerDocumentNumber;
}