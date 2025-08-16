package com.codemon.sulrail.stamp.application;

import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.AuthErrorCode;
import com.codemon.sulrail.member.domain.Member;
import com.codemon.sulrail.member.persistence.MemberRepository;
import com.codemon.sulrail.security.util.UserPrincipalUtil;
import com.codemon.sulrail.stamp.application.command.CreateStampCommand;
import com.codemon.sulrail.stamp.application.result.CreateStampResult;
import com.codemon.sulrail.stamp.application.result.StampCountResult;
import com.codemon.sulrail.stamp.application.result.StampListResult;
import com.codemon.sulrail.stamp.util.GeoBounds;
import com.codemon.sulrail.stamp.application.result.StampResult;
import com.codemon.sulrail.stamp.util.GeoBounds;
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

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class StampService {
    private final StationRepository stationRepository;
    private final StampRepository stampRepository;
    private final MemberRepository memberRepository;

    private final double radiusMeters = 500;

    @Transactional
    public CreateStampResult createStamp(CreateStampCommand command) {
        Long memberId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));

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
            return CreateStampResult.of(false,null);
        }

        Member owner = memberRepository.getReferenceById(memberId);
        Station station = stationRepository.getReferenceById(stationId);

        Stamp stamp = Stamp.builder()
                .member(owner)
                .station(station)
                .build();
        stampRepository.save(stamp);

        return CreateStampResult.of(true,station);
    }

    @Transactional(readOnly = true)
    public StampResult readMyStamps() {
        Long userId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));

        List<StampRepository.StationStampSummary> rows = stampRepository.findMyStationStampSummaries(userId);
        long total = stationRepository.count();
        long mineDistinct = stampRepository.countDistinctStationsByMemberId(userId);
        List<StampResult.StampReadResult> items = rows.stream()
                .map(r -> new StampResult.StampReadResult(
                        r.getStationId(),
                        r.getStationName(),
                        r.getImage(),
                        Math.toIntExact(r.getCount())
                ))
                .collect(Collectors.toList());

        return new StampResult(Math.toIntExact(total), Math.toIntExact(mineDistinct),items);
    }

    @Transactional(readOnly = true)
    public StampCountResult getStampCounts(){
        Long memberId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));
        long total = stationRepository.count();
        long mineDistinct = stampRepository.countDistinctStationsByMemberId(memberId);
        return new StampCountResult(true, Math.toIntExact(total), Math.toIntExact(mineDistinct));
    }

    @Transactional(readOnly = true)
    public StampListResult readAllStampsSplit() {
        Long userId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));

        List<Station> myStations    = stationRepository.findStationsStampedBy(userId);
        List<Station> notMyStations = stationRepository.findStationsNotStampedBy(userId);

        return StampListResult.of(myStations, notMyStations);
    }

}
