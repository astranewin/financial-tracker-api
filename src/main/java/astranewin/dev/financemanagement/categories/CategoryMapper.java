package astranewin.dev.financemanagement.categories;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CategoryMapper {
    Category toDomain(CategoryEntity categoryEntity);
    CategoryResponse toResponse(CategoryEntity categoryEntity);

}
