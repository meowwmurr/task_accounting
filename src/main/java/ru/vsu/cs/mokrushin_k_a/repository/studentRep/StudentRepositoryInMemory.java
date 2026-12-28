package ru.vsu.cs.mokrushin_k_a.repository.studentRep;

import ru.vsu.cs.mokrushin_k_a.exception.InvalidDataException;
import ru.vsu.cs.mokrushin_k_a.model.Student;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;


public class StudentRepositoryInMemory implements StudentRepository{
    private int nextId = 1;
    private final Map<Integer, Student> students = new HashMap<>();
    private final String filePath;

    public StudentRepositoryInMemory(String filePath){
        this.filePath = filePath;
        load();
    }

    private void load(){
        File file = new File(filePath);
        if(!file.exists()){
            return;
        }

        try(BufferedReader br = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null){
                if(line.isBlank()){continue;}
                String[] parts = line.split(";");
                int studentId = Integer.parseInt(parts[0]);
                String fullName = parts[1];
                int groupId = Integer.parseInt(parts[2]);
                HashMap<Integer, Boolean> tasks = new HashMap<>();
                tasks.put(1, Boolean.parseBoolean(parts[3]));
                tasks.put(2, Boolean.parseBoolean(parts[4]));
                tasks.put(3, Boolean.parseBoolean(parts[5]));

                Student student = new Student(fullName, groupId, studentId, tasks);
                students.put(studentId, student);

                if(studentId >= nextId){
                    nextId = studentId + 1;
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void save(){
        try(BufferedWriter bw = new BufferedWriter(new FileWriter(filePath, StandardCharsets.UTF_8))) {
            for(Student s : students.values()){
                String line = s.getStudentId() + ";" +
                        s.getFullName() + ";" +
                        s.getGroupId() + ";" +
                        s.taskStatus(1) + ";" +
                        s.taskStatus(2) + ";" +
                        s.taskStatus(3);
                bw.write(line);
                bw.newLine();
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void addStudentToRep(Student student){
        if (student == null){
            throw new InvalidDataException("Student can't be null");
        }
        if (students.containsKey(student.getStudentId())){
            throw new InvalidDataException("Student with id " + student.getStudentId() + " already exists");
        }
        students.put(student.getStudentId(), student);
        save();
    }

    @Override
    public void deleteStudentFromRepo(Student student){
        if (student == null) throw new IllegalArgumentException();
        students.remove(student.getStudentId());
        save();
    }

    @Override
    public void updateStudent(Student student){
        if(student == null){
            throw new InvalidDataException("Student can't be null");
        }

        students.put(student.getStudentId(), student);
        save();
    }

    @Override
    public Optional<Student> findById(int id){
        return Optional.ofNullable(students.get(id));
    }

    @Override
    public List<Student> findAll(){
        return new ArrayList<>(students.values());
    }

    public int generateId(){
        return nextId++;
    }

    @Override
    public List<Student> findByGroupId(int groupId) {
        List<Student> result = new ArrayList<>();

        for (Student student : findAll()) {
            if (student.getGroupId() == groupId) {
                result.add(student);
            }
        }
        return result;
    }

    @Override
    public void updateTaskStatus(int studentId, int taskNum, boolean status) {
        Student student = findById(studentId).orElseThrow();
        student.updateTasks(taskNum, status);
        updateStudent(student);
    }
}
