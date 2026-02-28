package astranewin.dev.financemanagement.users;

import astranewin.dev.financemanagement.common.exceptions.DuplicateException;
import astranewin.dev.financemanagement.common.exceptions.NotFoundException;
import astranewin.dev.financemanagement.transactions.TransactionMapping;
import astranewin.dev.financemanagement.transactions.TransactionRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.EmptyResultDataAccessException;

import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock private UserRepository userRepository;
    @Mock private TransactionRepository transactionRepository;
    @Mock private UserMapping mapping;

    private UserService underTest;

    @BeforeEach
    void setUp() {
        mapping = mock(UserMapping.class);
        underTest = new UserService(userRepository, transactionRepository, mapping);
    }

    @Test
    void shouldCreateUserAndReturn() {
        SaveUserRequest request = new SaveUserRequest(
            "alan",
            "alan@gmail.com"
        );

        UserEntity entity = new UserEntity(1L, "alan", "alan@gmail.com");
        UpdateUserResponse userResponse = new UpdateUserResponse(1L, request.username(), request.email());

        when(userRepository.existsByEmail(any())).thenReturn(false);
        when(userRepository.existsByUsername(any())).thenReturn(false);

        when(mapping.toUpdateResponse(any(Long.class), any(String.class), any(String.class)))
                .thenReturn(userResponse);
        when(mapping.toEntity(any(SaveUserRequest.class)))
                .thenReturn(entity);
        when(userRepository.save(any(UserEntity.class))).thenReturn(entity);

        UpdateUserResponse response = underTest.create(request);

        assertThat(response).isNotNull();
        assertThat(response.username()).isEqualTo(request.username());
        assertThat(response.email()).isEqualTo(request.email());
    }

    @Test
    void shouldCheckIfUsernameDoesExists() {
        String username = "alan";
        SaveUserRequest request = new SaveUserRequest(
                username,
                "alan@gmai.com"
        );

        when(userRepository.existsByUsername(username)).thenReturn(true);

        assertThatThrownBy(() -> underTest.create(request))
                .isInstanceOf(DuplicateException.class);

        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldCheckIfUsernameDoesNotAlreadyExists() {
        String email = "alan@gmai.com";
        SaveUserRequest request = new SaveUserRequest(
                "alan",
                email
        );

        when(userRepository.existsByEmail(email)).thenReturn(true);

        assertThatThrownBy(() -> underTest.create(request))
                .isInstanceOf(DuplicateException.class);

        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldReturnUserWithId() {
        Long id = 1L;
        UserEntity entity = new UserEntity(1L, "alan", "alan@gmail.com");
        UserResponse response = new UserResponse(1L, "alan");

        when(userRepository.findById(id)).thenReturn(Optional.of(entity));
        when(mapping.toResponse(entity)).thenReturn(response);

        UserResponse byId = underTest.findById(id);

        ArgumentCaptor<Long> idArgumentCaptor =
                ArgumentCaptor.forClass(Long.class);

        verify(userRepository)
                .findById(idArgumentCaptor.capture());

        Long capturedId = idArgumentCaptor.getValue();

        assertThat(capturedId).isEqualTo(id);
        assertThat(byId.id()).isEqualTo(id);
        assertThat(byId).isEqualTo(response);
    }

    @Test
    void shouldThrowWhenUserNotFound() {
        Long id = 1L;

        when(userRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> underTest.findById(id))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void shouldCallDeleteById() {
        Long id = 1L;

        when(userRepository.existsById(id)).thenReturn(true);
        underTest.delete(id);

        verify(userRepository).deleteById(id);
        verify(transactionRepository).deleteAllByUser_Id(id);
    }

    @Test
    void shouldThrowWhenUserNotFoundToDelete() {
        Long id = 1L;

        when(userRepository.existsById(id)).thenReturn(false);

        assertThatThrownBy(() -> underTest.delete(id))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Couldn't find user with id = " + id);
    }

    @Test
    void shouldReturnUpdatedUser() {
        Long id = 1L;
        String username = "alan";
        String email = "alan@gmail.com";
        SaveUserRequest request = new SaveUserRequest(username, email);

        UserEntity entity = new UserEntity(
                1L,
                "heyio",
                "heyio@gmail.com"
        );

        when(userRepository.findById(id)).thenReturn(Optional.of(entity));

        doAnswer(invocation -> {
            SaveUserRequest req = invocation.getArgument(0);
            UserEntity ent = invocation.getArgument(1);
            ent.setEmail(req.email());
            ent.setUsername(req.username());
            return null;
        }).when(mapping).updateEntityFromRequest(any(SaveUserRequest.class), any(UserEntity.class));

        UpdateUserResponse result = underTest.update(id, request);

        verify(userRepository).findById(id);

        assertThat(result.id()).isEqualTo(id);
        assertThat(result.username()).isEqualTo(username);
        assertThat(result.email()).isEqualTo(email);
    }

    @Test
    void shouldThrowWhenUserNotFoundToUpdate() {
        Long id = 1L;
        SaveUserRequest request = new SaveUserRequest("alan", "alan@gmail.com");

        when(userRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> underTest.update(id, request))
                .isInstanceOf(NotFoundException.class);
    }
}