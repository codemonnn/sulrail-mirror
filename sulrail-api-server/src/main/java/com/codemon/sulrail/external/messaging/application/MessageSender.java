package com.codemon.sulrail.external.messaging.application;

@FunctionalInterface
public interface MessageSender {
    Boolean send(String to, String content);
}
