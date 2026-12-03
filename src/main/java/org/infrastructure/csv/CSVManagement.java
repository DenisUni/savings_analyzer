package org.infrastructure.csv;
import de.siegmar.fastcsv.reader.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
//Source
// https://stackbriefly.com/blog/java-csv-libraries-2026-commons-csv-fastcsv-univocity-jackson-opencsv
// https://fastcsv.org/guides/basic/#iterative-reading-of-some-csv-data-with-a-header

public class CSVManagement {
    private static final Logger log = LogManager.getLogger(CSVManagement.class);

    private static String PATH = "src/main/resources/data/";


    public static void setPATH(String PATH) {
        CSVManagement.PATH = PATH;
    }

    public String findCsvFile() throws IOException {
        Path p = Paths.get(PATH);

        try(Stream<Path> files = Files.list(p)){

            List<Path> csvFile = files
                    .filter(Files::isRegularFile)
                    .filter(file -> file.toString().toLowerCase().endsWith(".csv"))
                    .toList();

            if(csvFile.size() == 1){
                log.info("Exactly one CSV file was found: {}" , csvFile.get(0).getFileName());
                String link = "/data/"+csvFile.get(0).getFileName();
                return link;
            } else if (csvFile.isEmpty()) {
                log.debug("No CSV file is not exist.");
            }

            else{
                log.debug("More than one CSV file was found.");
            }
        }

        return "";
    }


    public ArrayList<Double> csvReaderFunc() throws CsvParseException , IOException {

        double total_sum = 0.0;
        double negativ_sum = 0.0;
        double positiv_sum = 0.0;

        ArrayList <Double> result = new ArrayList<>();
        String link = findCsvFile();
        try(CsvReader<NamedCsvRecord> csv = CsvReader.builder()
                .ofNamedCsvRecord(readFromClasspath(link))){

            for(NamedCsvRecord rec: csv) {

                String amount_tmp = rec.getField("Amount (EUR)");
                if(amount_tmp == null || amount_tmp.trim().isEmpty())
                    throw new IllegalArgumentException("Amount field is empty!");

                try{
                    double amount = Double.parseDouble(amount_tmp.trim());

                    if(!Double.isFinite(amount))
                        throw new IllegalArgumentException("Amount must be finite!");

                    total_sum += amount;
                    if(amount > 0 ) positiv_sum += amount;
                    else negativ_sum += amount;

                }
                catch (NumberFormatException e){
                    throw new IllegalArgumentException("Invalid amount format: " + amount_tmp, e);
                }


            }
            result.add(total_sum);
            result.add(negativ_sum);
            result.add(positiv_sum);


        }


        return result;
    }
    //belong to csvReaderFunc() . Don`t change.
    InputStream readFromClasspath(final String name) throws FileNotFoundException {
        final InputStream in = getClass().getResourceAsStream(name);
        if (in == null) {
            throw new FileNotFoundException("Resource not found on classpath: " + name);
        }
        return in;
    }
}