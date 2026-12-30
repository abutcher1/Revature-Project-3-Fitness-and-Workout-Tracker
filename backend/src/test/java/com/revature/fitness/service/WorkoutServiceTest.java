package com.revature.fitness.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.revature.fitness.dto.WorkoutRequest;
import com.revature.fitness.dto.WorkoutResponse;
import com.revature.fitness.exception.ResourceNotFoundException;
import com.revature.fitness.model.Workout;
import com.revature.fitness.repository.WorkoutRepository;

@ExtendWith(MockitoExtension.class)
class WorkoutServiceTest {

    private static final LocalDate DATE = LocalDate.of(2026, 1, 15);

    private static final WorkoutRequest REQUEST = new WorkoutRequest(
            "Bench Press", "Upper body", 45, DATE, 3, 10, new BigDecimal("135.50"));

    @Mock
    private WorkoutRepository workoutRepository;

    @InjectMocks
    private WorkoutService workoutService;

    @Test
    void saveWorkoutPersistsRequestAndReturnsGeneratedId() {
        // Mimic the database assigning an id to a new entity
        when(workoutRepository.save(any(Workout.class))).thenAnswer(invocation -> {
            Workout saved = invocation.getArgument(0);
            assertThat(saved.getId()).isNull();
            saved.setId(1L);
            return saved;
        });

        WorkoutResponse response = workoutService.saveWorkout(REQUEST);

        assertThat(response).isEqualTo(new WorkoutResponse(
                1L, "Bench Press", "Upper body", 45, DATE, 3, 10, new BigDecimal("135.50")));
    }

    @Test
    void updateWorkoutOverwritesExistingWorkout() {
        Workout existing = workout(1L, "Old name");
        when(workoutRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(workoutRepository.save(existing)).thenReturn(existing);

        WorkoutResponse response = workoutService.updateWorkout(1L, REQUEST);

        assertThat(response).isEqualTo(new WorkoutResponse(
                1L, "Bench Press", "Upper body", 45, DATE, 3, 10, new BigDecimal("135.50")));
        verify(workoutRepository).save(existing);
    }

    @Test
    void updateWorkoutClearsOptionalFieldsMissingFromRequest() {
        Workout existing = workout(1L, "Bench Press");
        existing.setDescription("Upper body");
        existing.setSets(3);
        existing.setReps(10);
        existing.setWeightLbs(new BigDecimal("135.50"));
        when(workoutRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(workoutRepository.save(existing)).thenReturn(existing);

        WorkoutResponse response = workoutService.updateWorkout(
                1L, new WorkoutRequest("Run", null, 20, DATE, null, null, null));

        assertThat(response).isEqualTo(new WorkoutResponse(1L, "Run", null, 20, DATE, null, null, null));
    }

    @Test
    void updateWorkoutThrowsWhenNotFound() {
        when(workoutRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> workoutService.updateWorkout(99L, REQUEST))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Workout not found: 99");
        verify(workoutRepository, never()).save(any());
    }

    @Test
    void getWorkoutByIdReturnsWorkout() {
        when(workoutRepository.findById(1L)).thenReturn(Optional.of(workout(1L, "Run")));

        assertThat(workoutService.getWorkoutById(1L))
                .isEqualTo(new WorkoutResponse(1L, "Run", null, 30, DATE, null, null, null));
    }

    @Test
    void getWorkoutByIdThrowsWhenNotFound() {
        when(workoutRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> workoutService.getWorkoutById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Workout not found: 99");
    }

    @Test
    void getAllWorkoutsReturnsEveryWorkout() {
        when(workoutRepository.findAll()).thenReturn(List.of(workout(1L, "Run"), workout(2L, "Swim")));

        assertThat(workoutService.getAllWorkouts())
                .extracting(WorkoutResponse::id, WorkoutResponse::name)
                .containsExactly(
                        tuple(1L, "Run"),
                        tuple(2L, "Swim"));
    }

    @Test
    void getAllWorkoutsReturnsEmptyListWhenNoneExist() {
        when(workoutRepository.findAll()).thenReturn(List.of());

        assertThat(workoutService.getAllWorkouts()).isEmpty();
    }

    @Test
    void deleteWorkoutDeletesExistingWorkout() {
        Workout existing = workout(1L, "Run");
        when(workoutRepository.findById(1L)).thenReturn(Optional.of(existing));

        workoutService.deleteWorkout(1L);

        verify(workoutRepository).delete(existing);
    }

    @Test
    void deleteWorkoutThrowsWhenNotFound() {
        when(workoutRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> workoutService.deleteWorkout(99L))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(workoutRepository, never()).delete(any());
    }

    private static Workout workout(Long id, String name) {
        Workout workout = new Workout();
        workout.setId(id);
        workout.setName(name);
        workout.setDurationMinutes(30);
        workout.setWorkoutDate(DATE);
        return workout;
    }
}
