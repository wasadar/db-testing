package org.test;

import org.testng.Assert;
import org.testng.annotations.Test;

import java.sql.*;

public class ProcedureTests extends BaseTest {

    @Test(priority = 1)
    public void test_SelectCustomersByCountryAndCityExists() throws SQLException {
        try (Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery("SHOW PROCEDURE STATUS WHERE Name='SelectCustomersByCountryAndCity'")) {
            rs.next();
            Assert.assertEquals(rs.getString("Name"), "SelectCustomersByCountryAndCity");
        }
    }

    @Test(priority = 2)
    public void test_GetOrderByCustomerExists() throws SQLException {
        try (Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery("SHOW PROCEDURE STATUS WHERE Name='GetOrderByCustomer'")) {
            rs.next();
            Assert.assertEquals(rs.getString("Name"), "GetOrderByCustomer");
        }
    }

    @Test(priority = 3)
    public void test_SelectCustomersByCountryAndCity() throws SQLException {
        try (CallableStatement cs = con.prepareCall("{call SelectCustomersByCountryAndCity(?,?)}");
             Statement stmt = con.createStatement()) {
            cs.setString(1, "USA");
            cs.setString(2, "Las Vegas");
            try (ResultSet rs1 = cs.executeQuery();
                 ResultSet rs2 = stmt.executeQuery("SELECT * FROM customers WHERE country='USA' AND city='Las Vegas'")) {
                Assert.assertTrue(ResultSetComparator.compareResultSets(rs1, rs2));
            }
        }
    }

    @Test(priority = 4)
    public void test_GetOrderByCustomer() throws SQLException {
        try (CallableStatement cs = con.prepareCall("{call GetOrderByCustomer(?,?,?,?,?)}");
             Statement stmt = con.createStatement()) {
            cs.setInt(1, 141);
            cs.registerOutParameter(2, Types.INTEGER);
            cs.registerOutParameter(3, Types.INTEGER);
            cs.registerOutParameter(4, Types.INTEGER);
            cs.registerOutParameter(5, Types.INTEGER);
            cs.execute();

            try (ResultSet rs = stmt.executeQuery(
                    "SELECT\n" +
                    "(SELECT count(*) FROM orders WHERE customerNumber = 141 AND status = 'Shipped') AS Shipped,\n" +
                    "(SELECT count(*) FROM orders WHERE customerNumber = 141 AND status = 'Cancelled') AS Cancelled,\n" +
                    "(SELECT count(*) FROM orders WHERE customerNumber = 141 AND status = 'Resolved') AS Resolved,\n" +
                    "(SELECT count(*) FROM orders WHERE customerNumber = 141 AND status = 'Disputed') AS Disputed")) {
                rs.next();

                Assert.assertEquals(cs.getInt(2), rs.getInt("Shipped"));
                Assert.assertEquals(cs.getInt(3), rs.getInt("Cancelled"));
                Assert.assertEquals(cs.getInt(4), rs.getInt("Resolved"));
                Assert.assertEquals(cs.getInt(5), rs.getInt("Disputed"));
            }
        }
    }
}
