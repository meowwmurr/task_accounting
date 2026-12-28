package ru.vsu.cs.mokrushin_k_a.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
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
@RequestMapping("/api")
public class WebGroupController {
    private final StudentService studentService;
    private final GroupService groupService;

    public WebGroupController(StudentService studentService, GroupService groupService) {
        this.studentService = studentService;
        this.groupService = groupService;
    }

    @GetMapping("/summary")
    public HomeSummary home(){
        List<Group> groups = groupService.getAllGroups();
        List<Student> students = studentService.getAllStudents();
        long completedTasks = students.stream().mapToLong(student ->
                student.getTasks().values().stream().filter(Boolean.TRUE::equals).count()).sum();

        return new HomeSummary(groups.size(), students.size(), completedTasks, students.size() * 3L);
    }

    @GetMapping("/groups")
    public List<Group> groups(){
        return groupService.getAllGroups();
    }

    @PostMapping("/groups")
    public ResponseEntity<Void> addGroup(@RequestBody CreateGroupRequest request){
        String groupName = request.groupName();
        int courseNum = request.courseNumber();

        if(groupName == null || groupName.isBlank() || courseNum < 1 || courseNum > 6){
            return ResponseEntity.badRequest().build();
        }

        groupService.createGroup(courseNum, groupName);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/groups/{groupId}")
    public ResponseEntity<Void> deleteGroup(@PathVariable int groupId) {
        groupService.deleteGroup(groupId);
        return ResponseEntity.noContent().build();
    }
}
