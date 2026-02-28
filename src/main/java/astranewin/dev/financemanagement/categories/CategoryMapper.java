package astranewin.dev.financemanagement.categories;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CategoryMapper {
    CategoryResponse toResponse(CategoryEntity categoryEntity);
}
