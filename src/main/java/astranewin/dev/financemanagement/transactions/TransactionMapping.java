package astranewin.dev.financemanagement.transactions;

import astranewin.dev.financemanagement.categories.CategoryEntity;
import astranewin.dev.financemanagement.users.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface TransactionMapping {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "time", ignore = true)
    @Mapping(target = "user", source = "userEntity")
    @Mapping(target = "category", source = "categoryEntity")
    TransactionEntity toEntity(CreateTransactionRequest request,
                               CategoryEntity categoryEntity,
                               UserEntity userEntity);

    TransactionResponse toResponse(TransactionEntity transactionEntity);

    void updateEntityFromRequest(UpdateTransactionRequest request,
                                 @MappingTarget TransactionEntity transactionEntity,
                                 CategoryEntity categoryEntity);
}
