package com.codemon.sulrail.feature.place.util;

import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.PlaceErrorCode;
import com.codemon.sulrail.infra.qdrant.util.VectorUtil;
import com.codemon.sulrail.feature.place.persistence.VPlaceRepository;
import com.codemon.sulrail.feature.place.persistence.po.VPlace;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public class VPlaceManager {
    private static final int ORIGIN_RATIO = 9;
    private static final int UPDATE_RATIO = 1;

    private final VPlaceRepository vPlaceRepository;

    public void updateTextVector(Long id, List<Float> textVector) {
        VPlace vPlace = vPlaceRepository.findById(id)
                .orElseThrow(() -> new SulrailException(PlaceErrorCode.NOT_FOUND_PLACE_ID, id.toString()));

        List<Float> newTextVector = VectorUtil.mergeVectorsByRatio(vPlace.getTextVector(), textVector, ORIGIN_RATIO, UPDATE_RATIO);
        vPlace.updateTextVector(newTextVector);

        vPlaceRepository.save(vPlace);
    }
}
