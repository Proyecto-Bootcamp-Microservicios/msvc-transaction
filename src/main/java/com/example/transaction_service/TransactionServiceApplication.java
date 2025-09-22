
		package com.example.transaction_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.repository.config.EnableReactiveMongoRepositories;


		/**
 * Aplicación principal del microservicio de transacciones.
 *
 * Este microservicio maneja las transacciones bancarias incluyendo:
 * - Depósitos (CU-8)
 * - Retiros (CU-9) 
 * - Consulta de movimientos (CU-16)
 *
 * @author BANER MURGA GUIMARAY
 * @version 1.0.0
 */
@SpringBootApplication
public class TransactionServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(TransactionServiceApplication.class, args);
	}
}