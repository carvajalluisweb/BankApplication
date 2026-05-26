package com.devsu.hackerearth.backend.account.service;

import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Collectors;

import javax.transaction.Transactional;

import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import com.devsu.hackerearth.backend.account.exception.BadRequestException;
import com.devsu.hackerearth.backend.account.exception.ResourceNotFoundException;
import com.devsu.hackerearth.backend.account.mapper.AccountMapper;
import com.devsu.hackerearth.backend.account.model.Account;
import com.devsu.hackerearth.backend.account.model.dto.AccountDto;
import com.devsu.hackerearth.backend.account.model.dto.ClientResponseDto;
import com.devsu.hackerearth.backend.account.model.dto.PartialAccountDto;
import com.devsu.hackerearth.backend.account.repository.AccountRepository;

@Service
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final AccountMapper accountMapper;
    private final RestTemplate restTemplate;

    public AccountServiceImpl(AccountRepository accountRepository, AccountMapper accountMapper,
            RestTemplate restTemplate) {
        this.accountRepository = accountRepository;
        this.accountMapper = accountMapper;
        this.restTemplate = restTemplate;
    }

    @Override
    public List<AccountDto> getAll() {
        // Get all accounts
        List<Account> accounts = accountRepository.findAll();

        return accounts.stream().map(accountMapper::toDto).collect(Collectors.toList());
    }

    @Override
    public AccountDto getById(Long id) {
        // Get accounts by id
        if (id == null) {
            throw new BadRequestException("Account id is required");
        }

        final Account account = accountRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Account with id: " + id + " not found"));

        return accountMapper.toDto(account);
    }

    @Override
    @Transactional
    public AccountDto create(AccountDto accountDto) {
        // Create account
        validateClientExists(accountDto.getClientId());

        accountDto.setNumber(generateAccountNumber());

        final Account account = accountMapper.toEntity(accountDto);

        Account saveAccount = accountRepository.save(account);

        return accountMapper.toDto(saveAccount);
    }

    @Override
    public AccountDto update(AccountDto accountDto) {
        // Update account
        final Long accountId = accountDto.getId();

        if (accountId == null) {
            throw new BadRequestException("Account id is required");
        }

        Account existAccount = accountRepository.findById(accountId).orElseThrow(
                () -> new ResourceNotFoundException("Account with id: " + accountId + " not found"));

        Optional<Account> numberAccount = accountRepository.findByNumber(accountDto.getNumber());

        if (numberAccount.isPresent() && !numberAccount.get().getId().equals(accountId)) {
            throw new BadRequestException("Account with number: " + accountDto.getNumber() + " already exists");
        }

        existAccount.setType(accountDto.getType());
        existAccount.setInitialAmount(accountDto.getInitialAmount());
        existAccount.setActive(accountDto.isActive());
        existAccount.setClientId(accountDto.getClientId());

        Account updatedAccount = accountRepository.save(existAccount);

        return accountMapper.toDto(updatedAccount);
    }

    @Override
    public AccountDto partialUpdate(Long id, PartialAccountDto partialAccountDto) {
        // Partial update account
        if (id == null) {
            throw new BadRequestException("Account id is required");
        }

        final Account account = accountRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Account with id: " + id + " not found"));

        account.setActive(partialAccountDto.isActive());
        Account updatedAccount = accountRepository.save(account);

        return accountMapper.toDto(updatedAccount);
    }

    @Override
    public void deleteById(Long id) {
        // Delete account
        if (id == null) {
            throw new BadRequestException("Account id is required");
        }

        Account account = accountRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Account with id: " + id + " not found"));

        accountRepository.delete(account);
    }

    private void validateClientExists(Long clientId) {
        try {
            String url = "http://localhost:8001/api/clients/" + clientId;

            ClientResponseDto client = restTemplate.getForObject(url, ClientResponseDto.class);

            if (client == null) {
                throw new BadRequestException("Client with id: " + clientId + " does not exist");
            }

            if (!client.isActive()) {
                throw new BadRequestException("Client with id: " + clientId + " is not active");

            }

        } catch (HttpClientErrorException.NotFound ex) {
            throw new BadRequestException("Client with id: " + clientId + " does not exist");
        }
    }

    private String generateAccountNumber() {

        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

        Random random = new Random();

        String accountNumber;

        do {

            StringBuilder builder = new StringBuilder("ACC");

            for (int i = 0; i < 8; i++) {

                int index = random.nextInt(characters.length());

                builder.append(characters.charAt(index));
            }

            accountNumber = builder.toString();

        } while (accountRepository.existsAccountByNumber(accountNumber));

        return accountNumber;
    }
}
