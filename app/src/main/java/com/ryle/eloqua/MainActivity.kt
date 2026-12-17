
package com.ryle.eloqua

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import com.ryle.eloqua.Navigation.AppNavHost
import com.ryle.eloqua.ui.theme.ELOQUAAppearance
import com.ryle.eloqua.ui.theme.ELOQUATheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {

            val preferences = remember {
                getSharedPreferences(
                    "eloqua_user_preferences",
                    Context.MODE_PRIVATE
                )
            }

            val initialUserId = FirebaseAuth.getInstance()
                .currentUser?.uid

            var selectedAppearance by remember {
                mutableStateOf(
                    if (initialUserId != null) {
                        preferences.getString(
                            "${initialUserId}_appearance",
                            ELOQUAAppearance.FOREST_GREEN
                        ) ?: ELOQUAAppearance.FOREST_GREEN
                    } else {
                        ELOQUAAppearance.FOREST_GREEN
                    }
                )
            }

            val navController = rememberNavController()

            ELOQUATheme(
                appearance = selectedAppearance
            ) {
                AppNavHost(
                    navController = navController,
                    appearance = selectedAppearance,
                    onAppearanceSelected = { newAppearance ->
                        selectedAppearance = newAppearance
                    }
                )
            }
        }
    }
}
