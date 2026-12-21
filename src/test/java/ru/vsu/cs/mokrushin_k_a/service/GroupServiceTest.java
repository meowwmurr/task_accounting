package ru.vsu.cs.mokrushin_k_a.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.vsu.cs.mokrushin_k_a.model.Group;
import ru.vsu.cs.mokrushin_k_a.repository.groupRep.GroupRepositoryInMemory;
import ru.vsu.cs.mokrushin_k_a.repository.studentRep.StudentRepository;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

class GroupServiceTest {

    @TempDir
    Path tempDir;

    @Test
    void createGroup() {
        String groupFile = tempDir.resolve("groupFile.txt").toString();
        GroupRepositoryInMemory groupRepo = new GroupRepositoryInMemory(groupFile);
        StudentRepository studentRepo = mock(StudentRepository.class);

        GroupService groupService = new GroupService(groupRepo, studentRepo);

        groupService.createGroup(1, "ПИ-201");
        assertEquals(1, groupRepo.findAll().size());
    }

    @Test
    void deleteGroup() {
        String groupFile = tempDir.resolve("groupFile.txt").toString();
        GroupRepositoryInMemory groupRepo = new GroupRepositoryInMemory(groupFile);
        StudentRepository studentRepo = mock(StudentRepository.class);

        GroupService groupService = new GroupService(groupRepo, studentRepo);

        groupService.createGroup(1, "ПИ-201");
        Group group = groupRepo.findAll().getFirst();

        groupService.deleteGroup(group.getGroupId());
        assertEquals(0, groupRepo.findAll().size());
    }
}