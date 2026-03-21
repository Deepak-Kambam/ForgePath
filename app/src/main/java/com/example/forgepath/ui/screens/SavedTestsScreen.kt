package com.example.forgepath.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.forgepath.ui.components.*
import com.example.forgepath.ui.theme.*

data class SavedTestItem(
    val title: String,
    val subject: String,
    val score: String,
    val date: String,
    val total: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedTestsScreen(onBack: () -> Unit) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val savedTests = listOf(
        SavedTestItem("Electrostatics", "Physics", "12", "Oct 24, 2023", "15"),
        SavedTestItem("Mole Concept", "Chemistry", "18", "Oct 21, 2023", "20"),
        SavedTestItem("Relations", "Mathematics", "15", "Oct 18, 2023", "20"),
        SavedTestItem("Kinematics", "Physics", "10", "Oct 15, 2023", "15")
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            JEEPathLargeTopAppBar(
                title = "Study Vault",
                onBackClick = onBack,
                scrollBehavior = scrollBehavior
            )
        },
        containerColor = Color.Transparent
    ) { padding ->
        TactileBackground {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .nestedScroll(scrollBehavior.nestedScrollConnection)
                    .padding(padding),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 24.dp)
            ) {
                items(savedTests) { test ->
                    SavedTestCard(test)
                }
                
                item { Spacer(modifier = Modifier.height(32.dp)) }
            }
        }
    }
}

@Composable
fun SavedTestCard(test: SavedTestItem) {
    val accentColor = when (test.subject) {
        "Physics" -> PrimaryBlue
        "Chemistry" -> SuccessGreen
        "Mathematics" -> AccentIndigo
        else -> PrimaryBlue
    }

    ClayPanel(
        modifier = Modifier.fillMaxWidth().wrapContentHeight(),
        shape = RoundedCornerShape(16.dp),
        elevation = 4.dp
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(accentColor.copy(alpha = 0.12f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.History, contentDescription = null, tint = accentColor, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(test.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Text(test.date, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(test.subject, color = accentColor, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("•", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Score: ${test.score}/${test.total}", color = SuccessGreen, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
            }
            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
        }
    }
}
