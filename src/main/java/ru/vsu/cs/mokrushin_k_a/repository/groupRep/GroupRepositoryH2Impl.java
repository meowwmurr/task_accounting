package ru.vsu.cs.mokrushin_k_a.repository.groupRep;

import jakarta.annotation.PostConstruct;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import ru.vsu.cs.mokrushin_k_a.exception.InvalidDataException;
import ru.vsu.cs.mokrushin_k_a.model.Group;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class GroupRepositoryH2Impl implements GroupRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private int nextId;

    public GroupRepositoryH2Impl(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Group> rowMapper = (rs, rowNum) -> new Group(
            rs.getInt("course"),
            rs.getInt("group_id"),
            rs.getString("group_name"),
            rs.getInt("students_count")
    );

    @PostConstruct
    private void initNextId() {
        Integer max = jdbcTemplate.queryForObject(
                "SELECT COALESCE(MAX(group_id), 0) + 1 FROM groups",
                Map.of(),
                Integer.class
        );
        this.nextId = (max != null) ? max : 1;
    }

    @Override
    public void addGroupToRep(Group group) {
        if (group == null) {
            throw new InvalidDataException("Группа не может быть null");
        }

        var sql = """
                INSERT INTO groups (group_id, course, group_name)
                VALUES (:group_id, :course, :group_name)
                """;

        var params = Map.of(
                "group_id", group.getGroupId(),
                "course", group.getCourseNumber(),
                "group_name", group.getGroupName()
        );

        try {
            jdbcTemplate.update(sql, params);
        } catch (DuplicateKeyException e) {
            throw new InvalidDataException("Группа с id " + group.getGroupId() + " уже существует");
        }
    }

    @Override
    public void deleteGroupById(int groupId) {
        var sql = """
                DELETE FROM groups
                WHERE group_id = :group_id
                """;

        try {
            var rows = jdbcTemplate.update(sql, Map.of("group_id", groupId));
            if (rows == 0) {
                throw new InvalidDataException("Группа с id " + groupId + " не найдена");
            }
        } catch (DataIntegrityViolationException e) {
            throw new InvalidDataException("Нельзя удалить группу " + groupId + ", в ней есть студенты");
        }
    }

    @Override
    public void updateGroup(Group group) {
        if (group == null) {
            throw new InvalidDataException("Группа не может быть null");
        }

        var sql = """
                UPDATE groups
                SET course = :course, group_name = :group_name
                WHERE group_id = :group_id
                """;

        var params = Map.of(
                "course", group.getCourseNumber(),
                "group_name", group.getGroupName(),
                "group_id", group.getGroupId()
        );

        var rows = jdbcTemplate.update(sql, params);
        if (rows == 0) {
            throw new InvalidDataException("Группа с id " + group.getGroupId() + " не найдена");
        }
    }

    @Override
    public Optional<Group> findGroupById(int id) {
        var sql = """
                SELECT g.group_id, g.course, g.group_name,
                       (SELECT COUNT(*) FROM students s WHERE s.group_id = g.group_id) AS students_count
                FROM groups g
                WHERE g.group_id = :id
                """;

        return jdbcTemplate.query(sql, Map.of("id", id), rowMapper)
                .stream().findAny();
    }

    @Override
    public List<Group> findAll() {
        var sql = """
                SELECT g.group_id, g.course, g.group_name,
                       (SELECT COUNT(*) FROM students s WHERE s.group_id = g.group_id) AS students_count
                FROM groups g
                """;

        return jdbcTemplate.query(sql, rowMapper);
    }

    @Override
    public List<Group> findGroupsByCourse(int courseNumber) {
        var sql = """
                SELECT g.group_id, g.course, g.group_name,
                       (SELECT COUNT(*) FROM students s WHERE s.group_id = g.group_id) AS students_count
                FROM groups g
                WHERE g.course = :course
                """;

        return jdbcTemplate.query(sql, Map.of("course", courseNumber), rowMapper);
    }

    @Override
    public int generateId() {
        return nextId++;
    }
}