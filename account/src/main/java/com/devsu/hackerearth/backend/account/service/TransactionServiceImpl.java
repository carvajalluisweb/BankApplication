package com.devsu.hackerearth.backend.account.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import javax.transaction.Transactional;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.devsu.hackerearth.backend.account.exception.BadRequestException;
import com.devsu.hackerearth.backend.account.exception.ResourceNotFoundException;
import com.devsu.hackerearth.backend.account.mapper.TransactionMapper;
import com.devsu.hackerearth.backend.account.model.Account;
import com.devsu.hackerearth.backend.account.model.Transaction;
import com.devsu.hackerearth.backend.account.model.dto.BankStatementDto;
import com.devsu.hackerearth.backend.account.model.dto.ClientResponseDto;
import com.devsu.hackerearth.backend.account.model.dto.TransactionDto;
import com.devsu.hackerearth.backend.account.repository.AccountRepository;
import com.devsu.hackerearth.backend.account.repository.TransactionRepository;

@Service
@Transactional
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final TransactionMapper transactionMapper;
    private final RestTemplate restTemplate;

    public TransactionServiceImpl(TransactionRepository transactionRepository, AccountRepository accountRepository,
            RestTemplate restTemplate,
            TransactionMapper transactionMapper) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
        this.transactionMapper = transactionMapper;
        this.restTemplate = restTemplate;
    }

    @Override
    public List<TransactionDto> getAll() {
        // Get all transactions
        List<Transaction> transactions = transactionRepository.findAll();

        return transactions.stream().map(transactionMapper::toDto).collect(Collectors.toList());
    }

    @Override
    public TransactionDto getById(Long id) {
        // Get transactions by id
        if (id == null) {
            throw new BadRequestException("Transaction id is required");
        }

        Transaction transaction = findTransactionById(id);

        return transactionMapper.toDto(transaction);
    }

    @Override
    public TransactionDto create(TransactionDto transactionDto) {
        // Create transaction

        validateTransactionAmount(transactionDto.getAmount());

        Account account = findAccountById(transactionDto.getAccountId());
        validateActiveAccount(account);

        double currentBalance = getCurrentBalance(account);
        double newBalance = currentBalance + transactionDto.getAmount();

        validateBalance(newBalance);

        Transaction transaction = transactionMapper.toEntity(transactionDto);

        transaction.setDate(new Date());
        transaction.setType(assignTransactionType(transactionDto.getAmount()));
        transaction.setBalance(newBalance);

        Transaction savedTransaction = transactionRepository.save(transaction);

        return transactionMapper.toDto(savedTransaction);
    }

    @Override
    public List<BankStatementDto> getAllByAccountClientIdAndDateBetween(Long clientId, Date dateTransactionStart,
            Date dateTransactionEnd) {
        // Report
        validateDateRange(dateTransactionStart, dateTransactionEnd);

        List<Account> accounts = accountRepository.findByClientId(clientId);

        if (accounts.isEmpty()) {
            throw new ResourceNotFoundException("No accounts found for client with id: " + clientId);
        }

        List<BankStatementDto> report = new ArrayList<>();

        for (Account account : accounts) {
            List<Transaction> transactions = transactionRepository.findByAccountIdAndDateBetween(account.getId(),
                    dateTransactionStart, dateTransactionEnd);

            for (Transaction transaction : transactions) {
                BankStatementDto statement = new BankStatementDto();

                statement.setDate(transaction.getDate());

                String url = "http://localhost:8001/api/clients/" + account.getClientId();

                ClientResponseDto client = restTemplate.getForObject(url, ClientResponseDto.class);

                if (client != null) {
                    statement.setClient(client.getName());
                }

                statement.setAccountNumber(account.getNumber());
                statement.setAccountType(account.getType());
                statement.setInitialAmount(account.getInitialAmount());
                statement.setActive(account.isActive());
                statement.setTransactionType(transaction.getType());
                statement.setAmount(transaction.getAmount());
                statement.setBalance(transaction.getBalance());

                report.add(statement);
            }
        }
        return report;
    }

    @Override
    public TransactionDto getLastByAccountId(Long accountId) {
        // If you need it
        Transaction transaction = transactionRepository.findTopByAccountIdOrderByDateDesc(accountId);

        if (transaction == null) {
            return null;
        }
        return transactionMapper.toDto(transaction);
    }

    private Transaction findTransactionById(Long transactionId) {

        return transactionRepository.findById(transactionId).orElseThrow(
                () -> new ResourceNotFoundException("Transaction with id: " + transactionId + " not found"));
    }

    private Account findAccountById(Long accountId) {

        return accountRepository.findById(accountId).orElseThrow(
                () -> new ResourceNotFoundException("Account with id: " + accountId + " not found"));
    }

    private double getCurrentBalance(Account account) {

        Transaction lastTransaction = transactionRepository.findTopByAccountIdOrderByDateDesc(account.getId());

        if (lastTransaction == null) {
            return account.getInitialAmount();
        }

        return lastTransaction.getBalance();
    }

    private void validateBalance(double balance) {

        if (balance < 0) {
            throw new BadRequestException("Saldo no disponible");
        }
    }

    private void validateTransactionAmount(double amount) {

        if (amount == 0) {
            throw new BadRequestException("Transaction amount cannot be 0");
        }
    }

    private String assignTransactionType(double amount) {

        if (amount > 0) {
            return "deposit";
        }

        return "withdrawal";
    }

    private void validateActiveAccount(Account account) {
        if (!account.isActive()) {
            throw new BadRequestException("Account is not active");
        }
    }

    private void validateDateRange(Date startDate, Date endDate) {

        if (startDate == null || endDate == null) {
            throw new BadRequestException("Star and end date are required");
        }

        if (startDate.after(endDate)) {
            throw new BadRequestException("Start date cannot be after end date");
        }
    }

}
