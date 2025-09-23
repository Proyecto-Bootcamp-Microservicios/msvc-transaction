package com.example.transaction_service.client;

import com.example.transaction_service.dto.AccountTransactionResponse;
import com.example.transaction_service.model.TransactionRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountServiceClient {

  private final WebClient.Builder webClient;


  public Mono<AccountTransactionResponse> executeTransaction(String accountNumber, TransactionRequest request) {
    log.info("Executing transaction on account: {} with amount: {}", accountNumber, request.getAmount());

    return webClient
        .baseUrl("http://msvc-account/accounts")
        .build()
        .post()
        .uri("/{accountNumber}", accountNumber)
        .contentType(MediaType.APPLICATION_JSON)
        .bodyValue(request)
        .retrieve()
        .bodyToMono(AccountTransactionResponse.class)
        .doOnSuccess(response -> log.info("Transaction executed successfully for account: {}", accountNumber))
        .doOnError(error -> log.error("Error executing transaction for account: {} - {}", accountNumber, error.getMessage()));
  }
}
