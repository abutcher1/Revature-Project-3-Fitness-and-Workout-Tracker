package com.revature.fitness.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.revature.fitness.dto.WorkoutRequest;
import com.revature.fitness.dto.WorkoutResponse;
import com.revature.fitness.exception.ResourceNotFoundException;
import com.revature.fitness.service.WorkoutService;

@WebMvcTest(WorkoutController.class)
class WorkoutControllerTest {

    private static final LocalDate DATE = LocalDate.of(2026, 1, 15);

    private static final WorkoutRequest REQUEST = new WorkoutRequest(
            "Bench Press", "Upper body", 45, DATE, 3, 10, new BigDecimal("135.50"));

    private static final WorkoutResponse RESPONSE = new WorkoutResponse(
            1L, "Bench Press", "Upper body", 45, DATE, 3, 10, new BigDecimal("135.50"));

    private static final String VALID_JSON = """
            {
              "name": "Bench Press",
              "description": "Upper body",
              "durationMinutes": 45,
              "workoutDate": "2026-01-15",
              "sets": 3,
              "reps": 10,
              "weightLbs": 135.50
            }
            """;

    private static final String INVALID_JSON = """
            {
              "name": " ",
              "durationMinutes": 0,
              "sets": 0,
              "reps": -1,
              "weightLbs": 10000
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WorkoutService workoutService;

    @Test
    void getAllWorkoutsReturnsList() throws Exception {
        when(workoutService.getAllWorkouts()).thenReturn(List.of(RESPONSE));

        mockMvc.perform(get("/api/workouts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Bench Press"));
    }

    @Test
    void getWorkoutByIdReturnsWorkout() throws Exception {
        when(workoutService.getWorkoutById(1L)).thenReturn(RESPONSE);

        mockMvc.perform(get("/api/workouts/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Bench Press"))
                .andExpect(jsonPath("$.description").value("Upper body"))
                .andExpect(jsonPath("$.durationMinutes").value(45))
                .andExpect(jsonPath("$.workoutDate").value("2026-01-15"))
                .andExpect(jsonPath("$.sets").value(3))
                .andExpect(jsonPath("$.reps").value(10))
                .andExpect(jsonPath("$.weightLbs").value(135.5));
    }

    @Test
    void getWorkoutByIdReturns404WhenNotFound() throws Exception {
        when(workoutService.getWorkoutById(99L)).thenThrow(new ResourceNotFoundException("Workout", 99L));

        mockMvc.perform(get("/api/workouts/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Workout not found: 99"));
    }

    @Test
    void saveWorkoutReturns201() throws Exception {
        when(workoutService.saveWorkout(REQUEST)).thenReturn(RESPONSE);

        mockMvc.perform(post("/api/workouts").contentType(MediaType.APPLICATION_JSON).content(VALID_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void saveWorkoutReturns400WithFieldErrorsWhenInvalid() throws Exception {
        mockMvc.perform(post("/api/workouts").contentType(MediaType.APPLICATION_JSON).content(INVALID_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Validation failed"))
                .andExpect(jsonPath("$.errors.name").value("Name cannot be blank"))
                .andExpect(jsonPath("$.errors.durationMinutes").value("Duration must be positive"))
                .andExpect(jsonPath("$.errors.workoutDate").value("Date cannot be null"))
                .andExpect(jsonPath("$.errors.sets").value("Sets must be positive"))
                .andExpect(jsonPath("$.errors.reps").value("Reps must be positive"))
                .andExpect(jsonPath("$.errors.weightLbs")
                        .value("Weight must have at most 4 integer digits and 2 fraction digits"));

        verifyNoInteractions(workoutService);
    }

    @Test
    void updateWorkoutReturnsUpdatedWorkout() throws Exception {
        when(workoutService.updateWorkout(1L, REQUEST)).thenReturn(RESPONSE);

        mockMvc.perform(put("/api/workouts/1").contentType(MediaType.APPLICATION_JSON).content(VALID_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Bench Press"));
    }

    @Test
    void updateWorkoutReturns400WhenInvalid() throws Exception {
        mockMvc.perform(put("/api/workouts/1").contentType(MediaType.APPLICATION_JSON).content(INVALID_JSON))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(workoutService);
    }

    @Test
    void updateWorkoutReturns404WhenNotFound() throws Exception {
        when(workoutService.updateWorkout(eq(99L), any())).thenThrow(new ResourceNotFoundException("Workout", 99L));

        mockMvc.perform(put("/api/workouts/99").contentType(MediaType.APPLICATION_JSON).content(VALID_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteWorkoutReturns204() throws Exception {
        mockMvc.perform(delete("/api/workouts/1"))
                .andExpect(status().isNoContent());

        verify(workoutService).deleteWorkout(1L);
    }

    @Test
    void deleteWorkoutReturns404WhenNotFound() throws Exception {
        doThrow(new ResourceNotFoundException("Workout", 99L)).when(workoutService).deleteWorkout(99L);

        mockMvc.perform(delete("/api/workouts/99"))
                .andExpect(status().isNotFound());
    }
}
