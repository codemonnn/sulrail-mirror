package com.codemon.sulrail.domain.entity.place

enum class PlaceCategoryType {
    ALL,        // 전체
    ATTRACTION, // 명소 (id: 1)
    SHOP,       // 가게 (id: 2)
    RESTAURANT, // 음식점 (id: 3)
    FESTIVAL,   // 축제 (id: 4)
    ACCOMMODATION, // 숙소 (id: 5)
    MARKET;     // 시장 (id: 6)
    
    companion object {
        /**
         * 카테고리 이름으로 PlaceCategoryType 반환
         */
        fun fromString(categoryName: String): PlaceCategoryType {
            return when (categoryName) {
                "명소" -> ATTRACTION
                "가게" -> SHOP
                "음식점" -> RESTAURANT
                "축제" -> FESTIVAL
                "숙소" -> ACCOMMODATION
                "시장" -> MARKET
                else -> ALL
            }
        }
        
        /**
         * PlaceCategory entity로부터 PlaceCategoryType 반환
         */
        fun fromPlaceCategory(placeCategory: PlaceCategory?): PlaceCategoryType {
            return placeCategory?.name?.let { fromString(it) } ?: ALL
        }
        
        /**
         * PlaceCategoryType을 표시용 한글 이름으로 변환
         */
        fun toDisplayName(type: PlaceCategoryType): String {
            return when (type) {
                ALL -> "전체"
                ATTRACTION -> "명소"
                SHOP -> "가게"
                RESTAURANT -> "음식점"
                FESTIVAL -> "축제"
                ACCOMMODATION -> "숙소"
                MARKET -> "시장"
            }
        }
        
        /**
         * 카테고리 ID로 PlaceCategoryType 반환
         */
        fun fromId(categoryId: Long): PlaceCategoryType {
            return when (categoryId) {
                1L -> ATTRACTION
                2L -> SHOP
                3L -> RESTAURANT
                4L -> FESTIVAL
                5L -> ACCOMMODATION
                6L -> MARKET
                else -> ALL
            }
        }
    }
}