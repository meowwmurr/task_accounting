package ru.vsu.cs.mokrushin_k_a;

import ru.vsu.cs.mokrushin_k_a.controller.CmdController;
import ru.vsu.cs.mokrushin_k_a.model.Student;
import ru.vsu.cs.mokrushin_k_a.repository.groupRep.GroupRepositoryInMemory;
import ru.vsu.cs.mokrushin_k_a.repository.studentRep.StudentRepositoryInMemory;
import ru.vsu.cs.mokrushin_k_a.service.GroupService;
import ru.vsu.cs.mokrushin_k_a.service.StudentService;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class Main {
        public static void main(String[] args) {
            System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
            System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8));
            String studentsFilePath = "src/data/studentRepository.csv";
            String groupsFilePath = "src/data/groupRepository.csv";
            StudentRepositoryInMemory studentRepositoryInMemory = new StudentRepositoryInMemory(studentsFilePath);
            GroupRepositoryInMemory groupRepositoryInMemory = new GroupRepositoryInMemory(groupsFilePath);

            for (Student student : studentRepositoryInMemory.findAll()) {
                groupRepositoryInMemory.findGroupById(student.getGroupId())
                        .ifPresent(group -> group.addStudent(student));
            }

            StudentService studentService = new StudentService(studentRepositoryInMemory, groupRepositoryInMemory);
            GroupService groupService = new GroupService(groupRepositoryInMemory);
            Scanner scanner = new Scanner(System.in);
            CmdController controller = new CmdController(studentService, groupService, scanner);
            controller.run();
        }
}