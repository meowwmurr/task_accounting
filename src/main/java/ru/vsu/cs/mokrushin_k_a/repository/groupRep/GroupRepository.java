package ru.vsu.cs.mokrushin_k_a.repository.groupRep;

import ru.vsu.cs.mokrushin_k_a.model.Group;

import java.util.List;
import java.util.Optional;

public interface GroupRepository {

    void addGroupToRep(Group group);

    void deleteGroupById(int groupId);

    Optional<Group> findGroupById(int id);

    List<Group> findAll();

    void updateGroup(Group group);

    int generateId();

    List<Group> findGroupsByCourse(int courseNumber);
}
