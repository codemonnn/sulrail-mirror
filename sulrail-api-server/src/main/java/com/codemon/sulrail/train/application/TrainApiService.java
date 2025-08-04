package com.codemon.sulrail.train.application;

import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.TrainErrorCode;
import com.codemon.sulrail.train.application.result.TrainRouteResult;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

@Service
public class TrainApiService {
    private final TrainApiClient trainApiClient;

    public TrainApiService(TrainApiClient trainApiClient) {
        this.trainApiClient = trainApiClient;
    }

    public TrainRouteResult getTrainRoutes(String depPlaceId, String arrPlaceId, String depPlandTime, int pageNo) {
        Optional.ofNullable(depPlaceId)
                .filter(s -> !s.isBlank())
                .orElseThrow(() -> new SulrailException(TrainErrorCode.INVALID_PARAMETER));
        Optional.ofNullable(arrPlaceId)
                .filter(s -> !s.isBlank())
                .orElseThrow(() -> new SulrailException(TrainErrorCode.INVALID_PARAMETER));
        Optional.ofNullable(depPlandTime)
                .filter(s -> !s.isBlank())
                .orElseThrow(() -> new SulrailException(TrainErrorCode.INVALID_PARAMETER));

        String dateStr = depPlandTime.length() >= 8 ? depPlandTime.substring(0, 8) : depPlandTime;
        LocalDate depDate = parseDate(dateStr)
                .orElseThrow(() -> new SulrailException(TrainErrorCode.INVALID_PARAMETER, depPlandTime));
        if (depDate.isBefore(LocalDate.now())) {
            throw new SulrailException(TrainErrorCode.PAST_DATE_REQUEST, depPlandTime);
        }

        TrainRouteResult result = Optional.ofNullable(
                trainApiClient.getTrainSchedule(depPlaceId, arrPlaceId, depPlandTime, pageNo)
        ).orElseThrow(() -> new SulrailException(TrainErrorCode.EXTERNAL_API_ERROR));

        Optional.ofNullable(result.routes())
                .filter(list -> !list.isEmpty())
                .orElseThrow(() -> new SulrailException(TrainErrorCode.NOT_FOUND_ROUTE));

        return result;
    }

    private Optional<LocalDate> parseDate(String dateStr) {
        try {
            return Optional.of(LocalDate.parse(dateStr, DateTimeFormatter.ofPattern("yyyyMMdd")));
        } catch (Exception e) {
            return Optional.empty();
        }
    }
}
