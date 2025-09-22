package com.example.transaction_service.controller;

import com.example.transaction_service.dto.*;
import com.example.transaction_service.enums.OperationDirection;
import com.example.transaction_service.enums.OperationType;
import com.example.transaction_service.service.TransactionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/transactions")
@RequiredArgsConstructor
@Slf4j
public class TransactionController {

  private final TransactionService transactionService;

  @PostMapping("/transfer")
  public Mono<ResponseEntity<TransferResponse>> createTransfer(@RequestBody TransferRequest request) {
    return transactionService.createTransfer(request)
        .map(ResponseEntity::ok)
        .defaultIfEmpty(ResponseEntity.badRequest().build())
        .onErrorReturn(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build());
  }

  @PostMapping("/payment")
  public Mono<ResponseEntity<TransactionResponse>> createPayment(
      @RequestParam String accountNumber,
      @RequestParam BigDecimal amount,
      @RequestParam(required = false) String description,
      @RequestParam(required = false) String customerDocumentType,
      @RequestParam(required = false) String customerDocumentNumber) {

    TransactionRequest request = TransactionRequest.builder()
        .transactionId(UUID.randomUUID().toString())
        .accountNumber(accountNumber)
        .operationType(OperationType.PAYMENT)
        .operationDirection(OperationDirection.OUT)
        .amount(amount)
        .description(description != null ? description : "Payment transaction")
        .customerDocumentType(customerDocumentType)
        .customerDocumentNumber(customerDocumentNumber)
        .build();

    return transactionService.createTransaction(request)
        .map(ResponseEntity::ok)
        .defaultIfEmpty(ResponseEntity.badRequest().build());
  }

  @PostMapping("/deposit")
  public Mono<ResponseEntity<TransactionResponse>> createDeposit(
      @RequestParam String accountNumber,
      @RequestParam BigDecimal amount,
      @RequestParam(required = false) String description,
      @RequestParam(required = false) String customerDocumentType,
      @RequestParam(required = false) String customerDocumentNumber) {

    TransactionRequest request = TransactionRequest.builder()
        .transactionId(UUID.randomUUID().toString())
        .accountNumber(accountNumber)
        .operationType(OperationType.DEPOSIT)
        .operationDirection(OperationDirection.IN)
        .amount(amount)
        .description(description != null ? description : "Deposit transaction")
        .customerDocumentType(customerDocumentType)
        .customerDocumentNumber(customerDocumentNumber)
        .build();

    return transactionService.createTransaction(request)
        .map(ResponseEntity::ok)
        .defaultIfEmpty(ResponseEntity.badRequest().build());
  }

  @PostMapping("/withdrawal")
  public Mono<ResponseEntity<TransactionResponse>> createWithdrawal(
      @RequestParam String accountNumber,
      @RequestParam BigDecimal amount,
      @RequestParam(required = false) String description,
      @RequestParam(required = false) String customerDocumentType,
      @RequestParam(required = false) String customerDocumentNumber) {

    TransactionRequest request = TransactionRequest.builder()
        .transactionId(UUID.randomUUID().toString())
        .accountNumber(accountNumber)
        .operationType(OperationType.WITHDRAWAL)
        .operationDirection(OperationDirection.OUT)
        .amount(amount)
        .description(description != null ? description : "Withdrawal transaction")
        .customerDocumentType(customerDocumentType)
        .customerDocumentNumber(customerDocumentNumber)
        .build();

    return transactionService.createTransaction(request)
        .map(ResponseEntity::ok)
        .defaultIfEmpty(ResponseEntity.badRequest().build());
  }

  @GetMapping
  public Flux<TransactionResponse> getAllTransactions() {
    return transactionService.getAllTransactions();
  }

  @GetMapping("/{id}")
  public Mono<ResponseEntity<TransactionResponse>> getTransactionById(@PathVariable String id) {
    return transactionService.getTransactionById(id)
        .map(ResponseEntity::ok)
        .defaultIfEmpty(ResponseEntity.notFound().build());
  }

  @GetMapping("/transaction-id/{transactionId}")
  public Mono<ResponseEntity<TransactionResponse>> getTransactionByTransactionId(@PathVariable String transactionId) {
    return transactionService.getTransactionByTransactionId(transactionId)
        .map(ResponseEntity::ok)
        .defaultIfEmpty(ResponseEntity.notFound().build());
  }

  @GetMapping("/account/{accountNumber}")
  public Flux<TransactionResponse> getTransactionsByAccountNumber(@PathVariable String accountNumber) {
    return transactionService.getTransactionsByAccountNumber(accountNumber);
  }

  @GetMapping("/account/{accountNumber}/commissions")
  public Flux<CommissionResponse> getCommissionsByAccountAndDateRange(
      @PathVariable String accountNumber,
      @RequestParam String startDate,
      @RequestParam String endDate) {

    LocalDateTime start = LocalDateTime.parse(startDate);
    LocalDateTime end = LocalDateTime.parse(endDate);

    return transactionService.getCommissionsByAccountAndDateRange(accountNumber, start, end);
  }
}
