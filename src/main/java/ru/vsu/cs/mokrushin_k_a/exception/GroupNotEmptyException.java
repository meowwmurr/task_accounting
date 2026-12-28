package ru.vsu.cs.mokrushin_k_a.exception;

public class GroupNotEmptyException extends RuntimeException {
    public GroupNotEmptyException(int groupId) {
        super("Нельзя удалить группу " + groupId + ": в ней есть студенты");
    }
}
