package com.ecommerce.orderservice.core.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CheckoutRequest {

    @NotBlank(message = "User session or customer identifier is mandatory")
    private String userId;

    @NotBlank(message = "Credit card number is required for mock payment authorization")
    private String cardNumber;

    @NotBlank(message = "Cardholder name is required")
    private String cardHolder;

    @NotBlank(message = "Destination shipping address cannot be empty")
    private String shippingAddress;
}
