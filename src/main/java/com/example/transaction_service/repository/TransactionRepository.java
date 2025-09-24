package com.example.transaction_service.repository;

import com.example.transaction_service.enums.TransactionStatus;
import com.example.transaction_service.model.Transaction;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Repository
public interface TransactionRepository extends ReactiveMongoRepository<Transaction, String> {

  Mono<Transaction> findById(String transactionId);

  Flux<Transaction> findByAccountNumber(String accountNumber);

  Flux<Transaction> findByAccountNumberAndCreatedAtBetween(String accountNumber, LocalDateTime start, LocalDateTime end);

  Flux<Transaction> findByCardIdOrderByCreatedAtDesc(String cardId);

  Flux<Transaction> findByStatus(Mono<TransactionStatus> status);

  Flux<Transaction> findByCustomerDocumentNumber(String customerDocumentNumber);

  Flux<Transaction> findByCustomerDocumentNumberAndCreatedAtBetween(String customerDocumentNumber, LocalDateTime start, LocalDateTime end);
}
