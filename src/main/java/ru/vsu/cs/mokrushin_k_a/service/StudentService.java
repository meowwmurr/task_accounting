package ru.vsu.cs.mokrushin_k_a.service;

import ru.vsu.cs.mokrushin_k_a.exception.GroupNotFoundException;
import ru.vsu.cs.mokrushin_k_a.exception.StudentNotFoundException;
import ru.vsu.cs.mokrushin_k_a.model.Group;
import ru.vsu.cs.mokrushin_k_a.model.Student;
import ru.vsu.cs.mokrushin_k_a.repository.groupRep.GroupRepositoryInMemory;
import ru.vsu.cs.mokrushin_k_a.repository.studentRep.StudentRepositoryInMemory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

public class StudentService {
    private final StudentRepositoryInMemory studentRepositoryInMemory;
    private final GroupRepositoryInMemory groupRepositoryInMemory;

    public StudentService(StudentRepositoryInMemory studentRepositoryInMemory, GroupRepositoryInMemory groupRepositoryInMemory){
        this.studentRepositoryInMemory = studentRepositoryInMemory;
        this.groupRepositoryInMemory = groupRepositoryInMemory;
    }

    public void addStudent(String fullName, int groupId){
        Group group = groupRepositoryInMemory.findGroupById(groupId).orElseThrow(() -> new GroupNotFoundException(groupId));
        Student student = new Student(fullName, groupId, studentRepositoryInMemory.generateId(), new HashMap<>());

        studentRepositoryInMemory.addStudentToRep(student);
        group.addStudent(student);
        groupRepositoryInMemory.updateGroup(group);
    }

    public void deleteStudent(int studentId){
            Student student = studentRepositoryInMemory.findById(studentId).orElseThrow(() -> new IllegalArgumentException(String.valueOf(studentId)));
            Group group = groupRepositoryInMemory.findGroupById(student.getGroupId()).orElseThrow(() -> new IllegalArgumentException(String.valueOf(student.getGroupId())));

            group.deleteStudent(student);
            studentRepositoryInMemory.deleteStudentFromRepo(student);
            groupRepositoryInMemory.updateGroup(group);
    }

    public void updateTaskStatus(int studentId, int taskNum, boolean status){
        Student student = studentRepositoryInMemory.findById(studentId).orElseThrow(() -> new StudentNotFoundException(studentId));

        student.updateTasks(taskNum, status);
        studentRepositoryInMemory.updateStudent(student);
    }

    public Optional<Student> getStudentById(int studentId) {
        return studentRepositoryInMemory.findById(studentId);
    }

    public List<Student> getAllStudents() {
        return new ArrayList<>(studentRepositoryInMemory.findAll());
    }

    public List<Student> getStudentsByGroup(int groupId) {
        Group group = groupRepositoryInMemory.findGroupById(groupId).orElseThrow(() -> new GroupNotFoundException(groupId));
        return group.getStudentsList();
    }
}
