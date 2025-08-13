package com.codemon.sulrail.schedule.persistence;

import com.codemon.sulrail.schedule.persistence.po.VPlace;
import com.codemon.sulrail.schedule.persistence.po.SearchVPlaceCommand;
import io.qdrant.client.PointIdFactory;
import io.qdrant.client.QdrantClient;
import io.qdrant.client.WithVectorsSelectorFactory;
import jakarta.annotation.PostConstruct;
import io.qdrant.client.grpc.Points.Filter;
import io.qdrant.client.grpc.Points.Sample;
import io.qdrant.client.grpc.Points.Condition;
import io.qdrant.client.grpc.Points.PointStruct;
import io.qdrant.client.grpc.Points.ScoredPoint;
import io.qdrant.client.grpc.Points.QueryPoints;
import io.qdrant.client.grpc.Points.RetrievedPoint;
import io.qdrant.client.grpc.Collections.Distance;
import io.qdrant.client.grpc.Collections.VectorParams;
import io.qdrant.client.grpc.JsonWithInt.Value;
import io.qdrant.client.grpc.JsonWithInt.Struct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;


import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

import static io.qdrant.client.ConditionFactory.matchKeyword;
import static io.qdrant.client.ConditionFactory.geoRadius;
import static io.qdrant.client.ConditionFactory.matchKeywords;
import static io.qdrant.client.QueryFactory.nearest;
import static io.qdrant.client.QueryFactory.sample;
import static io.qdrant.client.VectorsFactory.vectors;
import static io.qdrant.client.WithPayloadSelectorFactory.enable;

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

    public void save(VPlace place) {
        saveAll(List.of(place));
    }

    public void saveAll(List<VPlace> places) {
        List<PointStruct> pointStructs = places.stream().map(p -> toPointStruct(p, false)).toList();
        try {
            qdrantClient.upsertAsync(COLLECTION_NAME, pointStructs).get();
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException(e);
        }
    }

    public void saveVectorOnly(VPlace place) {
        saveVectorOnly(List.of(place));
    }

    public void saveVectorOnly(List<VPlace> places) {
        List<PointStruct> pointStructs = places.stream().map(p -> toPointStruct(p, true)).toList();
        qdrantClient.upsertAsync(COLLECTION_NAME, pointStructs);
    }

    public List<VPlace> search(SearchVPlaceCommand command) {
        Filter.Builder filterBuilder = Filter.newBuilder();

        if (command.getLatitude() != null && command.getLongitude() != null && command.getDistance() != null) {
            Condition geoCondition = geoRadius("location", command.getLatitude(), command.getLongitude(), command.getDistance());
            filterBuilder.addMust(geoCondition);
        }
        if (command.getFirstCategory() != null) {
            filterBuilder.addMust(matchKeyword("firstCategory", command.getFirstCategory()));
        }
        if (command.getSecondCategories() != null) {
            filterBuilder.addMust(matchKeywords("secondCategory", command.getSecondCategories()));
        }

        QueryPoints.Builder queryBuilder = QueryPoints.newBuilder()
                .setCollectionName(COLLECTION_NAME)
                .setFilter(filterBuilder.build())
                .setWithPayload(enable(true))
                .setWithVectors(WithVectorsSelectorFactory.enable(true))
                .setLimit(command.getLimit());

        if (command.getTextVector() != null) {
            queryBuilder.setQuery(nearest(command.getTextVector()));
        }

        if (command.getThreshold() != null) {
            queryBuilder.setScoreThreshold(command.getThreshold());
        }

        if (command.getIsRandom()) {
            queryBuilder.setQuery(sample(Sample.Random));
        }

        List<ScoredPoint> points;
        try {
            points = qdrantClient.queryAsync(queryBuilder.build()).get();
        } catch (InterruptedException | ExecutionException e) {
            // TODO: 커스텀 예외처리
            throw new RuntimeException(e);
        }

        return points.stream().map(this::toVPlace).toList();
    }

    public Optional<VPlace> findById(Long id) {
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
                : Optional.of(toVPlace(points.getFirst()));
    }

    private PointStruct toPointStruct(VPlace place, boolean onlyVector) {
        PointStruct.Builder builder = PointStruct.newBuilder()
                .setId(PointIdFactory.id(place.getId()))
                .setVectors(vectors(place.getTextVector()));

        if (!onlyVector) {
            builder.putAllPayload(place.getPayload());
        }

        return builder.build();
    }

    private VPlace toVPlace(ScoredPoint point) {
        return toVPlace(
                point.getId().getNum(),
                point.getVectors().getVector().getDataList(),
                point.getPayloadMap()
        );
    }
    private VPlace toVPlace(RetrievedPoint point) {
        return toVPlace(
                point.getId().getNum(),
                point.getVectors().getVector().getDataList(),
                point.getPayloadMap()
        );
    }

    private VPlace toVPlace(Long id, List<Float> textVector, Map<String, Value> payload) {
        Value locationValue = payload.get("location");
        Struct struct = locationValue.getStructValue();
        Map<String, Value> locMap = struct.getFieldsMap();
        Value latitude = locMap.get("lat");
        Value longitude = locMap.get("lon");

        return VPlace.builder()
                .id(id)
                .textVector(textVector)
                .name(payload.get("name").getStringValue())
                .firstCategory(payload.get("firstCategory").getStringValue())
                .secondCategory(payload.get("secondCategory").getStringValue())
                .latitude(latitude.getDoubleValue())
                .longitude(longitude.getDoubleValue())
                .streetAddress(payload.get("streetAddress").getStringValue())
                .sdCode(payload.get("sdCode").getStringValue())
                .sggCode(payload.get("sggCode").getStringValue())
                .umdCode(payload.get("umdCode").getStringValue())
                .summary(payload.get("summary").getStringValue())
                .build();
    }

}
