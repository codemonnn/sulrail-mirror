package com.codemon.sulrail.presentation.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.codemon.sulrail.data.auth.AuthEvent
import com.codemon.sulrail.domain.entity.place.PlaceCardDetail
import com.codemon.sulrail.presentation.ui.component.LoadingAi
import com.codemon.sulrail.presentation.ui.screen.auth.RegisterScreen
import com.codemon.sulrail.presentation.ui.component.SulrailBottomNavigation
import com.codemon.sulrail.presentation.ui.component.map.MapState
import com.codemon.sulrail.presentation.ui.component.map.TravelMarker
import com.codemon.sulrail.presentation.ui.component.map.TravelRoute
import com.codemon.sulrail.presentation.ui.screen.auth.LoginScreen
import com.codemon.sulrail.presentation.ui.screen.chat.ChatLobbyScreen
import com.codemon.sulrail.presentation.ui.screen.chat.ChatRoomScreen
import com.codemon.sulrail.presentation.ui.screen.chat.ChatLobbyViewModel
import com.codemon.sulrail.presentation.ui.screen.chat.ChatScheduleSelectScreen
import com.codemon.sulrail.presentation.ui.screen.mate.MateScheduleSelectScreen
import com.codemon.sulrail.presentation.ui.screen.mate.MateReviewScreen
import com.codemon.sulrail.presentation.ui.screen.schedule.ScheduleMainScreen
import com.codemon.sulrail.presentation.ui.screen.schedule.ScheduleCreateScreen
import com.codemon.sulrail.presentation.ui.screen.schedule.ScheduleDetailScreen
import com.codemon.sulrail.presentation.ui.screen.schedule.ScheduleMethodSelectScreen
import com.codemon.sulrail.presentation.ui.screen.place.PlaceSearchScreen
import com.codemon.sulrail.presentation.ui.screen.place.PlaceAddMethodSelectScreen
import com.codemon.sulrail.presentation.ui.screen.train.TrainPickScreen
import com.codemon.sulrail.presentation.ui.screen.train.TrainSelectScreen
import com.codemon.sulrail.presentation.ui.screen.mate.MateDetailScreen
import com.codemon.sulrail.presentation.ui.screen.mate.MatePlanSelectScreen
import com.codemon.sulrail.presentation.ui.screen.mate.MateRecruitmentCreateScreen
import com.codemon.sulrail.presentation.ui.screen.mate.MateRecruitmentPlansScreen
import com.codemon.sulrail.presentation.ui.screen.mate.MateSearchScreen
import com.codemon.sulrail.presentation.ui.screen.place.PlaceDetailScreen
import com.codemon.sulrail.presentation.ui.screen.place.PersonalPlaceScreen
import com.codemon.sulrail.presentation.ui.screen.profile.ProfileDetailScreen
import com.codemon.sulrail.presentation.ui.screen.profile.ProfileMainScreen
import com.codemon.sulrail.presentation.ui.screen.schedule.ScheduleDetailItem
import com.codemon.sulrail.presentation.ui.screen.train.TrainAddMethodSelectScreen
import com.codemon.sulrail.presentation.ui.screen.train.TrainAiRecommendationScreen
import com.codemon.sulrail.presentation.ui.screen.train.TrainRecommendationResultScreen
import com.codemon.sulrail.presentation.viewmodel.UserDataViewModel
import java.net.URLDecoder
import java.net.URLEncoder
import java.time.LocalDate

