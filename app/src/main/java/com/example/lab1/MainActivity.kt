package com.example.lab1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.lab1.navigation.AppDestinations
import com.example.lab1.navigation.OverviewNavGraph
import com.example.lab1.ui.ModulesScreen
import com.example.lab1.ui.WorkspaceSettingsScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                TaskHubApp()
            }
        }
    }
}

@Composable
fun TaskHubApp() {
    var currentTab by rememberSaveable { mutableStateOf(AppDestinations.OVERVIEW) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                AppDestinations.entries.forEach { destination ->
                    NavigationBarItem(
                        selected = currentTab == destination,
                        onClick = { currentTab = destination },
                        icon = {
                            Text(
                                text = destination.code,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        label = { Text(destination.title) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            when (currentTab) {
                AppDestinations.OVERVIEW -> OverviewNavGraph()
                AppDestinations.MODULES -> ModulesScreen()
                AppDestinations.WORKSPACE -> WorkspaceSettingsScreen()
            }
        }
    }
}