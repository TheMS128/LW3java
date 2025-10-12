package org.example.config;

import com.mysql.cj.jdbc.MysqlDataSource;
import java.sql.*;
import javax.sql.DataSource;

import static org.example.enums.DBConstants.*;

public class ConnectionManager {

    private static DataSource getDataSource() {
        MysqlDataSource dataSource = new MysqlDataSource();
        dataSource.setURL(URL.getValue());
        dataSource.setUser(USER.getValue());
        dataSource.setPassword(PASSWORD.getValue());
        return dataSource;
    }

    public static Connection getConnectionByDataSource() throws SQLException {
        return getDataSource().getConnection();
    }

    public static Connection getConnectionByDriverManager() throws SQLException {
        return DriverManager.getConnection(
                URL.getValue(),
                USER.getValue(),
                PASSWORD.getValue()
        );
    }
}