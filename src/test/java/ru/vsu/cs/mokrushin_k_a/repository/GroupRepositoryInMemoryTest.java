package ru.vsu.cs.mokrushin_k_a.repository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.vsu.cs.mokrushin_k_a.model.Group;
import ru.vsu.cs.mokrushin_k_a.repository.groupRep.GroupRepositoryInMemory;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;

class GroupRepositoryInMemoryTest {
    @TempDir
    Path tempDir;

    @Test
    void addGroupToRep(){
        String filepath = tempDir.resolve("testStudent.txt").toString();
        GroupRepositoryInMemory groupRepositoryInMemory = new GroupRepositoryInMemory(filepath);
        Group group = new Group(1, 101, "ПИ-202");
        groupRepositoryInMemory.addGroupToRep(group);

        assertEquals(1, groupRepositoryInMemory.findAll().size());
    }

    @Test
    void deleteGroupFromRep(){
        String filepath = tempDir.resolve("testStudent.txt").toString();
        GroupRepositoryInMemory groupRepositoryInMemory = new GroupRepositoryInMemory(filepath);
        Group group = new Group(1, 101, "ПИ-202");
        groupRepositoryInMemory.addGroupToRep(group);
        groupRepositoryInMemory.deleteGroupById(group.getGroupId());

        assertEquals(0, groupRepositoryInMemory.findAll().size());
    }

    @Test
    void updateGroup(){
        String filepath = tempDir.resolve("testStudent.txt").toString();
        GroupRepositoryInMemory groupRepositoryInMemory = new GroupRepositoryInMemory(filepath);
        Group group = new Group(1, 101, "ПИ-202");
        groupRepositoryInMemory.addGroupToRep(group);

        Group newGroup = new Group(1, 101, "ПИ-202-new");
        groupRepositoryInMemory.updateGroup(newGroup);
        Group groupInMemory = groupRepositoryInMemory.findGroupById(group.getGroupId()).orElseThrow();

        assertEquals("ПИ-202-new", groupInMemory.getGroupName());
    }
}
