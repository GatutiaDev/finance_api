package com.portfolio.finance.dto.response;

import com.portfolio.finance.entity.Category;
import com.portfolio.finance.enums.TransactionType;

public record CategoryResponseDTO(Long id, String name, TransactionType type, boolean system) {

    public static CategoryResponseDTO from(Category category){
        return new CategoryResponseDTO(category.getId(), category.getName(), category.getType(), category.getUser()==null);
    }

}
