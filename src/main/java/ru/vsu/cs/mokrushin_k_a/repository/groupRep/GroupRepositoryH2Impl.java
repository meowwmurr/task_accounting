package ru.vsu.cs.mokrushin_k_a.repository.groupRep;

import ru.vsu.cs.mokrushin_k_a.model.Group;

import java.sql.*;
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
            throw  new RuntimeException("Ошибка создания таблицы H2 (groups)");
        }
    }

    private Group mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("group_id");
        int course = rs.getInt("course");
        String name = rs.getString("group_name");
        return new Group(course, id, name);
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

    }

    @Override
    public void deleteGroupById(int groupId) {

    }

    @Override
    public Optional<Group> findGroupById(int id) {
        return Optional.empty();
    }

    @Override
    public List<Group> findAll() {
        return List.of();
    }

    @Override
    public List<Group> findGroupsByCourse(int courseNumber) {
        return List.of();
    }

    @Override
    public void updateGroup(Group group) {

    }

    @Override
    public int generateId() {
        return nextId++;
    }

}
