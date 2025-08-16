package com.codemon.sulrail.stamp.application.result;

import com.codemon.sulrail.train.domain.Station;
import java.util.List;

public record StampListResult(
        boolean success,
        List<MyStampResult> myStamps,
        List<NotMyStampResult> notMyStamps
) {
    public static StampListResult of(List<Station> myStations, List<Station> notMyStations) {
        List<MyStampResult> myStamps = myStations.stream().map(MyStampResult::from).toList();
        List<NotMyStampResult> notMyStamps = notMyStations.stream().map(NotMyStampResult::from).toList();
        return new StampListResult(true, myStamps, notMyStamps);
    }

    public record MyStampResult(Long stationId, String stationName, String image) {
        public static MyStampResult from(Station st) {
            return new MyStampResult(st.getId(), st.getName(), st.getImage());
        }
    }

    public record NotMyStampResult(Long stationId, String stationName, String image) {
        public static NotMyStampResult from(Station st) {
            return new NotMyStampResult(st.getId(), st.getName(), st.getImage());
        }
    }
}
