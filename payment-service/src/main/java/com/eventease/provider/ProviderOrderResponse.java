package com.eventease.provider;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProviderOrderResponse {

    private String provider;

    private String providerOrderId;

    private String status;
}