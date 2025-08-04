package com.codemon.sulrail

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.codemon.sulrail.presentation.navigation.SulrailNavigation
import com.codemon.sulrail.presentation.theme.SulrailTheme
import com.codemon.sulrail.presentation.ui.screen.mate.MateScreenTest
import com.codemon.sulrail.presentation.ui.screen.train.TrainChangeScreen
import com.codemon.sulrail.presentation.ui.screen.train.TrainPickScreen
import com.codemon.sulrail.presentation.ui.screen.chat.ChatLobbyScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SulrailTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {

                    val navController = rememberNavController()

                    SulrailNavigation()
//                    FontTestScreen()
//                    ColorTestScreen()
//                    LoadingPage()
//                    TrainChangeScreen()
//                    TrainPickScreen()
//                    ChatLobbyScreen(navController = navController)
//                    MateScreenTest()
                }
            }
        }
    }
}