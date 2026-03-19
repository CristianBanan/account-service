package com.accountservice.controller;

import com.accountservice.dto.AccountResponse;
import com.accountservice.dto.CreateAccountRequest;
import com.accountservice.dto.FundsRequest;
import com.accountservice.exception.AccountNotFoundException;
import com.accountservice.service.AccountService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AccountController.class)
class AccountControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AccountService accountService;

    @Autowired
    private ObjectMapper objectMapper;

    private AccountResponse testAccountResponse;

    @BeforeEach
    void setUp() {
        testAccountResponse = AccountResponse.builder()
                .id(1L)
                .name("John Doe")
                .email("john@example.com")
                .balance(BigDecimal.valueOf(100.00))
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void testCreateAccountSuccess() throws Exception {
        CreateAccountRequest request = CreateAccountRequest.builder()
                .name("Jane Doe")
                .email("jane@example.com")
                .build();

        when(accountService.createAccount(any())).thenReturn(testAccountResponse);

        mockMvc.perform(post("/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("John Doe"));
    }

    @Test
    void testCreateAccountValidationError() throws Exception {
        CreateAccountRequest invalidRequest = CreateAccountRequest.builder()
                .name("")
                .email("invalid-email")
                .build();

        mockMvc.perform(post("/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testGetAccountSuccess() throws Exception {
        when(accountService.getAccount(1L)).thenReturn(testAccountResponse);

        mockMvc.perform(get("/accounts/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("John Doe"))
                .andExpect(jsonPath("$.balance").value(100.00));
    }

    @Test
    void testGetAccountNotFound() throws Exception {
        when(accountService.getAccount(999L)).thenThrow(new AccountNotFoundException(999L));

        mockMvc.perform(get("/accounts/999")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void testDepositFundsSuccess() throws Exception {
        FundsRequest request = FundsRequest.builder()
                .amount(BigDecimal.valueOf(50.00))
                .description("Test deposit")
                .build();

        AccountResponse updatedResponse = testAccountResponse.toBuilder()
                .balance(BigDecimal.valueOf(150.00))
                .build();

        when(accountService.addFunds(eq(1L), any())).thenReturn(updatedResponse);

        mockMvc.perform(post("/accounts/1/deposit")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(150.00));
    }

    @Test
    void testWithdrawFundsSuccess() throws Exception {
        FundsRequest request = FundsRequest.builder()
                .amount(BigDecimal.valueOf(30.00))
                .build();

        AccountResponse updatedResponse = testAccountResponse.toBuilder()
                .balance(BigDecimal.valueOf(70.00))
                .build();

        when(accountService.withdrawFunds(eq(1L), any())).thenReturn(updatedResponse);

        mockMvc.perform(post("/accounts/1/withdraw")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(70.00));
    }

    @Test
    void testGetAccountHistorySuccess() throws Exception {
        when(accountService.getAccountHistory(1L)).thenReturn(java.util.Collections.emptyList());

        mockMvc.perform(get("/accounts/1/history")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }
}
