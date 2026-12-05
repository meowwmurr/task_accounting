package ru.vsu.cs.mokrushin_k_a.service;

import ru.vsu.cs.mokrushin_k_a.exception.BusinessException;
import ru.vsu.cs.mokrushin_k_a.exception.GroupNotFoundException;
import ru.vsu.cs.mokrushin_k_a.model.Group;
import ru.vsu.cs.mokrushin_k_a.model.Student;
import ru.vsu.cs.mokrushin_k_a.repository.groupRep.GroupRepositoryInMemory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class GroupService {
    private final GroupRepositoryInMemory groupRepositoryInMemory;

    public GroupService(GroupRepositoryInMemory groupRepositoryInMemory) {
        this.groupRepositoryInMemory = groupRepositoryInMemory;
    }

    public void createGroup(int courseNum, String groupName){
        if (courseNum < 1 || courseNum > 6){throw new BusinessException("Invalid course number");
        }
        Group group = new Group(courseNum, groupRepositoryInMemory.generateId(), groupName);
        groupRepositoryInMemory.addGroupToRep(group);
    }

    public void deleteGroup(int groupId){
        Group group = groupRepositoryInMemory.findGroupById(groupId).orElseThrow(() -> new GroupNotFoundException(groupId));

        if(!group.isEmpty()){throw new BusinessException("Can't delete a non-empty group. Expel students first.");}
        groupRepositoryInMemory.deleteGroupById(groupId);
    }

    public Optional<Group> getGroupById(int groupId){
        return groupRepositoryInMemory.findGroupById(groupId);
    }

    public List<Group> getAllGroups() {
        return new ArrayList<>(groupRepositoryInMemory.findAll());
    }

    public List<Group> getGroupsByCourse(int courseNumber) {
        return groupRepositoryInMemory.findGroupsByCourse(courseNumber);
    }

    public List<Student> getStudentsFromGroup(int groupId){
        Group group = groupRepositoryInMemory.findGroupById(groupId).orElseThrow(() -> new GroupNotFoundException(groupId));
        return group.getStudentsList();
    }
}
