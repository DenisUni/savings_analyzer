package org.infrastructure.databaseManagementTest.database;

import org.domain.SavingsCategory;
import org.infrastructure.AppPaths;
import org.infrastructure.database.DatabaseManagement;
import org.junit.jupiter.api.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.*;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class SavingsCategoryTest {


    @BeforeEach
    void setUp() throws SQLException, IOException {

        //Create the test database
        AppPaths.createFolders();

        DatabaseManagement.createTables();

        //Start with an empty database
        try (Connection conn = DatabaseManagement.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("DELETE FROM SavingsCategory");
            stmt.executeUpdate("DELETE FROM IncomeSource");
            stmt.executeUpdate("DELETE FROM SaveProfile");
            stmt.executeUpdate("DELETE FROM User");
        }
    }

    /*@AfterAll
    static void tearDown() throws SQLException, IOException
    {
        Files.delete(Paths.get(DB_TEST_URL));
    }*/



    @Test
    void testForeignKeyInsertSavingsCategory() throws SQLException {

        DatabaseManagement.userInsert(
                "001", "test_user", "test_email");

        //SavingsProfile not exist

        SQLException e = assertThrows(SQLException.class, () ->
                DatabaseManagement.savingsCategoryInsert(
                        "cat_01",
                        "unknown_profile",
                        "001",
                        "Food",
                        0.3,
                        "Food savings"
                )
        );

        assertEquals(19, e.getErrorCode());

        ArrayList<SavingsCategory> list =
                DatabaseManagement.savingsCategorySearch("001", "unknown_profile");

        assertTrue(list.isEmpty());
    }

    @Test
    void testInvalidPercentSavingsCategory() throws SQLException {

        DatabaseManagement.userInsert(
                "001", "test_user", "test_email");

        DatabaseManagement.saveProfileInsert(
                "001", "sp_01", "test_profile", 0.5);

        SQLException e = assertThrows(SQLException.class, () ->
                DatabaseManagement.savingsCategoryInsert(
                        "cat_01",
                        "sp_01",
                        "001",
                        "Food",
                        1.01,
                        "Food savings"
                )
        );

        assertEquals(19, e.getErrorCode());

        ArrayList<SavingsCategory> list =
                DatabaseManagement.savingsCategorySearch("001", "sp_01");

        assertTrue(list.isEmpty());
    }

    @Test
    void testDuplicateCategoryId() throws SQLException {

        DatabaseManagement.userInsert(
                "001", "test_user", "test_email"
        );

        DatabaseManagement.saveProfileInsert(
                "001", "sp_01", "test_profile", 0.5
        );

        DatabaseManagement.savingsCategoryInsert(
                "cat_01",
                "sp_01",
                "001",
                "Food",
                0.3,
                "Food savings"
        );

        SQLException e = assertThrows(SQLException.class, () ->
                DatabaseManagement.savingsCategoryInsert(
                        "cat_01",
                        "sp_01",
                        "001",
                        "Transport",
                        0.2,
                        "Transport savings"
                )
        );

        assertEquals(19, e.getErrorCode());

        ArrayList<SavingsCategory> list =
                DatabaseManagement.savingsCategorySearch("001", "sp_01");

        assertEquals(1, list.size());
        assertEquals("Food", list.get(0).getName());
    }



}
