package astranewin.dev.financemanagement.transactions;

import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
public class Transaction{
    private final Long id;
    private final BigDecimal amount;
    private final TransactionType type;
    private final String description;
    private final LocalDateTime time;

    private Transaction(Long id, BigDecimal amount, TransactionType type, String description, LocalDateTime time) {
        this.id = id;
        this.amount = amount;
        this.type = type;
        this.description = description;
        this.time = time;
    }

    public static Transaction create(BigDecimal amount, TransactionType type, String description) {
        return new Transaction(null, amount, type, description, null);
    }
}
