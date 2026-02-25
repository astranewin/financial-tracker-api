package astranewin.dev.financemanagement.categories;

import astranewin.dev.financemanagement.common.exceptions.DuplicateException;
import astranewin.dev.financemanagement.common.exceptions.NotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;

@Service
public class CategoryService {
    private final CategoryRepository repository;
    private final CategoryMapper mapper;

    public CategoryService(CategoryRepository repository, CategoryMapper mapping) {
        this.repository = repository;
        this.mapper = mapping;
    }

    @Transactional
    public CategoryResponse create(String name) {
        if (repository.existsByName(name)) {
            throw new DuplicateException("Element with provided name is already exists.");
        }

        CategoryEntity categoryEntity = repository.save(
                new CategoryEntity(null, name)
        );

        return mapper.toResponse(categoryEntity);
    }

    @Transactional
    public CategoryResponse update(Long id, String name) {
        CategoryEntity categoryEntity = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Category with provided id is not found."));

        categoryEntity.setName(name);
        return mapper.toResponse(categoryEntity);
    }

    @Transactional
    public void delete(Long id) {
        try {
            repository.deleteById(id);
        } catch (EmptyResultDataAccessException e) {
            throw new NotFoundException("Couldn't find category with id = " + id);
        }
    }

    public CategoryResponse findById(Long id) {
        CategoryEntity categoryEntity = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Category with provided id is not found."));

        return mapper.toResponse(categoryEntity);
    }
}
