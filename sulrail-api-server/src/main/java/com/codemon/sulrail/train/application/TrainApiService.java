package com.codemon.sulrail.train.application;

import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.TrainErrorCode;
import com.codemon.sulrail.train.presentation.response.TrainApiResponse;
import com.codemon.sulrail.train.presentation.response.TrainRouteResponse;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TrainApiService {

    private final TrainApiClient trainApiClient;

    public TrainApiService(TrainApiClient trainApiClient) {
        this.trainApiClient = trainApiClient;
    }

    public TrainRouteResponse getTrainRoutes(String depPlaceId, String arrPlaceId, String depPlandTime, int pageNo) {
        TrainApiResponse apiResponse = trainApiClient.getTrainSchedule(depPlaceId, arrPlaceId, depPlandTime,pageNo);

        List<TrainApiResponse.Item> items = null;
        if (apiResponse != null
                && apiResponse.getResponse() != null
                && apiResponse.getResponse().getBody() != null
                && apiResponse.getResponse().getBody().getItems() != null) {
            items = apiResponse.getResponse().getBody().getItems().getItem();
        }

        if (items == null || items.isEmpty()) {
            throw new SulrailException(TrainErrorCode.NO_ROUTE_FOUND);
        }

        return new TrainRouteResponse(true, items);
    }
}
