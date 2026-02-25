package astranewin.dev.financemanagement.transactions;

import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
public class Transaction{
    private Long id;
    private BigDecimal amount;
    private TransactionType type;
    private String description;
    private LocalDateTime time;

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

    public static Transaction rehydrate(Long id, BigDecimal amount, TransactionType type,
                                        String description, LocalDateTime time) {
        return new Transaction(id, amount, type, description, time);
    }
}
