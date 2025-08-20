package com.codemon.sulrail.feature.place.application;

import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.AuthErrorCode;
import com.codemon.sulrail.exception.code.ScheduleErrorCode;
import com.codemon.sulrail.feature.member.domain.Member;
import com.codemon.sulrail.feature.member.persistence.MemberRepository;
import com.codemon.sulrail.feature.member.persistence.po.VMember;
import com.codemon.sulrail.feature.member.util.VMemberManager;
import com.codemon.sulrail.feature.place.application.command.RecommendPlaceCommand;
import com.codemon.sulrail.feature.place.application.result.RecommendPlaceResult;
import com.codemon.sulrail.feature.place.domain.Place;
import com.codemon.sulrail.feature.place.persistence.PlaceRepository;
import com.codemon.sulrail.feature.schedule.domain.CustomPlan;
import com.codemon.sulrail.feature.schedule.domain.PlacePlan;
import com.codemon.sulrail.feature.schedule.domain.Plan;
import com.codemon.sulrail.feature.schedule.domain.Schedule;
import com.codemon.sulrail.feature.schedule.domain.TrainPlan;
import com.codemon.sulrail.feature.schedule.persistence.PlanRepository;
import com.codemon.sulrail.feature.schedule.persistence.ScheduleRepository;
import com.codemon.sulrail.feature.place.persistence.VPlaceRepository;
import com.codemon.sulrail.feature.place.persistence.po.SearchVPlaceCommand;
import com.codemon.sulrail.feature.place.persistence.po.VPlace;
import com.codemon.sulrail.security.util.UserPrincipalUtil;
import com.codemon.sulrail.feature.train.domain.Station;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class PlaceAiService {
    private final PlaceRepository placeRepository;
    private final ScheduleRepository scheduleRepository;
    private final MemberRepository memberRepository;
    private final VPlaceRepository vPlaceRepository;
    private final PlanRepository planRepository;

    private final VMemberManager vMemberManager;

    @Transactional(readOnly = true)
    public RecommendPlaceResult recommendPlace(RecommendPlaceCommand command) {
        Long userId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));
        Member requester = memberRepository.getReferenceById(userId);
        Schedule schedule = scheduleRepository.findById(command.scheduleId())
                .orElseThrow(() -> new SulrailException(ScheduleErrorCode.NOT_FOUND_SCHEDULE_ID, String.valueOf(command.scheduleId())));
        VMember vMember = vMemberManager.findOrCreateById(userId);

        if (!schedule.isOwnedBy(requester)) {
            throw new SulrailException(ScheduleErrorCode.NOT_FOUND_SCHEDULE_ID, String.valueOf(command.scheduleId()));
        }

        List<Coordinate> candidateCoordinate = new ArrayList<>();

        List<Plan> candidatePlaces = planRepository.findAllByScheduleAndDateEqualsAndIsDeletedIsFalse(schedule, command.date());
        candidatePlaces.forEach(plan -> {
            if (plan instanceof TrainPlan trainPlan) {
                Station departureStation = trainPlan.getDepartureStation();
                Station arrivalStation = trainPlan.getArrivalStation();
                candidateCoordinate.add(new Coordinate(departureStation.getLatitude(), departureStation.getLongitude()));
                candidateCoordinate.add(new Coordinate(arrivalStation.getLatitude(), arrivalStation.getLongitude()));
            } else if (plan instanceof PlacePlan placePlan) {
                Place place = placePlan.getPlace();
                candidateCoordinate.add(new Coordinate(place.getLatitude(), place.getLongitude()));
            } else if (plan instanceof CustomPlan customPlan) {
                if (customPlan.getLatitude() != null && customPlan.getLongitude() != null) {
                    candidateCoordinate.add(new Coordinate(customPlan.getLatitude(), customPlan.getLongitude()));
                }
            }
        });

        Map<String, Category> recommendBase = Map.of(
                "관광 명소", new Category("명소", List.of(
                        "궁궐/종묘",
                        "유적지",
                        "지역축제",
                        "천연기념물",
                        "고택/생가/민속마을",
                        "비/탑/문/각",
                        "왕릉/고분",
                        "서원/향교/서당",
                        "유원지",
                        "성터",
                        "국보"
                )),
                "취향 맛집", new Category("음식점", List.of(
                        "일식 면 요리",
                        "일식 카레/돈가스/덮밥",
                        "전/부침개",
                        "마라탕/훠궈",
                        "곱창 전골/구이",
                        "베트남식 전문",
                        "기타 한식 음식점",
                        "해산물 구이/찜",
                        "냉면/밀면",
                        "국/탕/찌개류",
                        "백반/한정식",
                        "파스타/스테이크",
                        "닭/오리고기 구이/찜",
                        "소고기 구이/찜",
                        "김밥/만두/분식",
                        "국수/칼국수",
                        "경양식",
                        "횟집"
                )),
                "카페", new Category("음식점", List.of("카페")),
                "가벼운 먹거리", new Category("음식점", List.of(
                        "그 외 기타 간이 음식점",
                        "토스트/샌드위치/샐러드"
                ))
        );

        List<Long> placeIds = new ArrayList<>();
        Map<String, List<VPlace>> recommendedVPlaces = new HashMap<>();
        for (String categoryName : recommendBase.keySet()) {
            Collections.shuffle(candidateCoordinate);
            List<VPlace> vPlaces = new ArrayList<>();
            for (int i=0; i<Math.min(1, candidateCoordinate.size()); i++) {
                Coordinate coordinate = candidateCoordinate.get(i);
                Category category = recommendBase.get(categoryName);
                SearchVPlaceCommand svpCommand = SearchVPlaceCommand.builder()
                        .textVector(vMember.getTextVector())
                        .geoInfo(coordinate.latitude, coordinate.longitude, 1000.0f)
                        .firstCategory(category.first)
                        .secondCategories(category.seconds)
                        .limit(1)
                        .build();
                vPlaces.addAll(vPlaceRepository.search(svpCommand));
                vPlaces.forEach(vPlace -> placeIds.add(vPlace.getId()));
            }
            recommendedVPlaces.put(categoryName, vPlaces);
        }
        Map<Long, Place> idPlaceMap = placeRepository.findAllById(placeIds).stream()
                .collect(Collectors.toMap(Place::getId, Function.identity()));

        Map<String, List<Place>> recommendedPlaces = new HashMap<>();
        for (String categoryName : recommendedVPlaces.keySet()) {
            List<VPlace> vPlaces = recommendedVPlaces.get(categoryName);
            List<Place> places = new ArrayList<>();
            vPlaces.forEach(vPlace -> places.add(idPlaceMap.get(vPlace.getId())));
            recommendedPlaces.put(categoryName, places);
        }

        Map<Long, String> imageUrlByPlaceId = placeRepository.findRepresentativeImagesByPlaceIds(placeIds).stream()
                .collect(Collectors.toMap(
                        PlaceRepository.PlaceImageProjection::getPlaceId,
                        PlaceRepository.PlaceImageProjection::getImgUrl,
                        (a, b) -> a
                ));

        return RecommendPlaceResult.of(recommendedPlaces, imageUrlByPlaceId);
    }

    public record Category(String first, List<String> seconds) {}
    public record Coordinate(Double latitude, Double longitude) {}
}
