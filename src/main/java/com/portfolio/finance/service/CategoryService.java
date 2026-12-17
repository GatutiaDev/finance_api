package com.portfolio.finance.service;

import com.portfolio.finance.dto.request.CategoryRequestDTO;
import com.portfolio.finance.dto.response.CategoryResponseDTO;
import com.portfolio.finance.entity.Category;
import com.portfolio.finance.entity.User;
import com.portfolio.finance.exception.CategoryRulesException;
import com.portfolio.finance.exception.ResourceNotFoundException;
import com.portfolio.finance.exception.TransactionRulesException;
import com.portfolio.finance.repository.CategoryRepository;
import com.portfolio.finance.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository repository;

    private final TransactionRepository transactionRepository;

    @Transactional
    public CategoryResponseDTO create(CategoryRequestDTO dados, User user){

        Category categoria = Category.builder().name(dados.name()).type(dados.type()).user(user).build();

        repository.save(categoria);

        return CategoryResponseDTO.from(categoria);

    }

    @Transactional(readOnly = true)
    public List<CategoryResponseDTO> list(User user){
        var lista = repository.findAllByUserIdOrUserIdIsNull(user.getId());

        return lista.stream().map(CategoryResponseDTO::from).toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponseDTO findCategoryById(Long id, User user){
        return CategoryResponseDTO.from(findVisible(id, user));
    }

    @Transactional
    public CategoryResponseDTO update(Long id, User user, CategoryRequestDTO dados){
        Category category = findVisible(id, user);

        if(category.getUser() == null){
            throw new CategoryRulesException("Categorias do sistema não encontrada");
        }

        category.setName(dados.name());
        if (category.getType() != dados.type()
                && transactionRepository.existsByCategoryId(category.getId())) {
            throw new TransactionRulesException("Não é possível mudar o tipo de uma categoria com transações vinculadas");
        }
        category.setType(dados.type());
        repository.save(category);

        return CategoryResponseDTO.from(category);
    }

    @Transactional
    public void delete(Long id, User user){
        Category category = findVisible(id, user);

        if(category.getUser() == null){
            throw new CategoryRulesException("Categorias do sistema não podem ser excluídas");
        }

        if(transactionRepository.existsByCategoryId(category.getId())){
            throw new TransactionRulesException("Não é possível excluir uma categoria com transações vinculadas");
        }

        repository.delete(category);

    }

    private Category findVisible(Long id, User user){
        return repository.findVisible(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("categoria nao encontrada!"));
    }

}
