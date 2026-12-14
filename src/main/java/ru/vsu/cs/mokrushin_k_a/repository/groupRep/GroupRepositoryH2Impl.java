package ru.vsu.cs.mokrushin_k_a.repository.groupRep;

import ru.vsu.cs.mokrushin_k_a.exception.InvalidDataException;
import ru.vsu.cs.mokrushin_k_a.model.Group;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class GroupRepositoryH2Impl implements GroupRepository{

    private final String url;
    private int nextId;

    public GroupRepositoryH2Impl(String url){
        this.url = url;
        createTable();
        initNextId();
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url);
    }

    private void createTable(){
        String sql = """
                CREATE TABLE IF NOT EXISTS groups (
                    group_id INT PRIMARY KEY,
                    course INT NOT NULL,
                    group_name VARCHAR(36) NOT NULL
                );
                """;
        try (Connection connection = getConnection();
            Statement statement = connection.createStatement();){
            statement.execute(sql);
        } catch (SQLException e){
            throw  new RuntimeException("Ошибка создания таблицы H2 (groups)", e);
        }
    }

    private Group mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("group_id");
        int course = rs.getInt("course");
        String name = rs.getString("group_name");
        int count = rs.getInt("students_count");

        return new Group(course, id, name, count);
    }

    private void initNextId() {
        String sql = "SELECT COALESCE(MAX(group_id), 0) + 1 FROM groups";
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(sql)) {
            if (rs.next()) {
                nextId = rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка инициализации id группы", e);
        }
    }

    @Override
    public void addGroupToRep(Group group) {
        if(group == null){throw new InvalidDataException("Группа не может быть null");}
        String sql = """
                INSERT INTO groups (group_id, course, group_name)
                VALUES (?, ?, ?)
                """;
        try (Connection connection = getConnection(); PreparedStatement preparedStatement = connection.prepareStatement(sql)){
            preparedStatement.setInt(1, group.getGroupId());
            preparedStatement.setInt(2, group.getCourseNumber());
            preparedStatement.setString(3, group.getGroupName());

            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new InvalidDataException("Группа с id " + group.getGroupId() + " уже существует");
            }
            throw new RuntimeException("Ошибка добавления группы", e);
        }
    }

    @Override
    public void deleteGroupById(int groupId) {
        String sql = """
                DELETE FROM groups
                WHERE group_id = ?;
                """;
        try(Connection connection = getConnection(); PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, groupId);
            int rows = preparedStatement.executeUpdate();
            if(rows == 0){
                throw new InvalidDataException("Группа с id " + groupId + " не найдена");
            }
        } catch (SQLException e) {
            if ("23503".equals(e.getSQLState())){
                throw new InvalidDataException("Нельзя удалить группу " + groupId + ", в ней есть студенты");
            }
            throw new RuntimeException("Ошибка удаления группы", e);
        }
    }

    @Override
    public void updateGroup(Group group) {
        if(group == null){throw new InvalidDataException("Группа не может быть null");}
        String sql = """
                UPDATE groups
                SET course = ?, group_name = ?
                WHERE group_id = ?;
                """;

        try(Connection connection = getConnection(); PreparedStatement preparedStatement = connection.prepareStatement(sql);) {
            preparedStatement.setInt(1, group.getCourseNumber());
            preparedStatement.setString(2, group.getGroupName());
            preparedStatement.setInt(3, group.getGroupId());

            int rows = preparedStatement.executeUpdate();
            if(rows == 0){
                throw new InvalidDataException("Группа с id " + group.getGroupId() + " не найдена");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка обновления группы", e);
        }
    }

    @Override
    public Optional<Group> findGroupById(int id) {
        String sql = """
                SELECT g.group_id, g.course, g.group_name,
                    (SELECT COUNT (*) FROM students s WHERE s.group_id = g.group_id) AS students_count FROM groups g
                WHERE group_id = ?
                """;

        try (Connection connection = getConnection(); PreparedStatement preparedStatement = connection.prepareStatement(sql);){
            preparedStatement.setInt(1, id);
            try(ResultSet rs = preparedStatement.executeQuery()){
                if(rs.next()){
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка поиска группы с id " + id, e);
        }
    }

    @Override
    public List<Group> findAll() {
        String sql = """
                SELECT g.group_id, g.course, g.group_name,
                    (SELECT COUNT (*) FROM students s WHERE s.group_id = g.group_id) AS students_count FROM groups g
                """;
        List<Group> res = new ArrayList<>();

        try (Connection connection = getConnection(); Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(sql);){
            while (rs.next()){
                res.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка чтения всех групп", e);
        }

        return res;
    }

    @Override
    public List<Group> findGroupsByCourse(int courseNumber) {
        String sql = """
                SELECT g.group_id, g.course, g.group_name,
                    (SELECT COUNT (*) FROM students s WHERE s.group_id = g.group_id) AS students_count FROM groups g
                WHERE course = ?;
                """;
        List<Group> res = new ArrayList<>();
        try (Connection connection = getConnection(); PreparedStatement preparedStatement = connection.prepareStatement(sql);){
            preparedStatement.setInt(1, courseNumber);
            try (ResultSet rs = preparedStatement.executeQuery()){
                while (rs.next()){
                    res.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка поиска групп по курсу " + courseNumber, e);
        }

        return res;
    }



    @Override
    public int generateId() {
        return nextId++;
    }
}
