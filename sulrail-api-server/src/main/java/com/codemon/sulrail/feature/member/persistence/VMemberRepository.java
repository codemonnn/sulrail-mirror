package com.codemon.sulrail.feature.member.persistence;

import com.codemon.sulrail.feature.member.persistence.po.VMember;
import com.codemon.sulrail.feature.member.domain.Gender;
import io.qdrant.client.PointIdFactory;
import io.qdrant.client.QdrantClient;
import io.qdrant.client.VectorsFactory;
import io.qdrant.client.grpc.Collections;
import io.qdrant.client.grpc.Points.RetrievedPoint;
import io.qdrant.client.grpc.Points.PointStruct;
import io.qdrant.client.grpc.JsonWithInt.Value;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;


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

    public void save(VMember member) {
        saveAll(List.of(member));
    }

    public void saveAll(List<VMember> members) {
        List<PointStruct> pointStructs = members.stream().map(m -> toPointStruct(m, false)).toList();
        try {
            qdrantClient.upsertAsync(COLLECTION_NAME, pointStructs).get();
        } catch (InterruptedException | ExecutionException e) {
            // TODO: 커스텀 예외 정의
            throw new RuntimeException(e);
        }
    }

    public void saveVectorOnly(VMember member) {
        saveAllVectorOnly(List.of(member));
    }

    public void  saveAllVectorOnly(List<VMember> members) {
        List<PointStruct> pointStructs = members.stream().map(m -> toPointStruct(m, true)).toList();
        try {
            qdrantClient.upsertAsync(COLLECTION_NAME, pointStructs).get();
        } catch (InterruptedException | ExecutionException e) {
            // TODO: 커스텀 예외 정의
            throw new RuntimeException(e);
        }
    }

    public Optional<VMember> findById(Long id) {
        List<RetrievedPoint> points = null;
        try {
            points = qdrantClient
                    .retrieveAsync(COLLECTION_NAME, PointIdFactory.id(id), true, true, null)
                    .get();
        } catch (InterruptedException | ExecutionException e) {
            // TODO: 커스텀 예외처리
            throw new RuntimeException(e);
        }

        return points.isEmpty()
                ? Optional.empty()
                : Optional.of(toVMember(points.getFirst()));
    }

    public PointStruct toPointStruct(VMember member, boolean onlyVector) {
        PointStruct.Builder builder = PointStruct.newBuilder()
                .setId(PointIdFactory.id(member.getId()))
                .setVectors(VectorsFactory.vectors(member.getTextVector()));
        if (!onlyVector) {
            builder.putAllPayload(member.getPayload());
        }

        return builder.build();
    }

    private VMember toVMember(RetrievedPoint point) {
        return toVMember(
                point.getId().getNum(),
                point.getVectors().getVector().getDataList(),
                point.getPayloadMap()
        );
    }

    private VMember toVMember(Long id, List<Float> textVector, Map<String, Value> payload) {
        return VMember.builder()
                .id(id)
                .textVector(textVector)
                .age((int) payload.get("age").getIntegerValue())
                .gender(Gender.valueOf(payload.get("gender").getStringValue()))
                .mbti(payload.get("mbti").getStringValue())
                .build();
    }
}
