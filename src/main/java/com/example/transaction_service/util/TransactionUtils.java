package com.example.transaction_service.util;

import org.springframework.stereotype.Component;

@Component
public class TransactionUtils {
  public String defaultIfBlank(String value) {
    return (value == null || value.trim().isEmpty()) ? "-" : value;
  }
}
