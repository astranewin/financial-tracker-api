package astranewin.dev.financemanagement.transactions;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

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
}
