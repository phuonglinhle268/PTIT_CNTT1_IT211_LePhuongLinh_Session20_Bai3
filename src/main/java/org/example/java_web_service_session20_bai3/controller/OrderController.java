package org.example.java_web_service_session20_bai3.controller;

import lombok.RequiredArgsConstructor;
import org.example.java_web_service_session20_bai3.dto.OrderSummaryDTO;
import org.example.java_web_service_session20_bai3.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/inventory/orders")
public class OrderController {
    private final OrderService orderService;

    @GetMapping("/my-summary")
    public ResponseEntity<OrderSummaryDTO> getMySummary() {
        return ResponseEntity.ok(orderService.getMySummary());
    }
}
