package com.orienting.menu;

import com.orienting.utils.Messages;
import lombok.Getter;
import java.util.Scanner;

@Getter
public class Argument {
    private final String name;
    private String value;

    public Argument(String name) {
        this.name = name;
    }

    public void enterValue() {
        Scanner sc = new Scanner(System.in);
        System.out.printf(Messages.ENTER_VALUE, name);
        String input = sc.nextLine();
        this.value = input.replaceAll(" ", "%20");
    }
}
