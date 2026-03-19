package com.example.forgepath.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.forgepath.ui.components.*
import com.example.forgepath.ui.theme.*

@Composable
fun AntiGravityModeScreen(onNavigateToPhysicsPlayground: () -> Unit) {
    val satellites = listOf(
        "Rocket Dynamics",
        "Orbital Mechanics",
        "Aerodynamics",
        "Astrodynamics",
        "Quantum Propulsion",
        "Space Physics"
    )

    TactileBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(48.dp))
            Text(
                "ANTI-GRAVITY MODE",
                style = Typography.headlineMedium,
                color = PrimaryViolet,
                modifier = Modifier
            )
            Spacer(modifier = Modifier.height(16.dp))
            
            // "Orbit Cadet" Neon helmet
            PrimaryClayButton(
                text = "👨🚀 Orbit Cadet",
                onClick = onNavigateToPhysicsPlayground,
                color = SecondaryCoral
            )
            
            Spacer(modifier = Modifier.height(48.dp))

            // 6 Orbital satellites
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                items(satellites) { sat ->
                    BentoItem(
                        text = sat,
                        icon = Icons.Filled.Public,
                        onClick = onNavigateToPhysicsPlayground
                    )
                }
            }
        }
    }
}
