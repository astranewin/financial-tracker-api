package astranewin.dev.financemanagement.transactions;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionSearchFilter(
        LocalDateTime fromDate,
        LocalDateTime toDate,
        @Positive
        Long userId,
        @Positive
        Long categoryId,
        TransactionType type,
        @PositiveOrZero
        BigDecimal fromAmount,
        @PositiveOrZero
        BigDecimal toAmount
) {
}
