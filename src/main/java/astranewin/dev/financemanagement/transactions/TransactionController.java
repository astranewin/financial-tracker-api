package astranewin.dev.financemanagement.transactions;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/transactions")
public class TransactionController {
    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse createTransaction(
            @RequestBody @Valid CreateTransactionRequest request
    ) {
        return transactionService.create(request);
    }

    @GetMapping("/{id}")
    public TransactionResponse findById(
            @PathVariable Long id
    ) {
        return transactionService.findById(id);
    }

    @GetMapping
    public Page<TransactionResponse> searchByFilters(
            @Valid TransactionSearchFilter filter,
            @PageableDefault(size = 15, sort = "time", direction = Sort.Direction.DESC)
            Pageable pageable
    ) {
        return transactionService.searchByFilters(filter, pageable);
    }

    @PutMapping("/{id}")
    public TransactionResponse updateTransaction(
            @PathVariable Long id,
            @RequestBody @Valid UpdateTransactionRequest request
    ) {
        return transactionService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTransaction(
            @PathVariable Long id
    ) {
        transactionService.delete(id);
    }
}
