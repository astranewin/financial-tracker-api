package astranewin.dev.financemanagement.categories;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/categories")
public class CategoryController {
    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse createCategory(
            @RequestBody @Valid SaveCategoryRequest request
    ) {
        return categoryService.create(request.name());
    }

    @PutMapping("/{id}")
    public CategoryResponse updateCategory(
            @PathVariable Long id,
            @RequestBody @Valid SaveCategoryRequest request
    ) {
        return categoryService.update(id, request.name());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCategory(
            @PathVariable Long id
    ) {
        categoryService.delete(id);
    }

    @GetMapping("/{id}")
    public CategoryResponse findCategoryById(
            @PathVariable Long id
    ) {
        return categoryService.findById(id);
    }
}
