package org.application;

import org.infrastructure.AppPaths;
import org.infrastructure.database.DatabaseManagement;
import org.presentation.CLI;
import org.apache.logging.log4j.*;


import java.sql.SQLException;
//https://martinfowler.com/bliki/PresentationDomainDataLayering.html
//https://docs.oracle.com/javase/tutorial/essential/exceptions/index.html

public class Main {

    private static final Logger log = LogManager.getLogger(Main.class.getName());

    public static void main(String[] args) {
        String user_id;
        String save_id;

        try {
            AppPaths.createFolders();
            DatabaseManagement.createTables();
            user_id = CLI.startPage();
            save_id = CLI.profilePage(user_id);
            if(save_id == null){
                save_id = "Login again or Problem";
                log.debug("END! save_id: {} and user_id: {}" , save_id,user_id);
                return;
            }

            CLI.incomeSourcePage(user_id,save_id);
            CLI.savingsCategoryPage(user_id,save_id);
            CLI.basicAnalysis(user_id, save_id);

            log.info("END! save_id: {} and user_id: {}" , save_id,user_id);
        }
        catch (Exception e){
            log.error("MAIN: " , e);
        }
    }


}