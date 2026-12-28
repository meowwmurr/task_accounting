CREATE TABLE IF NOT EXISTS groups (
    group_id INT PRIMARY KEY,
    course INT NOT NULL,
    group_name VARCHAR(36) NOT NULL
);

CREATE TABLE IF NOT EXISTS students (
    student_id INT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    group_id INT NOT NULL,
    task1 BOOLEAN NOT NULL DEFAULT FALSE,
    task2 BOOLEAN NOT NULL DEFAULT FALSE,
    task3 BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_student_group FOREIGN KEY (group_id) REFERENCES groups(group_id)
);