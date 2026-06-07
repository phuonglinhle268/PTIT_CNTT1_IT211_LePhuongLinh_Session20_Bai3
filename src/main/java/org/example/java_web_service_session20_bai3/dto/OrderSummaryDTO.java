package org.example.java_web_service_session20_bai3.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderSummaryDTO {
    private double totalSpent;
    private List<String> purchasedItems;
}
