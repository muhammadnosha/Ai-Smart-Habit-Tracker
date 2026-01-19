package com.example.aismarttracker.ui.profile

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aismarttracker.network.UserBadgeResponse
import com.example.aismarttracker.ui.theme.PrimaryBlue
import com.example.aismarttracker.ui.theme.SurfaceWhite

@Composable
fun ProfileScreen(viewModel: ProfileViewModel) {
    val uiState = viewModel.uiState
    val context = LocalContext.current

    var name by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var preferences by remember { mutableStateOf("") }

    LaunchedEffect(uiState) {
        if (uiState is ProfileUiState.Success) {
            name = uiState.name
            age = uiState.age
            preferences = uiState.preferences
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Your Profile") },
                backgroundColor = PrimaryBlue,
                contentColor = SurfaceWhite
            )
        }
    ) { paddingValues ->
        when (uiState) {
            is ProfileUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is ProfileUiState.Error -> {
                Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                    Text(text = uiState.message, color = MaterialTheme.colors.error)
                }
            }
            is ProfileUiState.Success -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    PointsCard(points = uiState.points)
                    Spacer(modifier = Modifier.height(24.dp))
                    BadgesSection(badges = uiState.badges)
                    Divider(modifier = Modifier.padding(vertical = 24.dp))

                    Text("Edit Details", style = MaterialTheme.typography.h6, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(value = age, onValueChange = { age = it }, label = { Text("Age") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(value = preferences, onValueChange = { preferences = it }, label = { Text("Preferences") }, modifier = Modifier.fillMaxWidth().height(120.dp))
                    Spacer(modifier = Modifier.height(32.dp))
                    Button(
                        onClick = {
                            viewModel.updateUserProfile(name, age, preferences)
                            Toast.makeText(context, "Profile Saved!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Save Profile")
                    }
                }
            }
        }
    }
}


@Composable
fun PointsCard(points: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = 4.dp,
        backgroundColor = MaterialTheme.colors.primaryVariant
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Total Points", style = MaterialTheme.typography.h6, color = Color.White)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = points.toString(),
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

@Composable
fun BadgesSection(badges: List<UserBadgeResponse>) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("My Badges", style = MaterialTheme.typography.h6)
        Spacer(modifier = Modifier.height(16.dp))
        if (badges.isEmpty()) {
            Text("No badges earned yet. Keep logging your habits to unlock them!", color = Color.Gray)
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(badges) { userBadge ->
                    BadgeItem(userBadge = userBadge)
                }
            }
        }
    }
}

@Composable
fun BadgeItem(userBadge: UserBadgeResponse) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(90.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Star,
            contentDescription = "Badge Icon",
            modifier = Modifier.size(50.dp),
            tint = Color(0xFFFFD700)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = userBadge.badge.name,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            fontSize = 14.sp,
            maxLines = 1
        )
        Text(
            text = userBadge.badge.description,
            textAlign = TextAlign.Center,
            fontSize = 12.sp,
            color = Color.Gray,
            maxLines = 2
        )
    }
}