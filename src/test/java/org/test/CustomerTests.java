package org.test;

import org.testng.Assert;
import org.testng.annotations.Test;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class CustomerTests extends BaseTest {

    @Test(priority = 5)
    public void test_customers_count() throws SQLException {
        try (Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) AS cnt FROM customers")) {
            rs.next();
            Assert.assertEquals(rs.getInt("cnt"), 122);
        }
    }

    @Test(priority = 6)
    public void test_customers_group_by_country_ordered() throws SQLException {
        try (Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(
                     "SELECT country, COUNT(*) AS cnt " +
                     "FROM customers " +
                     "GROUP BY country " +
                     "ORDER BY cnt DESC")) {
            int prevCount = Integer.MAX_VALUE;
            int rows = 0;
            boolean usaFound = false;

            while (rs.next()) {
                String country = rs.getString("country");
                int cnt = rs.getInt("cnt");

                Assert.assertTrue(cnt <= prevCount);
                prevCount = cnt;

                if (rows == 0) {
                    Assert.assertEquals(country, "USA");
                    Assert.assertEquals(cnt, 36);
                }

                if ("USA".equals(country)) {
                    usaFound = true;
                    Assert.assertEquals(cnt, 36);
                }
                rows++;
            }

            Assert.assertEquals(rows, 28);
            Assert.assertTrue(usaFound);
        }
    }

    @Test(priority = 7)
    public void test_customers_from_usa() throws SQLException {
        try (Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(
                     "SELECT customerNumber, customerName, country " +
                     "FROM customers WHERE country = 'USA'")) {
            int rows = 0;
            boolean specificCustomerFound = false;

            while (rs.next()) {
                Assert.assertEquals(rs.getString("country"), "USA");

                if (rs.getInt("customerNumber") == 112) {
                    Assert.assertEquals(rs.getString("customerName"), "Signal Gift Stores");
                    specificCustomerFound = true;
                }
                rows++;
            }

            Assert.assertEquals(rows, 36);
            Assert.assertTrue(specificCustomerFound);
        }
    }

    @Test(priority = 8)
    public void test_customers_without_orders() throws SQLException {
        try (Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(
                     "SELECT customerNumber FROM customers " +
                     "WHERE customerNumber NOT IN (SELECT DISTINCT customerNumber FROM orders)")) {
            int rows = 0;
            while (rs.next()) {
                int customerNumber = rs.getInt("customerNumber");
                try (Statement s2 = con.createStatement();
                     ResultSet rs2 = s2.executeQuery(
                             "SELECT COUNT(*) AS cnt FROM orders WHERE customerNumber = " + customerNumber)) {
                    rs2.next();
                    Assert.assertEquals(rs2.getInt("cnt"), 0);
                }
                rows++;
            }
            Assert.assertTrue(rows > 0);
        }
    }
}
