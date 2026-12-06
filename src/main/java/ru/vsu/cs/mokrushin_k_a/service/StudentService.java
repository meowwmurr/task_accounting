package ru.vsu.cs.mokrushin_k_a.service;

import ru.vsu.cs.mokrushin_k_a.exception.GroupNotFoundException;
import ru.vsu.cs.mokrushin_k_a.exception.StudentNotFoundException;
import ru.vsu.cs.mokrushin_k_a.model.Group;
import ru.vsu.cs.mokrushin_k_a.model.Student;
import ru.vsu.cs.mokrushin_k_a.repository.groupRep.GroupRepositoryH2Impl;
import ru.vsu.cs.mokrushin_k_a.repository.studentRep.StudentRepositoryH2Impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

public class StudentService {
    private final StudentRepositoryH2Impl studentRepositoryH2Impl;
    private final GroupRepositoryH2Impl groupRepositoryH2Impl;

    public StudentService(StudentRepositoryH2Impl studentRepositoryH2Impl, GroupRepositoryH2Impl groupRepositoryH2Impl){
        this.studentRepositoryH2Impl = studentRepositoryH2Impl;
        this.groupRepositoryH2Impl = groupRepositoryH2Impl;
    }

    public void addStudent(String fullName, int groupId){
        Group group = groupRepositoryH2Impl.findGroupById(groupId).orElseThrow(() -> new GroupNotFoundException(groupId));
        Student student = new Student(fullName, groupId, studentRepositoryH2Impl.generateId(), new HashMap<>());

        studentRepositoryH2Impl.addStudentToRep(student);
        group.addStudent(student);
        groupRepositoryH2Impl.updateGroup(group);
    }

    public void deleteStudent(int studentId){
            Student student = studentRepositoryH2Impl.findById(studentId).orElseThrow(() -> new IllegalArgumentException(String.valueOf(studentId)));
            Group group = groupRepositoryH2Impl.findGroupById(student.getGroupId()).orElseThrow(() -> new IllegalArgumentException(String.valueOf(student.getGroupId())));

            group.deleteStudent(student);
            studentRepositoryH2Impl.deleteStudentFromRepo(student);
            groupRepositoryH2Impl.updateGroup(group);
    }

    public void updateTaskStatus(int studentId, int taskNum, boolean status){
        Student student = studentRepositoryH2Impl.findById(studentId).orElseThrow(() -> new StudentNotFoundException(studentId));

        student.updateTasks(taskNum, status);
        studentRepositoryH2Impl.updateStudent(student);
    }

    public Optional<Student> getStudentById(int studentId) {
        return studentRepositoryH2Impl.findById(studentId);
    }

    public List<Student> getAllStudents() {
        return new ArrayList<>(studentRepositoryH2Impl.findAll());
    }

    public List<Student> getStudentsByGroup(int groupId) {
        Group group = groupRepositoryH2Impl.findGroupById(groupId).orElseThrow(() -> new GroupNotFoundException(groupId));
        return group.getStudentsList();
    }
}
