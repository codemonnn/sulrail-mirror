package com.codemon.sulrail.infra.messaging.application;

@FunctionalInterface
public interface MessageSender {
    void send(String to, String content);
}
