package com.codemon.sulrail.infra.ai.application.command;

import com.codemon.sulrail.schedule.persistence.po.VPlace;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Builder
public record RecommendMealPlanCommand(
        String concept,
        List<GroupCommand> groups
) {
    public static class RecommendMealPlanCommandBuilder {
        private List<GroupCommand> groups = new ArrayList<>();

        public RecommendMealPlanCommandBuilder addCandidate (
                LocalDateTime visitTime,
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

            GroupCommand groupCommand = new GroupCommand(
                    visitTime,
                    candidates
            );
            groups.add(groupCommand);
            return this;
        }
    }

    public record GroupCommand(
            LocalDateTime visitTime,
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
