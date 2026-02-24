package astranewin.dev.financemanagement.categories;

import org.springframework.stereotype.Component;

@Component
public class CategoryMapping {
    public Category toDomain(CategoryEntity categoryEntity) {
        return new Category(categoryEntity.getId(), categoryEntity.getName());
    }
}
