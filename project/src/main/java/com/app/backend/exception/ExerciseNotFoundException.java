package com.app.backend.exception;

public class ExerciseNotFoundException extends AppException {
    public ExerciseNotFoundException() {
        super(404, "exercise_not_found", "Exercise not found");
    }
    public ExerciseNotFoundException(String message) {
        super(404, "exercise_not_found", message);
    }
}
