package com.orienting.controller;

import com.orienting.command.Command;
import com.orienting.menu.Menu;
import com.orienting.menu.MenuEntry;
import com.orienting.utils.Messages;

import java.util.List;
import java.util.Map;

import static com.orienting.menu.MenuSwitch.showMenu;

public class MainController extends OrientingMainController {
    public MainController(Map<String, Menu> menus, String hostAndPort) {
        super(menus, hostAndPort, Messages.EMPTY_STRING);
    }

    public void addMainMenu(MenuEntry getAllClubs, MenuEntry getAllCompetitions) {
        MenuEntry register = new MenuEntry(Messages.REGISTER_MENU_ENTRY, new Command(() -> showMenu(Messages.REGISTER_MENU)), null);
        MenuEntry login = new MenuEntry(Messages.LOGIN_MENU_ENTRY, new Command(() -> showMenu(Messages.LOGIN_MENU)), null);

        Menu mainMenu = new Menu(Messages.MAIN_MENU, List.of(register, login, getAllClubs, getAllCompetitions, exit()));
        menus.put(Messages.MAIN_MENU, mainMenu);
    }

    private MenuEntry exit() {
        return new MenuEntry(Messages.EXIT_ENTRY, new Command(() -> {
        }), null);
    }
}
