package com.codemon.sulrail.presentation.ui.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.codemon.sulrail.R
import com.codemon.sulrail.presentation.theme.SulrailTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CenterAlignedAppBar(
    title: String,
    onNavigationClick: () -> Unit = {},
    showNavigationIcon: Boolean = true,
    actions: @Composable () -> Unit = {}
) {
    CenterAlignedTopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall.copy(fontSize = 20.sp)
            )
        },
        navigationIcon = {
            if (showNavigationIcon) {
                IconButton(onClick = onNavigationClick) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_back_fill),
                        contentDescription = "뒤로가기"
                    )
                }
            }
        },
        actions = { actions() },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        windowInsets = WindowInsets(0),
        modifier = Modifier.shadow(elevation = 2.dp)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CenterAlignedAppBarWithOneAction(
    title: String,
    onNavigationClick: () -> Unit = {},
    showNavigationIcon: Boolean = true,
    @DrawableRes actionIcon: Int = R.drawable.ic_menu_fill,
    onActionClick: () -> Unit,
    actionContentDescription: String = "메뉴"
) {
    CenterAlignedTopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall.copy(fontSize = 20.sp)
            )
        },
        navigationIcon = {
            if (showNavigationIcon) {
                IconButton(onClick = onNavigationClick) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_back_fill),
                        contentDescription = "뒤로가기"
                    )
                }
            }
        },
        actions = {
            IconButton(onClick = onActionClick) {
                Icon(
                    painter = painterResource(id = actionIcon),
                    contentDescription = actionContentDescription
                )
            }
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        windowInsets = WindowInsets(0),
        modifier = Modifier.shadow(elevation = 2.dp)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CenterAlignedAppBarWithTwoActions(
    title: String,
    onNavigationClick: () -> Unit = {},
    showNavigationIcon: Boolean = true,
    @DrawableRes firstActionIcon: Int = R.drawable.ic_search_fill,
    onFirstActionClick: () -> Unit,
    firstActionContentDescription: String = "검색",
    @DrawableRes secondActionIcon: Int = R.drawable.ic_menu_fill,
    onSecondActionClick: () -> Unit,
    secondActionContentDescription: String = "메뉴"
) {
    CenterAlignedTopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall.copy(fontSize = 20.sp)
            )
        },
        navigationIcon = {
            if (showNavigationIcon) {
                IconButton(onClick = onNavigationClick) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_back_fill),
                        contentDescription = "뒤로가기"
                    )
                }
            }
        },
        actions = {
            IconButton(onClick = onFirstActionClick) {
                Icon(
                    painter = painterResource(id = firstActionIcon),
                    contentDescription = firstActionContentDescription
                )
            }
            IconButton(onClick = onSecondActionClick) {
                Icon(
                    painter = painterResource(id = secondActionIcon),
                    contentDescription = secondActionContentDescription
                )
            }
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        windowInsets = WindowInsets(0),
        modifier = Modifier.shadow(elevation = 2.dp)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CenterAlignedAppBarNoButtons(
    title: String,
    showNavigationIcon: Boolean = true
) {
    CenterAlignedTopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall.copy(fontSize = 20.sp)
            )
        },
        navigationIcon = {},
        actions = {},
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        windowInsets = WindowInsets(0),
        modifier = Modifier.shadow(elevation = 2.dp)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CenterAlignedAppBarWithMenuOnly(
    title: String,
    onMenuClick: () -> Unit
) {
    CenterAlignedTopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall.copy(fontSize = 20.sp)
            )
        },
        navigationIcon = {},
        actions = {
            IconButton(onClick = onMenuClick) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_menu_fill),
                    contentDescription = "메뉴"
                )
            }
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        windowInsets = WindowInsets(0),
        modifier = Modifier.shadow(elevation = 2.dp)
    )
}

@Preview(showBackground = true)
@Composable
fun CenterAlignedAppBarPreview() {
    SulrailTheme {
        CenterAlignedAppBar(
            title = "뒤로가기",
            onNavigationClick = {},
            showNavigationIcon = true
        )
    }
}

@Preview(showBackground = true)
@Composable
fun CenterAlignedAppBarWithOneActionPreview() {
    SulrailTheme {
        CenterAlignedAppBarWithOneAction(
            title = "뒤로가기, 메뉴",
            onActionClick = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
fun CenterAlignedAppBarWithTwoActionsPreview() {
    SulrailTheme {
        CenterAlignedAppBarWithTwoActions(
            title = "뒤로가기, 검색, 메뉴",
            onFirstActionClick = {},
            onSecondActionClick = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
fun CenterAlignedAppBarNoButtonsPreview() {
    SulrailTheme {
        CenterAlignedAppBarNoButtons(
            title = "버튼 없음"
        )
    }
}

@Preview(showBackground = true)
@Composable
fun CenterAlignedAppBarWithMenuOnlyPreview() {
    SulrailTheme {
        CenterAlignedAppBarWithMenuOnly(
            title = "메뉴 버튼만",
            onMenuClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun test() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        SulrailTheme {
            CenterAlignedAppBarWithTwoActions(
                title = "제목",
                onFirstActionClick = {},
                onSecondActionClick = {},
            )
        }

        // 나머지 컨텐츠
        // ...
    }
}