package com.tehacko.demo.service;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.sql.DataSource;

import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.tehacko.demo.jooq.tables.Payments;

@Service
public class PaymentProcessor {

    private static final Logger logger = LoggerFactory.getLogger(PaymentProcessor.class);

    private final DataSource dataSource;
    private final PaymentService paymentService;
    private final ExecutorService executorService;

    public PaymentProcessor(DataSource dataSource, PaymentService paymentService) {
        this.dataSource = dataSource;
        this.paymentService = paymentService;
        this.executorService = Executors.newFixedThreadPool(5); // 5 worker threads
    }

    /**
     * Process payment asynchronously and thus more efficiently
     */
    public CompletableFuture<PaymentResult> processPaymentAsync(UUID paymentId) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                logger.info("Starting payment processing for ID: {}", paymentId);

                // Simulate payment processing time
                Thread.sleep(2000); // 2 seconds

                // Update payment status
                updatePaymentStatus(paymentId, "PROCESSING");

                // Simulate more processing
                Thread.sleep(1000); // 1 more second

                // Randomly succeed or fail (80% success rate)
                boolean success = Math.random() > 0.2;
                String finalStatus = success ? "COMPLETED" : "FAILED";

                updatePaymentStatus(paymentId, finalStatus);

                logger.info("Payment processing completed for ID: {} with status: {}", paymentId, finalStatus);

                return new PaymentResult(paymentId, finalStatus, success ? "Payment processed successfully" : "Payment processing failed");

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logger.error("Payment processing interrupted for ID: {}", paymentId, e);
                updatePaymentStatus(paymentId, "FAILED");
                return new PaymentResult(paymentId, "FAILED", "Payment processing was interrupted");
            } catch (Exception e) {
                logger.error("Error processing payment for ID: {}", paymentId, e);
                updatePaymentStatus(paymentId, "FAILED");
                return new PaymentResult(paymentId, "FAILED", "Error: " + e.getMessage());
            }
        }, executorService);
    }

    /**
     * Update payment status in database using jOOQ
     */
    private void updatePaymentStatus(UUID paymentId, String status) {
        var ctx = DSL.using(dataSource, SQLDialect.POSTGRES);
            ctx.update(Payments.PAYMENTS)
               .set(Payments.PAYMENTS.STATUS, status)
               .where(Payments.PAYMENTS.ID.eq(paymentId))
               .execute();
            logger.debug("Updated payment {} status to: {}", paymentId, status);
    }

    /**
     * Get payment status
     */
    public String getPaymentStatus(UUID paymentId) {
        var ctx = DSL.using(dataSource, SQLDialect.POSTGRES);
            return ctx.select(Payments.PAYMENTS.STATUS)
                     .from(Payments.PAYMENTS)
                     .where(Payments.PAYMENTS.ID.eq(paymentId))
                     .fetchOptional(Payments.PAYMENTS.STATUS)
                     .orElse("NOT_FOUND");
    }

    /**
     * Shutdown executor service gracefully
     */
    public void shutdown() {
        logger.info("Shutting down payment processor...");
        executorService.shutdown();
    }

    /**
     * Payment processing result
     */
    public static class PaymentResult {
        private final UUID paymentId;
        private final String status;
        private final String message;
        private final LocalDateTime processedAt;

        public PaymentResult(UUID paymentId, String status, String message) {
            this.paymentId = paymentId;
            this.status = status;
            this.message = message;
            this.processedAt = LocalDateTime.now();
        }

        // Getters
        public UUID getPaymentId() { return paymentId; }
        public String getStatus() { return status; }
        public String getMessage() { return message; }
        public LocalDateTime getProcessedAt() { return processedAt; }
    }
}
