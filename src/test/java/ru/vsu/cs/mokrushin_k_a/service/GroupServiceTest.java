package ru.vsu.cs.mokrushin_k_a.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.vsu.cs.mokrushin_k_a.model.Group;
import ru.vsu.cs.mokrushin_k_a.repository.groupRep.GroupRepositoryInMemory;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;

class GroupServiceTest {
    @TempDir
    Path tempDir;

    @Test
    void createGroup(){
        String groupFile = tempDir.resolve("groupFile.txt").toString();

        GroupRepositoryInMemory groupRepositoryInMemory = new GroupRepositoryInMemory(groupFile);
        GroupService groupService = new GroupService(groupRepositoryInMemory);

        groupService.createGroup(1, "ПИ-201");
        assertEquals(1, groupRepositoryInMemory.findAll().size());
    }

    @Test
    void deleteGroup(){
        String groupFile = tempDir.resolve("groupFile.txt").toString();

        GroupRepositoryInMemory groupRepositoryInMemory = new GroupRepositoryInMemory(groupFile);
        GroupService groupService = new GroupService(groupRepositoryInMemory);

        groupService.createGroup(1, "ПИ-201");
        Group group = groupRepositoryInMemory.findAll().getFirst();

        groupService.deleteGroup(group.getGroupId());
        assertEquals(0, groupRepositoryInMemory.findAll().size());
    }
}
