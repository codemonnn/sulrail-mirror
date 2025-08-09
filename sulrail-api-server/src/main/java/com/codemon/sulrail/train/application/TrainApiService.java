package com.codemon.sulrail.train.application;

import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.TrainErrorCode;
import com.codemon.sulrail.train.application.command.GetTrainRoutesCommand;
import com.codemon.sulrail.train.application.result.TrainRouteResult;
import com.codemon.sulrail.train.presentation.response.TrainRouteResponse;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public class TrainApiService {
    private final TrainApiClient trainApiClient;

    public TrainRouteResult  getTrainRoutes(GetTrainRoutesCommand command) {
        if (command.depDate().isBefore(LocalDate.now())) {
            throw new SulrailException(TrainErrorCode.PAST_DATE_REQUEST, command.depDate().toString());
        }

        int size = Optional.ofNullable(command.size()).orElse(20);
        int fetchSize = Math.min(size + 1, 200); // hasNext 판단용

        String depDateString = command.depDate().format(DateTimeFormatter.ofPattern("yyyyMMdd"));

        // 외부 API에서 최신순 정렬된 데이터 fetchSize개 받아옴
        TrainRouteResult result = Optional.ofNullable(
                trainApiClient.getTrainSchedule(
                        command.depPlaceCode(),
                        command.arrPlaceCode(),
                        depDateString,
                        fetchSize
                )
        ).orElseThrow(() -> new SulrailException(TrainErrorCode.EXTERNAL_API_ERROR));

        // 커서 필터
        List<TrainRouteResult.Route> filtered = result.routes().stream()
                .filter(r -> {
                    if (command.lastDepPlanTime() == null || command.lastTrainNo() == null) return true;
                    if (r.depPlanTime().isBefore(command.lastDepPlanTime())) return true;
                    return r.depPlanTime().isEqual(command.lastDepPlanTime()) && r.trainNo() < command.lastTrainNo();
                })
                .toList();

        boolean hasNext = filtered.size() > size;
        List<TrainRouteResult.Route> pageItems = hasNext ? filtered.subList(0, size) : filtered;
        return TrainRouteResult.of(pageItems, hasNext);
    }
}
