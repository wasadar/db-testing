package org.test;

import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class BaseTest {
    protected Connection con = null;

    @BeforeClass
    public void setup() throws SQLException {
        con = DriverManager.getConnection("jdbc:mysql://localhost:3306/classicmodels", "user", "password");
    }

    @AfterClass
    public void tearDown() throws SQLException {
        if (con != null && !con.isClosed()) {
            con.close();
        }
    }
}