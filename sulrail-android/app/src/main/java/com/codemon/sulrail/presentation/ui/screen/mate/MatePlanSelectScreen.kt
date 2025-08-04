package com.codemon.sulrail.presentation.ui.screen.mate

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.codemon.sulrail.R
import com.codemon.sulrail.presentation.theme.SulrailTheme
import com.codemon.sulrail.presentation.ui.component.CenterAlignedAppBar

data class TravelPlan(
    val id: String,
    val title: String,
    val dateRange: String,
    val destinations: List<String>
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatePlanSelectScreen(
    navController: NavController,
    onPlanSelected: (TravelPlan) -> Unit = {}
) {
    Scaffold(
        topBar = {
            CenterAlignedAppBar(
                title = "어떤 계획을 불러올까요?",
                onNavigationClick = { navController.popBackStack() }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 16.dp)
        ) {
            items(getSampleTravelPlans()) { plan ->
                TravelPlanCard(
                    plan = plan,
                    onClick = { onPlanSelected(plan) }
                )
            }
        }
    }
}

@Composable
fun TravelPlanCard(
    plan: TravelPlan,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Text(
                text = plan.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.calendar),
                    contentDescription = "날짜",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = plan.dateRange,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))

            TrainRouteDisplay(destinations = plan.destinations)
        }
    }
}

@Composable
fun TrainRouteDisplay(
    destinations: List<String>
) {
    val screenWidth = 320.dp
    val connectionLineWidth = (screenWidth - 36.dp) / 2
    
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        itemsIndexed(destinations) { index, destination ->
            Row(
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // 지역 점
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(
                                color = MaterialTheme.colorScheme.primary,
                                shape = CircleShape
                            )
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // 지역명
                    Text(
                        text = destination,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Medium
                    )
                }
                
                // 마지막이 아니면 연결선 표시
                if (index < destinations.size - 1) {
                    Column {
                        Spacer(modifier = Modifier.height(5.dp))
                        Box(
                            modifier = Modifier
                                .width(connectionLineWidth)
                                .height(2.dp)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                    }
                }
            }
        }
    }
}


// 샘플 데이터
fun getSampleTravelPlans(): List<TravelPlan> {
    return listOf(
        TravelPlan(
            id = "1",
            title = "서울 - 구미 - 대구 - 부산 4박 5일",
            dateRange = "2032.12.32 ~ 2033.01.35",
            destinations = listOf("서울", "구미", "부산")
        ),
        TravelPlan(
            id = "2",
            title = "전국 일주 기차 여행",
            dateRange = "2033.03.15 ~ 2033.03.25",
            destinations = listOf("서울", "대전", "대구", "부산")
        ),
        TravelPlan(
            id = "3",
            title = "남부 지방 맛집 투어",
            dateRange = "2033.05.10 ~ 2033.05.17",
            destinations = listOf("서울", "대전", "대구", "광주", "부산")
        ),
        TravelPlan(
            id = "4",
            title = "동해안 해안 기차 여행",
            dateRange = "2033.07.01 ~ 2033.07.10",
            destinations = listOf("서울", "강릉", "동해", "포항", "부산", "여수")
        ),
        TravelPlan(
            id = "5",
            title = "호남선 완주 여행",
            dateRange = "2033.09.20 ~ 2033.09.30",
            destinations = listOf("서울", "대전", "익산", "광주", "목포", "순천", "여수")
        ),
        TravelPlan(
            id = "6",
            title = "2개 지역 테스트",
            dateRange = "2033.09.20 ~ 2033.09.30",
            destinations = listOf("서울", "대전")
        )
    )
}

@Preview(showBackground = true)
@Composable
fun TravelPlanSelectScreenPreview() {
    SulrailTheme {
        MatePlanSelectScreen(navController = rememberNavController())
    }
}