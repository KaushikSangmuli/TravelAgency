package com.agency;

import javafx.application.Application;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) {

//        if (com.agency.service.MaintenanceService.isUnderMaintenance()) {
//
//            com.agency.ui.MaintenanceScreen.show(stage);
//
//        } else {
//
//            com.agency.ui.LoginScreen.show(stage);
//        }
         com.agency.ui.DashboardScreen.show(stage);
    }    public static void main(String[] args) {
        launch();
    }
}