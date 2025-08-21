package com.codemon.sulrail.feature.chat.presentation.dto;

import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.connection.stream.RecordId;

import java.util.Iterator;

public class ChatMessageEvent implements MapRecord {
    @Override
    public Object getStream() {
        return null;
    }

    @Override
    public RecordId getId() {
        return null;
    }

    @Override
    public Object getValue() {
        return null;
    }

    @Override
    public MapRecord withId(RecordId id) {
        return null;
    }

    @Override
    public MapRecord withStreamKey(Object key) {
        return null;
    }

    @Override
    public Iterator iterator() {
        return null;
    }
}
