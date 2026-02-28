package astranewin.dev.financemanagement.categories;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class CategoryRepositoryTest {
    @Autowired
    private CategoryRepository underTest;

    @AfterEach
    void tearDown() {
        underTest.deleteAll();
    }

    @Test
    void returnTrueIfUserWithNameExists() {
        String name = "Insurance";

        CategoryEntity entity = new CategoryEntity(null, "Insurance");
        underTest.save(entity);

        boolean exists = underTest.existsByName(name);

        assertThat(exists).isTrue();
    }

    @Test
    void returnFalseIfUserWithNameDoesNotExists() {
        String name = "Insurance";

        boolean exists = underTest.existsByName(name);

        assertThat(exists).isFalse();
    }
}