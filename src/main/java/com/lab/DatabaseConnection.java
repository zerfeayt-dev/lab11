package com.lab;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Окремий тип для створення з'єднання з БД.
 * Параметри (url, user, password) беруться з файлу властивостей db.properties.
 */
public class DatabaseConnection {

    private final String url;
    private final String user;
    private final String password;

    public DatabaseConnection(String propertiesFileName) throws IOException {
        Properties props = new Properties();
        try (InputStream in = DatabaseConnection.class
                .getClassLoader().getResourceAsStream(propertiesFileName)) {
            if (in == null) {
                throw new IOException("Файл властивостей не знайдено: " + propertiesFileName);
            }
            props.load(in);
        }
        this.url = props.getProperty("db.url");
        this.user = props.getProperty("db.user");
        this.password = props.getProperty("db.password");
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}
