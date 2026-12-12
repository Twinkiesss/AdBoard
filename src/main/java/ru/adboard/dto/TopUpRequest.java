package ru.adboard.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record TopUpRequest(
        @NotNull(message = "Введите сумму")
        @DecimalMin(value = "0.01", message = "Минимальная сумма — 0.01")
        @Digits(integer = 10, fraction = 2,
                message = "Допускается не более двух знаков после запятой")
        BigDecimal amount
) {
}