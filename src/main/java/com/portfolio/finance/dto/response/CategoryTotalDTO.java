package com.portfolio.finance.dto.response;

import java.math.BigDecimal;

public record CategoryTotalDTO(Long categoryId, String categoryName, BigDecimal total) {
}
