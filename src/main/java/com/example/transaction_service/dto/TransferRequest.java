package com.example.transaction_service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.*;
import java.math.BigDecimal;

/*to json example: { transactionI*/

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransferRequest {

  @NotBlank(message = "Transaction ID is required")
  private String transactionId;

  @NotBlank(message = "Source account number is required")
  private String sourceAccountNumber;

  @NotBlank(message = "Destination account number is required")
  private String destinationAccountNumber;

  @NotNull(message = "Amount is required")
  @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
  private BigDecimal amount;

  private String description;
  private String customerDocumentType;
  private String customerDocumentNumber;
}
