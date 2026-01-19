package com.example.aismarttracker

import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.navigation.compose.rememberNavController
import com.example.aismarttracker.navigation.AppNavHost
import com.example.aismarttracker.ui.theme.AISmartHabitTrackerTheme
import com.example.aismarttracker.utils.NotificationScheduler

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        NotificationScheduler.createNotificationChannel(this)

        val userId = intent.getIntExtra("USER_ID", -1)
        if (userId == -1) {
            finish()
            return
        }

        setContent {
            AISmartHabitTrackerTheme {
                val context = LocalContext.current

                // This logic now works with compileSdk 32
                // We use the integer 33 instead of Build.VERSION_CODES.TIRAMISU
                if (Build.VERSION.SDK_INT >= 33) {
                    val permissionLauncher = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.RequestPermission(),
                        onResult = { /* You can optionally handle if isGranted is false */ }
                    )
                    LaunchedEffect(key1 = true) {
                        // We use the permission's full string name directly
                        val permissionString = "android.permission.POST_NOTIFICATIONS"
                        if (ContextCompat.checkSelfPermission(context, permissionString) != PackageManager.PERMISSION_GRANTED) {
                            permissionLauncher.launch(permissionString)
                        }
                    }
                }

                val navController = rememberNavController()
                AppNavHost(
                    navController = navController,
                    userId = userId
                )
            }
        }
    }
}