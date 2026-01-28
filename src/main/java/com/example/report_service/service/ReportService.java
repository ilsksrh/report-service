package com.example.report_service.service;

import com.example.report_service.dto.DeliveryStatusDto;
import com.example.report_service.dto.ProductDeliveryReport;
import com.example.report_service.dto.ProductDto;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final WebClient productWebClient;
    private final WebClient deliveryWebClient;

    public Mono<List<ProductDeliveryReport>> getDeliveryReport(List<Long> productIds) {
        System.out.println("Дебаг " + productIds + ":");

        Flux<ProductDto> productsFlux = Flux.fromIterable(productIds)
                .flatMap(id -> productWebClient.get()
                        .uri("/product/{id}", id)
                        .retrieve()
                        .bodyToMono(ProductDto.class)
                        .doOnNext(dto -> System.out.println("Product found for ID " + id + ": " + dto))
                        .doOnError(e -> System.out.println("Product ERROR for ID " + id + ": " + e.getMessage()))
                        .onErrorResume(e -> Mono.just(new ProductDto(id, "NOT_FOUND", BigDecimal.ZERO, null)))
                );

        Mono<List<DeliveryStatusDto>> statusesMono = deliveryWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/delivery/statuses")
                        .queryParam("productIds", productIds)
                        .build())
                .retrieve()
                .bodyToFlux(DeliveryStatusDto.class)
                .doOnNext(dto -> System.out.println("Delivery status: " + dto))
                .doOnError(e -> System.out.println("Delivery ERROR: " + e.getMessage()))
                .collectList()
                .onErrorResume(e -> Mono.just(List.of()));

        return Mono.zip(productsFlux.collectList(), statusesMono)
                .doOnNext(tuple -> {
                    System.out.println("Collected products count: " + tuple.getT1().size());
                    System.out.println("Collected statuses count: " + tuple.getT2().size());
                })
                .map(tuple -> {
                    List<ProductDto> prods = tuple.getT1();
                    Map<Long, String> statusMap = tuple.getT2().stream()
                            .collect(Collectors.toMap(DeliveryStatusDto::productId, DeliveryStatusDto::status));

                    List<ProductDeliveryReport> reports = prods.stream()
                            .peek(p -> System.out.println("Processing product: " + p))  // ← добавь
                            .filter(p -> p.nameDto() != null && !"NOT_FOUND".equals(p.nameDto()))
                            .map(p -> new ProductDeliveryReport(
                                    p.id(),
                                    p.nameDto(),
                                    p.priceDto(),
                                    statusMap.getOrDefault(p.id(), "UNKNOWN")
                            ))
                            .toList();
                    return reports;
                });
    }
}