package com.example.transaction_service.model;
import com.example.transaction_service.enums.OperationDirection;
import com.example.transaction_service.enums.OperationType;
import com.example.transaction_service.enums.TransactionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "transactions")
public class Transaction {

  @Id
  private String id;

  private String accountNumber;
  private String cardId;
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
  @CreatedDate
  private LocalDateTime createdAt;
  @LastModifiedDate
  private LocalDateTime updatedAt;
  private String errorMessage;

  // Campos para transferencias
  private String sourceTransactionId; // Para la transacción de origen en transferencias
  private String destinationTransactionId; // Para la transacción de destino en transferencias
}
