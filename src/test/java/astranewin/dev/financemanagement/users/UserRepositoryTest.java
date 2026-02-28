package astranewin.dev.financemanagement.users;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository underTest;

    @AfterEach
    void tearDown() {
        underTest.deleteAll();
    }

    @Test
    void itShouldCheckIfUserExistsByEmail() {
        String email = "alan@gmail.com";
        UserEntity userEntity = new UserEntity(
                null,
                "Alan",
                email
        );
        underTest.save(userEntity);

        boolean expected = underTest.existsByEmail(email);

        assertThat(expected).isTrue();
    }

    @Test
    void itShouldCheckIfUserDoesNotExistsByEmail() {
        String email = "alan@gmail.com";

        boolean expected = underTest.existsByEmail(email);

        assertThat(expected).isFalse();
    }

    @Test
    void shouldCheckIfUserExistsByUsername() {
        String username = "Alan";
        UserEntity userEntity = new UserEntity(
                null,
                username,
                "alan@gmail.com"
        );

        underTest.save(userEntity);

        boolean exists = underTest.existsByUsername(username);

        assertThat(exists).isTrue();
    }

    @Test
    void shouldCheckIfUserDoesNotExistsByUsername() {
        String username = "Alan";

        boolean exists = underTest.existsByUsername(username);

        assertThat(exists).isFalse();
    }
}