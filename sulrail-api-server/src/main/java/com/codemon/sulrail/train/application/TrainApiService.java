package com.codemon.sulrail.train.application;

import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.TrainErrorCode;
import com.codemon.sulrail.train.application.command.GetTrainRoutesCommand;
import com.codemon.sulrail.train.application.result.TrainRouteResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TrainApiService {

    private final TrainApiClient trainApiClient;

    public TrainRouteResult getTrainRoutes(GetTrainRoutesCommand command) {

        if (command.depDate().isBefore(LocalDate.now())) {
            throw new SulrailException(TrainErrorCode.PAST_DATE_REQUEST, command.depDate().toString());
        }

        String depDateString = command.depDate().format(DateTimeFormatter.ofPattern("yyyyMMdd"));

        TrainRouteResult result = Optional.ofNullable(
                trainApiClient.getTrainSchedule(
                        command.depPlaceCode(),
                        command.arrPlaceCode(),
                        depDateString,
                        command.pageNo()
                )
        ).orElseThrow(() -> new SulrailException(TrainErrorCode.EXTERNAL_API_ERROR));

        Optional.ofNullable(result.routes())
                .filter(list -> !list.isEmpty())
                .orElseThrow(() -> new SulrailException(TrainErrorCode.NOT_FOUND_ROUTE));

        return result;
    }
}
