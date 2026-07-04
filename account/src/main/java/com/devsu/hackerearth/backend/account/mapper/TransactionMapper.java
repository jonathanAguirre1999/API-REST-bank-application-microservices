package com.devsu.hackerearth.backend.account.mapper;

import java.util.function.Function;

import org.springframework.stereotype.Component;

import com.devsu.hackerearth.backend.account.model.Transaction;
import com.devsu.hackerearth.backend.account.model.dto.TransactionDto;

@Component
public class TransactionMapper {
    
    public final Function<Transaction, TransactionDto> toDto = transaction ->
    TransactionDto.builder()
        .id(transaction.getId())
        .date(transaction.getDate())
        .type(transaction.getType())
        .amount(transaction.getAmount())
        .balance(transaction.getBalance())
        .accountId(transaction.getAccountId())
        .build();

    public final Function<TransactionDto, Transaction> toEntity  = dto -> {
        Transaction transaction = new Transaction();

        transaction.setDate(dto.getDate());
        transaction.setType(dto.getType());
        transaction.setAmount(dto.getAmount());
        transaction.setBalance(dto.getBalance());
        transaction.setAccountId(dto.getAccountId());
        return transaction;
    };
}
