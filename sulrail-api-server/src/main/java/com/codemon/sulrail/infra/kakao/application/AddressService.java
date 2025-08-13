package com.codemon.sulrail.infra.kakao.application;

import com.codemon.sulrail.infra.kakao.application.dto.TransformCoordinateResult;

public interface AddressService {
    TransformCoordinateResult transformAddressToCoordinate(String address);
}
