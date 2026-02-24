package astranewin.dev.financemanagement.users;

import org.springframework.stereotype.Controller;

@Controller
public class UserMapping {
    public UserEntity toEntity(User user) {
        return new UserEntity(user.id(), user.username(), user.email());
    }

    public User toDomain(UserEntity userEntity) {
        return new User(userEntity.getId(), userEntity.getUsername(), userEntity.getEmail());
    }

    public UserResponse toResponse(User user) {
        return new UserResponse(user.id(), user.username());
    }

    public UpdateUserResponse toUpdateResponse(Long id, User domain) {
        return new UpdateUserResponse(id, domain.username(), domain.email());
    }
}
