package ru.vsu.cs.mokrushin_k_a.service;

import org.springframework.stereotype.Service;
import ru.vsu.cs.mokrushin_k_a.exception.BusinessException;
import ru.vsu.cs.mokrushin_k_a.exception.GroupNotEmptyException;
import ru.vsu.cs.mokrushin_k_a.exception.GroupNotFoundException;
import ru.vsu.cs.mokrushin_k_a.model.Group;
import ru.vsu.cs.mokrushin_k_a.model.Student;
import ru.vsu.cs.mokrushin_k_a.repository.groupRep.GroupRepository;
import ru.vsu.cs.mokrushin_k_a.repository.studentRep.StudentRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class GroupService {
    private final GroupRepository groupRepositoryH2Impl;
    private final StudentRepository studentRepositoryH2Impl;

    public GroupService(GroupRepository groupRepositoryH2Impl, StudentRepository studentRepositoryH2Impl) {
        this.groupRepositoryH2Impl = groupRepositoryH2Impl;
        this.studentRepositoryH2Impl = studentRepositoryH2Impl;
    }

    public void createGroup(int courseNum, String groupName){
        if (courseNum < 1 || courseNum > 6){throw new BusinessException("Invalid course number");
        }
        Group group = new Group(courseNum, groupRepositoryH2Impl.generateId(), groupName);
        groupRepositoryH2Impl.addGroupToRep(group);
    }

    public void deleteGroup(int groupId){
        Group group = groupRepositoryH2Impl.findGroupById(groupId).orElseThrow(() -> new GroupNotFoundException(groupId));

        if(!group.isEmpty()){throw new GroupNotEmptyException(groupId);}
        groupRepositoryH2Impl.deleteGroupById(groupId);
    }

    public Optional<Group> getGroupById(int groupId){
        return groupRepositoryH2Impl.findGroupById(groupId);
    }

    public List<Group> getAllGroups() {
        return new ArrayList<>(groupRepositoryH2Impl.findAll());
    }

    public List<Group> getGroupsByCourse(int courseNumber) {
        return groupRepositoryH2Impl.findGroupsByCourse(courseNumber);
    }

    public List<Student> getStudentsFromGroup(int groupId){
        groupRepositoryH2Impl.findGroupById(groupId).orElseThrow(() -> new GroupNotFoundException(groupId));
        return studentRepositoryH2Impl.findByGroupId(groupId);
    }
}
