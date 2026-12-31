package com.revature.fitness.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.revature.fitness.dto.ExerciseLogRequest;
import com.revature.fitness.dto.ExerciseLogResponse;
import com.revature.fitness.exception.ResourceNotFoundException;
import com.revature.fitness.model.ExerciseLog;
import com.revature.fitness.model.User;
import com.revature.fitness.model.Workout;
import com.revature.fitness.repository.ExerciseLogRepository;
import com.revature.fitness.repository.WorkoutRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ExerciseLogServiceTest {

    private static final Long USER_ID = 1L;

    @Mock
    private ExerciseLogRepository exerciseLogRepository;
    @Mock
    private WorkoutRepository workoutRepository;
    @Mock
    private CurrentUserService currentUserService;
    @InjectMocks
    private ExerciseLogService exerciseLogService;

    private User user;
    private Workout pushDay;
    private Workout legDay;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(USER_ID);
        user.setUsername("alice");

        pushDay = workout(10L, "Push Day");
        legDay = workout(20L, "Leg Day");
    }

    private static Workout workout(Long id, String name) {
        Workout workout = new Workout();
        workout.setId(id);
        workout.setName(name);
        return workout;
    }

    private ExerciseLog exercise(Long id, Workout workout, String name) {
        ExerciseLog exercise = new ExerciseLog();
        exercise.setId(id);
        exercise.setWorkout(workout);
        exercise.setOwner(user);
        exercise.setExerciseName(name);
        exercise.setSets(3);
        exercise.setReps(10);
        exercise.setWeightLbs(new BigDecimal("100.00"));
        return exercise;
    }

    private static ExerciseLogRequest request(String name, BigDecimal weight, Long workoutId) {
        return new ExerciseLogRequest(name, 4, 8, weight, "notes", workoutId);
    }

    // ---------- create ----------

    @Test
    void createSavesExerciseForCurrentUserAndReturnsWorkoutName() {
        when(workoutRepository.findById(10L)).thenReturn(Optional.of(pushDay));
        when(currentUserService.getCurrentUser()).thenReturn(user);
        when(exerciseLogRepository.save(any(ExerciseLog.class))).thenAnswer(inv -> {
            ExerciseLog saved = inv.getArgument(0);
            saved.setId(99L);
            return saved;
        });

        ExerciseLogResponse response =
                exerciseLogService.create(10L, request("  Bench Press ", new BigDecimal("135.50"), null));

        ArgumentCaptor<ExerciseLog> captor = ArgumentCaptor.forClass(ExerciseLog.class);
        verify(exerciseLogRepository).save(captor.capture());
        ExerciseLog saved = captor.getValue();
        assertThat(saved.getOwner()).isSameAs(user);
        assertThat(saved.getWorkout()).isSameAs(pushDay);
        assertThat(saved.getExerciseName()).isEqualTo("Bench Press");

        assertThat(response.id()).isEqualTo(99L);
        assertThat(response.workoutId()).isEqualTo(10L);
        assertThat(response.workoutName()).isEqualTo("Push Day");
        assertThat(response.exerciseName()).isEqualTo("Bench Press");
        assertThat(response.sets()).isEqualTo(4);
        assertThat(response.reps()).isEqualTo(8);
        assertThat(response.weightLbs()).isEqualByComparingTo("135.50");
        assertThat(response.notes()).isEqualTo("notes");
    }

    @Test
    void createAllowsZeroWeightForBodyweightExercises() {
        when(workoutRepository.findById(10L)).thenReturn(Optional.of(pushDay));
        when(currentUserService.getCurrentUser()).thenReturn(user);
        when(exerciseLogRepository.save(any(ExerciseLog.class))).thenAnswer(inv -> inv.getArgument(0));

        ExerciseLogResponse response =
                exerciseLogService.create(10L, request("Push-Ups", new BigDecimal("0.00"), null));

        assertThat(response.weightLbs()).isEqualByComparingTo("0.00");
    }

    @Test
    void createIgnoresWorkoutIdInBodyAndUsesPathWorkout() {
        when(workoutRepository.findById(10L)).thenReturn(Optional.of(pushDay));
        when(currentUserService.getCurrentUser()).thenReturn(user);
        when(exerciseLogRepository.save(any(ExerciseLog.class))).thenAnswer(inv -> inv.getArgument(0));

        ExerciseLogResponse response =
                exerciseLogService.create(10L, request("Squat", new BigDecimal("200"), 20L));

        assertThat(response.workoutId()).isEqualTo(10L);
        verify(workoutRepository, never()).findById(20L);
    }

    @Test
    void createThrowsWhenWorkoutDoesNotExist() {
        when(workoutRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> exerciseLogService.create(404L, request("Squat", BigDecimal.TEN, null)))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Workout");
        verify(exerciseLogRepository, never()).save(any());
    }

    // ---------- read ----------

    @Test
    void getAllForCurrentUserScopesToUserAndMapsResponses() {
        when(currentUserService.getCurrentUserId()).thenReturn(USER_ID);
        when(exerciseLogRepository.findAllByOwnerIdOrderByCreatedAtDesc(USER_ID))
                .thenReturn(List.of(exercise(1L, pushDay, "Bench"), exercise(2L, legDay, "Squat")));

        List<ExerciseLogResponse> result = exerciseLogService.getAllForCurrentUser();

        assertThat(result).extracting(ExerciseLogResponse::exerciseName).containsExactly("Bench", "Squat");
        assertThat(result).extracting(ExerciseLogResponse::workoutName).containsExactly("Push Day", "Leg Day");
        verify(exerciseLogRepository).findAllByOwnerIdOrderByCreatedAtDesc(USER_ID);
    }

    @Test
    void getByWorkoutScopesToWorkoutAndCurrentUser() {
        when(workoutRepository.findById(10L)).thenReturn(Optional.of(pushDay));
        when(currentUserService.getCurrentUserId()).thenReturn(USER_ID);
        when(exerciseLogRepository.findAllByWorkoutIdAndOwnerIdOrderByCreatedAtAsc(10L, USER_ID))
                .thenReturn(List.of(exercise(1L, pushDay, "Bench")));

        List<ExerciseLogResponse> result = exerciseLogService.getByWorkout(10L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).workoutId()).isEqualTo(10L);
        verify(exerciseLogRepository).findAllByWorkoutIdAndOwnerIdOrderByCreatedAtAsc(10L, USER_ID);
    }

    @Test
    void getByWorkoutThrowsWhenWorkoutDoesNotExist() {
        when(workoutRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> exerciseLogService.getByWorkout(404L))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(exerciseLogRepository, never()).findAllByWorkoutIdAndOwnerIdOrderByCreatedAtAsc(any(), any());
    }

    @Test
    void getByIdReturnsExerciseForOwner() {
        when(currentUserService.getCurrentUserId()).thenReturn(USER_ID);
        when(exerciseLogRepository.findByIdAndOwnerId(1L, USER_ID))
                .thenReturn(Optional.of(exercise(1L, pushDay, "Bench")));

        ExerciseLogResponse response = exerciseLogService.getById(1L);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.workoutName()).isEqualTo("Push Day");
    }

    @Test
    void getByIdThrowsWhenMissingOrOwnedBySomeoneElse() {
        // The repository query is owner-scoped, so "someone else's" and "missing" both return empty.
        when(currentUserService.getCurrentUserId()).thenReturn(USER_ID);
        when(exerciseLogRepository.findByIdAndOwnerId(5L, USER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> exerciseLogService.getById(5L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("ExerciseLog");
    }

    // ---------- update ----------

    @Test
    void updateChangesFieldsForOwnerAndKeepsWorkoutWhenNoWorkoutId() {
        ExerciseLog existing = exercise(1L, pushDay, "Bench");
        when(currentUserService.getCurrentUserId()).thenReturn(USER_ID);
        when(exerciseLogRepository.findByIdAndOwnerId(1L, USER_ID)).thenReturn(Optional.of(existing));
        when(exerciseLogRepository.save(existing)).thenReturn(existing);

        ExerciseLogResponse response =
                exerciseLogService.update(1L, request("Incline Bench", new BigDecimal("145.5"), null));

        assertThat(response.exerciseName()).isEqualTo("Incline Bench");
        assertThat(response.sets()).isEqualTo(4);
        assertThat(response.reps()).isEqualTo(8);
        assertThat(response.weightLbs()).isEqualByComparingTo("145.5");
        assertThat(response.notes()).isEqualTo("notes");
        assertThat(response.workoutId()).isEqualTo(10L);
        verify(workoutRepository, never()).findById(any());
    }

    @Test
    void updateDoesNotLookUpWorkoutWhenWorkoutIdIsUnchanged() {
        ExerciseLog existing = exercise(1L, pushDay, "Bench");
        when(currentUserService.getCurrentUserId()).thenReturn(USER_ID);
        when(exerciseLogRepository.findByIdAndOwnerId(1L, USER_ID)).thenReturn(Optional.of(existing));
        when(exerciseLogRepository.save(existing)).thenReturn(existing);

        exerciseLogService.update(1L, request("Bench", BigDecimal.TEN, 10L));

        verify(workoutRepository, never()).findById(any());
    }

    @Test
    void updateMovesExerciseToAnotherWorkout() {
        ExerciseLog existing = exercise(1L, pushDay, "Squat");
        when(currentUserService.getCurrentUserId()).thenReturn(USER_ID);
        when(exerciseLogRepository.findByIdAndOwnerId(1L, USER_ID)).thenReturn(Optional.of(existing));
        when(workoutRepository.findById(20L)).thenReturn(Optional.of(legDay));
        when(exerciseLogRepository.save(existing)).thenReturn(existing);

        ExerciseLogResponse response = exerciseLogService.update(1L, request("Squat", BigDecimal.TEN, 20L));

        assertThat(response.workoutId()).isEqualTo(20L);
        assertThat(response.workoutName()).isEqualTo("Leg Day");
    }

    @Test
    void updateThrowsWhenTargetWorkoutDoesNotExist() {
        ExerciseLog existing = exercise(1L, pushDay, "Squat");
        when(currentUserService.getCurrentUserId()).thenReturn(USER_ID);
        when(exerciseLogRepository.findByIdAndOwnerId(1L, USER_ID)).thenReturn(Optional.of(existing));
        when(workoutRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> exerciseLogService.update(1L, request("Squat", BigDecimal.TEN, 404L)))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Workout");
        verify(exerciseLogRepository, never()).save(any());
        assertThat(existing.getWorkout()).isSameAs(pushDay);
    }

    @Test
    void updateThrowsWhenExerciseBelongsToAnotherUser() {
        when(currentUserService.getCurrentUserId()).thenReturn(USER_ID);
        when(exerciseLogRepository.findByIdAndOwnerId(7L, USER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> exerciseLogService.update(7L, request("Squat", BigDecimal.TEN, null)))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("ExerciseLog");
        verify(exerciseLogRepository, never()).save(any());
    }

    // ---------- delete ----------

    @Test
    void deleteRemovesExerciseForOwner() {
        ExerciseLog existing = exercise(1L, pushDay, "Bench");
        when(currentUserService.getCurrentUserId()).thenReturn(USER_ID);
        when(exerciseLogRepository.findByIdAndOwnerId(1L, USER_ID)).thenReturn(Optional.of(existing));

        exerciseLogService.delete(1L);

        verify(exerciseLogRepository).delete(existing);
    }

    @Test
    void deleteThrowsWhenMissingOrOwnedBySomeoneElse() {
        when(currentUserService.getCurrentUserId()).thenReturn(USER_ID);
        when(exerciseLogRepository.findByIdAndOwnerId(8L, USER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> exerciseLogService.delete(8L))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(exerciseLogRepository, never()).delete(any());
    }
}
