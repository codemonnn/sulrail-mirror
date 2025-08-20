package com.codemon.sulrail.feature.place.application;

import com.codemon.sulrail.feature.place.persistence.MenuRepository;
import com.codemon.sulrail.feature.place.domain.Menu;
import com.codemon.sulrail.feature.place.domain.Place;
import com.codemon.sulrail.feature.place.util.MenuParser;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public class MenuService {

    private final MenuRepository menuRepository;
    private final MenuParser menuParser;

    @Transactional
    public int addNewMenusFromReceipt(Place place, String ocrText) {
        List<MenuParser.MenuCandidate> candidates = menuParser.parse(ocrText);
        if (candidates.isEmpty()) {
            return 0;
        }

        List<Menu> existing = menuRepository.findAllByPlaceIdAndIsDeletedFalse(place.getId());
        Set<String> existingKeys = existing.stream()
                .map(m -> MenuParser.normalizeKey(m.getName()))
                .collect(Collectors.toSet());

        int inserted = 0;

        for (MenuParser.MenuCandidate c : candidates) {
            String key = MenuParser.normalizeKey(c.name());
            if (existingKeys.contains(key)) {
                continue;
            }

            Menu menu = Menu.builder()
                    .place(place)
                    .name(c.name())
                    .price(c.unitPrice().orElse(null)) // ← 여기!
                    .build();

            menuRepository.save(menu);
            existingKeys.add(key);
            inserted++;
        }

        return inserted;
    }
}
