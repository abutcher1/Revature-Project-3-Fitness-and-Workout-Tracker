package com.revature.fitness.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.revature.fitness.model.ExerciseLog;
import com.revature.fitness.model.User;
import com.revature.fitness.model.Workout;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

/** Persistence checks against the H2 test database. Each test rolls back. */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ExerciseLogRepositoryTest {

    @Autowired
    private ExerciseLogRepository exerciseLogRepository;
    @Autowired
    private WorkoutRepository workoutRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private EntityManager entityManager;

    private User alice;
    private User bob;
    private Workout workout;

    @BeforeEach
    void setUp() {
        alice = saveUser("repo-alice");
        bob = saveUser("repo-bob");

        workout = new Workout();
        workout.setName("Push Day");
        workout.setDurationMinutes(60);
        workout.setWorkoutDate(LocalDate.of(2026, 12, 31));
        workout = workoutRepository.save(workout);
    }

    private User saveUser(String username) {
        User user = new User();
        user.setUsername(username);
        user.setEmail(username + "@example.com");
        user.setPasswordHash("hash");
        return userRepository.save(user);
    }

    private ExerciseLog saveExercise(User owner, Workout forWorkout, String name, String weight) {
        ExerciseLog exercise = new ExerciseLog();
        exercise.setOwner(owner);
        exercise.setWorkout(forWorkout);
        exercise.setExerciseName(name);
        exercise.setSets(3);
        exercise.setReps(10);
        exercise.setWeightLbs(new BigDecimal(weight));
        return exerciseLogRepository.saveAndFlush(exercise);
    }

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void exerciseLogTableAndDecimalColumnAreCreated() {
        Number tables = (Number) entityManager.createNativeQuery(
                "select count(*) from information_schema.tables where lower(table_name) = 'exercise_log'")
                .getSingleResult();
        assertThat(tables.intValue()).isEqualTo(1);

        Object[] weightColumn = (Object[]) entityManager.createNativeQuery(
                "select numeric_precision, numeric_scale from information_schema.columns "
                        + "where lower(table_name) = 'exercise_log' and lower(column_name) = 'weight_lbs'")
                .getSingleResult();
        assertThat(((Number) weightColumn[0]).intValue()).isEqualTo(6);
        assertThat(((Number) weightColumn[1]).intValue()).isEqualTo(2);
    }

    @Test
    void decimalWeightAndZeroWeightArePersistedExactly() {
        Long heavyId = saveExercise(alice, workout, "Bench", "135.25").getId();
        Long bodyweightId = saveExercise(alice, workout, "Push-Ups", "0.00").getId();
        flushAndClear();

        assertThat(exerciseLogRepository.findById(heavyId).orElseThrow().getWeightLbs())
                .isEqualByComparingTo("135.25");
        assertThat(exerciseLogRepository.findById(bodyweightId).orElseThrow().getWeightLbs())
                .isEqualByComparingTo("0.00");
    }

    @Test
    void createdAtIsSetAutomatically() {
        ExerciseLog saved = saveExercise(alice, workout, "Bench", "100");

        assertThat(saved.getCreatedAt()).isNotNull();
    }

    @Test
    void ownerScopedQueriesNeverReturnAnotherUsersRows() {
        ExerciseLog mine = saveExercise(alice, workout, "Mine", "100");
        saveExercise(bob, workout, "Theirs", "100");
        flushAndClear();

        List<ExerciseLog> aliceAll = exerciseLogRepository.findAllByOwnerIdOrderByCreatedAtDesc(alice.getId());
        List<ExerciseLog> aliceInWorkout = exerciseLogRepository
                .findAllByWorkoutIdAndOwnerIdOrderByCreatedAtAsc(workout.getId(), alice.getId());

        assertThat(aliceAll).extracting(ExerciseLog::getExerciseName).containsExactly("Mine");
        assertThat(aliceInWorkout).extracting(ExerciseLog::getExerciseName).containsExactly("Mine");
        assertThat(exerciseLogRepository.findByIdAndOwnerId(mine.getId(), alice.getId())).isPresent();
        assertThat(exerciseLogRepository.findByIdAndOwnerId(mine.getId(), bob.getId())).isEmpty();
    }

    @Test
    void deletingAWorkoutCascadesToItsExerciseLogs() {
        Long exerciseId = saveExercise(alice, workout, "Bench", "100").getId();
        flushAndClear();

        // Delete the workout row directly; the database's ON DELETE CASCADE must remove the child.
        entityManager.createQuery("delete from Workout w where w.id = :id")
                .setParameter("id", workout.getId())
                .executeUpdate();
        flushAndClear();

        assertThat(workoutRepository.findById(workout.getId())).isEmpty();
        assertThat(exerciseLogRepository.findById(exerciseId)).isEmpty();
    }
}
