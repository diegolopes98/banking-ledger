package com.banking.ledger.infrastructure.rest.controller;

import com.banking.ledger.application.account.transaction.create.CreateAccountTransactionUseCase;
import com.banking.ledger.application.account.transaction.list.ListAccountTransactionsUseCase;
import com.banking.ledger.application.exception.UseCaseRuntimeException;
import com.banking.ledger.application.metadata.Metadata;
import com.banking.ledger.infrastructure.configuration.AbstractE2ETest;
import com.banking.ledger.infrastructure.configuration.TestDataHelper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AccountsControllerE2ETest extends AbstractE2ETest {

    @Autowired
    private TestDataHelper testDataHelper;

    @Nested
    class CreateTransaction {

        private UUID sourceAccountId;
        private UUID beneficiaryAccountId;


        @BeforeEach
        void setUp() {
            sourceAccountId = testDataHelper.setUpAccount(
                    "John Doe",
                    "MERCHANT",
                    "USD",
                    10000L
            );

            beneficiaryAccountId = testDataHelper.setUpAccount(
                    "Jane Smith",
                    "PERSONAL",
                    "USD",
                    0L
            );
        }

        @AfterEach
        void tearDown() {
            testDataHelper.tearDownAccount(sourceAccountId);
            testDataHelper.tearDownAccount(beneficiaryAccountId);
        }

        @Test
        void shouldSuccessfullyCreateTransaction() throws Exception {
            String requestBody = """
                    {
                        "beneficiaryName": "Jane Smith",
                        "amount": 1000,
                        "paymentReference": "Payment for services"
                    }
                    """;

            mockMvc.perform(post("/v1/accounts/{id}/transactions", sourceAccountId)
                            .contentType("application/json")
                            .content(requestBody))
                    .andDo(print())
                    .andExpect(status().isNoContent());

            Integer transactionCount = testDataHelper.countTransactionsByAccountId(sourceAccountId);
            assert transactionCount != null && transactionCount == 1;
        }

        @Test
        void shouldReturn404WhenAccountDoesNotExist() throws Exception {
            UUID nonExistentAccountId = UUID.randomUUID();

            String requestBody = """
                    {
                        "beneficiaryName": "Jane Smith",
                        "amount": 1000,
                        "paymentReference": "Payment for services"
                    }
                    """;

            mockMvc.perform(post("/v1/accounts/{id}/transactions", nonExistentAccountId)
                            .contentType("application/json")
                            .content(requestBody))
                    .andDo(print())
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentType("application/problem+json"))
                    .andExpect(jsonPath("$.title").value("Not Found"))
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.detail").value("Account was not found"));
        }

        @Test
        void shouldReturn422WhenAmountIsNegative() throws Exception {
            String requestBody = """
                    {
                        "beneficiaryName": "Jane Smith",
                        "amount": -1000,
                        "paymentReference": "Payment for services"
                    }
                    """;

            mockMvc.perform(post("/v1/accounts/{id}/transactions", sourceAccountId)
                            .contentType("application/json")
                            .content(requestBody))
                    .andDo(print())
                    .andExpect(status().isUnprocessableContent())
                    .andExpect(content().contentType("application/problem+json"))
                    .andExpect(jsonPath("$.title").value("Unprocessable Content"))
                    .andExpect(jsonPath("$.status").value(422))
                    .andExpect(jsonPath("$.detail").value("Invalid Delta for financial operation"));
        }

        @Test
        void shouldReturn422WhenInsufficientFunds() throws Exception {
            String requestBody = """
                    {
                        "beneficiaryName": "Jane Smith",
                        "amount": 20000,
                        "paymentReference": "Payment for services"
                    }
                    """;

            mockMvc.perform(post("/v1/accounts/{id}/transactions", sourceAccountId)
                            .contentType("application/json")
                            .content(requestBody))
                    .andDo(print())
                    .andExpect(status().isUnprocessableContent())
                    .andExpect(content().contentType("application/problem+json"))
                    .andExpect(jsonPath("$.title").value("Unprocessable Content"))
                    .andExpect(jsonPath("$.status").value(422))
                    .andExpect(jsonPath("$.detail").value("Insufficient funds to complete financial operation"));
        }

        @Nested
        @DirtiesContext
        class DirtyContextTests {

            @MockitoBean
            private CreateAccountTransactionUseCase createAccountTransactionUseCase;

            @Test
            void shouldReturn500WhenUseCaseRuntimeExceptionOccurs() throws Exception {
                when(createAccountTransactionUseCase.execute(any()))
                        .thenThrow(new UseCaseRuntimeException(
                                new RuntimeException("Database connection failed"),
                                Metadata.empty()
                        ));

                String requestBody = """
                        {
                            "beneficiaryName": "Jane Smith",
                            "amount": 1000,
                            "paymentReference": "Payment for services"
                        }
                        """;

                mockMvc.perform(post("/v1/accounts/{id}/transactions", sourceAccountId)
                                .contentType("application/json")
                                .content(requestBody))
                        .andDo(print())
                        .andExpect(status().isInternalServerError())
                        .andExpect(content().contentType("application/problem+json"))
                        .andExpect(jsonPath("$.title").value("Internal Server Error"))
                        .andExpect(jsonPath("$.status").value(500))
                        .andExpect(jsonPath("$.detail").value("Database connection failed"));
            }
        }
    }

    @Nested
    class ListTransactions {

        private UUID accountId;

        @BeforeEach
        void setUp() {
            accountId = testDataHelper.setUpAccount(
                    "John Doe",
                    "MERCHANT",
                    "USD",
                    10000L
            );
        }

        @AfterEach
        void tearDown() {
            testDataHelper.tearDownAccount(accountId);
        }

        @Test
        void shouldSuccessfullyListTransactions() throws Exception {
            testDataHelper.setUpTransaction(
                    accountId,
                    "DEBIT",
                    1000L,
                    "Payment 1"
            );

            testDataHelper.setUpTransaction(
                    accountId,
                    "CREDIT",
                    500L,
                    "Payment 2"
            );

            testDataHelper.setUpTransaction(
                    accountId,
                    "DEBIT",
                    2000L,
                    "Payment 3"
            );

            mockMvc.perform(get("/v1/accounts/{id}/transactions", accountId)
                            .contentType("application/json")
                            .param("page", "0")
                            .param("perPage", "10")
                            .param("dir", "DESC"))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(content().contentType("application/json"))
                    .andExpect(jsonPath("$.currentPage").value(0))
                    .andExpect(jsonPath("$.perPage").value(10))
                    .andExpect(jsonPath("$.total").value(3))
                    .andExpect(jsonPath("$.items").isArray())
                    .andExpect(jsonPath("$.items", hasSize(3)))
                    .andExpect(jsonPath("$.items[0].id").exists())
                    .andExpect(jsonPath("$.items[0].type").exists())
                    .andExpect(jsonPath("$.items[0].amount").exists())
                    .andExpect(jsonPath("$.items[0].paymentReference").exists())
                    .andExpect(jsonPath("$.items[1].id").exists())
                    .andExpect(jsonPath("$.items[1].type").exists())
                    .andExpect(jsonPath("$.items[1].amount").exists())
                    .andExpect(jsonPath("$.items[2].id").exists())
                    .andExpect(jsonPath("$.items[2].type").exists())
                    .andExpect(jsonPath("$.items[2].amount").exists());
        }

        @Test
        void shouldReturn404WhenAccountDoesNotExist() throws Exception {
            UUID nonExistentAccountId = UUID.randomUUID();

            mockMvc.perform(get("/v1/accounts/{id}/transactions", nonExistentAccountId)
                            .contentType("application/json")
                            .param("page", "0")
                            .param("perPage", "10")
                            .param("dir", "DESC"))
                    .andDo(print())
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentType("application/problem+json"))
                    .andExpect(jsonPath("$.title").value("Not Found"))
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.detail").value("Account was not found"));
        }

        @Nested
        @DirtiesContext
        class DirtyContextTests {

            @MockitoBean
            private ListAccountTransactionsUseCase listAccountTransactionsUseCase;

            @Test
            void shouldReturn500WhenUseCaseRuntimeExceptionOccurs() throws Exception {
                when(listAccountTransactionsUseCase.execute(any()))
                        .thenThrow(new UseCaseRuntimeException(
                                new RuntimeException("Database connection failed"),
                                Metadata.empty()
                        ));

                mockMvc.perform(get("/v1/accounts/{id}/transactions", accountId)
                                .contentType("application/json")
                                .param("page", "0")
                                .param("perPage", "10")
                                .param("dir", "DESC"))
                        .andDo(print())
                        .andExpect(status().isInternalServerError())
                        .andExpect(content().contentType("application/problem+json"))
                        .andExpect(jsonPath("$.title").value("Internal Server Error"))
                        .andExpect(jsonPath("$.status").value(500))
                        .andExpect(jsonPath("$.detail").value("Database connection failed"));
            }
        }
    }
}
