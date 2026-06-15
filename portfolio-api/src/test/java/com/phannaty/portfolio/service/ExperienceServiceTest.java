package com.phannaty.portfolio.service;

import com.phannaty.portfolio.model.Experience;
import com.phannaty.portfolio.repository.ExperienceRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Pure unit test — no Spring context, no H2, just fast Mockito.
 *
 * Laravel analogy (PHPUnit + Mockery):
 *   $repo = Mockery::mock(ExperienceRepository::class);
 *   $repo->shouldReceive('findAll')->andReturn([...]);
 *   $service = new ExperienceService($repo);
 *
 * @ExtendWith(MockitoExtension.class) → enables @Mock / @InjectMocks — no need to call MockitoAnnotations.openMocks()
 * @Mock                               → creates a fake repository (like Mockery::mock())
 * @InjectMocks                        → creates ExperienceService and injects the mocked repo
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Experience Service")
class ExperienceServiceTest {

    @Mock
    private ExperienceRepository experienceRepository;

    @InjectMocks
    private ExperienceService experienceService;

    // ─── getAll() ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("getAll() → returns ordered list from repository")
    void getAll_returnsOrderedList() {
        // Arrange: tell the mock what to return
        // Laravel: $repo->shouldReceive('findAll')->andReturn([...])
        List<Experience> fakeList = List.of(
            Experience.builder().id(1L).company("HH Bank").role("Manager").sortOrder(1).build(),
            Experience.builder().id(2L).company("MW Group").role("Developer").sortOrder(2).build()
        );
        when(experienceRepository.findAllByOrderBySortOrderAsc()).thenReturn(fakeList);

        // Act
        List<Experience> result = experienceService.getAll();

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getCompany()).isEqualTo("HH Bank");
        assertThat(result.get(1).getCompany()).isEqualTo("MW Group");

        // Verify the repository method was actually called
        // Laravel: $repo->shouldHaveReceived('findAll')->once()
        verify(experienceRepository, times(1)).findAllByOrderBySortOrderAsc();
    }

    // ─── getById() ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("getById() → returns experience when found")
    void getById_whenFound_returnsExperience() {
        Experience fake = Experience.builder()
            .id(1L).company("HH Bank").role("Manager").build();

        // Mock: findById(1L) → returns Optional containing the fake experience
        when(experienceRepository.findById(1L)).thenReturn(Optional.of(fake));

        Experience result = experienceService.getById(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getCompany()).isEqualTo("HH Bank");
    }

    @Test
    @DisplayName("getById() → throws 404 ResponseStatusException when not found")
    void getById_whenNotFound_throwsNotFound() {
        // Mock: findById(999L) → returns empty Optional (like null in Laravel)
        when(experienceRepository.findById(999L)).thenReturn(Optional.empty());

        // assertThatThrownBy = expect an exception to be thrown
        // Laravel: $this->expectException(ModelNotFoundException::class)
        assertThatThrownBy(() -> experienceService.getById(999L))
            .isInstanceOf(ResponseStatusException.class)
            .hasMessageContaining("Experience not found");
    }

    // ─── create() ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("create() → saves and returns the new experience")
    void create_savesAndReturnsExperience() {
        Experience input = Experience.builder()
            .company("New Company").role("Dev").sortOrder(3).build();

        Experience saved = Experience.builder()
            .id(10L).company("New Company").role("Dev").sortOrder(3).build();

        // Mock: save(input) → returns saved (with assigned ID)
        when(experienceRepository.save(input)).thenReturn(saved);

        Experience result = experienceService.create(input);

        assertThat(result.getId()).isEqualTo(10L);
        assertThat(result.getCompany()).isEqualTo("New Company");
        verify(experienceRepository).save(input);
    }

    // ─── update() ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("update() → updates fields and saves")
    void update_modifiesFieldsAndSaves() {
        Experience existing = Experience.builder()
            .id(1L).company("Old Co").role("Old Role").sortOrder(1).build();

        Experience updateRequest = Experience.builder()
            .company("New Co").role("New Role").sortOrder(2).current(true)
            .responsibilities(List.of("New task")).build();

        Experience afterSave = Experience.builder()
            .id(1L).company("New Co").role("New Role").sortOrder(2).build();

        when(experienceRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(experienceRepository.save(any(Experience.class))).thenReturn(afterSave);

        Experience result = experienceService.update(1L, updateRequest);

        assertThat(result.getCompany()).isEqualTo("New Co");
        assertThat(result.getRole()).isEqualTo("New Role");
        verify(experienceRepository).save(any(Experience.class));
    }

    // ─── delete() ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("delete() → calls repository.delete when experience exists")
    void delete_whenFound_callsRepositoryDelete() {
        Experience fake = Experience.builder().id(1L).company("HH Bank").build();
        when(experienceRepository.findById(1L)).thenReturn(Optional.of(fake));

        // doNothing is the default for void mocks, but being explicit here for clarity
        doNothing().when(experienceRepository).delete(fake);

        experienceService.delete(1L);

        // Verify delete was called with the correct object
        verify(experienceRepository).delete(fake);
    }

    @Test
    @DisplayName("delete() → throws 404 when experience does not exist")
    void delete_whenNotFound_throwsNotFound() {
        when(experienceRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> experienceService.delete(999L))
            .isInstanceOf(ResponseStatusException.class)
            .hasMessageContaining("Experience not found");

        // Verify delete was NEVER called (because the experience wasn't found)
        verify(experienceRepository, never()).delete(any());
    }
}
