package astranewin.dev.financemanagement.transactions;

import astranewin.dev.financemanagement.categories.CategoryEntity;
import astranewin.dev.financemanagement.categories.CategoryRepository;
import astranewin.dev.financemanagement.users.UserEntity;
import astranewin.dev.financemanagement.users.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;


@DataJpaTest
class TransactionRepositoryTest {

    @Autowired
    private TransactionRepository underTest;
    @Autowired
    private CategoryRepository categoryRepository;
    @Autowired
    private UserRepository userRepository;

    @AfterEach
    void tearDown() {
        underTest.deleteAll();
    }

    @Test
    void shouldDeleteAllUserTransactionsById() {
        CategoryEntity categoryEntity = new CategoryEntity(null, "Fun");
        categoryRepository.save(categoryEntity);
        UserEntity userEntity = new UserEntity(null, "Alan", "alan@gmail.com");
        userRepository.save(userEntity);

        underTest.saveAll(List.of(
                tx(null, BigDecimal.valueOf(2000), TransactionType.EXPENSE, LocalDateTime.now(), null, userEntity, categoryEntity),
                tx(null, BigDecimal.valueOf(2000), TransactionType.EXPENSE, LocalDateTime.now(), null, userEntity, categoryEntity),
                tx(null, BigDecimal.valueOf(2000), TransactionType.EXPENSE, LocalDateTime.now(), null, userEntity, categoryEntity)
        ));

        underTest.deleteAllByUser_Id(1L);

        List<TransactionEntity> remaining = underTest.findAllByUser_Id(1L);

        assertThat(remaining).isEmpty();
    }

    @Test
    void shouldReturnAllTransactions() {
        CategoryEntity categoryEntity = new CategoryEntity(null, "Fun");
        categoryRepository.save(categoryEntity);
        UserEntity userEntity = new UserEntity(null, "Alan", "alan@gmail.com");
        userRepository.save(userEntity);

        underTest.saveAll(List.of(
                tx(null, BigDecimal.valueOf(1000), TransactionType.EXPENSE, LocalDateTime.now(), null, userEntity, categoryEntity),
                tx(null, BigDecimal.valueOf(1500), TransactionType.EXPENSE, LocalDateTime.now(), null, userEntity, categoryEntity),
                tx(null, BigDecimal.valueOf(2500), TransactionType.EXPENSE, LocalDateTime.now(), null, userEntity, categoryEntity)
        ));

        TransactionSearchFilter filter = new TransactionSearchFilter(
                LocalDateTime.now(),
                LocalDateTime.now().plusDays(5),
                1L,
                null,
                TransactionType.EXPENSE,
                BigDecimal.valueOf(1000),
                BigDecimal.valueOf(2000)
        );

        Specification<TransactionEntity> spec =
                Specification.where(TransactionSpecifications.hasFromDate(filter.fromDate()))
                        .and(TransactionSpecifications.hasToDate(filter.toDate()))
                        .and(TransactionSpecifications.hasUserId(filter.userId()))
                        .and(TransactionSpecifications.hasCategoryId(filter.categoryId()))
                        .and(TransactionSpecifications.hasType(filter.type()))
                        .and(TransactionSpecifications.hasFromAmount(filter.fromAmount()))
                        .and(TransactionSpecifications.hasToAmount(filter.toAmount()));

        Pageable pageable = Pageable.ofSize(10).withPage(0);

        Page<TransactionEntity> all = underTest.findAll(spec, pageable);

        assertThat(all)
                .allSatisfy((tx) -> {
                    assertThat(tx.getType()).isEqualTo(TransactionType.EXPENSE);
                    assertThat(tx.getAmount()).isBetween(BigDecimal.valueOf(1000), BigDecimal.valueOf(2000));
                    assertThat(tx.getUser().getId()).isEqualTo(1L);
                    assertThat(tx.getCategory().getId()).isEqualTo(1L);
                    assertThat(tx.getTime()).isBetween(LocalDateTime.now(), LocalDateTime.now().plusDays(5));
                }
        );
    }

