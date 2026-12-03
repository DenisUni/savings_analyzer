package org.application;

import de.siegmar.fastcsv.reader.CsvParseException;
import org.domain.DistributionListElement;
import org.domain.SaveProfile;
import org.domain.SavingsCategory;
import org.infrastructure.csv.CSVManagement;
import org.infrastructure.database.DatabaseManagement;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;

public class AnalysisManager {


    // List <IncomsFormCsv>
    // List<ListOfMoneyForSavingscategory>

    /** return : [0]total_saved , [1]total_expenditure , [2]total_income */
    public static ArrayList<Double> basicCalculation() throws CsvParseException, IOException {

        CSVManagement csvManagement = new CSVManagement();

        return  csvManagement.csvReaderFunc();
    }


    /** return : error -1 ; ok 0 ; less 1 , greater 2 */
    public static int incomeCheck(String user_id, String save_id ) throws IOException, SQLException,CsvParseException {

        ArrayList<Double> list = basicCalculation();
        double predefinedTotalIncome = UserManager.total_income_calculation(user_id, save_id);

        double total_saved = list.get(0);
        double total_expenditure = list.get(1);
        double total_income = list.get(2);


        if (Math.abs(predefinedTotalIncome - total_income) < 0.001) {
            return 0;
        }
        else if (predefinedTotalIncome > total_income) {
            //System.out.println("Your income is less than the amount you set!");
            return 1;

        } else if (predefinedTotalIncome < total_income) {
            return 2;
        }
        else return -1;

    }
    public static SaveProfile saveProfileClass(String user_id, String save_id) throws SQLException {

        ArrayList<SaveProfile> saveProfiles =  UserManager.saveProfilesSearch(user_id);

        for(SaveProfile saveProfile : saveProfiles){
            if(saveProfile.getSave_id().equals(save_id)){
                return saveProfile;
            }
        }

        return null;
    }



    public static ArrayList<DistributionListElement> distributionOfSavings(String user_id, String save_id)
            throws IOException, SQLException, CsvParseException{

        ArrayList<Double> list = basicCalculation();
        double total_saved = list.get(0);
        double total_expenditure = list.get(1);
        double total_income = list.get(2);

        SaveProfile saveProfile = saveProfileClass(user_id,save_id);

        ArrayList<SavingsCategory> savingsCategories =  UserManager.savingsCategorySearch(user_id, save_id);
        ArrayList<DistributionListElement> distributionListElementList = new ArrayList<DistributionListElement>();

        UserManager.saveProfilesSearch(user_id);


        for(int i = 0; i < savingsCategories.size() ; i++){
            String name = savingsCategories.get(i).getName();

            double percent = savingsCategories.get(i).getPercent();
            double result = (long) (total_saved * saveProfile.getSaving_rate() * percent * 100.0) / 100.0;

            DistributionListElement distributionListElement = new DistributionListElement(name,result);

            distributionListElementList.add(distributionListElement);
        }
        return distributionListElementList;

    }
}
