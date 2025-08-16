package com.codemon.sulrail.member.persistence;

import com.codemon.sulrail.member.persistence.po.VMember;
import io.qdrant.client.PointIdFactory;
import io.qdrant.client.QdrantClient;
import io.qdrant.client.VectorsFactory;
import io.qdrant.client.grpc.Collections;
import io.qdrant.client.grpc.Points.PointStruct;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.List;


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

    public void saveAll(List<VMember> members) {
        List<PointStruct> pointStructs = members.stream().map()
    }

    public PointStruct toPointStruct(VMember member, boolean onlyVector) {
        PointStruct.Builder builder = PointStruct.newBuilder()
                .setId(PointIdFactory.id(member.getId()))
                .setVectors(VectorsFactory.vectors(member.getTextVector()));
        if (onlyVector) {
            builder.putAllPayload(member.getPayload());
        }

        return builder.build();
    }
}
