package ru.vsu.cs.mokrushin_k_a.repository.studentRep;

import ru.vsu.cs.mokrushin_k_a.exception.InvalidDataException;
import ru.vsu.cs.mokrushin_k_a.model.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

public class StudentRepositoryH2Impl implements StudentRepository{
    private final String url;
    private int nextId = 1;

    public StudentRepositoryH2Impl(String url){
        this.url = url;
        createTable();
        initNextId();
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url);
    }

    private void createTable(){
        String sql = """
                CREATE TABLE IF NOT EXISTS students (
                    student_id INT PRIMARY KEY,
                    name VARCHAR(36) NOT NULL,
                    group_id INT NOT NULL,
                    task1 BOOLEAN NOT NULL DEFAULT FALSE,
                    task2 BOOLEAN NOT NULL DEFAULT FALSE,
                    task3 BOOLEAN NOT NULL DEFAULT FALSE,
                    CONSTRAINT student_group FOREIGN KEY (group_id) REFERENCES groups(group_id)
                );
                """;
        try (Connection connection = getConnection();
            Statement statement = connection.createStatement();){
            statement.execute(sql);
        } catch (SQLException e){
            throw  new RuntimeException("Ошибка создания таблицы H2 (student)");
        }
    }

    private Student mapRow(ResultSet rs) throws SQLException{
        int id = rs.getInt("student_id");
        String name = rs.getString("name");
        int groupId = rs.getInt("group_id");
        HashMap<Integer, Boolean> tasks = new HashMap<>();
        tasks.put(1, rs.getBoolean("task1"));
        tasks.put(2, rs.getBoolean("task2"));
        tasks.put(3, rs.getBoolean("task3"));

        return new Student(name, groupId, id, tasks);
    }


    @Override
    public void addStudentToRep(Student student) {
        if (student == null){throw new InvalidDataException("Студент не может быть null");
        }
        String sql = """
                INSERT INTO students (student_id, name, group_id, task1, task2, task3)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (Connection connection = getConnection();
        PreparedStatement preparedStatement = connection.prepareStatement(sql)){
            preparedStatement.setInt(1, student.getStudentId());
            preparedStatement.setString(2, student.getFullName());
            preparedStatement.setInt(3, student.getGroupId());
            preparedStatement.setBoolean(4, student.taskStatus(1));
            preparedStatement.setBoolean(5, student.taskStatus(2));
            preparedStatement.setBoolean(6, student.taskStatus(3));
            preparedStatement.executeUpdate();
        } catch (SQLException e){
            if ("23505".equals(e.getSQLState())){
                throw new InvalidDataException("Студент с id " + student.getStudentId() + " уже существует");
            }
            if ("23506".equals(e.getSQLState())){
                throw new InvalidDataException("Группы с id  " + student.getGroupId() + " не существует");
            }

            throw new RuntimeException("Ошибка доюбавления студента в БД", e);
        }
    }

    @Override
    public void deleteStudentFromRepo(Student student) {
        if (student == null){throw new InvalidDataException("Студент не может быть null");}
        String sql = """
                DELETE FROM students
                WHERE student_id = ?
                """;
        try(Connection connection = getConnection(); PreparedStatement preparedStatement = connection.prepareStatement(sql)){
            preparedStatement.setInt(1, student.getStudentId());
            int rows = preparedStatement.executeUpdate();
            if (rows == 0) {
                throw new InvalidDataException("Студент с id " + student.getStudentId() + " не найден");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка удаления студента из репы", e);
        }
    }

    @Override
    public void updateStudent(Student student) {
        if (student == null){throw new InvalidDataException("Студент не может быть null");}

        String sql = """
                UPDATE students
                SET name = ?, group_id = ?, task1 = ?, task2 = ?, task3 = ?
                WHERE student_id = ?
                """;

        try (Connection connection = getConnection(); PreparedStatement preparedStatement = connection.prepareStatement(sql)){
            preparedStatement.setString(1, student.getFullName());
            preparedStatement.setInt(2, student.getGroupId());
            preparedStatement.setBoolean(3, student.taskStatus(1));
            preparedStatement.setBoolean(4, student.taskStatus(2));
            preparedStatement.setBoolean(5, student.taskStatus(3));
            preparedStatement.setInt(6, student.getStudentId());

            int rows = preparedStatement.executeUpdate();
            if (rows == 0) {
                throw new InvalidDataException("Студент с id " + student.getStudentId() + " не найден");
            }
        } catch (SQLException e) {
            if("23506".equals(e.getSQLState())){
                throw new InvalidDataException("Нельзя обновить студента: группы с id " + student.getGroupId() + " не существует");
            }
            throw new RuntimeException("Ошибка обновления студента с id " + student.getStudentId() + "в репозитории" ,e);
        }
    }

    @Override
    public Optional<Student> findById(int id) {
        String sql = """
                SELECT student_id, name, group_id, task1, task2, task3 FROM students
                WHERE student_id = ?
                """;
        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)){
            preparedStatement.setInt(1, id);
            try(ResultSet rs = preparedStatement.executeQuery()){
                if(rs.next()){
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e){
            throw new RuntimeException("Ошибка вывода студента");
        }
    }

    @Override
    public List<Student> findAll() {
        String sql = """
        SELECT student_id, name, group_id, task1, task2, task3 FROM students
        """;

        List<Student> res = new ArrayList<>();
        try (Connection connection = getConnection();
            Statement statement = connection.createStatement();
            ResultSet rs = statement.executeQuery(sql);){
            while (rs.next()){
                res.add(mapRow(rs));
            }

        } catch (SQLException e){
            throw new RuntimeException("Ошибка вывода студентов");
        }

        return res;
    }

    public List<Student> findByGroupId(int groupId) {
        String sql = """
                SELECT * FROM students WHERE group_id = ?
                """;

        List<Student> res = new ArrayList<>();
        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, groupId);
            try (ResultSet rs = preparedStatement.executeQuery()) {
                while (rs.next()) {
                    res.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка поиска студентов группы", e);
        }
        return res;
    }

    private void initNextId(){
        String sql = """
                SELECT COALESCE(MAX(student_id), 0) + 1 FROM students
                """;
        try (Connection connection = getConnection();
        Statement statement = connection.createStatement();
        ResultSet rs = statement.executeQuery(sql)){
            if(rs.next()){
                nextId = rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка инициализации id студента");
        }
    }

    @Override
    public int generateId() {
        return nextId++;
    }
}
