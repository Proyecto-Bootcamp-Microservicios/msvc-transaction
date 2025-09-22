package com.example.transaction_service.service;

import com.example.transaction_service.dto.*;
import com.example.transaction_service.enums.OperationDirection;
import com.example.transaction_service.enums.OperationType;
import com.example.transaction_service.enums.TransactionStatus;
import com.example.transaction_service.model.Transaction;
import com.example.transaction_service.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionService {

  private final TransactionRepository transactionRepository;
  private final AccountServiceClient accountServiceClient;

  public Mono<TransactionResponse> createTransaction(TransactionRequest request) {
    log.info("Creating transaction: {}", request.getTransactionId());

    return accountServiceClient.executeTransaction(request.getAccountNumber(), request)
        .flatMap(accountResponse -> {
          Transaction transaction = buildTransaction(request, accountResponse);
          return transactionRepository.save(transaction);
        })
        .map(this::mapToResponse)
        .doOnSuccess(response -> log.info("Transaction created successfully: {}", response.getTransactionId()))
        .doOnError(error -> log.error("Error creating transaction: {} - {}", request.getTransactionId(), error.getMessage()));
  }

  public Mono<TransferResponse> createTransfer(TransferRequest request) {
    log.info("Creating transfer: {}", request.getTransactionId());

    String sourceTransactionId = UUID.randomUUID().toString();
    String destinationTransactionId = UUID.randomUUID().toString();

    TransactionRequest sourceRequest = TransactionRequest.builder()
        .transactionId(sourceTransactionId)
        .accountNumber(request.getSourceAccountNumber())
        .operationType(OperationType.TRANSFER_INTERNAL)
        .operationDirection(OperationDirection.OUT)
        .amount(request.getAmount())
        .description(request.getDescription())
        .destinationAccountNumber(request.getDestinationAccountNumber())
        .customerDocumentType(request.getCustomerDocumentType())
        .customerDocumentNumber(request.getCustomerDocumentNumber())
        .build();

    TransactionRequest destinationRequest = TransactionRequest.builder()
        .transactionId(destinationTransactionId)
        .accountNumber(request.getDestinationAccountNumber())
        .operationType(OperationType.TRANSFER_INTERNAL)
        .operationDirection(OperationDirection.IN)
        .amount(request.getAmount())
        .description(request.getDescription())
        .destinationAccountNumber(request.getSourceAccountNumber())
        .customerDocumentType(request.getCustomerDocumentType())
        .customerDocumentNumber(request.getCustomerDocumentNumber())
        .build();

    return createTransaction(sourceRequest)
        .flatMap(sourceResponse -> {
          return createTransaction(destinationRequest)
              .map(destinationResponse -> {
                return TransferResponse.builder()
                    .transferId(request.getTransactionId())
                    .sourceTransactionId(sourceTransactionId)
                    .destinationTransactionId(destinationTransactionId)
                    .sourceAccountNumber(request.getSourceAccountNumber())
                    .destinationAccountNumber(request.getDestinationAccountNumber())
                    .transactions(List.of(sourceResponse, destinationResponse))
                    .status("COMPLETED")
                    .message("Transfer completed successfully")
                    .createdAt(LocalDateTime.now())
                    .build();
              });
        })
        .doOnSuccess(response -> log.info("Transfer created successfully: {}", response.getTransferId()))
        .doOnError(error -> log.error("Error creating transfer: {} - {}", request.getTransactionId(), error.getMessage()));
  }

  public Mono<TransactionResponse> getTransactionById(String id) {
    return transactionRepository.findById(id)
        .map(this::mapToResponse);
  }

  public Mono<TransactionResponse> getTransactionByTransactionId(String transactionId) {
    return transactionRepository.findByTransactionId(transactionId)
        .map(this::mapToResponse);
  }

  public Flux<TransactionResponse> getTransactionsByAccountNumber(String accountNumber) {
    return transactionRepository.findByAccountNumber(accountNumber)
        .map(this::mapToResponse);
  }

  public Flux<TransactionResponse> getAllTransactions() {
    return transactionRepository.findAll()
        .map(this::mapToResponse);
  }

  private Transaction buildTransaction(TransactionRequest request, AccountTransactionResponse accountResponse) {
    return Transaction.builder()
        .transactionId(request.getTransactionId())
        .accountNumber(request.getAccountNumber())
        .operationType(request.getOperationType())
        .operationDirection(request.getOperationDirection())
        .amount(request.getAmount())
        .commission(accountResponse.getCommission())
        .totalAmount(accountResponse.getNewBalance())
        .description(request.getDescription())
        .destinationAccountNumber(request.getDestinationAccountNumber())
        .customerDocumentType(request.getCustomerDocumentType())
        .customerDocumentNumber(request.getCustomerDocumentNumber())
        .status(TransactionStatus.COMPLETED)
        .createdAt(LocalDateTime.now())
        .updatedAt(LocalDateTime.now())
        .build();
  }

  private TransactionResponse mapToResponse(Transaction transaction) {
    return TransactionResponse.builder()
        .id(transaction.getId())
        .transactionId(transaction.getTransactionId())
        .accountNumber(transaction.getAccountNumber())
        .operationType(transaction.getOperationType())
        .operationDirection(transaction.getOperationDirection())
        .amount(transaction.getAmount())
        .commission(transaction.getCommission())
        .totalAmount(transaction.getTotalAmount())
        .description(transaction.getDescription())
        .destinationAccountNumber(transaction.getDestinationAccountNumber())
        .customerDocumentType(transaction.getCustomerDocumentType())
        .customerDocumentNumber(transaction.getCustomerDocumentNumber())
        .status(transaction.getStatus())
        .createdAt(transaction.getCreatedAt())
        .updatedAt(transaction.getUpdatedAt())
        .errorMessage(transaction.getErrorMessage())
        .sourceTransactionId(transaction.getSourceTransactionId())
        .destinationTransactionId(transaction.getDestinationTransactionId())
        .build();
  }

  public Flux<CommissionResponse> getCommissionsByAccountAndDateRange(String accountNumber, LocalDateTime startDate, LocalDateTime endDate) {
    log.info("Getting commissions for account: {} between {} and {}", accountNumber, startDate, endDate);

    return transactionRepository.findByAccountNumberAndCreatedAtBetween(accountNumber, startDate, endDate)
        .filter(transaction -> transaction.getCommission() != null && transaction.getCommission().compareTo(BigDecimal.ZERO) > 0)
        .map(transaction -> CommissionResponse.builder()
            .transactionId(transaction.getTransactionId())
            .operationType(transaction.getOperationType())
            .commission(transaction.getCommission())
            .description(transaction.getDescription())
            .build())
        .doOnNext(commission -> log.info("Found commission: {} - {} - {}", commission.getTransactionId(), commission.getOperationType(), commission.getCommission()))
        .doOnComplete(() -> log.info("Finished getting commissions for account: {}", accountNumber));
  }

}
