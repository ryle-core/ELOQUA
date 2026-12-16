
package com.ryle.eloqua

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.ryle.eloqua.Navigation.AppNavHost
import com.ryle.eloqua.ui.theme.ELOQUATheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            ELOQUATheme {
                val navController = rememberNavController()

                AppNavHost(
                    navController = navController
                )
            }
        }
    }
}
