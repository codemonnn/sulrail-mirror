package com.codemon.sulrail.schedule.persistence;

import io.qdrant.client.PointIdFactory;
import io.qdrant.client.QdrantClient;
import jakarta.annotation.PostConstruct;
import io.qdrant.client.grpc.Collections.Distance;
import io.qdrant.client.grpc.Collections.VectorParams;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;


@Slf4j
@Repository
@RequiredArgsConstructor
public class VPlaceRepository {
    private static final String COLLECTION_NAME = "PLACE";
    private final QdrantClient qdrantClient;

    @PostConstruct
    public void init() {
        try {
            boolean exists = qdrantClient.collectionExistsAsync(COLLECTION_NAME).get();
            if (!exists) {
                VectorParams vectorParams = VectorParams.newBuilder().setDistance(Distance.Cosine).setSize(512).build();
                qdrantClient.createCollectionAsync(COLLECTION_NAME, vectorParams).get();
            }
        } catch (Exception e) {
            log.error(e.getMessage());
        }
    }
}
