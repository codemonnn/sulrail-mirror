package com.codemon.sulrail.external.ai.application.command;

import com.codemon.sulrail.feature.place.persistence.po.VPlace;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Builder
public record RecommendMealPlanCommand(
        String concept,
        List<TravelSegmentCommand> travelSegment
) {
    public static class RecommendMealPlanCommandBuilder {
        private List<TravelSegmentCommand> travelSegment = new ArrayList<>();

        public RecommendMealPlanCommandBuilder addTravelSegment(
                LocalDateTime visitTime,
                Double startLatitude,
                Double startLongitude,
                Double endLatitude,
                Double endLongitude,
                List<VPlace> vPlaces
        ) {
            List<PlaceCommand> candidates = new ArrayList<>();
            vPlaces.forEach((vPlace) -> {
                PlaceCommand placeCommand = new PlaceCommand(
                        vPlace.getId(),
                        vPlace.getName(),
                        vPlace.getLatitude(),
                        vPlace.getLongitude(),
                        vPlace.getStreetAddress(),
                        vPlace.getSummary(),
                        vPlace.getFirstCategory(),
                        vPlace.getSecondCategory()
                );
                candidates.add(placeCommand);
            });

            TravelSegmentCommand command = new TravelSegmentCommand(
                    visitTime,
                    startLatitude,
                    startLongitude,
                    endLatitude,
                    endLongitude,
                    candidates
            );
            travelSegment.add(command);

            return this;
        }
    }

    public record TravelSegmentCommand(
            LocalDateTime time,
            Double startLatitude,
            Double startLongitude,
            Double endLatitude,
            Double endLongitude,
            List<PlaceCommand> candidates
    ) {}

    public record PlaceCommand (
            Long placeId,
            String placeName,
            Double latitude,
            Double longitude,
            String address,
            String summary,
            String firstCategory,
            String secondCategory
    ) {}
}
