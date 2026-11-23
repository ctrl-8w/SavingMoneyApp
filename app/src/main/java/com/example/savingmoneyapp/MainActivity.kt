package com.example.savingmoneyapp

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.view.View
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.navOptions
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import android.os.Handler
import android.os.Looper

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        var isReady = false
        splashScreen.setKeepOnScreenCondition { !isReady }
        Handler(Looper.getMainLooper()).postDelayed({ isReady = true }, 1500)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        fun go(destinationId: Int) {
            if (navController.currentDestination?.id == destinationId) return
            navController.navigate(destinationId, null, navOptions {
                popUpTo(navController.graph.startDestinationId)
                launchSingleTop = true
            })
        }

        findViewById<View>(R.id.button_tohome).setOnClickListener { go(R.id.homeFragment) }
        findViewById<View>(R.id.button_input).setOnClickListener { go(R.id.inputFragment) }
        findViewById<View>(R.id.button_history).setOnClickListener { go(R.id.historyFragment) }
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}