    @Test
    void shouldReturnReport() {
        LocalDateTime currentTime = LocalDateTime.now();
        CategoryEntity categoryEntity = new CategoryEntity(null, "Fun");
        UserEntity userEntity = new UserEntity(null, "Alan", "alan@gmail.com");
        userEntity = userRepository.save(userEntity);
        categoryRepository.save(categoryEntity);

        underTest.saveAll(List.of(
                tx(null, BigDecimal.valueOf(1000), TransactionType.EXPENSE, currentTime, null, userEntity, categoryEntity),
                tx(null, BigDecimal.valueOf(1500), TransactionType.EXPENSE, currentTime.minusDays(1), null, userEntity, categoryEntity),
                tx(null, BigDecimal.valueOf(2500), TransactionType.EXPENSE, currentTime.plusDays(1), null, userEntity, categoryEntity)
        ));

        List<TransactionReportProjection> projections = underTest.reportAll(
                userEntity.getId(),
                currentTime.minusDays(2),
                currentTime.plusDays(2)
        );

        assertThat(projections).hasSize(1);

        TransactionReportProjection report = projections.getFirst();

        assertThat(report.getType()).isEqualTo(TransactionType.EXPENSE);
        assertThat(report.getTotalAmount()).isEqualByComparingTo(BigDecimal.valueOf(5000));
    }

    @Test
    void reportAllByCategories() {
        LocalDateTime currentTime = LocalDateTime.now();
        CategoryEntity categoryEntity1 = new CategoryEntity(null, "Insurance");
        CategoryEntity categoryEntity2 = new CategoryEntity(null, "Fun");
        CategoryEntity categoryEntity3 = new CategoryEntity(null, "Work");
        categoryRepository.saveAll(List.of(categoryEntity1, categoryEntity2, categoryEntity3));
        UserEntity userEntity = new UserEntity(null, "Alan", "alan@gmail.com");
        userEntity = userRepository.save(userEntity);

        underTest.saveAll(List.of(
                tx(null, BigDecimal.valueOf(1000), TransactionType.EXPENSE, currentTime, null, userEntity, categoryEntity1),
                tx(null, BigDecimal.valueOf(1500), TransactionType.INCOME, currentTime.minusDays(1), null, userEntity, categoryEntity2),
                tx(null, BigDecimal.valueOf(2500), TransactionType.INCOME, currentTime.plusDays(1), null, userEntity, categoryEntity2),
                tx(null, BigDecimal.valueOf(2500), TransactionType.EXPENSE, currentTime.plusDays(1), null, userEntity, categoryEntity3),
                tx(null, BigDecimal.valueOf(2500), TransactionType.EXPENSE, currentTime.plusDays(1), null, userEntity, categoryEntity1)
        ));

        List<TransactionReportCategoryProjection> projections = underTest.reportAllByCategories(
                userEntity.getId(),
                currentTime.minusDays(5),
                currentTime.plusDays(5)
        );

        assertThat(projections)
                .hasSize(3)
                .extracting(
                        TransactionReportCategoryProjection::getCategoryName,
                        TransactionReportCategoryProjection::getType,
                        TransactionReportCategoryProjection::getTotalAmount
                )
                .containsExactlyInAnyOrder(
                        tuple("Insurance", TransactionType.EXPENSE, BigDecimal.valueOf(3500).setScale(2)),
                        tuple("Fun", TransactionType.INCOME, BigDecimal.valueOf(4000).setScale(2)),
                        tuple("Work", TransactionType.EXPENSE, BigDecimal.valueOf(2500).setScale(2))
                );
    }

    private TransactionEntity tx(Long id, BigDecimal amount, TransactionType type, LocalDateTime time, String description, UserEntity user, CategoryEntity category) {
        return new TransactionEntity(id, amount, type, time, description, user, category);
    }
}