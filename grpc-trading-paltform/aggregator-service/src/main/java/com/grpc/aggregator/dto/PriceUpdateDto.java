package com.grpc.aggregator.dto;

public record PriceUpdateDto(String ticker,
                             Integer price) {
}
