package com.codemon.sulrail.infra.ai.application.command;

import com.codemon.sulrail.schedule.persistence.po.VPlace;
import com.codemon.sulrail.train.domain.Station;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Builder
public record RecommendPlacePlanCommand(
        String concept,
        List<RecommendCommand> recommends
) {
    public static class RecommendPlacePlanCommandBuilder {
        private List<RecommendCommand> recommends = new ArrayList<>();

        public RecommendPlacePlanCommandBuilder addRecommend(
                Station station,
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

            RecommendCommand recommend = new RecommendCommand(
                    station.getName() + "역",
                    station.getLatitude(),
                    station.getLongitude(),
                    times.size(),
                    times,
                    candidates
            );
            this.recommends.add(recommend);

            return this;
        }
    }

    public record RecommendCommand(
            String stationName,
            Double latitude,
            Double longitude,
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
