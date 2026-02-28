package astranewin.dev.financemanagement.users;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

public record SaveUserRequest(
        @NotNull
        String username,
        @NotNull
        @Email
        String email
) {
}
