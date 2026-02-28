package astranewin.dev.financemanagement.transactions;

import astranewin.dev.financemanagement.categories.CategoryEntity;
import astranewin.dev.financemanagement.categories.CategoryRepository;
import astranewin.dev.financemanagement.categories.CategoryResponse;
import astranewin.dev.financemanagement.common.exceptions.NotFoundException;
import astranewin.dev.financemanagement.users.UserEntity;
import astranewin.dev.financemanagement.users.UserRepository;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {
    @Mock private TransactionRepository transactionRepository;
    @Mock private CategoryRepository categoryRepository;
    @Mock private UserRepository userRepository;
    @Mock private TransactionMapping mapping;

    private TransactionService underTest;

    @BeforeEach
    void setUp() {
        underTest = new TransactionService(transactionRepository, categoryRepository, userRepository, mapping);
    }

    @Nested
    class Create {
        @Test
        void shouldCreateAndReturnTransaction() {
            CreateTransactionRequest request = new CreateTransactionRequest(
                    BigDecimal.valueOf(2_500_000),
                    TransactionType.EXPENSE,
                    1L,
                    1L,
                    null
            );

            CategoryEntity categoryEntity = new CategoryEntity(1L, "Work");
            UserEntity userEntity = new UserEntity(1L, "Alan", "alan@gmail.com");
            TransactionEntity entity = new TransactionEntity(
                    1L,
                    request.amount(),
                    request.type(),
                    LocalDateTime.now(),
                    null,
                    userEntity,
                    categoryEntity
            );

            TransactionResponse response = new TransactionResponse(
                    entity.getId(),
                    entity.getAmount(),
                    entity.getType(),
                    entity.getDescription(),
                    entity.getTime(),
                    new CategoryResponse(
                            entity.getCategory().getId(),
                            entity.getCategory().getName()
                    )
            );

            when(categoryRepository.findById(request.categoryId())).thenReturn(Optional.of(categoryEntity));
            when(userRepository.findById(request.userId())).thenReturn(Optional.of(userEntity));

            when(mapping.toEntity(any(CreateTransactionRequest.class), any(CategoryEntity.class), any(UserEntity.class)))
                    .thenReturn(entity);
            when(mapping.toResponse(any(TransactionEntity.class))).thenReturn(response);

            when(transactionRepository.save(any(TransactionEntity.class))).thenReturn(entity);

            TransactionResponse result = underTest.create(request);

            verify(transactionRepository).save(argThat(saved ->
                    saved.getAmount().compareTo(request.amount()) == 0 &&
                            saved.getType() == request.type()
            ));

            assertThat(result.amount()).isEqualByComparingTo(request.amount());
            assertThat(result.category().id()).isEqualTo(request.categoryId());
            assertThat(result.description()).isEqualTo(request.description());
            assertThat(result.type()).isEqualTo(request.type());
        }

        @Test
        void shouldThrowWhenUserNotFoundToCreateTransaction() {
            CreateTransactionRequest request = new CreateTransactionRequest(
                    BigDecimal.valueOf(2_500_000),
                    TransactionType.EXPENSE,
                    1L,
                    1L,
                    null
            );

            CategoryEntity categoryEntity = new CategoryEntity(1L, "Fun");

            when(userRepository.findById(request.userId())).thenReturn(Optional.empty());
            when(categoryRepository.findById(request.categoryId())).thenReturn(Optional.of(categoryEntity));

            assertThatThrownBy(() -> underTest.create(request))
                    .isInstanceOf(NotFoundException.class);

            verify(transactionRepository, never()).save(any());
        }

        @Test
        void shouldThrowWhenCategoryNotFoundToCreateTransaction() {
            CreateTransactionRequest request = new CreateTransactionRequest(
                    BigDecimal.valueOf(2_500_000),
                    TransactionType.EXPENSE,
                    1L,
                    1L,
                    null
            );

            when(categoryRepository.findById(request.categoryId())).thenReturn(Optional.empty());

            assertThatThrownBy(() -> underTest.create(request))
                    .isInstanceOf(NotFoundException.class);

            verify(transactionRepository, never()).save(any());
        }
    }

    @Nested
    class Get {
        @Test
        void shouldReturnTransactionById() {
            Long id = 1L;

            TransactionEntity entity = new TransactionEntity(
                    1L,
                    BigDecimal.valueOf(2000),
                    TransactionType.EXPENSE,
                    LocalDateTime.now(),
                    null,
                    new UserEntity(
                            1L,
                            "Alan",
                            "alan@gmail.com"
                    ),
                    new CategoryEntity(
                            1L,
                            "Fun"
                    )
            );

            TransactionResponse response = new TransactionResponse(
                    entity.getId(),
                    entity.getAmount(),
                    entity.getType(),
                    entity.getDescription(),
                    entity.getTime(),
                    new CategoryResponse(
                            entity.getCategory().getId(),
                            entity.getCategory().getName()
                    )
            );

            when(transactionRepository.findById(id)).thenReturn(Optional.of(entity));
            when(mapping.toResponse(any(TransactionEntity.class))).thenReturn(response);

            TransactionResponse byId = underTest.findById(id);

            assertThat(byId.type()).isEqualTo(entity.getType());
            assertThat(byId.description()).isEqualTo(entity.getDescription());
            assertThat(byId.id()).isEqualTo(entity.getId());
            assertThat(byId.time()).isEqualTo(entity.getTime());
            assertThat(byId.amount()).isEqualByComparingTo(entity.getAmount());
            assertThat(byId.category().id()).isEqualTo(entity.getCategory().getId());
            assertThat(byId.category().name()).isEqualTo(entity.getCategory().getName());
        }

        @Test
        void shouldThrowWhenTransactionNotFoundToReturn() {
            Long id = 1L;

            when(transactionRepository.findById(id)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> underTest.findById(id))
                    .isInstanceOf(NotFoundException.class);
        }

        @Test
        void shouldReturnTransactionsByFilters() {
            TransactionSearchFilter filter = new TransactionSearchFilter(
                    null,
                    null,
                    1L,
                    null,
                    null,
                    null,
                    null
            );

            Pageable pageable = PageRequest.of(0, 10);

            UserEntity userEntity = new UserEntity(1L, "alan", "alan@gmail.com");
            CategoryEntity categoryEntity = new CategoryEntity(1L, "Fun");

            TransactionEntity entity = new TransactionEntity(
                    1L,
                    BigDecimal.ONE,
                    TransactionType.EXPENSE,
                    LocalDateTime.now(),
                    null,
                    userEntity,
                    categoryEntity
            );
            TransactionResponse response = new TransactionResponse(
                    1L,
                    BigDecimal.TEN,
                    TransactionType.EXPENSE,
                    "Test",
                    LocalDateTime.now().minusMonths(2),
                    new CategoryResponse(1L, "Fun")
            );

            when(transactionRepository.findAll(any(Specification.class), eq(pageable)))
                    .thenReturn(new PageImpl<>(List.of(entity)));

            when(mapping.toResponse(any(TransactionEntity.class)))
                    .thenReturn(response);

            Page<TransactionResponse> result = underTest.searchByFilters(filter, pageable);

            assertThat(result).containsExactly(response);
            verify(transactionRepository)
                    .findAll(any(Specification.class), eq(pageable));
        }
    }

    @Nested
    class Update {
        @Test
        void shouldUpdateTransactionAndReturn() {
            Long id = 1L;
            UpdateTransactionRequest request = new UpdateTransactionRequest(
                    BigDecimal.ONE,
                    TransactionType.INCOME,
                    2L,
                    "New description"
            );

            UserEntity userEntity = new UserEntity(
                    1L,
                    "Alan",
                    "alan@gmail.com"
            );

            CategoryEntity categoryEntity = new CategoryEntity(1L, "Fun");
            CategoryEntity newCategoryEntity = new CategoryEntity(2L, "Work");

            TransactionEntity transactionEntity = new TransactionEntity(
                    1L,
                    BigDecimal.valueOf(50_000),
                    TransactionType.EXPENSE,
                    LocalDateTime.now().minusMonths(1),
                    null,
                    userEntity,
                    categoryEntity
            );

            TransactionResponse response = new TransactionResponse(
                    1L,
                    request.amount(),
                    request.type(),
                    request.description(),
                    LocalDateTime.now(),
                    new CategoryResponse(2L, "Work")
            );

            when(transactionRepository.findById(id))
                    .thenReturn(Optional.of(transactionEntity));

            when(categoryRepository.findById(request.categoryId()))
                    .thenReturn(Optional.of(newCategoryEntity));

            when(mapping.toResponse(any(TransactionEntity.class)))
                    .thenReturn(response);

            doAnswer(invocation -> {
                UpdateTransactionRequest req = invocation.getArgument(0);
                TransactionEntity ent = invocation.getArgument(1);

                ent.setAmount(req.amount());
                ent.setType(req.type());
                ent.setDescription(req.description());
                return null;
            }).when(mapping)
                    .updateEntityFromRequest(
                            any(UpdateTransactionRequest.class),
                            any(TransactionEntity.class),
                            any(CategoryEntity.class)
                    );

            TransactionResponse result = underTest.update(id, request);

            verify(mapping).toResponse(any(TransactionEntity.class));

            assertThat(result.amount()).isEqualByComparingTo(request.amount());
            assertThat(result.type()).isEqualTo(request.type());
            assertThat(result.description()).isEqualTo(request.description());
            assertThat(result.category().id()).isEqualTo(request.categoryId());
            assertThat(result.category().name()).isEqualTo(newCategoryEntity.getName());
        }

        @Test
        void shouldThrowWhenTransactionNotFoundToUpdateTransaction() {
            Long id = 1L;
            UpdateTransactionRequest request = new UpdateTransactionRequest(
                    BigDecimal.ONE,
                    TransactionType.INCOME,
                    2L,
                    "New description"
            );

            when(transactionRepository.findById(id)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> underTest.update(id, request))
                    .isInstanceOf(NotFoundException.class);
        }

        @Test
        void shouldThrowWhenCategoryNotFoundToUpdateTransaction() {
            Long id = 1L;
            UpdateTransactionRequest request = new UpdateTransactionRequest(
                    BigDecimal.ONE,
                    TransactionType.INCOME,
                    2L,
                    "New description"
            );

            UserEntity userEntity = new UserEntity(
                    1L,
                    "Alan",
                    "alan@gmail.com"
            );

            CategoryEntity categoryEntity = new CategoryEntity(1L, "Fun");

            TransactionEntity entity = new TransactionEntity(
                    1L,
                    BigDecimal.ONE,
                    TransactionType.EXPENSE,
                    LocalDateTime.now(),
                    null,
                    userEntity,
                    categoryEntity
            );

            when(transactionRepository.findById(id)).thenReturn(Optional.of(entity));
            when(categoryRepository.findById(request.categoryId())).thenReturn(Optional.empty());

            assertThatThrownBy(() -> underTest.update(id, request))
                    .isInstanceOf(NotFoundException.class);
        }
    }

    @Nested
    class Delete {
        @Test
        void shouldCallDeleteById() {
            Long id = 1L;

            when(transactionRepository.existsById(id)).thenReturn(true);

            underTest.delete(id);
            verify(transactionRepository).deleteById(id);
        }

        @Test
        void shouldThrowIfTransactionNotFoundToDeleteTransaction() {
            Long id = 1L;

            when(transactionRepository.existsById(id)).thenReturn(false);

            assertThatThrownBy(() -> underTest.delete(id))
                    .isInstanceOf(NotFoundException.class);
        }
    }

}