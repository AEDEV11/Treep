package com.aedev.treep.passenger

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.aedev.treep.core.designsystem.TreepTheme
import com.aedev.treep.core.navigation.TreepRoutes

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TreepTheme {
                PassengerNavigation()
            }
        }
    }
}

@Composable
private fun PassengerNavigation() {
    val navController = rememberNavController()

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { contentPadding ->
        NavHost(
            navController = navController,
            startDestination = TreepRoutes.FOUNDATION,
            modifier = Modifier.padding(contentPadding),
        ) {
            composable(TreepRoutes.FOUNDATION) {
                PassengerFoundationScreen()
            }
        }
    }
}

@Composable
private fun PassengerFoundationScreen() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Image(
            painter = painterResource(com.aedev.treep.core.designsystem.R.drawable.treep_logo),
            contentDescription = stringResource(R.string.app_name),
            modifier = Modifier.size(156.dp),
        )
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}
