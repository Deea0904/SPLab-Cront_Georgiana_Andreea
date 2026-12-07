package com.example.proj.command;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class CommandExecutor {

    @Transactional
    public <R> R run(Command<R> command) {
        return command.execute();
    }
}