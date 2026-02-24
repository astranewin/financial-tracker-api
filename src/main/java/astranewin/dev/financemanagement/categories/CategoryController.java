package astranewin.dev.financemanagement.categories;

import jakarta.validation.constraints.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/categories")
public class CategoryController {
    private static final Logger log = LoggerFactory.getLogger(CategoryController.class);
    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @PostMapping
    public ResponseEntity<Category> createCategory(
            @RequestBody @NotNull SaveCategoryRequest request
    ) {
        log.info("Called createCategory with name={}", request.name());
        Category category = categoryService.create(request.name());
        return ResponseEntity
                .status(HttpStatus.CREATED) // 201
                .body(category);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Category> updateCategory(
            @PathVariable Long id,
            @RequestBody @NotNull SaveCategoryRequest request
    ) {
        Category category = categoryService.update(id, request.name());

        return ResponseEntity
                .status(HttpStatus.OK) // 200
                .body(category);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(
            @PathVariable Long id
    ) {
        log.info("Called deleteCategory with id={}", id);
        categoryService.delete(id);
        return ResponseEntity
                .status(HttpStatus.OK) // 200
                .build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Category> findCategoryById(
            @PathVariable Long id
    ) {
        Category category = categoryService.findById(id);
        return ResponseEntity
                .status(HttpStatus.OK) // 200
                .body(category);
    }
}
