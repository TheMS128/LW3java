package org.example.config;

import org.apache.commons.dbcp2.BasicDataSource;
import org.example.enums.DBConstants;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

import java.sql.*;
import javax.sql.DataSource;

@Configuration
@ComponentScan(basePackages = "org.example")
public class ConnectionManager {

    @Bean
    public DataSource dataSource() {
        BasicDataSource dataSource = new BasicDataSource();
        dataSource.setUrl(DBConstants.URL.getValue());
        dataSource.setUsername(DBConstants.USER.getValue());
        dataSource.setPassword(DBConstants.PASSWORD.getValue());
        dataSource.setDriverClassName("com.mysql.cj.jdbc.Driver");
        return dataSource;
    }
}