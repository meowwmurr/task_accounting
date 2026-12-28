package ru.vsu.cs.mokrushin_k_a.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import ru.vsu.cs.mokrushin_k_a.exception.GroupNotEmptyException;
import ru.vsu.cs.mokrushin_k_a.exception.GroupNotFoundException;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(GroupNotFoundException.class)
    public ResponseEntity<Void> handleGroupNotFound(GroupNotFoundException exception) {
        return ResponseEntity.notFound().build();
    }

    @ExceptionHandler(GroupNotEmptyException.class)
    public ResponseEntity<Void> handleGroupNotEmpty() {
        return ResponseEntity.status(HttpStatus.CONFLICT).build();
    }
}