package astranewin.dev.financemanagement.users;

import astranewin.dev.financemanagement.common.exceptions.DuplicateException;
import astranewin.dev.financemanagement.common.exceptions.NotFoundException;
import astranewin.dev.financemanagement.transactions.TransactionRepository;
import jakarta.transaction.Transactional;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository repository;
    private final TransactionRepository transactionRepository;
    private final UserMapping mapping;

    public UserService(UserRepository repository, TransactionRepository transactionRepository, UserMapping mapping) {
        this.repository = repository;
        this.transactionRepository = transactionRepository;
        this.mapping = mapping;
    }

    @Transactional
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

    @Transactional
    public void delete(Long id) {
        try {
            transactionRepository.deleteAllByUser_Id(id);
            repository.deleteById(id);
        } catch (EmptyResultDataAccessException e) {
            throw new NotFoundException("Couldn't find user with id = " + id);
        }
    }

    @Transactional
    public UpdateUserResponse update(Long id, SaveUserRequest saveUserRequest) {
        UserEntity userEntity = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Couldn't find user with id = " + id));

        userEntity.setUsername(saveUserRequest.username());
        userEntity.setEmail(saveUserRequest.email());

        return new UpdateUserResponse(id, userEntity.getUsername(), userEntity.getEmail());
    }
}
