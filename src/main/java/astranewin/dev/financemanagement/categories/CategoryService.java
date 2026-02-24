package astranewin.dev.financemanagement.categories;

import astranewin.dev.financemanagement.common.exceptions.DuplicateException;
import astranewin.dev.financemanagement.common.exceptions.NotFoundException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;

@Service
public class CategoryService {
    private final CategoryRepository repository;
    private final CategoryMapping mapping;

    public CategoryService(CategoryRepository repository, CategoryMapping mapping) {
        this.repository = repository;
        this.mapping = mapping;
    }

    public Category create(String name) {
        if (repository.existsByName(name)) {
            throw new DuplicateException("Element with provided name is already exists.");
        }

        CategoryEntity categoryEntity = repository.save(
                new CategoryEntity(null, name)
        );

        return mapping.toDomain(categoryEntity);
    }

    public Category update(Long id, String name) {
        CategoryEntity categoryEntity = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Category with provided id is not found."));

        categoryEntity.setName(name);
        categoryEntity = repository.save(categoryEntity);
        return mapping.toDomain(categoryEntity);
    }

    public void delete(Long id) {
        try {
            repository.deleteById(id);
        } catch (EmptyResultDataAccessException e) {
            throw new NotFoundException("Couldn't find category with id = " + id);
        }
    }

    public Category findById(Long id) {
        CategoryEntity categoryEntity = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Category with provided id is not found."));

        return mapping.toDomain(categoryEntity);
    }
}
