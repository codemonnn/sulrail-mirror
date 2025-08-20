package com.codemon.sulrail.external.kakao;

import com.codemon.sulrail.external.kakao.dto.TransformCoordinateResult;

public interface AddressService {
    TransformCoordinateResult transformAddressToCoordinate(String address);
}
