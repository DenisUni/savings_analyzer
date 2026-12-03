package org.infrastructure.csv;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CsvManagementTest {
    private static String PATH = "src/test/resources/data/";

    @BeforeEach
    void setUp(){
        CSVManagement.setPATH(PATH);

    }

    @Test
    void start() throws IOException {

        CSVManagement csvManagement = new CSVManagement();

        csvManagement.findCsvFile();

        csvManagement.csvReaderFunc();

    }
    /** return : [0]total_saved , [1]total_expenditure , [2]total_income */

    @Test
    void csvReaderFuncTest() throws IOException {
        CSVManagement csvManagement = new CSVManagement();
        ArrayList<Double> result = csvManagement.csvReaderFunc();
        //total_saved
        assertEquals(443.00,result.get(0));
        //total_expenditure
        assertEquals(-157.00,result.get(1));
        //total_income
        assertEquals(600,result.get(2));

    }

}
