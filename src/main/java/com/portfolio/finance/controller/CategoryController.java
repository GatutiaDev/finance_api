package com.portfolio.finance.controller;

import com.portfolio.finance.dto.request.CategoryRequestDTO;
import com.portfolio.finance.dto.response.CategoryResponseDTO;
import com.portfolio.finance.entity.Category;
import com.portfolio.finance.entity.User;
import com.portfolio.finance.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService service;

    @PostMapping
    public ResponseEntity<CategoryResponseDTO> createCategory(@RequestBody @Valid CategoryRequestDTO dados, @AuthenticationPrincipal User user){
        CategoryResponseDTO category = service.create(dados, user);

        return ResponseEntity.status(HttpStatus.CREATED).body(category);
    }

    @GetMapping
    public ResponseEntity<List<CategoryResponseDTO>> listCategory(@AuthenticationPrincipal User user){
        List<CategoryResponseDTO> lista = service.list(user);

        return ResponseEntity.ok(lista);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponseDTO> categoryById(@PathVariable Long id, @AuthenticationPrincipal User user){
        CategoryResponseDTO category = service.findCategoryById(id, user);

        return ResponseEntity.ok(category);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponseDTO> updateCategory(@PathVariable Long id, @AuthenticationPrincipal User user, @RequestBody @Valid CategoryRequestDTO dados){
        CategoryResponseDTO category = service.update(id, user, dados);

        return ResponseEntity.ok(category);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id, @AuthenticationPrincipal User user){
        service.delete(id, user);

        return ResponseEntity.noContent().build();
    }


}
