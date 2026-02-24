package astranewin.dev.financemanagement.users;

public record UpdateUserResponse(
        Long id,
        String username,
        String email
) {
}
