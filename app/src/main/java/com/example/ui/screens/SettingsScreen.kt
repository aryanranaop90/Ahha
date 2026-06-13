package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.UnityBannerAdView
import com.example.ui.viewmodel.MainViewModel

@Composable
fun SettingsScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isDarkTheme by remember { mutableStateOf(true) }
    var expandedGuideStep by remember { mutableStateOf<Int?>(null) }
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Preferences & Diagnostics",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // PREFERENCES MODULE CARD
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = "App Settings",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                // Theme Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "Enforce AMOLED Dark Mode", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(text = "Default high contrast for OLED displays", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = isDarkTheme,
                        onCheckedChange = {
                            isDarkTheme = it
                            Toast.makeText(context, "AMOLED Dark theme is strictly optimized by default.", Toast.LENGTH_SHORT).show()
                        }
                    )
                }

                Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))

                // Unity Ads Integration diagnostics
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(text = "Unity Ads Placement Core IDs", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(text = "Active Game ID: 800005794\nBanner Placement: Banner_Android\nRewarded Placement: Rewarded_Android", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))

        // PRODUCTION STEP-BY-STEP INSTALLATION GUIDE (COLLAPSIBLE)
        Text(
            text = "STEP-BY-STEP RUNTIME GUIDE",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
        )

        StepGuideTile(
            stepNumber = 1,
            title = "Firebase setup (Firestore & Auth)",
            description = "1. Navigate to console.firebase.google.com and produce a new project titled 'Pay Tube'.\n\n2. Register an Android Application with ID 'com.aistudio.paytube.kyztla' matching your Gradle specification.\n\n3. Click and download configuration file 'google-services.json' and copy paste inside '/app/' parent directory.",
            isExpanded = expandedGuideStep == 1,
            onToggle = { expandedGuideStep = if (expandedGuideStep == 1) null else 1 }
        )

        StepGuideTile(
            stepNumber = 2,
            title = "Configure Firebase Rules",
            description = "1. Activate 'Firestore Database' in Firebase side tab and create Cloud Database instances.\n\n2. Open Rules module panel and ensure write and read permissions matches:\nallow read, write: if true;\n\n3. Activate 'Authentication' panel tab and enable Email or Anonymous SignIn protocols.",
            isExpanded = expandedGuideStep == 2,
            onToggle = { expandedGuideStep = if (expandedGuideStep == 2) null else 2 }
        )

        StepGuideTile(
            stepNumber = 3,
            title = "Unity Publisher Portal Initialization",
            description = "1. Navigate to discover.unity.com/monetization and select Organization core.\n\n2. Create primary monetization placements: Banner Placement (BANNER_PLACEMENT_ID = 'Banner_Android') and Rewarded Placement (REWARDED_PLACEMENT_ID = 'Rewarded_Android') with GAME_ID = 800005794.\n\n3. Toggle SDK Test Mode controls strictly inside developer modes before testing.",
            isExpanded = expandedGuideStep == 3,
            onToggle = { expandedGuideStep = if (expandedGuideStep == 3) null else 3 }
        )

        StepGuideTile(
            stepNumber = 4,
            title = "Room Persistent Caching Engine",
            description = "This application implements the Repository Pattern backed by Room Database. Submissions are always saved to your phone's persistent storage, making it instantly responsive and fully available even when working offline. When Firestore connectivity sync succeeds, status registers immediately.",
            isExpanded = expandedGuideStep == 4,
            onToggle = { expandedGuideStep = if (expandedGuideStep == 4) null else 4 }
        )

        Spacer(modifier = Modifier.height(8.dp))
        UnityBannerAdView(modifier = Modifier.fillMaxWidth())
    }
}

@Composable
fun StepGuideTile(
    stepNumber: Int,
    title: String,
    description: String,
    isExpanded: Boolean,
    onToggle: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() },
        colors = CardDefaults.cardColors(
            containerColor = if (isExpanded) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stepNumber.toString(),
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (isExpanded) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = description,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 16.sp
                )
            }
        }
    }
}
