package com.devsu.hackerearth.backend.account;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.devsu.hackerearth.backend.account.controller.AccountController;
import com.devsu.hackerearth.backend.account.model.Account;
import com.devsu.hackerearth.backend.account.model.dto.AccountDto;
import com.devsu.hackerearth.backend.account.repository.AccountRepository;
import com.devsu.hackerearth.backend.account.service.AccountService;

@SpringBootTest
public class sampleTest {

	private AccountService accountService = mock(AccountService.class);
	private AccountController accountController = new AccountController(accountService);

	@Autowired
	private AccountRepository accountRepository;

	@Test
	void createAccountTest() {
		// Arrange
		AccountDto newAccount = new AccountDto(1L, "number", "savings", 0.0, true, 1L);
		AccountDto createdAccount = new AccountDto(1L, "number", "savings", 0.0, true, 1L);
		when(accountService.create(newAccount)).thenReturn(createdAccount);

		// Act
		ResponseEntity<AccountDto> response = accountController.create(newAccount);

		// Assert
		assertEquals(HttpStatus.CREATED, response.getStatusCode());
		assertEquals(createdAccount, response.getBody());
	}

	@Test
	void testAccountEntity() {
		Account account = new Account();
		account.setNumber("12345");
		account.setType("Savings");
		account.setInitialAmount(1500.00);
		account.setActive(true);
		account.setClientId(10L);

		assertEquals("12345", account.getNumber());
		assertEquals("Savings", account.getType());
		assertEquals(1500.00, account.getInitialAmount());
		assertNotNull(account.isActive());
		assertEquals(10L, account.getClientId());
	}

	@Test
	void integrationTestAccountDatabase() {
		Account account = new Account();
		account.setNumber("9988776655");
		account.setType("Savings");
		account.setInitialAmount(5500.50);
		account.setActive(true);
		account.setClientId(1L);

		Account saved = accountRepository.save(account);

		assertNotNull(saved.getId());
		assertEquals("9988776655", saved.getNumber());
		assertEquals(5500.50, saved.getInitialAmount());

		// clean up
		accountRepository.deleteById(saved.getId());
	}
}
