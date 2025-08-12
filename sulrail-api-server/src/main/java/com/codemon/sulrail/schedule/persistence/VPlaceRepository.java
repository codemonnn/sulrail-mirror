package com.codemon.sulrail.schedule.persistence;

import io.qdrant.client.QdrantClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;


@Slf4j
@Repository
@RequiredArgsConstructor
public class VPlaceRepository {
    private static final String COLLECTION_NAME = "PLACE";
    private final QdrantClient qdrantClient;
}
