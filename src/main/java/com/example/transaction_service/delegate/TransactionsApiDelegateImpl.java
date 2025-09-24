package com.example.transaction_service.delegate;

import com.example.transaction_service.api.TransactionsApiDelegate;
import com.example.transaction_service.model.*;
import com.example.transaction_service.service.TransactionService;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Implementación del delegate para la API de transacciones.
 * Proporciona endpoints para el manejo completo de transacciones financieras,
 * incluyendo transferencias, pagos, depósitos, retiros y consulta de comisiones.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TransactionsApiDelegateImpl implements TransactionsApiDelegate {

  private final TransactionService transactionService;

  /**
   * Crea una nueva transferencia entre cuentas.
   * Valida las cuentas origen y destino, y procesa la transferencia como dos transacciones.
   *
   * @param transferRequest Datos de la transferencia (cuentas origen/destino, monto)
   * @param exchange       Contexto del servidor web
   * @return Mono con ResponseEntity que contiene la transferencia creada o error
   */
  @Override
  public Mono<ResponseEntity<TransferResponse>> createTransfer(
    Mono<TransferRequest> transferRequest,
    ServerWebExchange exchange) {

    log.info("Creating new transfer - Request received");

    return transferRequest
      .doOnNext(request -> log.info("Creating transfer from {} to {} for amount: {}",
        request.getSourceAccountNumber(), request.getDestinationAccountNumber(), request.getAmount()))
      .flatMap(transactionService::createTransfer)
      .map(response -> {
        log.info("Transfer created successfully with ID: {}", response.getTransferId());
        return ResponseEntity.ok(response);
      })
      .onErrorResume(error -> {
        log.error("Error creating transfer: {}", error.getMessage());
        return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build());
      });
  }

  /**
   * Crea una nueva transacción de pago.
   * Procesa un pago saliente desde una cuenta específica.
   *
   * @param accountNumber         Número de cuenta para el pago
   * @param amount               Monto del pago
   * @param description          Descripción del pago (opcional)
   * @param customerDocumentType Tipo de documento del cliente (opcional)
   * @param customerDocumentNumber Número de documento del cliente (opcional)
   * @param exchange             Contexto del servidor web
   * @return Mono con ResponseEntity que contiene la transacción creada
   */
  @Override
  public Mono<ResponseEntity<TransactionResponse>> createPayment(
    String accountNumber,
    Double amount,
    String description,
    String customerDocumentType,
    String customerDocumentNumber,
    ServerWebExchange exchange) {

    log.info("Creating payment for account: {} - amount: {}", accountNumber, amount);

    TransactionRequest request = new TransactionRequest();
    request.setTransactionId(UUID.randomUUID().toString());
    request.setAccountNumber(accountNumber);
    request.setOperationType(com.example.transaction_service.model.OperationType.PAYMENT);
    request.setOperationDirection(com.example.transaction_service.model.OperationDirection.OUT);
    request.setAmount(amount);
    request.setDescription(description != null ? description : "Payment transaction");
    request.setCustomerDocumentType(customerDocumentType);
    request.setCustomerDocumentNumber(customerDocumentNumber);

    return transactionService.createTransaction(request)
      .map(response -> {
        log.info("Payment created successfully: {}", response.getId());
        return ResponseEntity.ok(response);
      })
      .onErrorResume(error -> {
        log.error("Error creating payment: {}", error.getMessage());
        return Mono.just(ResponseEntity.badRequest().build());
      });
  }

  /**
   * Crea una nueva transacción de depósito.
   * Procesa un depósito entrante a una cuenta específica.
   *
   * @param accountNumber         Número de cuenta para el depósito
   * @param amount               Monto del depósito
   * @param description          Descripción del depósito (opcional)
   * @param customerDocumentType Tipo de documento del cliente (opcional)
   * @param customerDocumentNumber Número de documento del cliente (opcional)
   * @param exchange             Contexto del servidor web
   * @return Mono con ResponseEntity que contiene la transacción creada
   */
  @Override
  public Mono<ResponseEntity<TransactionResponse>> createDeposit(
    String accountNumber,
    Double amount,
    String description,
    String customerDocumentType,
    String customerDocumentNumber,
    ServerWebExchange exchange) {

    log.info("Creating deposit for account: {} - amount: {}", accountNumber, amount);

    TransactionRequest request = new TransactionRequest();
    request.setTransactionId(UUID.randomUUID().toString());
    request.setAccountNumber(accountNumber);
    request.setOperationType(com.example.transaction_service.model.OperationType.DEPOSIT);
    request.setOperationDirection(com.example.transaction_service.model.OperationDirection.IN);
    request.setAmount(amount);
    request.setDescription(description != null ? description : "Deposit transaction");
    request.setCustomerDocumentType(customerDocumentType);
    request.setCustomerDocumentNumber(customerDocumentNumber);

    return transactionService.createTransaction(request)
      .map(response -> {
        log.info("Deposit created successfully: {}", response.getId());
        return ResponseEntity.ok(response);
      })
      .onErrorResume(error -> {
        log.error("Error creating deposit: {}", error.getMessage());
        return Mono.just(ResponseEntity.badRequest().build());
      });
  }

  /**
   * Crea una nueva transacción de retiro.
   * Procesa un retiro saliente desde una cuenta específica.
   *
   * @param accountNumber         Número de cuenta para el retiro
   * @param amount               Monto del retiro
   * @param description          Descripción del retiro (opcional)
   * @param customerDocumentType Tipo de documento del cliente (opcional)
   * @param customerDocumentNumber Número de documento del cliente (opcional)
   * @param exchange             Contexto del servidor web
   * @return Mono con ResponseEntity que contiene la transacción creada
   */
  @Override
  public Mono<ResponseEntity<TransactionResponse>> createWithdrawal(
    String accountNumber,
    Double amount,
    String description,
    String customerDocumentType,
    String customerDocumentNumber,
    ServerWebExchange exchange) {

    log.info("Creating withdrawal for account: {} - amount: {}", accountNumber, amount);

    TransactionRequest request = new TransactionRequest();
    request.setTransactionId(UUID.randomUUID().toString());
    request.setAccountNumber(accountNumber);
    request.setOperationType(com.example.transaction_service.model.OperationType.WITHDRAWAL);
    request.setOperationDirection(com.example.transaction_service.model.OperationDirection.OUT);
    request.setAmount(amount);
    request.setDescription(description != null ? description : "Withdrawal transaction");
    request.setCustomerDocumentType(customerDocumentType);
    request.setCustomerDocumentNumber(customerDocumentNumber);

    return transactionService.createTransaction(request)
      .map(response -> {
        log.info("Withdrawal created successfully: {}", response.getId());
        return ResponseEntity.ok(response);
      })
      .onErrorResume(error -> {
        log.error("Error creating withdrawal: {}", error.getMessage());
        return Mono.just(ResponseEntity.badRequest().build());
      });
  }

  /**
   * Obtiene todas las transacciones del sistema.
   *
   * @param exchange Contexto del servidor web
   * @return Mono con ResponseEntity que contiene el flujo de todas las transacciones
   */
  @Override
  public Mono<ResponseEntity<Flux<TransactionResponse>>> getAllTransactions(
    ServerWebExchange exchange) {

    log.info("Getting all transactions");

    Flux<TransactionResponse> transactions = transactionService.getAllTransactions()
      .doOnComplete(() -> log.info("All transactions retrieved successfully"));

    return Mono.just(ResponseEntity.ok(transactions));
  }

  /**
   * Obtiene una transacción específica por su ID interno.
   *
   * @param id       ID interno de la transacción
   * @param exchange Contexto del servidor web
   * @return Mono con ResponseEntity que contiene la transacción encontrada o 404
   */
  @Override
  public Mono<ResponseEntity<TransactionResponse>> getTransactionById(
    String id,
    ServerWebExchange exchange) {

    log.info("Getting transaction by ID: {}", id);

    return transactionService.getTransactionById(id)
      .map(response -> {
        log.info("Transaction found: {}", response.getId());
        return ResponseEntity.ok(response);
      })
      .switchIfEmpty(Mono.fromCallable(() -> {
        log.warn("Transaction not found with ID: {}", id);
        return ResponseEntity.notFound().build();
      }));
  }

  /**
   * Obtiene una transacción específica por su ID de negocio.
   *
   * @param transactionId ID de negocio de la transacción
   * @param exchange      Contexto del servidor web
   * @return Mono con ResponseEntity que contiene la transacción encontrada o 404
   */
  @Override
  public Mono<ResponseEntity<TransactionResponse>> getTransactionByTransactionId(
    String transactionId,
    ServerWebExchange exchange) {

    log.info("Getting transaction by transaction ID: {}", transactionId);

    return transactionService.getTransactionById(transactionId)
      .map(response -> {
        log.info("Transaction found: {}", response.getId());
        return ResponseEntity.ok(response);
      })
      .switchIfEmpty(Mono.fromCallable(() -> {
        log.warn("Transaction not found with transaction ID: {}", transactionId);
        return ResponseEntity.notFound().build();
      }));
  }

  /**
   * Obtiene todas las transacciones de una cuenta específica.
   *
   * @param accountNumber Número de cuenta
   * @param exchange      Contexto del servidor web
   * @return Mono con ResponseEntity que contiene el flujo de transacciones de la cuenta
   */
  @Override
  public Mono<ResponseEntity<Flux<TransactionResponse>>> getTransactionsByAccountNumber(
    String accountNumber,
    ServerWebExchange exchange) {

    log.info("Getting transactions for account: {}", accountNumber);

    Flux<TransactionResponse> transactions = transactionService.getTransactionsByAccountNumber(accountNumber)
      .doOnComplete(() -> log.info("Transactions retrieved successfully for account: {}", accountNumber));

    return Mono.just(ResponseEntity.ok(transactions));
  }

  /**
   * Obtiene las comisiones de una cuenta específica en un rango de fechas.
   * Filtra solo las transacciones que tienen comisiones mayores a cero.
   *
   * @param accountNumber Número de cuenta
   * @param startDate     Fecha de inicio en formato ISO (yyyy-MM-ddTHH:mm:ss)
   * @param endDate       Fecha de fin en formato ISO (yyyy-MM-ddTHH:mm:ss)
   * @param exchange      Contexto del servidor web
   * @return Mono con ResponseEntity que contiene el flujo de comisiones encontradas
   */
  @Override
  public Mono<ResponseEntity<Flux<CommissionResponse>>> getCommissionsByAccountAndDateRange(
    String accountNumber,
    OffsetDateTime startDate,
    OffsetDateTime  endDate,
    ServerWebExchange exchange) {

    log.info("Getting commissions for account: {} between {} and {}", accountNumber, startDate, endDate);

    try {
      LocalDateTime start = LocalDateTime.parse(startDate.toString());
      LocalDateTime end = LocalDateTime.parse(endDate.toString());

      Flux<CommissionResponse> commissions = transactionService.getCommissionsByAccountAndDateRange(accountNumber, start, end)
        .doOnComplete(() -> log.info("Commissions retrieved successfully for account: {}", accountNumber));

      return Mono.just(ResponseEntity.ok(commissions));

    } catch (Exception e) {
      log.error("Error parsing dates: startDate={}, endDate={}, error={}", startDate, endDate, e.getMessage());
      return Mono.just(ResponseEntity.badRequest().build());
    }
  }

  @Override
  public Mono<ResponseEntity<TransactionResponse>> createCreditCardCharge(
    Mono<CreditCardChargeRequest> creditCardChargeRequest,
    ServerWebExchange exchange) {

    return creditCardChargeRequest
      .flatMap(transactionService::createCreditCardCharge)
      .map(ResponseEntity::ok)
      .onErrorResume(error -> {
        log.error("Error in credit card charge: {}", error.getMessage());
        return Mono.just(ResponseEntity.badRequest().build());
      });
  }

  @Override
  public Mono<ResponseEntity<TransactionResponse>> createCreditCardPayment(
    Mono<CreditCardPaymentRequest> creditCardPaymentRequest,
    ServerWebExchange exchange) {

    return creditCardPaymentRequest
      .flatMap(transactionService::createCreditCardPayment)
      .map(ResponseEntity::ok)
      .onErrorResume(error -> {
        log.error("Error in credit card payment: {}", error.getMessage());
        return Mono.just(ResponseEntity.badRequest().build());
      });
  }

  @Override
  public Mono<ResponseEntity<DebitCardPurchaseResponse>> createDebitCardPurchase(
    Mono<DebitCardPurchaseRequest> debitCardPurchaseRequest,
    ServerWebExchange exchange) {

    return debitCardPurchaseRequest
      .flatMap(transactionService::createDebitCardPurchase)
      .map(ResponseEntity::ok)
      .onErrorResume(error -> {
        log.error("Error in debit card purchase: {}", error.getMessage());

        return Mono.just(ResponseEntity.badRequest().build());
      });
  }

  @Override
  public Mono<ResponseEntity<Flux<TransactionResponse>>> getLastCardMovements(
    String cardId,
    ServerWebExchange exchange) {

    log.info("Getting movements for card: {}", cardId);

    Flux<TransactionResponse> movements = transactionService.getLastCardMovements(cardId)
      .doOnComplete(() -> log.info("Movements retrieval completed for card: {}", cardId));

    return Mono.just(ResponseEntity.ok(movements));
  }
}
