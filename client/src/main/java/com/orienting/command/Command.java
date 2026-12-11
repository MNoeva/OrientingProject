package com.orienting.command;

public class Command implements Action {
    private final Runnable function;


    public Command(Runnable function) {
        this.function = function;
    }

    @Override
    public void doAction() {
        function.run();
    }
}
