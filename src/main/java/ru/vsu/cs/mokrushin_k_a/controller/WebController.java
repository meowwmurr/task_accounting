package ru.vsu.cs.mokrushin_k_a.controller;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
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

    @GetMapping("/")
    public String home(){
        List<Group> groups = groupService.getAllGroups();
        List<Student> students = studentService.getAllStudents();

        long completedTasks = students.stream().mapToLong(student ->
                student.getTasks().values().stream().filter(Boolean.TRUE::equals).count()).sum();

        return "index";
    }

    @GetMapping("/api/groups")
    public List<Group> groups(){
        return groupService.getAllGroups();
    }

    @PostMapping
    public String addGroup(@RequestParam int courseNumber, @RequestParam String groupName, RedirectAttributes redirectAttributes){
        try {
            if(groupName == null || groupName.isBlank()){throw  new IllegalArgumentException("Введите название группы");}

            groupService.createGroup(courseNumber, groupName);
            redirectAttributes.addFlashAttribute("successMessage", "Группа успешно создана!");
        } catch (RuntimeException e){

        }
    }
}
