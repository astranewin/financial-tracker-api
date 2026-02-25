package astranewin.dev.financemanagement.transactions;

import astranewin.dev.financemanagement.categories.CategoryEntity;
import astranewin.dev.financemanagement.categories.CategoryRepository;
import astranewin.dev.financemanagement.common.exceptions.NotFoundException;
import astranewin.dev.financemanagement.users.UserEntity;
import astranewin.dev.financemanagement.users.UserRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TransactionService {
    private static final Logger log = LoggerFactory.getLogger(TransactionService.class);
    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final TransactionMapping mapping;

    public TransactionService(TransactionRepository transactionRepository, CategoryRepository categoryRepository, UserRepository userRepository, TransactionMapping mapping) {
        this.transactionRepository = transactionRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.mapping = mapping;
    }

    @Transactional
    public TransactionResponse create(CreateTransactionRequest request) {
        CategoryEntity categoryEntity = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new NotFoundException("Couldn't find the category with provided ID: " + request.categoryId()));

        UserEntity userEntity = userRepository.findById(request.userId())
                .orElseThrow(() -> new NotFoundException("Couldn't find the user with provided ID: " + request.userId()));

        Transaction transaction = Transaction.create(request.amount(), request.type(), request.description());

        TransactionEntity entity = mapping.toEntity(transaction, categoryEntity, userEntity);
        TransactionEntity result = transactionRepository.save(entity);

        return mapping.toResponse(result);
    }

    public TransactionResponse findById(Long id) {
        TransactionEntity transactionEntity = transactionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Couldn't find the transaction with provided ID: " + id));

        return mapping.toResponse(transactionEntity);
    }

    public List<TransactionResponse> searchByFilters(
            TransactionSearchFilter filter,
            Pageable pageable
        ) {

        Specification<TransactionEntity> spec =
                Specification.where(TransactionSpecifications.hasFromDate(filter.fromDate()))
                        .and(TransactionSpecifications.hasToDate(filter.toDate()))
                        .and(TransactionSpecifications.hasUserId(filter.userId()))
                        .and(TransactionSpecifications.hasCategoryId(filter.categoryId()))
                        .and(TransactionSpecifications.hasType(filter.type()))
                        .and(TransactionSpecifications.hasFromAmount(filter.fromAmount()))
                        .and(TransactionSpecifications.hasToAmount(filter.toAmount()));

        return transactionRepository.findAll(spec, pageable)
                .stream()
                .map(mapping::toResponse)
                .toList();
    }

    @Transactional
    public TransactionResponse update(Long id, UpdateTransactionRequest request) {
        TransactionEntity transactionEntity = transactionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Couldn't find the transaction with id = " + id));

        CategoryEntity categoryEntity = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new NotFoundException("Couldn't find the category with id = " + request.categoryId()));

        transactionEntity.setCategory(categoryEntity);

        mapping.updateEntityFromRequest(request, transactionEntity);
        return mapping.toResponse(transactionEntity);
    }

    @Transactional
    public void delete(Long id) {
        try {
            transactionRepository.deleteById(id);
        } catch (EmptyResultDataAccessException e) {
            throw new NotFoundException("Couldn't find transaction with id = " + id);
        }
    }
}
