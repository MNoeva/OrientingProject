package com.orienting.command;

import com.orienting.menu.Argument;

import java.util.List;
import java.util.function.Consumer;

public class CommandWithInputs implements Action {
    private final List<Argument> arguments;
    private final Consumer<List<Argument>> function;

    public CommandWithInputs(List<Argument> arguments, Consumer<List<Argument>> function) {
        this.arguments = arguments;
        this.function = function;
    }

    @Override
    public void doAction() {
        arguments.forEach(Argument::enterValue);
        function.accept(arguments);
    }
}
