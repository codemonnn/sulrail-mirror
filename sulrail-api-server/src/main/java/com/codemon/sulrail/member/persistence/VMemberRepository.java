package com.codemon.sulrail.member.persistence;

import io.qdrant.client.QdrantClient;
import io.qdrant.client.grpc.Collections;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

@Slf4j
@Repository
@RequiredArgsConstructor
public class VMemberRepository {
    private static final String COLLECTION_NAME = "MEMBER";
    private final QdrantClient qdrantClient;

    @PostConstruct
    public void init() {
        try {
            boolean exists = qdrantClient.collectionExistsAsync(COLLECTION_NAME).get();
            if (!exists) {
                Collections.VectorParams vectorParams = Collections.VectorParams.newBuilder().setDistance(Collections.Distance.Cosine).setSize(512).build();
                qdrantClient.createCollectionAsync(COLLECTION_NAME, vectorParams).get();
            }
        } catch (Exception e) {
            log.error(e.getMessage());
        }
    }
}
