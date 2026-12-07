package com.example.proj.command;

public interface Command<R> {
    R execute();
}