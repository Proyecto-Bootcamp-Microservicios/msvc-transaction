package com.example.transaction_service.service;

import com.example.transaction_service.model.*;
import com.example.transaction_service.model.CommissionResponse;
import com.example.transaction_service.model.TransactionRequest;
import com.example.transaction_service.model.TransactionResponse;
import com.example.transaction_service.model.TransferRequest;
import com.example.transaction_service.model.TransferResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

public interface TransactionService {

  /**
   * Crea una nueva transacción
   * @param request Solicitud de transacción
   * @return Respuesta de la transacción creada
   */
  Mono<TransactionResponse> createTransaction(TransactionRequest request);

  /**
   * Crea una transferencia entre cuentas
   * @param request Solicitud de transferencia
   * @return Respuesta de la transferencia creada
   */
  Mono<TransferResponse> createTransfer(TransferRequest request);

  /**
   * Obtiene una transacción por su ID interno
   * @param id ID interno de la transacción
   * @return Transacción encontrada
   */
  Mono<TransactionResponse> getTransactionById(String id);


  /**
   * Obtiene todas las transacciones de una cuenta específica
   * @param accountNumber Número de cuenta
   * @return Flux de transacciones de la cuenta
   */
  Flux<TransactionResponse> getTransactionsByAccountNumber(String accountNumber);

  /**
   * Obtiene todas las transacciones del sistema
   * @return Flux de todas las transacciones
   */
  Flux<TransactionResponse> getAllTransactions();

  /**
   * Obtiene las comisiones aplicadas a una cuenta en un rango de fechas
   * @param accountNumber Número de cuenta
   * @param startDate Fecha de inicio del rango
   * @param endDate Fecha de fin del rango
   * @return Flux de comisiones aplicadas
   */
  Flux<CommissionResponse> getCommissionsByAccountAndDateRange(String accountNumber,
                                                               LocalDateTime startDate,
                                                               LocalDateTime endDate);

  /**
   * Crea una transacción de cargo de tarjeta de crédito
   * @param request Solicitud de cargo
   * @return Respuesta de la transacción creada
   */
  Mono<TransactionResponse> createCreditCardCharge(com.example.transaction_service.model.CreditCardChargeRequest request);

  /**
   * Crea una transacción de compra con tarjeta de débito (pago en cascada)
   * @param request Solicitud de compra con débito
   * @return Respuesta de la transacción creada
   */
  Mono<DebitCardPurchaseResponse> createDebitCardPurchase(DebitCardPurchaseRequest request);

  /**
   * Crea una transacción de pago de tarjeta
   * @param request Solicitud de pago con crédito
   * @return Respuesta de la transacción creada
   */
  Mono<TransactionResponse> createCreditCardPayment(CreditCardPaymentRequest request);

  /**
   * Obtiene los últimos movimientos de una tarjeta
   * @param cardId ID de la tarjeta
   * @return Flux de transacciones asociadas a la tarjeta
   */
  Flux<TransactionResponse> getLastCardMovements(String cardId);
}
