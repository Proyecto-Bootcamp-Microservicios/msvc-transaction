package com.example.transaction_service.dto;

import com.example.transaction_service.enums.OperationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommissionResponse {
  private String transactionId;
  private OperationType operationType;
  private BigDecimal commission;
  private String description;
}