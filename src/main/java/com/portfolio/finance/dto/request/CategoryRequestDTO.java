package com.portfolio.finance.dto.request;

import com.portfolio.finance.enums.TransactionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CategoryRequestDTO(@NotBlank @Size(max = 80) String name, @NotNull TransactionType type) {
}
