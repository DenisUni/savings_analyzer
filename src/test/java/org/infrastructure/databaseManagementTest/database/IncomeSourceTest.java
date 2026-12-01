
package org.infrastructure.databaseManagementTest.database;

import org.domain.IncomeSource;
import org.infrastructure.database.DatabaseManagement;
import org.junit.jupiter.api.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.*;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class IncomeSourceTest {

    private static final String DB_TEST_URL =
            "src/main/java/org/infrastructure/database/test-database.db";

    private static final String SQL_TEST_URL =
            "jdbc:sqlite:" + DB_TEST_URL;

    @BeforeEach
    void setUp() throws SQLException {

        DatabaseManagement.setUrl(SQL_TEST_URL);

        DatabaseManagement.createTables();

        try (Connection conn = DriverManager.getConnection(SQL_TEST_URL);
             Statement stmt = conn.createStatement()) {

            stmt.executeUpdate("DELETE FROM SavingsCategory");
            stmt.executeUpdate("DELETE FROM IncomeSource");
            stmt.executeUpdate("DELETE FROM SaveProfile");
            stmt.executeUpdate("DELETE FROM User");
        }
    }

    @AfterAll
    static void tearDown() throws SQLException, IOException {
        Files.deleteIfExists(Paths.get(DB_TEST_URL));
    }

    // Helper method

    private void createUserAndSaveProfile() throws SQLException {

        DatabaseManagement.userInsert(
                "001", "test_user", "test_email"
        );

        DatabaseManagement.saveProfileInsert(
                "001", "sp_01", "test_profile", 0.5
        );
    }


    @Nested
    @DisplayName("Normal cases: IncomeSource insert")
    class NormalCasesIncomeSourceInsert {

        @Test
        void testInsertIncomeSource() throws SQLException {

            createUserAndSaveProfile();

            DatabaseManagement.incomeSourceInsert(
                    "inc_01",
                    "001",
                    "sp_01",
                    "Salary",
                    2500.00,
                    "Monthly salary",
                    true
            );

            ArrayList<IncomeSource> list =
                    DatabaseManagement.incomeSourceSearch("001", "sp_01");

            assertEquals(1, list.size());

            assertEquals("inc_01", list.get(0).getIncome_id());
            assertEquals("001", list.get(0).getId());
            assertEquals("sp_01", list.get(0).getSave_id());
            assertEquals("Salary", list.get(0).getName());
            assertEquals(2500.00, list.get(0).getAmount());
            assertEquals("Monthly salary", list.get(0).getDescription());
            assertTrue(list.get(0).isActive());
        }

        @Test
        void testInsertTwoIncomeSources() throws SQLException {

            createUserAndSaveProfile();

            DatabaseManagement.incomeSourceInsert(
                    "inc_01", "001", "sp_01",
                    "Salary", 2500.00, "Monthly salary", true
            );

            DatabaseManagement.incomeSourceInsert(
                    "inc_02", "001", "sp_01",
                    "Side Job", 500.00, "Additional income", false
            );

            ArrayList<IncomeSource> list =
                    DatabaseManagement.incomeSourceSearch("001", "sp_01");

            assertEquals(2, list.size());
        }

        @Test
        void testInsertZeroAmount() throws SQLException {

            createUserAndSaveProfile();

            DatabaseManagement.incomeSourceInsert(
                    "inc_01", "001", "sp_01",
                    "Gift", 0.0, "No income", true
            );

            ArrayList<IncomeSource> list =
                    DatabaseManagement.incomeSourceSearch("001", "sp_01");

            assertEquals(1, list.size());
            assertEquals(0.0, list.get(0).getAmount());
        }

        @Test
        void testInsertInactiveIncomeSource() throws SQLException {

            createUserAndSaveProfile();

            DatabaseManagement.incomeSourceInsert(
                    "inc_01", "001", "sp_01",
                    "Old Job", 1500.0, "Previous job", false
            );

            ArrayList<IncomeSource> list =
                    DatabaseManagement.incomeSourceSearch("001", "sp_01");

            assertEquals(1, list.size());
            assertFalse(list.get(0).isActive());
        }

        @Test
        void testInsertSameIncomeIdDifferentSaveProfiles() throws SQLException {

            DatabaseManagement.userInsert("001", "user1", "email1");

            DatabaseManagement.saveProfileInsert(
        "001", "sp_01", "profile1", 0.4);

            DatabaseManagement.saveProfileInsert(
                    "001", "sp_02", "profile2", 0.6);

            DatabaseManagement.incomeSourceInsert(
                    "inc_01", "001", "sp_01",
                    "Salary", 2000.0, "Salary 1", true
            );

            SQLException e = assertThrows(SQLException.class, () ->
                    DatabaseManagement.incomeSourceInsert(
                            "inc_01", "001", "sp_02",
                            "Salary", 3000.0, "Salary 2", true
                    )
            );

            assertEquals(19, e.getErrorCode());
        }
    }

    // --------------------------------------------------
    // Edge Cases: IncomeSource Insert
    // --------------------------------------------------

    @Nested
    @DisplayName("Edge cases: IncomeSource insert")
    class EdgeCasesIncomeSourceInsert {

        @Test
        void testForeignKeyInsertIncomeSource() throws SQLException {

            createUserAndSaveProfile();

            SQLException e = assertThrows(SQLException.class, () ->
                    DatabaseManagement.incomeSourceInsert(
                            "inc_01",
                            "unknown_user",
                            "sp_01",
                            "Salary",
                            2500.0,
                            "Monthly salary",
                            true
                    )
            );

            assertEquals(19, e.getErrorCode());

            ArrayList<IncomeSource> list =
                    DatabaseManagement.incomeSourceSearch("001", "sp_01");

            assertTrue(list.isEmpty());
        }

        @Test
        void testForeignKeyInvalidSaveProfile() throws SQLException {

            DatabaseManagement.userInsert(
                    "001", "test_user", "test_email");

            SQLException e = assertThrows(SQLException.class, () ->
                    DatabaseManagement.incomeSourceInsert(
                            "inc_01",
                            "001",
                            "unknown_profile",
                            "Salary",
                            2500.0,
                            "Monthly salary",
                            true
                    )
            );

            assertEquals(19, e.getErrorCode());
        }

        @Test
        void testDuplicateIncomeId() throws SQLException {

            createUserAndSaveProfile();

            DatabaseManagement.incomeSourceInsert(
                    "inc_01", "001", "sp_01",
                    "Salary", 2500.0, "Salary 1", true
            );

            SQLException e = assertThrows(SQLException.class, () ->
                    DatabaseManagement.incomeSourceInsert(
                            "inc_01", "001", "sp_01",
                            "Side Job", 500.0, "Salary 2", true
                    )
            );

            assertEquals(19, e.getErrorCode());

            ArrayList<IncomeSource> list =
                    DatabaseManagement.incomeSourceSearch("001", "sp_01");

            assertEquals(1, list.size());
        }

        @Test
        void testNegativeAmount() throws SQLException {

            createUserAndSaveProfile();

            SQLException e = assertThrows(SQLException.class, () ->
                    DatabaseManagement.incomeSourceInsert(
                            "inc_01", "001", "sp_01",
                            "Salary", -100.0, "Negative amount", true
                    )
            );

            assertEquals(19, e.getErrorCode());

            assertTrue(DatabaseManagement.incomeSourceSearch("001", "sp_01").isEmpty());
        }

        @Test
        void testEmptyIncomeId() throws SQLException {

            createUserAndSaveProfile();

            // Empty income_id is currently allowed by your schema.
            // This test documents the current database behavior.
            SQLException e = assertThrows(SQLException.class, () ->
            {DatabaseManagement.incomeSourceInsert(
                    " ", "001", "sp_01",
                    "Salary", 1000.0, "Empty ID", true
            );});

            assertEquals(19, e.getErrorCode());

        }
    }

    @Nested
    @DisplayName("Search cases: IncomeSource search")
    class IncomeSourceSearchTests {

        @Test
        void testSearchNotExistingIncomeSource() throws SQLException {

            createUserAndSaveProfile();

            ArrayList<IncomeSource> list =
                    DatabaseManagement.incomeSourceSearch("001", "sp_01");

            assertTrue(list.isEmpty());
        }

        @Test
        void testSearchOnlySpecificSaveProfile() throws SQLException {

            DatabaseManagement.userInsert(
                    "001", "test_user", "test_email");

            DatabaseManagement.saveProfileInsert(
                    "001", "sp_01", "profile1", 0.4);

            DatabaseManagement.saveProfileInsert(
                    "001", "sp_02", "profile2", 0.6);

            DatabaseManagement.incomeSourceInsert(
                    "inc_01", "001", "sp_01",
                    "Salary", 2500.0, "Salary 1", true);

            DatabaseManagement.incomeSourceInsert(
                    "inc_02", "001", "sp_02",
                    "Side Job", 500.0, "Salary 2", true);

            ArrayList<IncomeSource> list =
                    DatabaseManagement.incomeSourceSearch("001", "sp_01");

            assertEquals(1, list.size());
            assertEquals("inc_01", list.get(0).getIncome_id());
        }

        @Test
        void testSearchOnlySpecificUser() throws SQLException {

            DatabaseManagement.userInsert(
                    "001", "user1", "email1");

            DatabaseManagement.userInsert(
                    "002", "user2", "email2");

            DatabaseManagement.saveProfileInsert(
                    "001", "sp_01", "profile1", 0.4);

            DatabaseManagement.saveProfileInsert(
                    "002", "sp_02", "profile2", 0.6);

            DatabaseManagement.incomeSourceInsert(
                    "inc_01", "001", "sp_01",
                    "Salary", 2500.0, "User 1 income", true
            );

            DatabaseManagement.incomeSourceInsert(
                    "inc_02", "002", "sp_02",
                    "Salary", 3000.0, "User 2 income", true
            );

            ArrayList<IncomeSource> list =
                    DatabaseManagement.incomeSourceSearch("001", "sp_01");

            assertEquals(1, list.size());
            assertEquals("inc_01", list.get(0).getIncome_id());
            assertEquals("001", list.get(0).getId());
        }
    }
}
