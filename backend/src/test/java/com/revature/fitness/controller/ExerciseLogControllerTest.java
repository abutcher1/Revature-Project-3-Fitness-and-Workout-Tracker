package com.revature.fitness.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Exercise Log endpoints through the real security filter chain, validation and an H2 database. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ExerciseLogControllerTest {

    private static final String PASSWORD = "password123";

    @Autowired
    private MockMvc mockMvc;

    private String token;
    private long workoutId;

    @BeforeEach
    void setUp() throws Exception {
        // Unique names so tests never collide in the shared in-memory database.
        String unique = Long.toString(System.nanoTime());
        token = register("ex" + unique, "ex" + unique + "@example.com");
        workoutId = createWorkout(token);
    }

    private String register(String username, String email) throws Exception {
        String body = """
                {"username": "%s", "email": "%s", "password": "%s"}
                """.formatted(username, email, PASSWORD);
        String json = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(json, "$.token");
    }

    private long createWorkout(String bearer) throws Exception {
        String json = mockMvc.perform(post("/api/workouts")
                        .header("Authorization", "Bearer " + bearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Push Day", "durationMinutes": 60, "workoutDate": "2026-12-31"}
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(json, "$.id")).longValue();
    }

    private ResultActions postExercise(String bearer, String body) throws Exception {
        return mockMvc.perform(post("/api/workouts/" + workoutId + "/exercises")
                .header("Authorization", "Bearer " + bearer)
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private static String body(String name, Object sets, Object reps, Object weight, String notes) {
        String notesJson = notes == null ? "null" : "\"" + notes + "\"";
        return """
                {"exerciseName": "%s", "sets": %s, "reps": %s, "weightLbs": %s, "notes": %s}
                """.formatted(name, sets, reps, weight, notesJson);
    }

    private long createExercise(String bearer) throws Exception {
        String json = postExercise(bearer, body("Bench Press", 4, 8, "135.5", "Felt strong"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(json, "$.id")).longValue();
    }

    // ---------- auth ----------

    @Test
    void endpointsRequireAToken() throws Exception {
        mockMvc.perform(get("/api/exercises")).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/workouts/" + workoutId + "/exercises")
                        .contentType(MediaType.APPLICATION_JSON).content(body("Squat", 3, 5, 100, null)))
                .andExpect(status().isUnauthorized());
    }

    // ---------- validation ----------

    @Test
    void blankExerciseNameReturns400WithErrorsMap() throws Exception {
        postExercise(token, body("   ", 3, 10, 50, null))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Validation failed"))
                .andExpect(jsonPath("$.errors.exerciseName").value("Exercise name cannot be blank"));
    }

    @Test
    void setsBelowOneReturns400() throws Exception {
        postExercise(token, body("Squat", 0, 10, 50, null))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.sets").value("Sets must be at least 1"));
    }

    @Test
    void repsBelowOneReturns400() throws Exception {
        postExercise(token, body("Squat", 3, 0, 50, null))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.reps").value("Reps must be at least 1"));
    }

    @Test
    void negativeWeightReturns400() throws Exception {
        postExercise(token, body("Squat", 3, 10, "-0.5", null))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.weightLbs").value("Weight cannot be negative"));
    }

    @Test
    void notesOver300CharactersReturns400() throws Exception {
        postExercise(token, body("Squat", 3, 10, 50, "x".repeat(301)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.notes").value("Notes cannot exceed 300 characters"));
    }

    @Test
    void notesOfExactly300CharactersAreAccepted() throws Exception {
        postExercise(token, body("Squat", 3, 10, 50, "x".repeat(300)))
                .andExpect(status().isCreated());
    }

    @Test
    void zeroWeightPassesValidationForBodyweightExercises() throws Exception {
        postExercise(token, body("Push-Ups", 3, 15, 0, null))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.weightLbs").value(0));
    }

    // ---------- happy path + not-found ----------

    @Test
    void validPostReturns201WithWorkoutName() throws Exception {
        postExercise(token, body("Bench Press", 4, 8, "135.5", "Felt strong"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.workoutId").value(workoutId))
                .andExpect(jsonPath("$.workoutName").value("Push Day"))
                .andExpect(jsonPath("$.exerciseName").value("Bench Press"))
                .andExpect(jsonPath("$.sets").value(4))
                .andExpect(jsonPath("$.reps").value(8))
                .andExpect(jsonPath("$.weightLbs").value(135.5))
                .andExpect(jsonPath("$.notes").value("Felt strong"));
    }

    @Test
    void postToUnknownWorkoutReturns404() throws Exception {
        mockMvc.perform(post("/api/workouts/999999/exercises")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(body("Squat", 3, 5, 100, null)))
                .andExpect(status().isNotFound());
    }

    @Test
    void fullCrudFlow() throws Exception {
        long id = createExercise(token);

        mockMvc.perform(get("/api/exercises/" + id).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.exerciseName").value("Bench Press"));

        mockMvc.perform(get("/api/workouts/" + workoutId + "/exercises").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(put("/api/exercises/" + id)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(body("Incline Bench", 5, 5, 145, null)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.exerciseName").value("Incline Bench"))
                .andExpect(jsonPath("$.sets").value(5));

        mockMvc.perform(delete("/api/exercises/" + id).header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/exercises/" + id).header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateValidatesTheBodyToo() throws Exception {
        long id = createExercise(token);

        mockMvc.perform(put("/api/exercises/" + id)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(body("", 0, 0, -1, null)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.exerciseName").exists())
                .andExpect(jsonPath("$.errors.sets").exists())
                .andExpect(jsonPath("$.errors.reps").exists())
                .andExpect(jsonPath("$.errors.weightLbs").exists());
    }

    @Test
    void anotherUsersExerciseReturns404ForReadUpdateDeleteAndIsHiddenFromLists() throws Exception {
        long id = createExercise(token);

        String unique = Long.toString(System.nanoTime());
        String otherToken = register("other" + unique, "other" + unique + "@example.com");
        String otherAuth = "Bearer " + otherToken;

        mockMvc.perform(get("/api/exercises/" + id).header("Authorization", otherAuth))
                .andExpect(status().isNotFound());
        mockMvc.perform(put("/api/exercises/" + id).header("Authorization", otherAuth)
                        .contentType(MediaType.APPLICATION_JSON).content(body("Hacked", 1, 1, 1, null)))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/exercises/" + id).header("Authorization", otherAuth))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/exercises").header("Authorization", otherAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
        mockMvc.perform(get("/api/workouts/" + workoutId + "/exercises").header("Authorization", otherAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        // The owner's exercise is untouched.
        mockMvc.perform(get("/api/exercises/" + id).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.exerciseName").value("Bench Press"));
    }
}
