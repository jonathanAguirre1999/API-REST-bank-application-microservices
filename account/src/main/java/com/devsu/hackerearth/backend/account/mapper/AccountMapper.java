package com.devsu.hackerearth.backend.account.mapper;

import org.springframework.stereotype.Component;
import com.devsu.hackerearth.backend.account.model.dto.*;
import com.devsu.hackerearth.backend.account.model.*;

import java.util.function.Function;;

@Component
public class AccountMapper {

    public final Function<Account, AccountDto> toDto = account -> AccountDto.builder()
            .id(account.getId())
            .number(account.getNumber())
            .type(account.getType())
            .initialAmount(account.getInitialAmount())
            .isActive(account.isActive())
            .clientId(account.getClientId())
            .build();

    public final Function<AccountDto, Account> toEntity = dto -> {
        Account account = new Account();

        account.setNumber(dto.getNumber());
        account.setType(dto.getType());
        account.setInitialAmount(dto.getInitialAmount());
        account.setActive(dto.isActive());
        account.setClientId(dto.getClientId());
        return account;
    };
}
