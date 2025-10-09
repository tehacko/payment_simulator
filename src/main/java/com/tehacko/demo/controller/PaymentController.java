package com.tehacko.demo.controller;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tehacko.demo.model.PaymentEntity;
import com.tehacko.demo.service.PaymentQueryService;
import com.tehacko.demo.service.PaymentService;
import com.tehacko.demo.service.PaymentProcessor;

@RestController
@RequestMapping("/payments")
public class PaymentController {

  private final PaymentService paymentService;
  private final PaymentQueryService paymentQueryService;
  private final PaymentProcessor paymentProcessor;

  public PaymentController(PaymentService paymentService, PaymentQueryService paymentQueryService, PaymentProcessor paymentProcessor) {
    this.paymentService = paymentService;
    this.paymentQueryService = paymentQueryService;
    this.paymentProcessor = paymentProcessor;
  }

  @GetMapping("/health")
  Map<String, String> health() {
    return Map.of("status", "ok");
  }

  @GetMapping("/{id}")
  Map<String, Object> getPayment(@PathVariable UUID id) {
    var e = paymentService.findById(id);
    if (e == null) {
      return Map.of("error", "Payment not found");
    }
    return Map.of("transactionId", e.getId(), "status", e.getStatus());
  }

  @GetMapping("/count")
  Map<String, Object> getPaymentCount() {
    int count = paymentQueryService.countAll();
    return Map.of("totalPayments", count);
  }

  @GetMapping("/{id}/status")
  Map<String, Object> getPaymentStatus(@PathVariable UUID id) {
    var status = paymentQueryService.statusById(id);
    if (status.isEmpty()) {
      return Map.of("error", "Payment not found");
    }
    return Map.of("status", status.get());
  }

  //Only simulating payment of course
  @PostMapping
  ResponseEntity<Map<String, Object>> createPayment(@RequestBody Map<String, Object> body) {
    UUID id = UUID.randomUUID();
    var e = new PaymentEntity();
    e.setId(id);e.setAmount((Integer) body.get("amount"));
    e.setCurrency((String) body.get("currency")); e.setStatus("PENDING");
    e.setCreatedAt(Timestamp.from(Instant.now()).toLocalDateTime());
    paymentService.savePayment(e);
    return ResponseEntity.status(201).body(Map.of("transactionId", id));
  }

  @PostMapping("/{id}/process")
  ResponseEntity<Map<String, Object>> processPayment(@PathVariable UUID id) {
    // Check if payment exists
    var payment = paymentService.findById(id);
    if (payment == null) {
      return ResponseEntity.status(404).body(Map.of("error", "Payment not found"));
    }

    // Start async processing
    var future = paymentProcessor.processPaymentAsync(id);

    return ResponseEntity.accepted().body(Map.of(
      "message", "Payment processing started",
      "transactionId", id,
      "status", "PROCESSING"
    ));
  }

  @GetMapping("/{id}/process-status")
  Map<String, Object> getProcessStatus(@PathVariable UUID id) {
    String status = paymentProcessor.getPaymentStatus(id);
    if ("NOT_FOUND".equals(status)) {
      return Map.of("error", "Payment not found");
    }
    return Map.of("transactionId", id, "status", status);
  }
}