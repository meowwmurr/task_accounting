package ru.vsu.cs.mokrushin_k_a.repository.studentRep;

import jakarta.annotation.PostConstruct;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import ru.vsu.cs.mokrushin_k_a.exception.InvalidDataException;
import ru.vsu.cs.mokrushin_k_a.exception.StudentNotFoundException;
import ru.vsu.cs.mokrushin_k_a.model.Student;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class StudentRepositoryH2Impl implements StudentRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private int nextId;

    public StudentRepositoryH2Impl(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Student> rowMapper = (rs, rowNum) -> {
        Map<Integer, Boolean> tasks = new HashMap<>();
        tasks.put(1, rs.getBoolean("task1"));
        tasks.put(2, rs.getBoolean("task2"));
        tasks.put(3, rs.getBoolean("task3"));

        return new Student(
                rs.getString("name"),
                rs.getInt("group_id"),
                rs.getInt("student_id"),
                tasks
        );
    };

    @PostConstruct
    private void initNextId() {
        Integer max = jdbcTemplate.queryForObject(
                "SELECT COALESCE(MAX(student_id), 0) + 1 FROM students",
                Map.of(),
                Integer.class
        );
        this.nextId = (max != null) ? max : 1;
    }

    @Override
    public void addStudentToRep(Student student) {
        if (student == null) {
            throw new InvalidDataException("Студент не может быть null");
        }

        var sql = """
                INSERT INTO students (student_id, name, group_id, task1, task2, task3)
                VALUES (:student_id, :name, :group_id, :task1, :task2, :task3)
                """;

        var params = Map.of(
                "student_id", student.getStudentId(),
                "name", student.getFullName(),
                "group_id", student.getGroupId(),
                "task1", student.taskStatus(1),
                "task2", student.taskStatus(2),
                "task3", student.taskStatus(3)
        );

        try {
            jdbcTemplate.update(sql, params);
        } catch (DuplicateKeyException e) {
            throw new InvalidDataException("Студент с id " + student.getStudentId() + " уже существует");
        } catch (DataIntegrityViolationException e) {
            throw new InvalidDataException("Группы с id " + student.getGroupId() + " не существует");
        }
    }

    @Override
    public void deleteStudentFromRepo(Student student) {
        if (student == null) {
            throw new InvalidDataException("Студент не может быть null");
        }

        var sql = """
                DELETE FROM students
                WHERE student_id = :student_id
                """;

        var rows = jdbcTemplate.update(sql, Map.of("student_id", student.getStudentId()));
        if (rows == 0) {
            throw new InvalidDataException("Студент с id " + student.getStudentId() + " не найден");
        }
    }

    @Override
    public void updateStudent(Student student) {
        if (student == null) {
            throw new InvalidDataException("Студент не может быть null");
        }

        var sql = """
                UPDATE students
                SET name = :name, group_id = :group_id,
                    task1 = :task1, task2 = :task2, task3 = :task3
                WHERE student_id = :student_id
                """;

        var params = Map.of(
                "name", student.getFullName(),
                "group_id", student.getGroupId(),
                "task1", student.taskStatus(1),
                "task2", student.taskStatus(2),
                "task3", student.taskStatus(3),
                "student_id", student.getStudentId()
        );

        var rows = jdbcTemplate.update(sql, params);
        if (rows == 0) {
            throw new InvalidDataException("Студент с id " + student.getStudentId() + " не найден");
        }
    }

    @Override
    public Optional<Student> findById(int id) {
        var sql = """
                SELECT student_id, name, group_id, task1, task2, task3
                FROM students
                WHERE student_id = :id
                """;

        return jdbcTemplate.query(sql, Map.of("id", id), rowMapper)
                .stream().findAny();
    }

    @Override
    public List<Student> findAll() {
        var sql = """
                SELECT student_id, name, group_id, task1, task2, task3
                FROM students
                """;

        return jdbcTemplate.query(sql, rowMapper);
    }

    public List<Student> findByGroupId(int groupId) {
        var sql = """
                SELECT student_id, name, group_id, task1, task2, task3
                FROM students
                WHERE group_id = :group_id
                """;

        return jdbcTemplate.query(sql, Map.of("group_id", groupId), rowMapper);
    }

    @Override
    public void updateTaskStatus(int studentId, int taskNum, boolean status) {
        String column = switch (taskNum) {
            case 1 -> "task1";
            case 2 -> "task2";
            case 3 -> "task 3";
            default -> throw new InvalidDataException("Неверный номер задачи: " + taskNum);
        };

        String sql = "UPDATE students SET " + column + " = :status WHERE student_id = :studentId";

        int rows = jdbcTemplate.update(sql, Map.of("status", status, "studentId", studentId));

        if(rows == 0){throw new StudentNotFoundException(studentId);}
    }


    @Override
    public int generateId() {
        return nextId++;
    }
}