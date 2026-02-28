package astranewin.dev.financemanagement.transactions;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface TransactionRepository extends JpaRepository<TransactionEntity, Long>, JpaSpecificationExecutor<TransactionEntity> {
    @Modifying
    @Query("""
        delete from TransactionEntity t
        where t.user.id = :userId
    """)
    void deleteAllByUser_Id(@Param("userId") Long userId);

    @Override
    @EntityGraph(attributePaths = {"category", "user"})
    Page<TransactionEntity> findAll(Specification<TransactionEntity> spec, Pageable pageable);

    @Query("""
        select t.type as type, sum(t.amount) as totalAmount from TransactionEntity t
        where t.user.id = :userId
        and t.time >= :fromDate
        and t.time <= :toDate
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
        and t.time >= :fromDate
        and t.time <= :toDate
        group by t.category.name, t.type
    """)
    List<TransactionReportCategoryProjection> reportAllByCategories(
            @Param("userId") Long userId,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate
    );

    List<TransactionEntity> findAllByUser_Id(Long user_id);
}
