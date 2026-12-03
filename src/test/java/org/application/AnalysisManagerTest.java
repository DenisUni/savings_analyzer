package org.application;

import org.domain.DistributionListElement;
import org.infrastructure.csv.CSVManagement;
import org.infrastructure.database.DatabaseManagement;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AnalysisManagerTest {
    private static final String DB_TEST_URL =
            "src/main/java/org/infrastructure/database/test-database.db";

    private static final String SQL_TEST_URL =
            "jdbc:sqlite:" + DB_TEST_URL;

    private static String PATH = "src/test/resources/data/";

    @BeforeEach
    void setUpCSV(){
        CSVManagement.setPATH(PATH);

    }

    @BeforeEach
    void setUpDB() throws SQLException {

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


    void setUpData() throws SQLException {
        //User
        String userId = "001";
        String userName = "test_name";
        String userEmail = "test_email";
        //
        String saveId = "sp_001";
        String saveName = "sp_name";
        double savingRate = 0.5;

        //Save profile
        String incomeId1 = "in_001";
        String incomeName1 = "Bafoeg";
        double amount1 = 100;
        boolean isActive1 = true;

        //Incomes
        String incomeId2 = "in_002";
        String incomeName2 = "Job";
        double amount2 = 500;
        boolean isActive2 = true;

        //Savings categories
        String savingsCatId1 = "sc_001";
        String savingsCatName1 = "Notgroschen";
        double precent1 = 0.4;

        String savingsCatId2 = "sc_002";
        String savingsCatName2 = "Tagesgeld";
        double precent2 = 0.6;


        DatabaseManagement.userInsert(userId,userName,userEmail);
        DatabaseManagement.saveProfileInsert(userId,saveId,saveName,savingRate);
        DatabaseManagement.incomeSourceInsert(incomeId1,userId,saveId,incomeName1,amount1,"",isActive1);
        DatabaseManagement.incomeSourceInsert(incomeId2,userId,saveId,incomeName2,amount2,"",isActive2);


        DatabaseManagement.savingsCategoryInsert(savingsCatId1,saveId,userId,savingsCatName1,precent1,"");
        DatabaseManagement.savingsCategoryInsert(savingsCatId2,saveId,userId,savingsCatName2,precent2,"");

    }



    @Test
    void distributionOfSavingsTest() throws SQLException, IOException {
        setUpData();
        String userId = "001";
        String saveId = "sp_001";

        ArrayList<DistributionListElement> distributionListElementList = AnalysisManager.distributionOfSavings(userId,saveId);
        assertEquals( "Notgroschen",distributionListElementList.get(0).getName());
        assertEquals( 88.60,distributionListElementList.get(0).getAmount());

        assertEquals( "Tagesgeld",distributionListElementList.get(1).getName());
        assertEquals( 132.9,distributionListElementList.get(1).getAmount());

    }

}
