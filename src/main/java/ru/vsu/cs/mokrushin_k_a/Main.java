package ru.vsu.cs.mokrushin_k_a;

import ru.vsu.cs.mokrushin_k_a.controller.CmdController;
import ru.vsu.cs.mokrushin_k_a.model.Group;
import ru.vsu.cs.mokrushin_k_a.model.Student;
import ru.vsu.cs.mokrushin_k_a.repository.groupRep.GroupRepository;
import ru.vsu.cs.mokrushin_k_a.repository.groupRep.GroupRepositoryH2Impl;
import ru.vsu.cs.mokrushin_k_a.repository.studentRep.StudentRepository;
import ru.vsu.cs.mokrushin_k_a.repository.studentRep.StudentRepositoryH2Impl;
import ru.vsu.cs.mokrushin_k_a.service.GroupService;
import ru.vsu.cs.mokrushin_k_a.service.StudentService;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8));

        String url = "jdbc:h2:file:./data/university";
        GroupRepositoryH2Impl groupRepository = new GroupRepositoryH2Impl(url);
        StudentRepositoryH2Impl studentRepository = new StudentRepositoryH2Impl(url);

        // ТУТ ТЕСТОВЫЕ ДАННЫЕ
//        if (groupRepository.findAll().isEmpty()) {
//            System.out.println("База пуста. Добавляем тестовые данные...");
//            int newGroupId = groupRepository.generateId();
//            Group testGroup = new Group(1, newGroupId, "ИС-21");
//            groupRepository.addGroupToRep(testGroup);
//
//            int newStudentId = studentRepository.generateId();
//            Map<Integer, Boolean> tasks = new HashMap<>();
//            tasks.put(1, false);
//            tasks.put(2, false);
//            tasks.put(3, false);
//            Student testStudent = new Student("Иванов Иван", newGroupId, newStudentId, tasks);
//            studentRepository.addStudentToRep(testStudent);
//
//            System.out.println("Тестовые данные добавлены.");
//        }
        GroupService groupService = new GroupService(groupRepository, studentRepository);
        StudentService studentService = new StudentService(studentRepository, groupRepository);
        Scanner scanner = new Scanner(System.in);
        CmdController controller = new CmdController(studentService, groupService, scanner);
        controller.run();
    }
}