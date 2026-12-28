package ru.vsu.cs.mokrushin_k_a.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.vsu.cs.mokrushin_k_a.dto.CreateStudentRequest;
import ru.vsu.cs.mokrushin_k_a.dto.UpdateTaskStatusRequest;
import ru.vsu.cs.mokrushin_k_a.model.Student;
import ru.vsu.cs.mokrushin_k_a.service.StudentService;

import java.util.List;

@RestController
@RequestMapping("/api")
public class WebStudentController {
    StudentService studentService;

    public WebStudentController(StudentService studentService){
        this.studentService = studentService;
    }

    @GetMapping("/students")
    public List<Student> students() {
        return studentService.getAllStudents();
    }

    @PostMapping("/students")
    public ResponseEntity<Void> addStudent(@RequestBody CreateStudentRequest request){
        String fullName = request.fullName();
        int groupId = request.groupId();

        if (fullName == null || fullName.isBlank() || groupId <= 0){
            return ResponseEntity.badRequest().build();
        }
        fullName = fullName.strip();
        if (fullName.isEmpty() || fullName.length() > 36) {
            return ResponseEntity.badRequest().build();
        }

        studentService.addStudent(fullName, groupId);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/students/{studentId}")
    public ResponseEntity<Void> deleteStudent(@PathVariable int studentId) {
        studentService.deleteStudent(studentId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/students/{studentId}/tasks/{taskNum}")
    public ResponseEntity<Void> updateTaskStatus(
            @PathVariable int studentId,
            @PathVariable int taskNum,
            @RequestBody UpdateTaskStatusRequest request
    ) {
        if (taskNum < 1 || taskNum > 3 || request.status() == null) {
            return ResponseEntity.badRequest().build();
        }

        studentService.updateTaskStatus(studentId, taskNum, request.status());
        return ResponseEntity.noContent().build();
    }
}
