package astranewin.dev.financemanagement.transactions;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface TransactionRepository extends JpaRepository<TransactionEntity, Long>, JpaSpecificationExecutor<TransactionEntity> {
    void deleteAllByUser_Id(Long userId);

    @EntityGraph(attributePaths = {"category", "user"})
    Page<TransactionEntity> findAll(Specification<TransactionEntity> spec, Pageable pageable);

    @Query("""
        select t.type as type, sum(t.amount) as totalAmount from TransactionEntity t
        where t.user.id = :userId
        and t.time between :fromDate and :toDate
        group by t.type
    """)
    List<TransactionReportProjection> reportAll(
            @Param("userId") Long userId,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate
    );

    @Query("""
        select t.category.name as categoryName, t.type as type, sum(t.amount) as totalAmount
        from TransactionEntity t
        where t.user.id = :userId
        and t.time between :fromDate and :toDate
        group by t.category.name, t.type
    """)
    List<TransactionReportCategoryProjection> reportAllByCategories(
            @Param("userId") Long userId,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate
    );

    List<TransactionEntity> findAllByUserId(Long user_id);
}
