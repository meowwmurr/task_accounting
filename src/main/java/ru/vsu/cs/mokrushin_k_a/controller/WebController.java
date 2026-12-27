package ru.vsu.cs.mokrushin_k_a.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.vsu.cs.mokrushin_k_a.dto.CreateGroupRequest;
import ru.vsu.cs.mokrushin_k_a.dto.CreateStudentRequest;
import ru.vsu.cs.mokrushin_k_a.dto.HomeSummary;
import ru.vsu.cs.mokrushin_k_a.dto.UpdateTaskStatusRequest;
import ru.vsu.cs.mokrushin_k_a.model.Group;
import ru.vsu.cs.mokrushin_k_a.model.Student;
import ru.vsu.cs.mokrushin_k_a.service.GroupService;
import ru.vsu.cs.mokrushin_k_a.service.StudentService;

import java.util.List;

@RestController
public class WebController {
    private final StudentService studentService;
    private final GroupService groupService;

    public WebController(StudentService studentService, GroupService groupService) {
        this.studentService = studentService;
        this.groupService = groupService;
    }

    @GetMapping("/api/summary")
    public HomeSummary home(){
        List<Group> groups = groupService.getAllGroups();
        List<Student> students = studentService.getAllStudents();

        long completedTasks = students.stream().mapToLong(student ->
                student.getTasks().values().stream().filter(Boolean.TRUE::equals).count()).sum();

        return new HomeSummary(groups.size(), students.size(), completedTasks, students.size() * 3L);
    }

    @GetMapping("/api/groups")
    public List<Group> groups(){
        return groupService.getAllGroups();
    }

    @PostMapping("/api/groups")
    public ResponseEntity<Void> addGroup(@RequestBody CreateGroupRequest request){
        String groupName = request.groupName();
        int courseNum = request.courseNumber();

        if(groupName == null || groupName.isBlank() || courseNum < 1 || courseNum > 6){
            return ResponseEntity.badRequest().build();
        }

        groupService.createGroup(courseNum, groupName);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/api/groups/{groupId}")
    public ResponseEntity<Void> deleteGroup(@PathVariable int groupId) {
        groupService.deleteGroup(groupId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/students")
    public List<Student> students() {
        return studentService.getAllStudents();
    }

    @PostMapping("/api/students")
    public ResponseEntity<Void> addStudent(@RequestBody CreateStudentRequest request){
        String fullName = request.fullName();
        int groupId = request.groupId();

        if (fullName == null || fullName.isBlank() || groupId <= 0){
            return ResponseEntity.badRequest().build();
        }

        fullName = fullName.strip();

        if (fullName.isEmpty() || fullName.length() > 100) {
            return ResponseEntity.badRequest().build();
        }

        studentService.addStudent(fullName, groupId);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/api/students/{studentId}")
    public ResponseEntity<Void> deleteStudent(@PathVariable int studentId) {
        studentService.deleteStudent(studentId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/api/students/{studentId}/tasks/{taskNum}")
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
