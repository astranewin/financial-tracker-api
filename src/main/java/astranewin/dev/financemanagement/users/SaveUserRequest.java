package astranewin.dev.financemanagement.users;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;

public record SaveUserRequest(
        @Null
        Long id,
        @NotNull
        String username,
        @NotNull
        @Email
        String email
) {
}
