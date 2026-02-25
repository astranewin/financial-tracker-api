package astranewin.dev.financemanagement.transactions;

import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/transactions")
public class TransactionController {
    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping
    public ResponseEntity<TransactionResponse> createTransaction(
            @RequestBody @Valid CreateTransactionRequest request
    ) {
        TransactionResponse response = transactionService.create(request);
        return ResponseEntity
                .status(HttpStatus.CREATED) // 201
                .body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransactionResponse> findById(
            @PathVariable Long id
    ) {
        TransactionResponse response = transactionService.findById(id);
        return ResponseEntity
                .status(HttpStatus.OK) // 200
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<TransactionResponse>> searchByFilters(
            @RequestParam(name = "fromDate", required = false) LocalDateTime fromDate,
            @RequestParam(name = "toDate", required = false) LocalDateTime toDate,
            @RequestParam(name = "userId", required = false) Long userId,
            @RequestParam(name = "categoryId", required = false) Long categoryId,
            @RequestParam(name = "type", required = false) TransactionType type,
            @RequestParam(name = "fromAmount", required = false) BigDecimal fromAmount,
            @RequestParam(name = "toAmount", required = false) BigDecimal toAmount,

            @PageableDefault(size = 15, sort = "time", direction = Sort.Direction.DESC)
            Pageable pageable
    ) {
        TransactionSearchFilter filter = new TransactionSearchFilter(
                fromDate, toDate, userId, categoryId, type, fromAmount, toAmount
        );

        return ResponseEntity
                .status(HttpStatus.OK) // 200
                .body(transactionService.searchByFilters(filter, pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TransactionResponse> updateTransaction(
            @PathVariable Long id,
            @RequestBody @Valid UpdateTransactionRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.OK) // 200
                .body(transactionService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTransaction(
            @PathVariable Long id
    ) {
        transactionService.delete(id);
        return ResponseEntity
                .status(HttpStatus.OK) // 200
                .build();
    }
}
