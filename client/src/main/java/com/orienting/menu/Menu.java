package com.orienting.menu;

import com.orienting.context.UserContext;
import com.orienting.utils.Messages;

import java.util.List;
import java.util.Scanner;

public class Menu {
    private final String name;
    private final List<MenuEntry> entries;

    public Menu(String name, List<MenuEntry> entries) {
        this.name = name;
        this.entries = entries;
    }

    public void show() {
        Scanner sc = new Scanner(System.in);

        System.out.println();
        System.out.println(name);
        System.out.println(Messages.DELIMITER);

        List<MenuEntry> permittedEntries = entries
                .stream()
                .filter(x -> x.getAccessRoles() == null || x.getAccessRoles().contains(UserContext.getRole()))
                .toList();
        for (int i = 0; i < permittedEntries.size(); i++) {
            System.out.printf(Messages.MENU_OPTIONS, i + 1, permittedEntries.get(i).getName());
        }

        int choice = -1;
        while (choice < 1 || choice > permittedEntries.size()) {
            try {
                System.out.print(Messages.CHOOSE_MENU);
                choice = Integer.parseInt(sc.nextLine());

                if (choice < 1 || choice > permittedEntries.size()) {
                    System.out.printf(Messages.CHOICE_MESSAGE, 1, permittedEntries.size());
                } else {
                    permittedEntries.get(choice - 1).getAction().doAction();
                }
            } catch (NumberFormatException e) {
                System.out.println(Messages.INVALID_INPUT);
            }
        }
    }
}
