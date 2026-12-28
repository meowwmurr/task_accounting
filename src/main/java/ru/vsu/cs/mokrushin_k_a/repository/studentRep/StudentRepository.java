package ru.vsu.cs.mokrushin_k_a.repository.studentRep;

import ru.vsu.cs.mokrushin_k_a.model.Student;

import java.util.List;
import java.util.Optional;

public interface StudentRepository {

    void addStudentToRep(Student student);

    void deleteStudentFromRepo(Student student);

    void updateStudent(Student student);

    Optional<Student> findById(int id);

    List<Student> findAll();

    int generateId();

    List<Student> findByGroupId(int groupId);

    void updateTaskStatus(int studentId, int taskNum, boolean status);
}
