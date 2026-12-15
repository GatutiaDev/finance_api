package com.portfolio.finance.dto.request;

import com.portfolio.finance.enums.AccountType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record AccountRequestDTO(@NotBlank @Size(max = 100)String name, @NotNull AccountType type, @NotNull @Digits(integer = 17, fraction = 2) BigDecimal initialBalance) {

}
