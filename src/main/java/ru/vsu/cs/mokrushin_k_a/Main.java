package ru.vsu.cs.mokrushin_k_a;

import ru.vsu.cs.mokrushin_k_a.controller.CmdController;
import ru.vsu.cs.mokrushin_k_a.model.Student;
import ru.vsu.cs.mokrushin_k_a.repository.groupRep.GroupRepository;
import ru.vsu.cs.mokrushin_k_a.repository.groupRep.GroupRepositoryH2Impl;
import ru.vsu.cs.mokrushin_k_a.repository.groupRep.GroupRepositoryInMemory;
import ru.vsu.cs.mokrushin_k_a.repository.studentRep.StudentRepository;
import ru.vsu.cs.mokrushin_k_a.repository.studentRep.StudentRepositoryH2Impl;
import ru.vsu.cs.mokrushin_k_a.repository.studentRep.StudentRepositoryInMemory;
import ru.vsu.cs.mokrushin_k_a.service.GroupService;
import ru.vsu.cs.mokrushin_k_a.service.StudentService;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Scanner;

public class Main {
        public static void main(String[] args) {
            System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
            System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8));
            String url = "jdbc:h2:file:./data/university";
            GroupRepositoryH2Impl groupRepository   = new GroupRepositoryH2Impl(url);
            StudentRepositoryH2Impl studentRepository = new StudentRepositoryH2Impl(url);


            for (Student student : studentRepository.findAll()) {
                groupRepository.findGroupById(student.getGroupId())
                        .ifPresent(group -> group.addStudent(student));
            }

            GroupService groupService = new GroupService(groupRepository);
            StudentService studentService = new StudentService(studentRepository, groupRepository);

            Scanner scanner = new Scanner(System.in);
            CmdController controller = new CmdController(studentService, groupService, scanner);
            controller.run();
        }
}