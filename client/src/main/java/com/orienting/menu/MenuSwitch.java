package com.orienting.menu;

import com.orienting.controller.*;
import com.orienting.utils.ConnectionUtil;

import java.util.*;

public class MenuSwitch {
    private static final Map<String, Menu> menus = new HashMap<>();

    static {
        final String hostAndPort = ConnectionUtil.getHostAndPort();

        AuthenticationController auth = new AuthenticationController(menus, hostAndPort);
        UserController usersController = new UserController(menus, hostAndPort);
        ClubController clubController = new ClubController(menus, hostAndPort);
        CompetitionController competitionController = new CompetitionController(menus, hostAndPort);
        MainController mainController = new MainController(menus, hostAndPort);

        auth.addLoginMenu();
        auth.addRegisterMenu();
        auth.addLoggedInUserMenu();
        usersController.addUserMenu(auth);
        clubController.addClubMenu(auth);
        competitionController.addCompetitionMenu(auth);
        mainController.addMainMenu(clubController.getAllClubs(), competitionController.getAllCompetitions());
    }

    public static void showMenu(String name) {
        menus.get(name).show();
    }
}
