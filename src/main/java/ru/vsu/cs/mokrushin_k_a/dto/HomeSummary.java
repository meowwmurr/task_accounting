package ru.vsu.cs.mokrushin_k_a.dto;

public record HomeSummary(
        int groupCount,
        int studentCount,
        long completedTasks,
        long possibleTasks
) {}