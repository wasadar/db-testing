package org.test;

import org.testng.Assert;
import org.testng.annotations.Test;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class PaymentTests extends BaseTest {

    @Test(priority = 17)
    public void test_payments_sum_per_customer() throws SQLException {
        try (Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(
                     "SELECT customerNumber, SUM(amount) AS total " +
                     "FROM payments GROUP BY customerNumber")) {
            while (rs.next()) {
                int customerNumber = rs.getInt("customerNumber");
                double total = rs.getDouble("total");

                try (Statement s2 = con.createStatement();
                     ResultSet rs2 = s2.executeQuery(
                             "SELECT SUM(amount) AS t FROM payments WHERE customerNumber = " + customerNumber)) {
                    rs2.next();
                    Assert.assertEquals(total, rs2.getDouble("t"));
                }
            }
        }
    }

    @Test(priority = 18)
    public void test_payments_positive_amounts() throws SQLException {
        try (Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) AS cnt FROM payments WHERE amount <= 0")) {
            rs.next();
            Assert.assertEquals(rs.getInt("cnt"), 0);
        }
    }

    @Test(priority = 19)
    public void test_customers_with_many_payments() throws SQLException {
        try (Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(
                     "SELECT customerNumber, COUNT(*) AS cnt " +
                     "FROM payments GROUP BY customerNumber HAVING cnt > 3")) {
            int rows = 0;
            while (rs.next()) {
                Assert.assertTrue(rs.getInt("cnt") > 3);
                rows++;
            }
            Assert.assertTrue(rows > 0);
        }
    }

    @Test(priority = 20)
    public void test_first_payment_is_min_date() throws SQLException {
        try (Statement stmt = con.createStatement()) {
            ResultSet rsFirst = stmt.executeQuery("SELECT paymentDate FROM payments ORDER BY paymentDate LIMIT 1");
            rsFirst.next();
            Date first = rsFirst.getDate("paymentDate");

            ResultSet rsMin = stmt.executeQuery("SELECT MIN(paymentDate) AS mind FROM payments");
            rsMin.next();

            Assert.assertEquals(first, rsMin.getDate("mind"));
        }
    }
}
