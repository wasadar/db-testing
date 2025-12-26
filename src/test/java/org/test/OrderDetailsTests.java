package org.test;

import org.testng.Assert;
import org.testng.annotations.Test;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class OrderDetailsTests extends BaseTest {

    @Test(priority = 13)
    public void test_orderdetails_have_existing_orders() throws SQLException {
        try (Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(
                     "SELECT COUNT(*) AS cnt FROM orderdetails od " +
                     "LEFT JOIN orders o ON od.orderNumber = o.orderNumber " +
                     "WHERE o.orderNumber IS NULL")) {
            rs.next();
            Assert.assertEquals(rs.getInt("cnt"), 0);
        }
    }

    @Test(priority = 14)
    public void test_orderdetails_total_calculation() throws SQLException {
        try (Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT quantityOrdered, priceEach FROM orderdetails LIMIT 50")) {
            while (rs.next()) {
                int q = rs.getInt("quantityOrdered");
                double p = rs.getDouble("priceEach");
                Assert.assertTrue(q > 0);
                Assert.assertTrue(p > 0);
                Assert.assertTrue(q * p > 0);
            }
        }
    }

    @Test(priority = 15)
    public void test_order_with_most_positions() throws SQLException {
        try (Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(
                     "SELECT orderNumber, COUNT(*) AS cnt " +
                     "FROM orderdetails GROUP BY orderNumber ORDER BY cnt DESC LIMIT 1")) {
            rs.next();
            Assert.assertTrue(rs.getInt("cnt") > 10);
        }
    }

    @Test(priority = 16)
    public void test_orderdetails_avg_quantity_gt_30() throws SQLException {
        try (Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT AVG(quantityOrdered) AS avgq FROM orderdetails")) {
            rs.next();
            Assert.assertTrue(rs.getDouble("avgq") > 30);
        }
    }
}
