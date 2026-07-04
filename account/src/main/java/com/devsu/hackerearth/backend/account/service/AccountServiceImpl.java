package com.devsu.hackerearth.backend.account.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.devsu.hackerearth.backend.account.exception.NotFoundException;
import com.devsu.hackerearth.backend.account.mapper.AccountMapper;
import com.devsu.hackerearth.backend.account.model.Account;
import com.devsu.hackerearth.backend.account.model.dto.AccountDto;
import com.devsu.hackerearth.backend.account.model.dto.PartialAccountDto;
import com.devsu.hackerearth.backend.account.repository.AccountRepository;

@Service
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final AccountMapper mapper;

    private static final String DEFAULT_NOT_FOUND_MESSAGE = "Account not found with ID: ";

    @Autowired
    public AccountServiceImpl(AccountRepository accountRepository, AccountMapper mapper) {
        this.accountRepository = accountRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountDto> getAll() {
        return accountRepository.findAll().stream().map(mapper.toDto).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public AccountDto getById(Long id) {
        if (id == null)
            throw new IllegalArgumentException("ID cannot be null");

        return accountRepository.findById(id)
                .map(mapper.toDto)
                .orElseThrow(() -> new NotFoundException(DEFAULT_NOT_FOUND_MESSAGE + id));
    }

    @Override
    @Transactional
    public AccountDto create(AccountDto accountDto) {
        Account toSave = mapper.toEntity.apply(accountDto);
        if (toSave == null)
            throw new IllegalArgumentException("Account cannot be null");

        Account saved = accountRepository.save(toSave);

        return mapper.toDto.apply(saved);
    }

    @Override
    @Transactional
    public AccountDto update(AccountDto accountDto) {

        Long id = accountDto.getId();
        if (id == null)
            throw new IllegalArgumentException("ID cannot be null");

        return accountRepository.findById(id).map(existingAccount -> {
            existingAccount.setNumber(accountDto.getNumber());
            existingAccount.setType(accountDto.getType());
            existingAccount.setInitialAmount(accountDto.getInitialAmount());
            existingAccount.setClientId(accountDto.getClientId());
            existingAccount.setActive(accountDto.isActive());
            return mapper.toDto.apply(accountRepository.save(existingAccount));
        }).orElseThrow(() -> new NotFoundException(DEFAULT_NOT_FOUND_MESSAGE));
    }

    @Override
    @Transactional
    public AccountDto partialUpdate(Long id, PartialAccountDto partialAccountDto) {
        if (id == null)
            throw new IllegalArgumentException("ID cannot be null");

        return accountRepository.findById(id).map(existingAccount -> {
            existingAccount.setActive(partialAccountDto.isActive());
            return mapper.toDto.apply(accountRepository.save(existingAccount));
        }).orElseThrow(() -> new NotFoundException(DEFAULT_NOT_FOUND_MESSAGE));
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (id == null)
            throw new IllegalArgumentException("Id cannot be null");
        if (!accountRepository.existsById(id))
            throw new NotFoundException(DEFAULT_NOT_FOUND_MESSAGE);

        accountRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void deleteByClientId(Long id) {
        List<Account> accounts = accountRepository.findByClientId(id);
        accountRepository.deleteAll(accounts);
    }

}
