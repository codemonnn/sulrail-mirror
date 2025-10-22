package com.codemon.sulrail.infra.server;

import org.springframework.stereotype.Component;

import java.net.InetAddress;

@Component
public class ServerInstanceIdProvider {
    private final String id;

    public ServerInstanceIdProvider() throws Exception {
        this.id = System.getenv().getOrDefault("SERVER_INSTANCE_ID", InetAddress.getLocalHost().getHostName());
    }

    public String getId() {
        return id;
    }
}
