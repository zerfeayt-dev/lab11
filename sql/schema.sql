-- Лабораторна робота 11: створення та наповнення бази даних
DROP DATABASE IF EXISTS company_db;
CREATE DATABASE company_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE company_db;

-- Відділи
CREATE TABLE departments (
    department_id INT          NOT NULL PRIMARY KEY,
    name          CHAR(30)     NOT NULL,
    phone         CHAR(15)     NULL
);

-- Співробітники
CREATE TABLE employees (
    employee_id   INT          NOT NULL PRIMARY KEY,
    last_name     VARCHAR(20)  NOT NULL,
    first_name    VARCHAR(10)  NOT NULL,
    position      VARCHAR(20)  NULL,
    department_id INT          NOT NULL,
    CONSTRAINT departments_employees_FK
        FOREIGN KEY (department_id) REFERENCES departments (department_id)
);

-- Завдання
CREATE TABLE tasks (
    task_id       INT          NOT NULL PRIMARY KEY AUTO_INCREMENT,
    description   VARCHAR(50)  NOT NULL,
    employee_id   INT          NOT NULL,
    CONSTRAINT employees_tasks_FK
        FOREIGN KEY (employee_id) REFERENCES employees (employee_id)
);

INSERT INTO departments (department_id, name, phone) VALUES
    (1, 'Бухгалтерія',       '+380441111111'),
    (2, 'Відділ розробки',   '+380442222222'),
    (3, 'Відділ кадрів',     NULL);

INSERT INTO employees (employee_id, last_name, first_name, position, department_id) VALUES
    (1, 'Шевченко', 'Олег',    'Бухгалтер',     1),
    (2, 'Коваль',   'Марія',   'Програміст',    2),
    (3, 'Бондар',   'Андрій',  'Тестувальник',  2),
    (4, 'Мельник',  'Ірина',   NULL,            3),
    (5, 'Ткачук',   'Петро',   'Керівник',      2);

INSERT INTO tasks (description, employee_id) VALUES
    ('Підготувати квартальний звіт',   1),
    ('Розробити модуль авторизації',   2),
    ('Написати unit-тести',            3),
    ('Виправити помилку у модулі БД',  2),
    ('Оновити особові справи',         4);
