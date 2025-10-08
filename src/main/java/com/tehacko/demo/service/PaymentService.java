package com.tehacko.demo.service;

import com.tehacko.demo.model.PaymentEntity;
import com.tehacko.demo.repository.PaymentRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    public PaymentEntity findById(UUID id) {
        return paymentRepository.findById(id).orElse(null);
    }

    public void savePayment(PaymentEntity e) {
        paymentRepository.save(e);
    }
}
