package com.lab;

import java.sql.Connection;

public class Main {

    public static void main(String[] args) {
        try {
            DatabaseConnection db = new DatabaseConnection("db.properties");

            try (Connection connection = db.getConnection()) {
                System.out.println("З'єднання з базою даних встановлено.\n");
                CompanyDao dao = new CompanyDao(connection);

                dao.printAllEmployees();                 // усі співробітники
                System.out.println();

                dao.printAllTasks();                     // усі завдання
                System.out.println();

                dao.printEmployeesByDepartment(2);       // співробітники відділу №2
                System.out.println();

                dao.addTask("Підготувати документацію", 2); // додати завдання співробітнику №2
                System.out.println();

                dao.printTasksByEmployee(2);             // завдання співробітника №2
                System.out.println();

                dao.deleteEmployee(4);                   // видалити співробітника №4
                System.out.println();

                dao.printAllEmployees();                 // перевірка після видалення
            }
        } catch (Exception e) {
            System.err.println("Помилка: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
