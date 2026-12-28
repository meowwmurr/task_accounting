package ru.vsu.cs.mokrushin_k_a.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import ru.vsu.cs.mokrushin_k_a.exception.InvalidDataException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Group {
    private final int groupId;
    private final int courseNumber;
    private final String groupName;
    private final List<Student> studentsList = new ArrayList<>();
    private int studentsCount;

    public Group(int courseNumber, int groupId, String groupName){
        this.courseNumber = courseNumber;
        this.groupId = groupId;
        this.groupName = groupName;
    }

    public Group(int courseNumber, int groupId, String groupName, int studentsCount){
        this.courseNumber = courseNumber;
        this.groupId = groupId;
        this.groupName = groupName;
        this.studentsCount = studentsCount;
    }

    public int getGroupId(){
        return groupId;
    }

    public void addStudent(Student student){
        if (student == null){
            throw new InvalidDataException("Student can't be null");
        }
        if (student.getGroupId() != this.groupId) {
            throw new InvalidDataException("Student from another group");
        }
        if (studentsList.contains(student)){
            throw new InvalidDataException("Student is already in this group");
        }

        studentsList.add(student);
        this.studentsCount++;
    }

    public void deleteStudent(Student student) {
        if (student == null) {
            throw new InvalidDataException("Student can't be null");
        }
        if (student.getGroupId() != this.groupId) {
            throw new InvalidDataException("Student from another group");
        }
        if (!studentsList.remove(student)) {
            throw new InvalidDataException("Student is not in this group");
        }

        this.studentsCount--;
    }

    @JsonIgnore
    public List<Student> getStudentsList(){
        return Collections.unmodifiableList(studentsList);
    }

    public String getGroupName() {
        return groupName;
    }

    public int getCourseNumber() {
        return courseNumber;
    }

    public int getStudentsCount(){
        return studentsCount;
    }

    public boolean isEmpty(){
        return studentsCount == 0;
    }

    @Override
    public boolean equals(Object o){
        if (o == this) return true;
        if (o == null || this.getClass() != o.getClass()) return false;

        Group group = (Group) o;
        return groupId == group.groupId;
    }

    @Override
    public int hashCode(){
        return Integer.hashCode(groupId);
    }

    @Override
    public String toString(){
        return "Group " +
                "{id = " + groupId +
                ", name = '" + groupName + '\'' +
                ", course = " + courseNumber +
                ", studentsCount = " + studentsCount +
                "}";
    }
}