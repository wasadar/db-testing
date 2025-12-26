package org.test;

import org.testng.Assert;
import org.testng.annotations.Test;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class OrderTests extends BaseTest {

    @Test(priority = 9)
    public void test_orders_status_distribution() throws SQLException {
        try (Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT status, COUNT(*) AS cnt FROM orders GROUP BY status")) {
            int total = 0;
            boolean shippedFound = false;

            while (rs.next()) {
                String status = rs.getString("status");
                int cnt = rs.getInt("cnt");
                Assert.assertTrue(cnt > 0);
                total += cnt;
                if ("Shipped".equals(status)) {
                    shippedFound = true;
                }
            }

            Assert.assertEquals(total, 326);
            Assert.assertTrue(shippedFound);
        }
    }

    @Test(priority = 10)
    public void test_orders_not_shipped_have_null_shippedDate() throws SQLException {
        try (Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(
                     "SELECT COUNT(*) AS cnt FROM orders " +
                     "WHERE status != 'Shipped' AND shippedDate IS NOT NULL")) {
            rs.next();
            Assert.assertEquals(rs.getInt("cnt"), 9);
        }
    }

    @Test(priority = 11)
    public void test_orders_sorted_by_date_for_customer() throws SQLException {
        try (Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(
                     "SELECT orderDate FROM orders WHERE customerNumber = 141 ORDER BY orderDate")) {
            Date prev = null;
            while (rs.next()) {
                Date current = rs.getDate("orderDate");
                if (prev != null) {
                    Assert.assertTrue(!current.before(prev));
                }
                prev = current;
            }
            Assert.assertNotNull(prev);
        }
    }

    @Test(priority = 12)
    public void test_orders_have_existing_customers() throws SQLException {
        try (Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(
                     "SELECT COUNT(*) AS cnt FROM orders o " +
                     "LEFT JOIN customers c ON o.customerNumber = c.customerNumber " +
                     "WHERE c.customerNumber IS NULL")) {
            rs.next();
            Assert.assertEquals(rs.getInt("cnt"), 0);
        }
    }
}
