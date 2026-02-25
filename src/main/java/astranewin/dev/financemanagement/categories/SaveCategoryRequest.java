package astranewin.dev.financemanagement.categories;

import jakarta.validation.constraints.NotNull;

public record SaveCategoryRequest(
        @NotNull
        String name
) {
}
