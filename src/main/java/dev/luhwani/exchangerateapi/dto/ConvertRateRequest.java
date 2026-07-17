package dev.luhwani.exchangerateapi.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;


/**
 * 
 * expected shape of json when making a conversion request
 * @param amount
 * @param fromCurrency
 * @param toCurrency
 */
public record ConvertRateRequest(
    @PositiveOrZero
    @Max(value = Integer.MAX_VALUE, message = "Max value exceeded")
    @Digits(fraction = 3, integer = 10,message = "Format must be at most 10 integer digits and 3 decimals")
    @NotNull
    BigDecimal amount,
    @NotBlank()
    @Size(min=3,max=3,message = "Currency code is to be 3 characters long")    
    String fromCurrency,
    @NotBlank()
    @Size(min=3,max=3,message = "Currency code is to be 3 characters long")    
    String toCurrency
) {
}
