package astranewin.dev.financemanagement.categories;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/categories")
public class CategoryController {
    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @PostMapping
    public ResponseEntity<CategoryResponse> createCategory(
            @RequestBody @Valid SaveCategoryRequest request
    ) {
        CategoryResponse category = categoryService.create(request.name());
        return ResponseEntity
                .status(HttpStatus.CREATED) // 201
                .body(category);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponse> updateCategory(
            @PathVariable Long id,
            @RequestBody @Valid SaveCategoryRequest request
    ) {
        CategoryResponse category = categoryService.update(id, request.name());

        return ResponseEntity
                .status(HttpStatus.OK) // 200
                .body(category);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(
            @PathVariable Long id
    ) {
        categoryService.delete(id);
        return ResponseEntity
                .status(HttpStatus.OK) // 200
                .build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponse> findCategoryById(
            @PathVariable Long id
    ) {
        CategoryResponse category = categoryService.findById(id);
        return ResponseEntity
                .status(HttpStatus.OK) // 200
                .body(category);
    }
}
