package com.devsu.hackerearth.backend.account.service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import com.devsu.hackerearth.backend.account.mapper.TransactionMapper;
import com.devsu.hackerearth.backend.account.model.Account;
import com.devsu.hackerearth.backend.account.model.Transaction;
import com.devsu.hackerearth.backend.account.model.dto.BankStatementDto;
import com.devsu.hackerearth.backend.account.model.dto.TransactionDto;
import com.devsu.hackerearth.backend.account.repository.AccountRepository;
import com.devsu.hackerearth.backend.account.repository.TransactionRepository;
import com.devsu.hackerearth.backend.account.exception.InsufficientFundsException;
import com.devsu.hackerearth.backend.account.exception.NotFoundException;

@Service
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final TransactionMapper mapper;
    private static final String DEFAULT_NOT_FOUND_MESSAGE = "Transaction not found with id: ";
    private static final String DEFAULT_INVALID_ID_MESSAGE = "ID cannot be null";

    @Autowired
    public TransactionServiceImpl(TransactionRepository transactionRepository,
            AccountRepository accountRepository, TransactionMapper mapper) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionDto> getAll() {
        return transactionRepository.findAll()
                .stream()
                .map(mapper.toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public TransactionDto getById(Long id) {
        if (id == null)
            throw new IllegalArgumentException(DEFAULT_INVALID_ID_MESSAGE);

        return transactionRepository.findById(id)
                .map(mapper.toDto).orElseThrow(() -> new NotFoundException(DEFAULT_NOT_FOUND_MESSAGE + id));
    }

    /**
     * Retrieves the last transaction for a given account
     * 
     * @param accountId is the id of the account
     * @return the last transaction of the account, or null if the account has no
     *         transactions yet
     */
    @Override
    @Transactional(readOnly = true)
    public TransactionDto getLastByAccountId(Long accountId) {
        if (accountId == null)
            throw new IllegalArgumentException(DEFAULT_INVALID_ID_MESSAGE);

        Transaction lastTransaction = transactionRepository.findFirstByAccountIdOrderByDateDesc(accountId);
        if (lastTransaction == null)
            return null;

        return mapper.toDto.apply(lastTransaction);
    }

    @Override
    @Transactional
    public TransactionDto create(TransactionDto transactionDto) {
        Long accountId = transactionDto.getAccountId();
        if (accountId == null)
            throw new IllegalArgumentException("Account ID cannot be null");

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new NotFoundException("Account not found with ID " + accountId));

        TransactionDto lastTransaction = this.getLastByAccountId(accountId);
        double currentBalance = (lastTransaction != null) ? lastTransaction.getBalance() : account.getInitialAmount();

        double newBalance = currentBalance + transactionDto.getAmount();

        //abort transaction if balance drops below 0
        if (newBalance < 0)
            throw new InsufficientFundsException("Insufficient funds in the account with ID: " + accountId);

        account.setInitialAmount(newBalance);
        accountRepository.save(account);

        Transaction transaction = mapper.toEntity.apply(transactionDto);
        transaction.setDate(new Date());
        transaction.setBalance(newBalance);

        Transaction saved = transactionRepository.save(transaction);
        return mapper.toDto.apply(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BankStatementDto> getAllByAccountClientIdAndDateBetween(Long clientId, Date dateTransactionStart,
            Date dateTransactionEnd) {

        List<Account> accounts = accountRepository.findByClientId(clientId);
        if (accounts.isEmpty())
            return List.of();

        List<Long> accountIds = accounts.stream().map(Account::getId).collect(Collectors.toList());

        List<Transaction> transactions = transactionRepository.findByAccountIdInAndDateBetween(accountIds,
                dateTransactionStart, dateTransactionEnd);

        //Communication between microservices
        String clientName = String.valueOf(clientId);
        try {
            RestTemplate restTemplate = new RestTemplate();
            String clientUrl = "http://localhost:8001/api/clients/" + clientId;

            Map<String, Object> clientData = restTemplate.getForObject(clientUrl, Map.class);

            if(clientData != null && clientData.containsKey("name")) {
                clientName = clientData.get("name").toString();
                System.out.println("successful communication between services");
            }
        } catch (Exception e) {
            System.err.println("communication between services failed, using ID");
        }

        final String finalClientName = clientName;
        
        return transactions.stream().map(t -> {
            Account currentAccount = accounts.stream()
                    .filter(acc -> acc.getId().equals(t.getAccountId()))
                    .findFirst()
                    .orElseThrow();

            return BankStatementDto.builder()
                    .date(t.getDate())
                    .client(finalClientName)
                    .accountNumber(currentAccount.getNumber())
                    .accountType(currentAccount.getType())
                    .initialAmount(currentAccount.getInitialAmount())
                    .isActive(currentAccount.isActive())
                    .transactionType(t.getType())
                    .amount(t.getAmount())
                    .balance(t.getBalance())
                    .build();
        }).collect(Collectors.toList());
    }

}
