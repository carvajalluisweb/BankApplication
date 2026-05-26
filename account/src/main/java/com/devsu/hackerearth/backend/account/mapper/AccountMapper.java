package com.devsu.hackerearth.backend.account.mapper;

import org.springframework.stereotype.Component;

import com.devsu.hackerearth.backend.account.model.Account;
import com.devsu.hackerearth.backend.account.model.dto.AccountDto;

@Component
public class AccountMapper {

    public Account toEntity(AccountDto accountDto){

        if(accountDto == null){
            return null;
        }

        Account account = new Account();

        account.setId(accountDto.getId());
        account.setNumber(accountDto.getNumber());
        account.setType(accountDto.getType());
        account.setInitialAmount(accountDto.getInitialAmount());
        account.setActive(accountDto.isActive());
        account.setClientId(accountDto.getClientId());

        return account;
    }

    public AccountDto toDto(Account account){

        if(account == null){
            return null;
        }

        AccountDto accountDto = new AccountDto();

        accountDto.setId(account.getId());
        accountDto.setNumber(account.getNumber());
        accountDto.setType(account.getType());
        accountDto.setInitialAmount(account.getInitialAmount());
        accountDto.setActive(account.isActive());
        accountDto.setClientId(account.getClientId());

        return accountDto;
    }



}
