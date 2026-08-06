package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.ui.MainViewModel
import com.example.ui.screens.*
import com.example.ui.theme.MdfMasterTheme

class MainActivity : ComponentActivity() {
    private val mainViewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MdfMasterTheme {
                MainAppScreen(viewModel = mainViewModel)
            }
        }
    }
}

@Composable
fun MainAppScreen(viewModel: MainViewModel) {
    val currentRoute by viewModel.currentRoute.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFF1E1813),
                contentColor = Color(0xFFD48C46)
            ) {
                NavigationBarItem(
                    selected = currentRoute == "home",
                    onClick = { viewModel.navigateTo("home") },
                    icon = { Icon(Icons.Default.Home, contentDescription = "الرئيسية") },
                    label = { Text("الرئيسية") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFFD48C46),
                        selectedTextColor = Color(0xFFD48C46),
                        unselectedIconColor = Color(0xFF8C7A6B),
                        unselectedTextColor = Color(0xFF8C7A6B),
                        indicatorColor = Color(0xFF33200F)
                    )
                )
                NavigationBarItem(
                    selected = currentRoute == "calculator",
                    onClick = { viewModel.navigateTo("calculator") },
                    icon = { Icon(Icons.Default.Calculate, contentDescription = "الحاسبة") },
                    label = { Text("الحاسبة") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFFD48C46),
                        selectedTextColor = Color(0xFFD48C46),
                        unselectedIconColor = Color(0xFF8C7A6B),
                        unselectedTextColor = Color(0xFF8C7A6B),
                        indicatorColor = Color(0xFF33200F)
                    )
                )
                NavigationBarItem(
                    selected = currentRoute == "designer3d",
                    onClick = { viewModel.navigateTo("designer3d") },
                    icon = { Icon(Icons.Default.ViewInAr, contentDescription = "تصميم 3D") },
                    label = { Text("تصميم 3D") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFFD48C46),
                        selectedTextColor = Color(0xFFD48C46),
                        unselectedIconColor = Color(0xFF8C7A6B),
                        unselectedTextColor = Color(0xFF8C7A6B),
                        indicatorColor = Color(0xFF33200F)
                    )
                )
                NavigationBarItem(
                    selected = currentRoute == "optimizer",
                    onClick = { viewModel.navigateTo("optimizer") },
                    icon = { Icon(Icons.Default.ContentCut, contentDescription = "Cut List") },
                    label = { Text("Cut List") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFFD48C46),
                        selectedTextColor = Color(0xFFD48C46),
                        unselectedIconColor = Color(0xFF8C7A6B),
                        unselectedTextColor = Color(0xFF8C7A6B),
                        indicatorColor = Color(0xFF33200F)
                    )
                )
                NavigationBarItem(
                    selected = currentRoute == "ai_assistant",
                    onClick = { viewModel.navigateTo("ai_assistant") },
                    icon = { Icon(Icons.Default.AutoAwesome, contentDescription = "AI Master") },
                    label = { Text("AI Master") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFFD48C46),
                        selectedTextColor = Color(0xFFD48C46),
                        unselectedIconColor = Color(0xFF8C7A6B),
                        unselectedTextColor = Color(0xFF8C7A6B),
                        indicatorColor = Color(0xFF33200F)
                    )
                )
                NavigationBarItem(
                    selected = currentRoute == "cnc",
                    onClick = { viewModel.navigateTo("cnc") },
                    icon = { Icon(Icons.Default.PrecisionManufacturing, contentDescription = "CNC") },
                    label = { Text("CNC") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFFD48C46),
                        selectedTextColor = Color(0xFFD48C46),
                        unselectedIconColor = Color(0xFF8C7A6B),
                        unselectedTextColor = Color(0xFF8C7A6B),
                        indicatorColor = Color(0xFF33200F)
                    )
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (currentRoute) {
                "home" -> HomeScreen(viewModel)
                "calculator" -> KitchenCalculatorScreen(viewModel)
                "designer3d" -> Kitchen3dDesignerScreen(viewModel)
                "optimizer" -> CutListOptimizerScreen(viewModel)
                "ai_assistant" -> AiAssistantScreen(viewModel)
                "cnc" -> CncPrepScreen(viewModel)
                "projects" -> ProjectManagerScreen(viewModel)
                else -> HomeScreen(viewModel)
            }
        }
    }
}
