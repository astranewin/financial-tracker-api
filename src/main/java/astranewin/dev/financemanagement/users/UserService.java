package astranewin.dev.financemanagement.users;

import astranewin.dev.financemanagement.common.exceptions.DuplicateException;
import astranewin.dev.financemanagement.common.exceptions.NotFoundException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository repository;
    private final UserMapping mapping;

    public UserService(UserRepository repository, UserMapping mapping) {
        this.repository = repository;
        this.mapping = mapping;
    }

    public UpdateUserResponse create(SaveUserRequest request) {
        if (repository.existsByEmail(request.email()) || repository.existsByUsername(request.username())){
            throw new DuplicateException("User with this email or username already exists");
        }
        User domainUser = new User(
                null,
                request.username(),
                request.email()
        );

        UserEntity userEntity = repository.save(
                mapping.toEntity(domainUser)
        );

        return new UpdateUserResponse(
                userEntity.getId(),
                userEntity.getUsername(),
                userEntity.getEmail()
        );
    }

    public UserResponse findById(Long id) {
        UserEntity userEntity = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Couldn't find user with id = " + id));

        User domain = mapping.toDomain(userEntity);
        return mapping.toResponse(domain);
    }

    public void delete(Long id) {
        try {
            repository.deleteById(id);
        } catch (EmptyResultDataAccessException e) {
            throw new NotFoundException("Couldn't find user with id = " + id);
        }
    }

    public UpdateUserResponse update(Long id, SaveUserRequest saveUserRequest) {
        UserEntity userEntity = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Couldn't find user with id = " + id));

        userEntity.setUsername(saveUserRequest.username());
        userEntity.setEmail(saveUserRequest.email());
        UserEntity updatedEntity = repository.save(userEntity);

        return new UpdateUserResponse(id, updatedEntity.getUsername(), updatedEntity.getEmail());
    }
}
