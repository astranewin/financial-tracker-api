package astranewin.dev.financemanagement.transactions;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record CreateTransactionRequest(
        @NotNull
        @Positive
        BigDecimal amount,
        @NotNull
        TransactionType type,
        @NotNull
        @Positive
        Long categoryId,
        @NotNull
        @Positive
        Long userId,
        String description
) {
}
