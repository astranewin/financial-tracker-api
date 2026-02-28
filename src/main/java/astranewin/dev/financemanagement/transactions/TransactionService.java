package astranewin.dev.financemanagement.transactions;

import astranewin.dev.financemanagement.categories.CategoryEntity;
import astranewin.dev.financemanagement.categories.CategoryRepository;
import astranewin.dev.financemanagement.common.exceptions.NotFoundException;
import astranewin.dev.financemanagement.users.UserEntity;
import astranewin.dev.financemanagement.users.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
public class TransactionService {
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
        CategoryEntity categoryEntity = getCategoryEntity(request.categoryId());
        UserEntity userEntity = getUserEntity(request.userId());

        TransactionEntity result = transactionRepository.save(
                mapping.toEntity(request, categoryEntity, userEntity)
        );

        return mapping.toResponse(result);
    }

    public TransactionResponse findById(Long id) {
        return mapping.toResponse(getTransactionEntity(id));
    }

    public Page<TransactionResponse> searchByFilters(
            TransactionSearchFilter filter,
            Pageable pageable
        ) {

        if (filter.fromDate() != null && filter.toDate() != null && filter.fromDate().isAfter(filter.toDate()))
            throw new IllegalStateException("From date can't be after end date");

        Specification<TransactionEntity> spec = buildSpecification(filter);

        return transactionRepository.findAll(spec, pageable)
                .map(mapping::toResponse);
    }

    @Transactional
    public TransactionResponse update(Long id, UpdateTransactionRequest request) {
        TransactionEntity transactionEntity = getTransactionEntity(id);
        CategoryEntity categoryEntity = getCategoryEntity(request.categoryId());

        mapping.updateEntityFromRequest(request, transactionEntity, categoryEntity);

        return mapping.toResponse(transactionEntity);
    }

    @Transactional
    public void delete(Long id) {
        if (!transactionRepository.existsById(id))
            throw new NotFoundException("Couldn't find transaction with id = " + id);

        transactionRepository.deleteById(id);
    }

    private Specification<TransactionEntity> buildSpecification(TransactionSearchFilter filter) {
        return Specification.where(TransactionSpecifications.hasFromDate(filter.fromDate()))
                .and(TransactionSpecifications.hasToDate(filter.toDate()))
                .and(TransactionSpecifications.hasUserId(filter.userId()))
                .and(TransactionSpecifications.hasCategoryId(filter.categoryId()))
                .and(TransactionSpecifications.hasType(filter.type()))
                .and(TransactionSpecifications.hasFromAmount(filter.fromAmount()))
                .and(TransactionSpecifications.hasToAmount(filter.toAmount()));
    }

    private CategoryEntity getCategoryEntity(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new NotFoundException("Couldn't find the category with provided ID: " + categoryId));
    }

    private UserEntity getUserEntity(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Couldn't find the user with provided ID: " + userId));
    }

    private TransactionEntity getTransactionEntity(Long transactionId) {
        return transactionRepository.findById(transactionId)
                .orElseThrow(() -> new NotFoundException("Couldn't find the transaction with provided ID: " + transactionId));
    }
}
