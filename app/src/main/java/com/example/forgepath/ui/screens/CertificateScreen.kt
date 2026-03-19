package com.example.forgepath.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.forgepath.ui.components.*
import com.example.forgepath.ui.theme.*

@Composable
fun CertificateScreen(onBackToHome: () -> Unit) {
    TactileBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "MISSION ACCOMPLISHED",
                style = Typography.headlineMedium,
                color = PrimaryViolet,
                modifier = Modifier
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Galactic Gold + Nebula Purple Certificate
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .height(400.dp)
                    .claymorphism(RoundedCornerShape(32.dp))
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0x66FFD700), // Galactic Gold
                                Color(0x66800080), // Nebula Purple
                                SurfaceWhite
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = "Ace Astronaut",
                        tint = Color(0xFFFFD700),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "ORBITAL MECHANICS",
                        style = Typography.titleLarge,
                        color = TextDark,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "ACE ASTRONAUT",
                        style = Typography.headlineMedium,
                        color = SecondaryCoral,
                        modifier = Modifier
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        "Awarded to:\nDeepak",
                        style = Typography.bodyLarge,
                        color = TextDark,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            // Mock QR Code Box
                            Box(modifier = Modifier.size(64.dp).background(TextDark)) {
                                Text("QR", modifier = Modifier.align(Alignment.Center), color = Color.Black)
                            }
                            Text("Verify", color = Color.LightGray, fontSize = 12.sp)
                        }

                        Text(
                            "Polygon Space Verified ☑️",
                            color = PrimaryViolet,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                PrimaryClayButton(
                    text = "WhatsApp",
                    onClick = { },
                    modifier = Modifier.weight(1f),
                    color = PrimaryViolet
                )
                PrimaryClayButton(
                    text = "LinkedIn",
                    onClick = { },
                    modifier = Modifier.weight(1f),
                    color = PrimaryViolet
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            PrimaryClayButton(
                text = "RETURN TO ORBIT",
                onClick = onBackToHome,
                modifier = Modifier.fillMaxWidth(),
                color = TextDark
            )
        }
    }
}
