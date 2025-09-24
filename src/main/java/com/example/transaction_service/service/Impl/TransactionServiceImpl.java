package com.example.transaction_service.service.Impl;

import com.example.transaction_service.client.AccountServiceClient;
import com.example.transaction_service.dto.*;
import com.example.transaction_service.enums.OperationDirection;
import com.example.transaction_service.enums.OperationType;
import com.example.transaction_service.enums.TransactionStatus;
import com.example.transaction_service.model.*;
import com.example.transaction_service.model.CommissionResponse;
import com.example.transaction_service.model.CreditCardChargeRequest;
import com.example.transaction_service.model.TransactionRequest;
import com.example.transaction_service.model.TransactionResponse;
import com.example.transaction_service.model.TransferResponse;
import com.example.transaction_service.repository.TransactionRepository;
import com.example.transaction_service.service.TransactionService;
import com.example.transaction_service.util.TransactionUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionServiceImpl implements TransactionService {

  private final TransactionRepository transactionRepository;
  private final AccountServiceClient accountServiceClient;
  private final TransactionUtils transactionUtils;

  @Override
  public Mono<TransactionResponse> createTransaction(TransactionRequest request) {
    log.info("Creating transaction: {}", request.getTransactionId());

    return accountServiceClient.executeTransaction(request.getAccountNumber(), request)
        .flatMap(accountResponse -> {
          Transaction transaction = buildTransaction(request, accountResponse);
          return transactionRepository.save(transaction);
        })
        .map(this::mapToResponse)
        .doOnSuccess(response -> log.info("Transaction created successfully: {}", response.getId()))
        .doOnError(error -> log.error("Error creating transaction: {} - {}", request.getTransactionId(), error.getMessage()));
  }

  @Override
  public Mono<TransferResponse> createTransfer(com.example.transaction_service.model.TransferRequest request) {
    log.info("Creating transfer: {}", request.getTransactionId());

    String sourceTransactionId = UUID.randomUUID().toString();
    String destinationTransactionId = UUID.randomUUID().toString();

    TransactionRequest sourceRequest = new TransactionRequest();
    sourceRequest.setTransactionId(sourceTransactionId);
    sourceRequest.setAccountNumber(request.getSourceAccountNumber());
    sourceRequest.setOperationType(com.example.transaction_service.model.OperationType.TRANSFER_INTERNAL);
    sourceRequest.setOperationDirection(com.example.transaction_service.model.OperationDirection.OUT);
    sourceRequest.setAmount(request.getAmount());
    sourceRequest.setDescription(request.getDescription());
    sourceRequest.setDestinationAccountNumber(request.getDestinationAccountNumber());
    sourceRequest.setCustomerDocumentType(request.getCustomerDocumentType());
    sourceRequest.setCustomerDocumentNumber(request.getCustomerDocumentNumber());

    TransactionRequest destinationRequest = new TransactionRequest();
    destinationRequest.setTransactionId(destinationTransactionId);
    destinationRequest.setAccountNumber(request.getDestinationAccountNumber());
    destinationRequest.setOperationType(com.example.transaction_service.model.OperationType.TRANSFER_INTERNAL);
    destinationRequest.setOperationDirection(com.example.transaction_service.model.OperationDirection.IN);
    destinationRequest.setAmount(request.getAmount());
    destinationRequest.setDescription(request.getDescription());
    destinationRequest.setDestinationAccountNumber(request.getSourceAccountNumber());
    destinationRequest.setCustomerDocumentType(request.getCustomerDocumentType());
    destinationRequest.setCustomerDocumentNumber(request.getCustomerDocumentNumber());

    return createTransaction(sourceRequest)
      .flatMap(sourceResponse -> createTransaction(destinationRequest)
        .map(destinationResponse -> {
          TransferResponse response = new TransferResponse();
          response.setTransferId(request.getTransactionId());
          response.setSourceTransactionId(sourceTransactionId);
          response.setDestinationTransactionId(destinationTransactionId);
          response.setSourceAccountNumber(request.getSourceAccountNumber());
          response.setDestinationAccountNumber(request.getDestinationAccountNumber());

          List<TransactionResponse> transactions = new ArrayList<>();
          transactions.add(sourceResponse);
          transactions.add(destinationResponse);
          response.setTransactions(transactions);

          response.setStatus(TransferResponse.StatusEnum.COMPLETED);
          response.setMessage("Transfer completed successfully");
          response.setCreatedAt(OffsetDateTime.now());

          return response;
        }))
      .doOnSuccess(response -> log.info("Transfer created successfully: {}", response.getTransferId()))
      .doOnError(error -> log.error("Error creating transfer: {} - {}", request.getTransactionId(), error.getMessage()));
  }

  @Override
  public Mono<TransactionResponse> getTransactionById(String id) {
    return transactionRepository.findById(id)
        .map(this::mapToResponse);
  }



  @Override
  public Flux<TransactionResponse> getTransactionsByAccountNumber(String accountNumber) {
    return transactionRepository.findByAccountNumber(accountNumber)
        .map(this::mapToResponse);
  }

  @Override
  public Flux<TransactionResponse> getAllTransactions() {
    return transactionRepository.findAll()
        .map(this::mapToResponse);
  }

  private Transaction buildTransaction(TransactionRequest request, AccountTransactionResponse accountResponse) {
    Transaction transaction = new Transaction();
    transaction.setId(request.getTransactionId());
    transaction.setAccountNumber(request.getAccountNumber());

    // Mapear enums del modelo a enums internos
    transaction.setOperationType(mapToInternalOperationType(request.getOperationType()));
    transaction.setOperationDirection(mapToInternalOperationDirection(request.getOperationDirection()));

    transaction.setAmount(BigDecimal.valueOf(request.getAmount()));
    transaction.setCommission(accountResponse.getCommission());
    transaction.setTotalAmount(accountResponse.getNewBalance());
    transaction.setDescription(request.getDescription());
    transaction.setDestinationAccountNumber(request.getDestinationAccountNumber());
    transaction.setCustomerDocumentType(request.getCustomerDocumentType());
    transaction.setCustomerDocumentNumber(request.getCustomerDocumentNumber());
    transaction.setStatus(TransactionStatus.COMPLETED);
    transaction.setCreatedAt(LocalDateTime.now());
    transaction.setUpdatedAt(LocalDateTime.now());

    return transaction;
  }

  private TransactionResponse mapToResponse(Transaction transaction) {
    TransactionResponse response = new TransactionResponse();
    response.setId(transaction.getId());
    //response.setTransactionId(transaction.getTransactionId());
    response.setAccountNumber(transactionUtils.defaultIfBlank(transaction.getAccountNumber()));
    response.setOperationType(mapToModelOperationType(transaction.getOperationType()));
    response.setOperationDirection(mapToModelOperationDirection(transaction.getOperationDirection()));
    response.setAmount(transaction.getAmount().doubleValue());

    if (transaction.getCommission() != null) {
      response.setCommission(transaction.getCommission().doubleValue());
    }
    if (transaction.getTotalAmount() != null) {
      response.setTotalAmount(transaction.getTotalAmount().doubleValue());
    }

    response.setDescription(transaction.getDescription());
    response.setDestinationAccountNumber(transactionUtils.defaultIfBlank(transaction.getDestinationAccountNumber()));
    response.setCustomerDocumentType(transactionUtils.defaultIfBlank(transaction.getCustomerDocumentType()));
    response.setCustomerDocumentNumber(transactionUtils.defaultIfBlank(transaction.getCustomerDocumentNumber()));
    response.setStatus(mapToModelTransactionStatus(transaction.getStatus()));
    response.setCreatedAt(transaction.getCreatedAt().atOffset(java.time.ZoneOffset.UTC));
    response.setUpdatedAt(transaction.getUpdatedAt().atOffset(java.time.ZoneOffset.UTC));
    response.setErrorMessage(transaction.getErrorMessage());
    response.setSourceTransactionId(transaction.getSourceTransactionId());
    response.setDestinationTransactionId(transaction.getDestinationTransactionId());

    return response;
  }

  @Override
  public Flux<CommissionResponse> getCommissionsByAccountAndDateRange(String accountNumber, LocalDateTime startDate, LocalDateTime endDate) {
    log.info("Getting commissions for account: {} between {} and {}", accountNumber, startDate, endDate);

    return transactionRepository.findByAccountNumberAndCreatedAtBetween(accountNumber, startDate, endDate)
      .filter(transaction -> transaction.getCommission() != null && transaction.getCommission().compareTo(BigDecimal.ZERO) > 0)
      .map(transaction -> {
        CommissionResponse commission = new CommissionResponse();
        commission.setTransactionId(transaction.getId());
        commission.setOperationType(mapToModelOperationType(transaction.getOperationType()));
        commission.setCommission(transaction.getCommission().doubleValue());
        commission.setDescription(transaction.getDescription());
        return commission;
      })
      .doOnNext(commission -> log.info("Found commission: {} - {} - {}", commission.getTransactionId(), commission.getOperationType(), commission.getCommission()))
      .doOnComplete(() -> log.info("Finished getting commissions for account: {}", accountNumber));
  }

  @Override
  public Mono<TransactionResponse> createCreditCardCharge(CreditCardChargeRequest request) {
    log.info("Creating credit card charge transaction: {} ", request.getCardId());

    Transaction transaction = buildCreditCardChargeTransaction(request);

    return transactionRepository.save(transaction)
      .map(this::mapToResponse)
      .doOnSuccess(response -> log.info("Credit card charge created successfully"));
  }

  private Transaction buildCreditCardChargeTransaction(CreditCardChargeRequest request) {
    Transaction transaction = new Transaction();
    //transaction.setTransactionId(request.getTransactionId());
    transaction.setAccountNumber("-");
    transaction.setCardId(request.getCardId());
    transaction.setOperationType(OperationType.CREDIT_CARD_CHARGE);
    transaction.setOperationDirection(OperationDirection.OUT);
    transaction.setAmount(BigDecimal.valueOf(request.getAmount()));
    transaction.setDescription(buildChargeDescription(request));
    transaction.setStatus(TransactionStatus.COMPLETED);
    //transaction.setCreatedAt(LocalDateTime.now());
    //transaction.setUpdatedAt(LocalDateTime.now());

    // Campos específicos de tarjeta de crédito
    //transaction.setDestinationAccountNumber(request.getMerchantName());
    transaction.setSourceTransactionId(request.getAuthCode());

    return transaction;
  }

  private String buildChargeDescription(CreditCardChargeRequest request) {
    StringBuilder description = new StringBuilder();
    description.append("Credit card charge");

    if (request.getDescription() != null) {
      description.append(" - ").append(request.getDescription());
    }

    if (request.getAuthCode() != null) {
      description.append(" (Auth: ").append(request.getAuthCode()).append(")");
    }

    return description.toString();
  }

  @Override
  public Mono<TransactionResponse> createCreditCardPayment(CreditCardPaymentRequest request) {
    log.info("Creating credit card payment transaction for card: {}", request.getCardId());

    Transaction transaction = new Transaction();
    transaction.setAccountNumber("-");
    transaction.setCardId(request.getCardId());
    transaction.setOperationType(OperationType.CREDIT_CARD_PAYMENT);
    transaction.setOperationDirection(OperationDirection.IN);
    transaction.setAmount(BigDecimal.valueOf(request.getAmount()));
    transaction.setDescription("Credit card payment");
    transaction.setStatus(TransactionStatus.COMPLETED);

    return transactionRepository.save(transaction)
      .map(this::mapToResponse);
  }

  @Override
  public Mono<DebitCardPurchaseResponse> createDebitCardPurchase(DebitCardPurchaseRequest request) {
    log.info("Creating debit card purchase transaction: {} for card: {}",
      request.getTransactionId(), request.getCardId());

    // transacciones individuales para cada cuenta usada
    return Flux.fromIterable(request.getAccountsUsed())
      .concatMap(accountUsage -> createIndividualAccountTransaction(request, accountUsage))
      .collectList()
      .map(transactions -> buildDebitPurchaseResponse(request, transactions))
      .doOnSuccess(response -> log.info("Debit card purchase created successfully: {}",
        response.getTransactionId()))
      .doOnError(error -> log.error("Error creating debit card purchase: {} - {}",
        request.getTransactionId(), error.getMessage()));
  }

  private Mono<Transaction> createIndividualAccountTransaction(DebitCardPurchaseRequest request,
                                                               AccountUsage accountUsage) {
    Transaction transaction = new Transaction();
    //transaction.setTransactionId(generateSubTransactionId(request.getTransactionId(), accountUsage.getAccountId()));
    transaction.setAccountNumber(accountUsage.getAccountId());
    transaction.setCardId(request.getCardId());
    transaction.setOperationType(OperationType.DEBIT_CARD_PURCHASE);
    transaction.setOperationDirection(OperationDirection.OUT);
    transaction.setAmount(BigDecimal.valueOf(accountUsage.getAmountDeducted()));
    transaction.setDescription(buildDebitPurchaseDescription(request, accountUsage));
    transaction.setStatus(TransactionStatus.COMPLETED);
    transaction.setDestinationAccountNumber(request.getMerchantName());
    transaction.setSourceTransactionId(request.getAuthCode());
    transaction.setCreatedAt(LocalDateTime.now());
    transaction.setUpdatedAt(LocalDateTime.now());

    // Guardar referencia de la transacción en la cuenta
    if (accountUsage.getTransactionReference() != null) {
      transaction.setDestinationTransactionId(accountUsage.getTransactionReference());
    }

    return transactionRepository.save(transaction);
  }

  private String buildDebitPurchaseDescription(DebitCardPurchaseRequest request, AccountUsage accountUsage) {
    StringBuilder description = new StringBuilder();
    description.append("Debit card purchase");

    if (request.getMerchantName() != null) {
      description.append(" at ").append(request.getMerchantName());
    }

    if (request.getDescription() != null) {
      description.append(" - ").append(request.getDescription());
    }

    description.append(" [Account: ").append(accountUsage.getAccountId())
      .append(", Amount: ").append(accountUsage.getAmountDeducted()).append("]");

    if (request.getAuthCode() != null) {
      description.append(" (Auth: ").append(request.getAuthCode()).append(")");
    }

    return description.toString();
  }

  private DebitCardPurchaseResponse buildDebitPurchaseResponse(DebitCardPurchaseRequest request,
                                                               List<Transaction> transactions) {
    DebitCardPurchaseResponse response = new DebitCardPurchaseResponse();
    response.setTransactionId(request.getTransactionId());
    //response.setCardNumber(request.getCardNumber());
    //response.setCardId(request.getCardId());
    response.setTotalAmount(request.getAmount());
    response.setMerchantName(request.getMerchantName());
    response.setDescription(request.getDescription());
    response.setAuthCode(request.getAuthCode());
    response.setStatus(com.example.transaction_service.model.TransactionStatus.COMPLETED);
    response.setAccountsUsed(request.getAccountsUsed());
    response.setCreatedAt(OffsetDateTime.now());

    return response;
  }

  @Override
  public Flux<TransactionResponse> getLastCardMovements(String cardId) {
    log.info("Getting all movements for card: {} ordered by date", cardId);

    return transactionRepository.findByCardIdOrderByCreatedAtDesc(cardId)
      .map(this::mapToResponse)
      .doOnNext(transaction -> log.debug("Found transaction: {} for card: {}",
        transaction.getId(), cardId))
      .doOnComplete(() -> log.info("Movements retrieval completed for card: {}", cardId))
      .switchIfEmpty(Flux.defer(() -> {
        log.info("No movements found for card: {}", cardId);
        return Flux.empty();
      }));
  }

  private OperationType mapToInternalOperationType(com.example.transaction_service.model.OperationType modelType) {
    switch (modelType) {
      case DEPOSIT: return OperationType.DEPOSIT;
      case WITHDRAWAL: return OperationType.WITHDRAWAL;
      case TRANSFER_INTERNAL: return OperationType.TRANSFER_INTERNAL;
      case TRANSFER_EXTERNAL: return OperationType.TRANSFER_EXTERNAL;
      case PAYMENT: return OperationType.PAYMENT;
      case MAINTENANCE_FEE: return OperationType.MAINTENANCE_FEE;
      default: throw new IllegalArgumentException("Unknown operation type: " + modelType);
    }
  }

  private OperationDirection mapToInternalOperationDirection(com.example.transaction_service.model.OperationDirection modelDirection) {
    switch (modelDirection) {
      case IN: return OperationDirection.IN;
      case OUT: return OperationDirection.OUT;
      default: throw new IllegalArgumentException("Unknown operation direction: " + modelDirection);
    }
  }

  private com.example.transaction_service.model.OperationType mapToModelOperationType(OperationType internalType) {
    switch (internalType) {
      case DEPOSIT: return com.example.transaction_service.model.OperationType.DEPOSIT;
      case WITHDRAWAL: return com.example.transaction_service.model.OperationType.WITHDRAWAL;
      case PAYMENT: return com.example.transaction_service.model.OperationType.PAYMENT;
      case TRANSFER_EXTERNAL: return com.example.transaction_service.model.OperationType.TRANSFER_EXTERNAL;
      case TRANSFER_INTERNAL: return com.example.transaction_service.model.OperationType.TRANSFER_INTERNAL;
      case MAINTENANCE_FEE: return com.example.transaction_service.model.OperationType.MAINTENANCE_FEE;
      case CREDIT_CARD_CHARGE: return com.example.transaction_service.model.OperationType.CREDIT_CARD_CHARGE;
      case CREDIT_CARD_PAYMENT: return com.example.transaction_service.model.OperationType.CREDIT_CARD_PAYMENT;
      case DEBIT_CARD_PURCHASE: return com.example.transaction_service.model.OperationType.DEBIT_CARD_PURCHASE;
      default: throw new IllegalArgumentException("Unknown operation type: " + internalType);
    }
  }

  private com.example.transaction_service.model.OperationDirection mapToModelOperationDirection(OperationDirection internalDirection) {
    switch (internalDirection) {
      case IN: return com.example.transaction_service.model.OperationDirection.IN;
      case OUT: return com.example.transaction_service.model.OperationDirection.OUT;
      default: throw new IllegalArgumentException("Unknown operation direction: " + internalDirection);
    }
  }

  private com.example.transaction_service.model.TransactionStatus mapToModelTransactionStatus(TransactionStatus internalStatus) {
    switch (internalStatus) {
      case PENDING: return com.example.transaction_service.model.TransactionStatus.PENDING;
      case COMPLETED: return com.example.transaction_service.model.TransactionStatus.COMPLETED;
      case FAILED: return com.example.transaction_service.model.TransactionStatus.FAILED;
      case CANCELLED: return com.example.transaction_service.model.TransactionStatus.CANCELLED;
      default: throw new IllegalArgumentException("Unknown transaction status: " + internalStatus);
    }
  }
}
