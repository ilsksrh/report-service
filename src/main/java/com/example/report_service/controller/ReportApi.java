package com.example.report_service.controller;

import com.example.report_service.dto.ProductDeliveryReport;
import com.example.report_service.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/report")
@RequiredArgsConstructor
public class ReportApi {
    private final ReportService reportService;

    @GetMapping("/delivery-status")
    public Mono<List<ProductDeliveryReport>> getReport(@RequestParam List<Long> productIds) {
        return reportService.getDeliveryReport(productIds);
    }
}
