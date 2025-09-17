package com.tehacko.demo.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/payments")
public class PaymentController {
  @GetMapping("/health")
  Map<String, String> health() {
    return Map.of("status", "ok");
  }
}