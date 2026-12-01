package org.infrastructure.databaseManagementTest.database;

import org.domain.SaveProfile;
import org.infrastructure.database.DatabaseManagement;
import org.junit.jupiter.api.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class SaveProfileTest {

    private static final String DB_TEST_URL = "src/main/java/org/infrastructure/database/test-database.db";
    private static final String SQL_TEST_URL = "jdbc:sqlite:"+ DB_TEST_URL;


    @BeforeEach
    void setUp() throws SQLException {

        //Create the test database
        DatabaseManagement.setUrl(SQL_TEST_URL);

        DatabaseManagement.createTables();

        //Start with an empty database
        try (Connection conn = DriverManager.getConnection(SQL_TEST_URL);
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("DELETE FROM SavingsCategory");
            stmt.executeUpdate("DELETE FROM IncomeSource");
            stmt.executeUpdate("DELETE FROM SaveProfile");
            stmt.executeUpdate("DELETE FROM User");
        }
    }

    @AfterAll
    static void tearDown() throws SQLException, IOException
    {
        Files.delete(Paths.get(DB_TEST_URL));
    }

    @Nested
    @DisplayName("Normal case: SaveProfile insert")
    class normalCaseProfileInsert{

        @Test
        void testInsertSaveProfile() throws SQLException{
            DatabaseManagement.userInsert(
                    "001","test_user_name","test_user_email");

            DatabaseManagement.saveProfileInsert("001","sp_01","test_profile",0.50);

            ArrayList< SaveProfile > list = DatabaseManagement.saveProfileSearch("001");

            assertEquals(1,list.size());

            assertEquals("001",list.get(0).getUser_id());
            assertEquals("sp_01",list.get(0).getSave_id());
            assertEquals("test_profile",list.get(0).getName());
            assertEquals(0.50,list.get(0).getSaving_rate());

        }

        @Test
        void testInsertTwoSaveProfile() throws SQLException{
            DatabaseManagement.userInsert(
                    "001","test_user_name1","test_user_email1");

            DatabaseManagement.saveProfileInsert("001","sp_01","test_profile1",0.40);
            DatabaseManagement.saveProfileInsert("001","sp_02","test_profile2",0.60);

            ArrayList< SaveProfile > list = DatabaseManagement.saveProfileSearch("001");

            assertEquals(2,list.size());

            assertEquals("001",list.get(0).getUser_id());
            assertEquals("sp_01",list.get(0).getSave_id());
            assertEquals("test_profile1",list.get(0).getName());
            assertEquals(0.40,list.get(0).getSaving_rate());


            assertEquals("001",list.get(1).getUser_id());
            assertEquals("sp_02",list.get(1).getSave_id());
            assertEquals("test_profile2",list.get(1).getName());
            assertEquals(0.60,list.get(1).getSaving_rate());

        }

        @Test
        void testZeroSavingRate() throws SQLException {

            DatabaseManagement.userInsert(
                    "001", "test_user", "test_email"
            );

            DatabaseManagement.saveProfileInsert(
                    "001", "sp_01", "test_profile", 0.0
            );

            ArrayList<SaveProfile> list =
                    DatabaseManagement.saveProfileSearch("001");

            assertEquals(1, list.size());
            assertEquals(0.0, list.get(0).getSaving_rate());
        }

        @Test
        void testMaximumSavingRate() throws SQLException {

            DatabaseManagement.userInsert(
                    "001", "test_user", "test_email"
            );

            DatabaseManagement.saveProfileInsert(
                    "001", "sp_01", "test_profile", 1.0
            );

            ArrayList<SaveProfile> list =
                    DatabaseManagement.saveProfileSearch("001");

            assertEquals(1, list.size());
            assertEquals(1.0, list.get(0).getSaving_rate());
        }

        @Test
        void testSameSaveIdDifferentUsers() throws SQLException {

            DatabaseManagement.userInsert(
                    "001", "user1", "email1"
            );

            DatabaseManagement.userInsert(
                    "002", "user2", "email2"
            );

            DatabaseManagement.saveProfileInsert(
                    "001", "sp_01", "profile1", 0.4
            );

            DatabaseManagement.saveProfileInsert(
                    "002", "sp_01", "profile2", 0.6
            );

            assertEquals(1,
                    DatabaseManagement.saveProfileSearch("001").size());

            assertEquals(1,
                    DatabaseManagement.saveProfileSearch("002").size());
        }

    }

    @Nested
    @DisplayName("Edge Cases: Profile Insert")
    class edgeCasesProfileInsert{

        @Test
        void testForeignKeyInsertSaveProfile() throws SQLException{

            SQLException e = assertThrows(SQLException.class ,
                    ()-> {DatabaseManagement.saveProfileInsert("unknow_user_id","sp_01","test_profile",0.50);});

            assertEquals("[SQLITE_CONSTRAINT_FOREIGNKEY] A foreign key constraint failed (FOREIGN KEY constraint failed)",e.getMessage());
            ArrayList< SaveProfile > list = DatabaseManagement.saveProfileSearch("unknow_user_id");

            assertTrue(list.isEmpty());
        }

        @Test
        void testEmptySaveIDInsertSaveProfile() throws SQLException{

            DatabaseManagement.userInsert(
                    "001","test_user_name1","test_user_email1");

            SQLException e = assertThrows(SQLException.class ,
                    ()-> {DatabaseManagement.saveProfileInsert("001"," ","test_profile",0.50);});

            assertEquals("[SQLITE_CONSTRAINT_CHECK] A CHECK constraint failed (CHECK constraint failed: TRIM (save_id) <> '')",e.getMessage());
            ArrayList< SaveProfile > list = DatabaseManagement.saveProfileSearch("001");

            assertTrue(list.isEmpty());
        }

        @Test
        void testEmptyNameSaveProfile() throws SQLException {

            DatabaseManagement.userInsert(
                    "001", "test_user", "test_email"
            );

            assertThrows(SQLException.class, () ->
                    DatabaseManagement.saveProfileInsert(
                            "001", "sp_01", " ", 0.5
                    )
            );

            assertTrue(
                    DatabaseManagement.saveProfileSearch("001").isEmpty()
            );
        }

        @Test
        void  testDuplicateSaveIdSaveInsert() throws SQLException {
            DatabaseManagement.userInsert(
                    "001","test_user_name1","test_user_email1");

            DatabaseManagement.saveProfileInsert("001","sp_01","test_profile1",0.40);

            SQLException e = assertThrows(SQLException.class ,
                    ()-> {DatabaseManagement.saveProfileInsert("001","sp_01","test_profile2",0.50);});

            assertEquals("[SQLITE_CONSTRAINT_PRIMARYKEY] A PRIMARY KEY constraint failed (UNIQUE constraint failed: SaveProfile.save_id, SaveProfile.id)",e.getMessage());

            ArrayList<SaveProfile> list =  DatabaseManagement.saveProfileSearch("001");

            assertEquals(1,list.size());
        }

        @Test
        void  testToLowRateSaveInsert() throws SQLException {
            DatabaseManagement.userInsert(
                    "001","test_user_name1","test_user_email1");

            SQLException e = assertThrows(SQLException.class ,
                    ()-> {DatabaseManagement.saveProfileInsert("001","sp_01","test_profile2",-0.01);});

            assertEquals("[SQLITE_CONSTRAINT_CHECK] A CHECK constraint failed (CHECK constraint failed: savings_rate between 0 and 1)",e.getMessage());

            ArrayList<SaveProfile> list =  DatabaseManagement.saveProfileSearch("001");

            assertTrue(list.isEmpty());

        }
        @Test
        void  testToLargeRateSaveInsert() throws SQLException {
            DatabaseManagement.userInsert(
                    "001","test_user_name1","test_user_email1");

            SQLException e = assertThrows(SQLException.class ,
                    ()-> {DatabaseManagement.saveProfileInsert("001","sp_01","test_profile2",1.01);});

            assertEquals("[SQLITE_CONSTRAINT_CHECK] A CHECK constraint failed (CHECK constraint failed: savings_rate between 0 and 1)",e.getMessage());

            ArrayList<SaveProfile> list =  DatabaseManagement.saveProfileSearch("001");

            assertTrue(list.isEmpty());

        }



    }
    @Nested
    @DisplayName("SearchProfile")
    class SearchProfile{
        @Test
        void testSearchNotExistProfile() throws SQLException {
            DatabaseManagement.userInsert(
                    "001","test_user_name1","test_user_email1");
            ArrayList<SaveProfile> list =  DatabaseManagement.saveProfileSearch("001");
            assertTrue(list.isEmpty());
        }

        @Test
        void testSearchProfilesOnlyForSpecificUser() throws SQLException {

            DatabaseManagement.userInsert(
                    "001", "user1", "email1"
            );

            DatabaseManagement.userInsert(
                    "002", "user2", "email2"
            );

            DatabaseManagement.saveProfileInsert(
                    "001", "sp_01", "profile1", 0.4
            );

            DatabaseManagement.saveProfileInsert(
                    "002", "sp_01", "profile2", 0.6
            );

            ArrayList<SaveProfile> result =
                    DatabaseManagement.saveProfileSearch("001");

            assertEquals(1, result.size());
            assertEquals("sp_01", result.get(0).getSave_id());
        }

    }









}
