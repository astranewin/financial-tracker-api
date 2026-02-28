package astranewin.dev.financemanagement.users;

import astranewin.dev.financemanagement.common.exceptions.DuplicateException;
import astranewin.dev.financemanagement.common.exceptions.NotFoundException;
import astranewin.dev.financemanagement.transactions.TransactionRepository;
import jakarta.transaction.Transactional;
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
        if (repository.existsByEmail(request.email()) ||
            repository.existsByUsername(request.username())
        ){
            throw new DuplicateException("User with this email or username already exists");
        }

        UserEntity userEntity = repository.save(mapping.toEntity(request));
        return mapping.toUpdateResponse(userEntity.getId(), userEntity.getUsername(), userEntity.getEmail());
    }

    public UserResponse findById(Long id) {
        UserEntity userEntity = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Couldn't find user with id = " + id));

        return mapping.toResponse(userEntity);
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id))
            throw new NotFoundException("Couldn't find user with id = " + id);

        transactionRepository.deleteAllByUser_Id(id);
        repository.deleteById(id);
    }

    @Transactional
    public UpdateUserResponse update(Long id, SaveUserRequest request) {
        UserEntity userEntity = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Couldn't find user with id = " + id));

        mapping.updateEntityFromRequest(request, userEntity);
        return new UpdateUserResponse(userEntity.getId(), userEntity.getUsername(), userEntity.getEmail());
    }
}
