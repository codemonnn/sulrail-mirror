package com.codemon.sulrail.stamp.application;

import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.AuthErrorCode;
import com.codemon.sulrail.member.domain.Member;
import com.codemon.sulrail.member.persistence.MemberRepository;
import com.codemon.sulrail.security.util.UserPrincipalUtil;
import com.codemon.sulrail.stamp.application.command.CreateStampCommand;
import com.codemon.sulrail.stamp.application.result.CreateStampResult;
import com.codemon.sulrail.stamp.domain.GeoBounds;
import com.codemon.sulrail.stamp.domain.Stamp;
import com.codemon.sulrail.stamp.persistence.StampRepository;
import com.codemon.sulrail.train.domain.Station;
import com.codemon.sulrail.train.persistence.StationRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class StampService {
    private final StationRepository stationRepository;
    private final StampRepository stampRepository;
    private final MemberRepository memberRepository;

    @Value("${stamp.radius-meters:500}")
    private double radiusMeters;

    @Transactional
    public CreateStampResult createStamp(CreateStampCommand command) {
        Long memberId = UserPrincipalUtil.getId()
                .orElseThrow(()-> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));

        double lat = command.latitude();
        double lon = command.longitude();

        GeoBounds.Box box = GeoBounds.around(lat, lon, radiusMeters);

        Long stationId = stationRepository.findNearestIdWithinRadiusInBox(
                lat, lon,
                box.minLat(), box.maxLat(),
                box.minLon(), box.maxLon(),
                radiusMeters
        );
        if (stationId == null) {
            return new CreateStampResult(false);
        }

        Member owner = memberRepository.getReferenceById(memberId);
        Station station = stationRepository.getReferenceById(stationId);

        Stamp stamp = Stamp.builder()
                .member(owner)
                .station(station)
                .build();
        stampRepository.save(stamp);

        return new CreateStampResult(true);
    }

}
