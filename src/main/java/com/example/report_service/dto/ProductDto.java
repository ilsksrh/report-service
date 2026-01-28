package com.example.report_service.dto;

import java.math.BigDecimal;
public record ProductDto(
        Long id,
        String nameDto,
        BigDecimal priceDto,
        String address
) {}