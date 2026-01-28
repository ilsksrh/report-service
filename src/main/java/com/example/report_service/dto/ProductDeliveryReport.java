package com.example.report_service.dto;

import java.math.BigDecimal;

public record ProductDeliveryReport(
        Long productId,
        String name,
        BigDecimal price,
        String deliveryStatus
) {}