package com.codemon.sulrail.external.ai.application.command;

import com.codemon.sulrail.feature.train.domain.Station;
import lombok.Builder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Builder
public record RecommendStationCommand(
        String concept,
        List<RegionCommand> regions
) {
    public static class RecommendStationCommandBuilder {
        private List<RegionCommand> regions = new ArrayList<>();

        public RecommendStationCommandBuilder addRegion(String regionCode, String regionName, List<Station> stations) {
            List<StationCommand> stationCommands = new ArrayList<>();
            for (Station station : stations) {
                stationCommands.add(new StationCommand(
                        station.getId(),
                        station.getCode(),
                        station.getName() + "역"
                ));
            }

            RegionCommand regionCommand = new RegionCommand(regionCode, regionName, Collections.unmodifiableList(stationCommands));
            this.regions.add(regionCommand);

            return this;
        }
    }

    public record RegionCommand(
            String regionCode,
            String regionName,
            List<StationCommand> stations
    ) {
    }

    public record StationCommand(
            Long stationId,
            String stationCode,
            String stationName
    ) {
    }
}
