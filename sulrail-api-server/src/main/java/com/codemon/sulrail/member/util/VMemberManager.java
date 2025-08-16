package com.codemon.sulrail.member.util;

import com.codemon.sulrail.member.persistence.VMemberRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public class VMemberManager {
    private final VMemberRepository vMemberRepository;
    private final EmbeddingModel embeddingModel;

}
