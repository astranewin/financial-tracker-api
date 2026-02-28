package astranewin.dev.financemanagement.categories;

import astranewin.dev.financemanagement.common.exceptions.DuplicateException;
import astranewin.dev.financemanagement.common.exceptions.NotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.EmptyResultDataAccessException;

import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {
    @Mock private CategoryRepository categoryRepository;
    @Mock private CategoryMapper mapper;
    @Mock private CategoryService underTest;

    @BeforeEach
    void setUp() {
        mapper = mock(CategoryMapper.class);
        underTest = new CategoryService(categoryRepository, mapper);
    }

    @Test
    void shouldCreateCategoryAndReturn() {
        String name = "Insurance";

        CategoryEntity entity = new CategoryEntity(1L, "Insurance");
        CategoryResponse response = new CategoryResponse(1L, "Insurance");

        when(mapper.toResponse(entity)).thenReturn(response);
        when(categoryRepository.save(any(CategoryEntity.class))).thenReturn(entity);

        when(categoryRepository.existsByName(name)).thenReturn(false);

        CategoryResponse result = underTest.create(name);

        verify(categoryRepository).save(any(CategoryEntity.class));
        verify(categoryRepository).existsByName(name);
        verify(mapper).toResponse(entity);

        assertThat(result).isEqualTo(response);
    }

    @Test
    void shouldNotCreateCategoryIfExistsByName() {
        String name = "Insurance";

        when(categoryRepository.existsByName(name)).thenReturn(true);

        assertThatThrownBy(() -> underTest.create(name))
                .isInstanceOf(DuplicateException.class);

        verify(categoryRepository, never()).save(any());
    }

    @Test
    void shouldChangeNameOfCategoryAndReturn() {
        Long id = 1L;
        String newName = "Fun";
        CategoryResponse response = new CategoryResponse(1L, "Fun");
        CategoryEntity entity = new CategoryEntity(1L, "Insurance");

        when(mapper.toResponse(any())).thenReturn(response);
        when(categoryRepository.findById(id)).thenReturn(Optional.of(entity));

        CategoryResponse result = underTest.update(id, newName);

        assertThat(result).isEqualTo(response);
    }

    @Test
    void shouldNotChangeNameOfCategoryIfDoesNotExist() {
        Long id = 1L;
        String newName = "Fun";

        when(categoryRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> underTest.update(id, newName))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void shouldCallDeleteById() {
        Long id = 1L;

        when(categoryRepository.existsById(id)).thenReturn(true);
        underTest.delete(id);

        verify(categoryRepository).deleteById(id);
    }

    @Test
    void shouldThrowWhenCategoryNotFoundToDelete() {
        Long id = 1L;

        when(categoryRepository.existsById(id)).thenReturn(false);

        assertThatThrownBy(() -> underTest.delete(id))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void shouldReturnCategoryById() {
        Long id = 1L;
        CategoryEntity entity = new CategoryEntity(1L, "Insurance");
        CategoryResponse response = new CategoryResponse(1L, "Insurance");

        when(mapper.toResponse(any())).thenReturn(response);
        when(categoryRepository.findById(id)).thenReturn(Optional.of(entity));

        CategoryResponse byId = underTest.findById(id);

        ArgumentCaptor<Long> longArgumentCaptor =
                ArgumentCaptor.forClass(Long.class);

        verify(categoryRepository).findById(longArgumentCaptor.capture());

        Long captureId = longArgumentCaptor.getValue();

        assertThat(captureId).isEqualTo(id);
        assertThat(byId.id()).isEqualTo(id);
    }

    @Test
    void shouldNotReturnCategoryByIdIfDoesNotExist() {
        Long id = 1L;

        when(categoryRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> underTest.findById(id))
                .isInstanceOf(NotFoundException.class);

        verify(mapper, never()).toResponse(any(CategoryEntity.class));
    }
}