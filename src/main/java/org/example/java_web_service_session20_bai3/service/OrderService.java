package org.example.java_web_service_session20_bai3.service;
import lombok.RequiredArgsConstructor;
import org.example.java_web_service_session20_bai3.dto.OrderSummaryDTO;
import org.example.java_web_service_session20_bai3.entity.AppUser;
import org.example.java_web_service_session20_bai3.entity.PurchaseOrder;
import org.example.java_web_service_session20_bai3.repository.AppUserRepository;
import org.example.java_web_service_session20_bai3.repository.PurchaseOrderRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final AppUserRepository appUserRepository;


    public OrderSummaryDTO getMySummary() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();

        Long userId = appUserRepository.findByUsername(username)
                .map(AppUser::getId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));

        List<PurchaseOrder> allOrders = purchaseOrderRepository.findByUserId(userId);


        List<PurchaseOrder> completedOrders = allOrders.stream()
                .filter(order -> order.getStatus().equals(org.example.java_web_service_session20_bai3.entity.OrderStatus.COMPLETED))
                .collect(Collectors.toList());

        double totalSpent = completedOrders.stream()
                .flatMap(order -> order.getOrderItems().stream())
                .mapToDouble(item -> item.getQuantity() * item.getUnitPrice())
                .sum();

        List<String> purchasedItems = completedOrders.stream()
                .flatMap(order -> order.getOrderItems().stream())
                .map(item -> item.getProduct().getName())
                .distinct()
                .collect(Collectors.toList());

        return new OrderSummaryDTO(totalSpent, purchasedItems);
    }
}