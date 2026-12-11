package com.lab;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** Виконує запити до бази даних та виводить результати на консоль. */
public class CompanyDao {

    private final Connection connection;

    public CompanyDao(Connection connection) {
        this.connection = connection;
    }

    /** 1. Список усіх співробітників. */
    public void printAllEmployees() throws SQLException {
        String sql = "SELECT e.employee_id, e.last_name, e.first_name, e.position, d.name " +
                     "FROM employees e JOIN departments d ON e.department_id = d.department_id " +
                     "ORDER BY e.employee_id";
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            System.out.println("=== Усі співробітники ===");
            printEmployees(rs);
        }
    }

    /** 2. Список усіх завдань. */
    public void printAllTasks() throws SQLException {
        String sql = "SELECT t.task_id, t.description, e.last_name, e.first_name " +
                     "FROM tasks t JOIN employees e ON t.employee_id = e.employee_id " +
                     "ORDER BY t.task_id";
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            System.out.println("=== Усі завдання ===");
            while (rs.next()) {
                System.out.printf("#%d | %s | виконавець: %s %s%n",
                        rs.getInt("task_id"), rs.getString("description"),
                        rs.getString("last_name"), rs.getString("first_name"));
            }
        }
    }

    /** 3. Список співробітників зазначеного відділу. */
    public void printEmployeesByDepartment(int departmentId) throws SQLException {
        String sql = "SELECT e.employee_id, e.last_name, e.first_name, e.position, d.name " +
                     "FROM employees e JOIN departments d ON e.department_id = d.department_id " +
                     "WHERE e.department_id = ? ORDER BY e.employee_id";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, departmentId);
            try (ResultSet rs = ps.executeQuery()) {
                System.out.println("=== Співробітники відділу №" + departmentId + " ===");
                printEmployees(rs);
            }
        }
    }

    /** 4. Додати завдання для співробітника. */
    public void addTask(String description, int employeeId) throws SQLException {
        String sql = "INSERT INTO tasks (description, employee_id) VALUES (?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, description);
            ps.setInt(2, employeeId);
            int rows = ps.executeUpdate();
            System.out.println("=== Додано завдань: " + rows + " (співробітник №" + employeeId + ") ===");
        }
    }

    /** 5. Список завдань зазначеного співробітника. */
    public void printTasksByEmployee(int employeeId) throws SQLException {
        String sql = "SELECT task_id, description FROM tasks WHERE employee_id = ? ORDER BY task_id";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, employeeId);
            try (ResultSet rs = ps.executeQuery()) {
                System.out.println("=== Завдання співробітника №" + employeeId + " ===");
                boolean any = false;
                while (rs.next()) {
                    any = true;
                    System.out.printf("#%d | %s%n", rs.getInt("task_id"), rs.getString("description"));
                }
                if (!any) {
                    System.out.println("(завдань немає)");
                }
            }
        }
    }

    /** 6. Видалити співробітника (разом з його завданнями, щоб не порушити зовнішній ключ). */
    public void deleteEmployee(int employeeId) throws SQLException {
        boolean oldAutoCommit = connection.getAutoCommit();
        connection.setAutoCommit(false);
        try (PreparedStatement delTasks = connection.prepareStatement(
                     "DELETE FROM tasks WHERE employee_id = ?");
             PreparedStatement delEmp = connection.prepareStatement(
                     "DELETE FROM employees WHERE employee_id = ?")) {
            delTasks.setInt(1, employeeId);
            delTasks.executeUpdate();
            delEmp.setInt(1, employeeId);
            int rows = delEmp.executeUpdate();
            connection.commit();
            System.out.println(rows > 0
                    ? "=== Співробітника №" + employeeId + " видалено ==="
                    : "=== Співробітника №" + employeeId + " не знайдено ===");
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(oldAutoCommit);
        }
    }

    private void printEmployees(ResultSet rs) throws SQLException {
        boolean any = false;
        while (rs.next()) {
            any = true;
            String position = rs.getString("position");
            System.out.printf("#%d | %s %s | посада: %s | відділ: %s%n",
                    rs.getInt("employee_id"), rs.getString("last_name"), rs.getString("first_name"),
                    position == null ? "-" : position, rs.getString("name").trim());
        }
        if (!any) {
            System.out.println("(записів немає)");
        }
    }
}
