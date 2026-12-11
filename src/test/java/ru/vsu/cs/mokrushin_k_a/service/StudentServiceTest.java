package ru.vsu.cs.mokrushin_k_a.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

import ru.vsu.cs.mokrushin_k_a.model.Group;
import ru.vsu.cs.mokrushin_k_a.model.Student;
import ru.vsu.cs.mokrushin_k_a.repository.groupRep.GroupRepositoryInMemory;
import ru.vsu.cs.mokrushin_k_a.repository.studentRep.StudentRepositoryInMemory;

import java.nio.file.Path;


class StudentServiceTest {
    @TempDir
    Path tempDir;

    @Test
    void addStudent(){
        String studentFile = tempDir.resolve("testStudent.txt").toString();
        String groupFile = tempDir.resolve("testGroup.txt").toString();

        StudentRepositoryInMemory studentRepositoryInMemory = new StudentRepositoryInMemory(studentFile);
        GroupRepositoryInMemory groupRepositoryInMemory = new GroupRepositoryInMemory(groupFile);
        StudentService studentService = new StudentService(studentRepositoryInMemory, groupRepositoryInMemory);

        Group group = new Group(1, 201, "ПИ-201");
        groupRepositoryInMemory.addGroupToRep(group);
        studentService.addStudent("Иванов", group.getGroupId());

        assertEquals(1, groupRepositoryInMemory.findAll().size());
    }

    @Test
    void deleteStudent(){
        String studentFile = tempDir.resolve("testStudent.txt").toString();
        String groupFile = tempDir.resolve("testGroup.txt").toString();

        StudentRepositoryInMemory studentRepositoryInMemory = new StudentRepositoryInMemory(studentFile);
        GroupRepositoryInMemory groupRepositoryInMemory = new GroupRepositoryInMemory(groupFile);
        StudentService studentService = new StudentService(studentRepositoryInMemory, groupRepositoryInMemory);

        Group group = new Group(1, 201, "ПИ-201");
        groupRepositoryInMemory.addGroupToRep(group);
        studentService.addStudent("Иванов", group.getGroupId());
        Student student = studentRepositoryInMemory.findAll().get(0);
        int id = student.getStudentId();
        studentService.deleteStudent(student.getStudentId());

        assertTrue(studentRepositoryInMemory.findById(id).isEmpty());
    }
}
