package com.codemon.sulrail.infra.messaging.application;

@FunctionalInterface
public interface MessageSender {
    Boolean send(String to, String content);
}
