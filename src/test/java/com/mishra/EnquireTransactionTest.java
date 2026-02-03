package com.mishra;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.Vector;

import static org.junit.jupiter.api.Assertions.*;

public class EnquireTransactionTest extends BaseTest {

    @Test
    @DisplayName("Test FetchTransaction with valid date range")
    public void testFetchTransactionSuccess() throws Exception {
        insertTestTransaction("TXN001", "Deposit", 500.0f, "10:00:00", "2024-06-15", "External", "Checking", "user1");
        insertTestTransaction("TXN002", "Withdrawal", 200.0f, "11:00:00", "2024-06-16", "Checking", "External", "user1");
        
        EnquireTransaction enquire = new EnquireTransaction();
        Vector[] results = enquire.FetchTransaction("user1", "2024-06-01", "2024-06-30");
        
        assertNotNull(results);
        assertEquals(2, results.length);
        assertNotNull(results[0]);
        assertNotNull(results[1]);
    }

    @Test
    @DisplayName("Test FetchTransaction with empty start date")
    public void testFetchTransactionEmptyStartDate() throws Exception {
        EnquireTransaction enquire = new EnquireTransaction();
        Vector[] results = enquire.FetchTransaction("user1", "", "2024-06-30");
        
        assertNotNull(results);
        assertEquals(2, results.length);
        assertTrue(results[0] == null || results[0].isEmpty());
        assertTrue(results[1] == null || results[1].isEmpty());
    }

    @Test
    @DisplayName("Test FetchTransaction with empty end date")
    public void testFetchTransactionEmptyEndDate() throws Exception {
        EnquireTransaction enquire = new EnquireTransaction();
        Vector[] results = enquire.FetchTransaction("user1", "2024-06-01", "");
        
        assertNotNull(results);
        assertEquals(2, results.length);
        assertTrue(results[0] == null || results[0].isEmpty());
        assertTrue(results[1] == null || results[1].isEmpty());
    }

    @Test
    @DisplayName("Test FetchTransaction with no matching transactions")
    public void testFetchTransactionNoResults() throws Exception {
        EnquireTransaction enquire = new EnquireTransaction();
        Vector[] results = enquire.FetchTransaction("user1", "2024-01-01", "2024-01-31");
        
        assertNotNull(results);
        assertEquals(2, results.length);
    }

    @Test
    @DisplayName("Test FetchTransaction returns column names")
    public void testFetchTransactionReturnsColumnNames() throws Exception {
        EnquireTransaction enquire = new EnquireTransaction();
        Vector[] results = enquire.FetchTransaction("user1", "2024-06-01", "2024-06-30");
        
        assertNotNull(results);
        Vector columnNames = results[0];
        assertNotNull(columnNames);
        assertTrue(columnNames.contains("Trans_Number"));
        assertTrue(columnNames.contains("Trans_Amount"));
        assertTrue(columnNames.contains("Trans_Time"));
        assertTrue(columnNames.contains("Trans_Date"));
        assertTrue(columnNames.contains("From_Acc"));
        assertTrue(columnNames.contains("To_Acc"));
        assertTrue(columnNames.contains("Trans_Type"));
    }
}