@Composable
fun SulrailNavigation() {

    val navController = rememberNavController()
    val navigationViewModel = hiltViewModel<NavigationViewModel>()

    // AuthEvent 구독 및 로그인 화면으로 네비게이션 처리
    LaunchedEffect(Unit) {
        navigationViewModel.authEventManager.authEvents.collect { event ->
            when (event) {
                is AuthEvent.TokenExpired,
                is AuthEvent.UnauthorizedAccess -> {
                    // 로그인 화면으로 이동
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }
        }
    }

    // 현재 스케줄 ID 추적
    var currentScheduleId by remember { mutableStateOf("") }

    // PlaceSearchScreen으로 전달할 지도 데이터를 저장하는 상태
    var placeSearchMapState by remember {
        mutableStateOf<MapState?>(
            null
        )
    }
    var placeSearchMarkers by remember {
        mutableStateOf<List<TravelMarker>>(
            emptyList()
        )
    }
    var placeSearchRoutes by remember {
        mutableStateOf<List<TravelRoute>>(
            emptyList()
        )
    }

    // 선택된 장소를 저장하는 상태 - 타임스탬프 포함으로 변경
    var selectedPlaceForSchedule by remember {
        mutableStateOf<Pair<PlaceCardDetail, Long>?>(
            null
        )
    }

    // 커스텀 플랜 생성 상태 - 타임스탬프 포함으로 변경
    var customPlanCreated by remember { mutableStateOf(0L) }

    // PlaceSearch에서 돌아갈 때 유지할 day 정보
    var returnToDayIndex by remember { mutableStateOf(0) }

    // ScheduleDetail의 데이터를 Navigation 레벨에서 보존
    var preservedScheduleData by remember {
        mutableStateOf<List<ScheduleDetailItem>?>(
            null
        )
    }

    // 안 읽은 메시지 갯수 정보
    val chatLobbyVM: ChatLobbyViewModel = hiltViewModel()
    val lobbyState by chatLobbyVM.uiState.collectAsStateWithLifecycle()

    // UserData 관찰
    val userDataVM: UserDataViewModel = hiltViewModel()
    val accessToken by userDataVM.userDataManager
        .getKey()
        .collectAsState(initial = null)

    // UserData 토큰이 준비될 때 호출
    LaunchedEffect(accessToken) {
        if (accessToken != null) {
            chatLobbyVM.loadChatRooms()
            chatLobbyVM.loadUnreadCount()
        }
    }

    val tabScreens = listOf(
        Screen.Schedule.route, Screen.Mate.route,
        Screen.Chat.route, Screen.Profile.route
    )

    val currentRoute = navController.currentBackStackEntryAsState()

    val shouldShowBottomBar by remember {
        derivedStateOf {
            currentRoute.value?.destination?.route in tabScreens
        }
    }

    Scaffold(
        bottomBar = {
            if (shouldShowBottomBar) {
                SulrailBottomNavigation(
                    navController = navController,
                    chatUnreadCount = lobbyState.totalUnreadCount
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Login.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Login.route) {
                LoginScreen(
                    onNavigateToHome = {
                        navController.navigate(Screen.Schedule.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onNavigateToSignup = { navController.navigate(Screen.Signup.route) },
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(Screen.Signup.route) {
                RegisterScreen(
                    navController = navController,
                    onNavigateBack = { navController.popBackStack() })
            }

            composable(Screen.ScheduleMethodSelect.route) { 
                ScheduleMethodSelectScreen(
                    onAiRecommendationClick = {
                        navController.navigate("schedule_create/true")
                    },
                    onManualPlanningClick = {
                        navController.navigate("schedule_create/false")
                    }
                )
            }

            composable(Screen.Schedule.route) { ScheduleScreen() }
            composable(Screen.Mate.route) { MateScreen(navController) }

            // 전체 채팅방 화면
            composable(Screen.Chat.route) {
                ChatLobbyScreen(
                    navController = navController,
                    onNavigateToChatRoom = { chatRoomId ->
                        navController.navigate("chat_room/$chatRoomId")
                    },
                    viewModel = chatLobbyVM
                )
            }

            composable(Screen.Profile.route) {
                ProfileScreen(navController)
                // 마이페이지 구현 전까지 임시 로그아웃 페이지
//                LogoutScreen(
//                    onNavigateToLogin = {
//                        navController.navigate(Screen.Login.route) {
//                            popUpTo(0) { inclusive = true }
//                        }
//                    },
//                )
            }

            composable(
                "profile_detail/{userId}",
                arguments = listOf(navArgument("userId") { type = NavType.LongType })
            ) {
                ProfileDetailScreen(onBackClick = { navController.popBackStack() })
            }

            composable("schedule") {
//                ScheduleScreen()
                ScheduleMainScreen(
                    onNavigateToCreateSchedule = {
                        navController.navigate("schedule_create/false")
                    },
                    onNavigateToAiRecommendation = {
                        navController.navigate("schedule_create/true")
                    },
                    onNavigateToScheduleDetail = { scheduleId ->
                        navController.navigate("schedule_detail/${scheduleId}?title=내 일정&isFromScheduleMain=true")
                    }
                )
            }

            composable("schedule_create/{isAiMode}") { backStackEntry ->
                val isAiMode = backStackEntry.arguments?.getString("isAiMode")?.toBoolean() ?: false
                ScheduleCreateScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onNavigateToScheduleDetail = { scheduleId, title ->
                        if (isAiMode) {
                            // AI 모드일 때는 Loading 화면을 먼저 표시
                            val encodedTitle = URLEncoder.encode(title, "UTF-8")
                            navController.navigate("ai_loading/$scheduleId?title=${encodedTitle}")
                        } else {
                            // 일반 모드일 때는 바로 ScheduleDetail로 이동
                            val encodedTitle = URLEncoder.encode(title, "UTF-8")
                            navController.navigate("schedule_detail/$scheduleId?title=${encodedTitle}&isFromAi=false&isFromScheduleMain=false")
                        }
                    },
                    isAiRecommendationMode = isAiMode
                )
            }

            // AI 일정 생성 Loading 화면
            composable("ai_loading/{scheduleId}?title={title}") { backStackEntry ->
                val scheduleId = backStackEntry.arguments?.getString("scheduleId") ?: ""
                val title = backStackEntry.arguments?.getString("title") ?: ""

                // Loading 화면 표시
                LoadingAi()
//                LoadingAi2()

                // AI 일정 생성이 완료되었으므로 바로 ScheduleDetailScreen으로 이동
                LaunchedEffect(Unit) {
                    val encodedTitle = URLEncoder.encode(title, "UTF-8")
                    navController.navigate("schedule_detail/$scheduleId?title=${encodedTitle}&isFromAi=true&isFromScheduleMain=false") {
                        popUpTo("ai_loading/{scheduleId}") { inclusive = true }
                    }
                }
            }

            composable("schedule_detail/{scheduleId}?title={title}&isFromAi={isFromAi}&isFromScheduleMain={isFromScheduleMain}&reload={reload}") { backStackEntry ->
                val scheduleId = backStackEntry.arguments?.getString("scheduleId") ?: ""
                val title = backStackEntry.arguments?.getString("title")?.let {
                    URLDecoder.decode(it, "UTF-8")
                } ?: ""
                val isFromAi = backStackEntry.arguments?.getString("isFromAi")?.toBoolean() ?: false
                val isFromScheduleMain =
                    backStackEntry.arguments?.getString("isFromScheduleMain")?.toBoolean() ?: false
                val reloadTimestamp =
                    backStackEntry.arguments?.getString("reload")?.toLongOrNull() ?: 0L

                // 스케줄 ID 변경 시 preserved data 초기화
                LaunchedEffect(scheduleId) {
                    if (currentScheduleId != scheduleId) {
                        preservedScheduleData = null
                        currentScheduleId = scheduleId
                    }
                }
                ScheduleDetailScreen(
                    scheduleId = scheduleId,
                    scheduleTitle = title,
                    isFromAiRecommendation = isFromAi,
                    isFromScheduleMain = isFromScheduleMain,
                    reloadTimestamp = reloadTimestamp,
                    selectedPlace = selectedPlaceForSchedule?.first,
                    selectedPlaceTimestamp = selectedPlaceForSchedule?.second ?: 0L,
                    customPlanCreatedTimestamp = customPlanCreated,
                    returnToDayIndex = returnToDayIndex,
                    preservedScheduleData = preservedScheduleData,
                    onDataPreserved = { scheduleData ->
                        // AI 모드가 아닐 때만 데이터 보존
                        if (!isFromAi && scheduleData.isNotEmpty()) {
                            preservedScheduleData = scheduleData
                        }
                    },
                    onPlaceAdded = {
                        // 상태를 초기화하지 않음 - 누적 추가를 위해
                        // selectedPlaceForSchedule = null  // 이 줄을 주석 처리
                    },
                    onCustomPlanAdded = {
                        customPlanCreated = 0L // 타임스탬프 초기화
                    },
                    onNavigateBack = {
                        // 전체 상태 초기화
                        selectedPlaceForSchedule = null
                        customPlanCreated = 0L
                        preservedScheduleData = null
                        returnToDayIndex = 0
                        placeSearchMapState = null
                        placeSearchMarkers = emptyList()
                        placeSearchRoutes = emptyList()
                        currentScheduleId = ""

                        // ScheduleMain으로 이동
                        navController.navigate("schedule") {
                            popUpTo("schedule_detail/{scheduleId}") { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onNavigateToPlaceSearch = { mapState, markers, routes, currentDay, schedule ->
                        // 지도 데이터와 현재 day 정보 저장
                        placeSearchMapState = mapState
                        placeSearchMarkers = markers
                        placeSearchRoutes = routes
                        returnToDayIndex = currentDay

                        // schedule과 currentDay를 사용해서 현재 날짜 계산
                        val currentDate =
                            schedule?.startDate?.plusDays(currentDay.toLong())?.toString()
                                ?: LocalDate.now().toString()
                        
                        // MethodSelectScreen으로 분기
                        navController.navigate("place_add_method_select/${scheduleId}/${currentDate}/${currentDay}")
                    },
                    onNavigateToTrainPick = { scheduleId ->
                        navController.navigate("train_add_method_select/${scheduleId}")
                    },
                    onNavigateToTrainChange = {

                    }
                )
            }
            
            composable(
                "place_add_method_select/{scheduleId}/{currentDate}/{dayIndex}",
                arguments = listOf(
                    navArgument("scheduleId") { type = NavType.LongType },
                    navArgument("currentDate") { type = NavType.StringType },
                    navArgument("dayIndex") { type = NavType.IntType }
                )
            ) { backStackEntry ->
                val scheduleId = backStackEntry.arguments?.getLong("scheduleId") ?: 0L
                val currentDate = backStackEntry.arguments?.getString("currentDate") ?: ""
                val dayIndex = backStackEntry.arguments?.getInt("dayIndex") ?: 0
                
                PlaceAddMethodSelectScreen(
                    scheduleId = scheduleId,
                    onAiRecommendationClick = { scheduleId ->
                        navController.navigate("place_search/${scheduleId}/${currentDate}/${dayIndex}?isAiRecommendMode=true")
                    },
                    onManualAddClick = { scheduleId ->
                        navController.navigate("place_search/${scheduleId}/${currentDate}/${dayIndex}?isAiRecommendMode=false")
                    }
                )
            }
            
            composable(
                "place_search/{scheduleId}/{currentDate}/{dayIndex}?isAiRecommendMode={isAiRecommendMode}",
                arguments = listOf(
                    navArgument("scheduleId") { type = NavType.LongType },
                    navArgument("currentDate") { type = NavType.StringType },
                    navArgument("dayIndex") { type = NavType.IntType },
                    navArgument("isAiRecommendMode") { 
                        type = NavType.BoolType
                        defaultValue = false
                    }
                )
            ) { backStackEntry ->
                val scheduleId = backStackEntry.arguments?.getLong("scheduleId") ?: 0L
                val currentDate = backStackEntry.arguments?.getString("currentDate") ?: ""
                val dayIndex = backStackEntry.arguments?.getInt("dayIndex") ?: 0
                val isAiRecommendMode = backStackEntry.arguments?.getBoolean("isAiRecommendMode") ?: false

                PlaceSearchScreen(
                    mapState = placeSearchMapState,
                    markers = placeSearchMarkers,
                    routes = placeSearchRoutes,
                    scheduleId = scheduleId,
                    currentDate = currentDate,
                    isAiRecommendMode = isAiRecommendMode,
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onNavigateToPlaceDetail = { placeId ->
                        navController.navigate("place_detail/$placeId")
                    },
                    onNavigateToPersonalPlace = { scheduleId, date ->
                        navController.navigate("personal_place/$scheduleId/$date/$dayIndex")
                    },
                    onPlaceSelected = { place ->
                        // 선택된 장소를 타임스탬프와 함께 저장하고 ScheduleDetailScreen으로 복귀
                        selectedPlaceForSchedule = Pair(place, System.currentTimeMillis())
                        navController.popBackStack()
                    }
                )
            }
            composable(
                "place_detail/{placeId}",
                arguments = listOf(navArgument("placeId") { type = NavType.LongType })
            ) { backStackEntry ->
                PlaceDetailScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }
            composable(
                "personal_place/{scheduleId}/{date}/{dayIndex}",
                arguments = listOf(
                    navArgument("scheduleId") { type = NavType.LongType },
                    navArgument("date") { type = NavType.StringType },
                    navArgument("dayIndex") { type = NavType.IntType }
                )
            ) { backStackEntry ->
                val scheduleId = backStackEntry.arguments?.getLong("scheduleId") ?: 0L
                val dateString = backStackEntry.arguments?.getString("date") ?: ""
                val dayIndex = backStackEntry.arguments?.getInt("dayIndex") ?: 0

                PersonalPlaceScreen(
                    scheduleId = scheduleId,
                    date = dateString,
                    dayIndex = dayIndex,
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onCustomPlanCreated = {
                        // 커스텀 플랜이 생성되었음을 타임스탬프로 기록
                        customPlanCreated = System.currentTimeMillis()
                        // PlaceSearchScreen과 PersonalPlaceScreen을 모두 pop하여 ScheduleDetailScreen으로 돌아가기
                        navController.popBackStack(
                            "schedule_detail/{scheduleId}",
                            inclusive = false
                        )
                    }
                )
            }

            composable(
                "train_add_method_select/{scheduleId}",
                arguments = listOf(navArgument("scheduleId") { type = NavType.LongType })
            ) {
                val scheduleId = it.arguments?.getLong("scheduleId") ?: 0L
                TrainAddMethodSelectScreen(
                    scheduleId = scheduleId,
                    onAiRecommendationClick = { scheduleId ->
                        navController.navigate("train_ai_recommendation/${scheduleId}")
                    },
                    onManualAddClick = { scheduleId ->
                        navController.navigate("train_select/${scheduleId}")
                    }
                )
            }

            composable(
                "train_ai_recommendation/{scheduleId}",
                arguments = listOf(navArgument("scheduleId") { type = NavType.LongType })
            ) {
                TrainAiRecommendationScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToAiRecommendation = { scheduleId, planId ->
                        navController.navigate("train_ai_recommendation_result?scheduleId=$scheduleId&planId=$planId")
                    }
                )
            }

            composable(
                "train_ai_recommendation_result?scheduleId={scheduleId}&planId={planId}",
                arguments = listOf(
                    navArgument("scheduleId") { type = NavType.LongType },
                    navArgument("planId") { type = NavType.LongType }
                )
            ) { backStackEntry ->
                val scheduleId = backStackEntry.arguments?.getLong("scheduleId") ?: 0L
                TrainRecommendationResultScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToScheduleDetail = {
                        navController.navigate("schedule_detail/${scheduleId}?reload=${System.currentTimeMillis()}") {
                            popUpTo("train_ai_recommendation_result") { inclusive = true }
                        }
                    }
                )
            }

            composable(
                "train_pick?scheduleId={scheduleId}&startStationId={startStationId}&endStationId={endStationId}&depPlaceCode={depPlaceCode}&arrPlaceCode={arrPlaceCode}&depPlaceName={depPlaceName}&arrPlaceName={arrPlaceName}&depDate={depDate}&selectedAmPm={selectedAmPm}&selectedHour={selectedHour}",
                arguments = listOf(
                    navArgument("scheduleId") { type = NavType.LongType },
                    navArgument("startStationId") { type = NavType.LongType },
                    navArgument("endStationId") { type = NavType.LongType },
                    navArgument("depPlaceCode") { type = NavType.StringType; nullable = true },
                    navArgument("arrPlaceCode") { type = NavType.StringType; nullable = true },
                    navArgument("depPlaceName") { type = NavType.StringType; nullable = true },
                    navArgument("arrPlaceName") { type = NavType.StringType; nullable = true },
                    navArgument("depDate") { type = NavType.StringType; nullable = true },
                    navArgument("selectedAmPm") { type = NavType.StringType; nullable = true },
                    navArgument("selectedHour") { type = NavType.StringType; nullable = true }
                )
            ) {
                TrainPickScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onNavigateToScheduleDetail = {
                        navController.popBackStack(
                            "schedule_detail/{scheduleId}",
                            inclusive = false
                        )
                    }
                )
            }

            composable(
                "train_select/{scheduleId}",
                arguments = listOf(navArgument("scheduleId") { type = NavType.LongType })
            ) {
                TrainSelectScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onNavigateToTrainPick = { params ->
                        val scheduleId = params["scheduleId"] ?: 0L
                        val startStationId = params["startStationId"] ?: 0L
                        val endStationId = params["endStationId"] ?: 0L
                        val depPlaceCode = params["depPlaceCode"] ?: ""
                        val arrPlaceCode = params["arrPlaceCode"] ?: ""
                        val depPlaceName = params["depPlaceName"] ?: ""
                        val arrPlaceName = params["arrPlaceName"] ?: ""
                        val depDate = params["depDate"] ?: ""
                        val selectedAmPm = params["selectedAmPm"] ?: ""
                        val selectedHour = params["selectedHour"] ?: ""

                        navController.navigate(
                            "train_pick?scheduleId=$scheduleId&startStationId=$startStationId&endStationId=$endStationId&depPlaceCode=$depPlaceCode&arrPlaceCode=$arrPlaceCode&depPlaceName=$depPlaceName&arrPlaceName=$arrPlaceName&depDate=$depDate&selectedAmPm=$selectedAmPm&selectedHour=$selectedHour"
                        )
                    }
                )
            }

            // 동행
            composable("mate_schedule_select") {
                MateScheduleSelectScreen(
                    navController = navController,
                    onScheduleSelected = { schedule ->
                        navController.navigate("mate_plan_select/${schedule.scheduleId}")
                    }
                )
            }

            composable(
                "mate_plan_select/{scheduleId}",
                arguments = listOf(navArgument("scheduleId") { type = NavType.LongType })
            ) {
                MatePlanSelectScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onPlanSelectionComplete = { startPlan, endPlan ->
                        navController.navigate("mate_create?startPlanId=${startPlan.id}&endPlanId=${endPlan.id}")
                    }
                )
            }

            composable(
                "mate_review/{mateRecruitmentId}",
                arguments = listOf(navArgument("mateRecruitmentId") { type = NavType.LongType })
            ) {
                MateReviewScreen(
                    navController = navController,
                    onReviewComplete = { navController.popBackStack() }
                )
            }

            composable(
                "mate_detail/{mateRecruitmentId}",
                arguments = listOf(navArgument("mateRecruitmentId") { type = NavType.LongType })
            ) {
                MateDetailScreen(
                    navController = navController,
                    onCompleteMateJoin = { chatRoomId ->
                        navController.navigate("chat_room/${chatRoomId}")
                    },
                    onViewPlans = { mateRecruitmentId ->
                        navController.navigate("mate_detail_plan/${mateRecruitmentId}")
                    },
                    onMemberClick = { userId ->
                        navController.navigate("profile_detail/$userId")
                    }
                )
            }

            composable(
                "mate_detail_plan/{mateRecruitmentId}",
                arguments = listOf(navArgument("mateRecruitmentId") { type = NavType.LongType })
            ) {
                MateRecruitmentPlansScreen(
                    onNavigateBack = { navController.popBackStack() },
                )
            }

            composable(
                "mate_create?startPlanId={startPlanId}&endPlanId={endPlanId}",
                arguments = listOf(
                    navArgument("startPlanId") { type = NavType.LongType },
                    navArgument("endPlanId") { type = NavType.LongType })
            ) {
                MateRecruitmentCreateScreen(
                    navController = navController,
                    onCreateComplete = { navController.popBackStack("mate", inclusive = false) }
                )
            }

            composable("mate_search") {
                MateSearchScreen(navController)
            }

            // 상세 채팅방 화면
            composable(
                "chat_room/{chatRoomId}",
                arguments = listOf(navArgument("chatRoomId") { type = NavType.LongType })
            ) {
                ChatRoomScreen(
                    navController = navController
                )
            }

            composable(
                "chat_schedule_select/{mateRecruitmentId}",
                arguments = listOf(navArgument("mateRecruitmentId") { type = NavType.LongType })
            ) {
                ChatScheduleSelectScreen(
                    onBackClick = { navController.popBackStack() },
                    onComplete = { scheduleId ->
                        navController.navigate("schedule_detail/${scheduleId}")
                    }
                )
            }

        }
    }
}

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Signup : Screen("signup")
    data object Logout : Screen("logout")
    data object Schedule : Screen("schedule")
    data object Mate : Screen("mate")
    data object ScheduleMethodSelect : Screen("schedule_method_select")
    data object Chat : Screen("chat")
    data object Profile : Screen("profile")
}

// 각 화면 컴포저블들
@Composable
fun ScheduleScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "여행 계획",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "나만의 여행 일정을 세워보세요",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun MateScreen(navController: NavHostController) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            com.codemon.sulrail.presentation.ui.screen.mate.MateScreen(navController = navController)
        }
    }
}

@Composable
fun ChatScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "채팅",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "동행자들과 대화를 나누세요",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ProfileScreen(navController: NavHostController) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ProfileMainScreen(navController = navController)
        }
    }
}
