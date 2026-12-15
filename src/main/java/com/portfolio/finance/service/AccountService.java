package com.portfolio.finance.service;

import com.portfolio.finance.dto.request.AccountRequestDTO;
import com.portfolio.finance.dto.response.AccountResponseDTO;
import com.portfolio.finance.entity.Account;
import com.portfolio.finance.entity.User;
import com.portfolio.finance.exception.ResourceNotFoundException;
import com.portfolio.finance.exception.TransactionRulesException;
import com.portfolio.finance.repository.AccountRepository;
import com.portfolio.finance.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;

    private final TransactionRepository transactionRepository;

    @Transactional
    public AccountResponseDTO create(AccountRequestDTO dados, User user){
        var account = Account.builder().name(dados.name()).type(dados.type()).initialBalance(dados.initialBalance()).user(user).build();

        accountRepository.save(account);

        return toResponse(account);
    }

    @Transactional(readOnly = true)
    public List<AccountResponseDTO> list(User user){
        List<Account> lista = accountRepository.findAllByUserId(user.getId());

        return lista.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public AccountResponseDTO findById(Long id, User user){
        var busca = findOwned(id, user);

        return toResponse(busca);
    }

    @Transactional
    public AccountResponseDTO update(Long id, AccountRequestDTO dados, User user){
        var busca = findOwned(id, user);

            busca.setName(dados.name());
            busca.setType(dados.type());
            busca.setInitialBalance(dados.initialBalance());
            accountRepository.save(busca);

            return toResponse(busca);
    }

    @Transactional
    public void delete(Long id, User user){
        Account busca = findOwned(id, user);

        if(transactionRepository.existsByAccountId(busca.getId())){
            throw new TransactionRulesException("Não é possível excluir uma conta com transações vinculadas");
        }

        accountRepository.delete(busca);
    }


    private Account findOwned(Long id, User user){
        return accountRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(()-> new ResourceNotFoundException("Conta nao encontrada"));
    }

    private AccountResponseDTO toResponse(Account account){
        var currentBalance = transactionRepository.sumByAccountId(account.getId());

        return AccountResponseDTO.from(account, currentBalance);
    }
}
