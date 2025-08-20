package com.codemon.sulrail.external.ai.application.command;

import com.codemon.sulrail.feature.place.persistence.po.VPlace;
import com.codemon.sulrail.feature.train.domain.Station;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Builder
public record RecommendPlacePlanCommand(
        String concept,
        List<TravelSegmentCommand> travelSegments
) {
    public static class RecommendPlacePlanCommandBuilder {
        private List<TravelSegmentCommand> travelSegments = new ArrayList<>();

        public RecommendPlacePlanCommandBuilder addTravelSegment(
                Station startStation,
                Station endStation,
                List<LocalDateTime> times,
                List<VPlace> vPlaces
        ) {
            List<CandidateCommand> candidates = new ArrayList<>();
            vPlaces.forEach(vPlace -> {
                CandidateCommand candidateCommand = new CandidateCommand(
                        vPlace.getId(),
                        vPlace.getName(),
                        vPlace.getLatitude(),
                        vPlace.getLongitude(),
                        vPlace.getStreetAddress(),
                        vPlace.getSummary(),
                        vPlace.getFirstCategory(),
                        vPlace.getSecondCategory()
                );
                candidates.add(candidateCommand);
            });

            TravelSegmentCommand command = new TravelSegmentCommand(
                    startStation.getName() + "역",
                    startStation.getLatitude(),
                    startStation.getLongitude(),
                    endStation.getName() + "역",
                    endStation.getLatitude(),
                    endStation.getLongitude(),
                    times.size(),
                    times,
                    candidates
            );
            this.travelSegments.add(command);

            return this;
        }
    }

    public record TravelSegmentCommand(
            String startStationName,
            Double startLatitude,
            Double startLongitude,
            String endStationName,
            Double endLatitude,
            Double endLongitude,
            Integer countOfTimes,
            List<LocalDateTime> times,
            List<CandidateCommand> candidates
    ) {}

    public record CandidateCommand(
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
