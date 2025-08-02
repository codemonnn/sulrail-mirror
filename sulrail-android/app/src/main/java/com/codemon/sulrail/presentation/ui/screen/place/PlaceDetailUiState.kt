package com.codemon.sulrail.presentation.ui.screen.place

data class PlaceDetailUiState(
    val placeId: String = "",
    val placeName: String = "",
    val category: String = "",
    val address: String = "",
    val image: String = "",
    val currentImageIndex: Int = 0,
    val isLiked: Boolean = false,
    val likeCount: Int = 0,
    
    // 탭 관련
    val selectedTab: PlaceDetailTab = PlaceDetailTab.PRICE_INFO,
    
    // 메뉴 정보
    val menuItems: List<MenuItem> = emptyList(),
    val showAllMenus: Boolean = false,
    val maxMenuItemsToShow: Int = 8,
    
    // 리뷰 정보
    val reviews: List<Review> = emptyList(),
    val averageRating: Float = 0f,
    val reviewCount: Int = 0,
    val showAllReviews: Boolean = false,
    val maxReviewsToShow: Int = 5,
    
    // 로딩 및 에러 상태
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

data class MenuItem(
    val name: String,
    val price: Int
)

data class Review(
    val id: String,
    val userName: String,
    val rating: Float,
    val content: String,
    val date: String,
    val images: List<String> = emptyList()
)

enum class PlaceDetailTab(val displayName: String) {
    PRICE_INFO("가격 정보"),
    REVIEWS("리뷰")
}