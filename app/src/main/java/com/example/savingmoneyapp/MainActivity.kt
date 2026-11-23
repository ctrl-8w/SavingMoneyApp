package com.example.savingmoneyapp

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.navOptions

class MainActivity : AppCompatActivity() {

    private val viewModel: MoneyViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()                       // ① super.onCreate より前
        super.onCreate(savedInstanceState)          // ② ここで、Activityの準備ができる
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)      // ③ ここで、画面の部品ができる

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

        // ④ 認証は、一番最後(画面と、ViewModelが使える状態になってから)
        val root = findViewById<View>(R.id.main)
        if (!viewModel.isUnlocked) {
            root.visibility = View.INVISIBLE        // 認証が終わるまで、中身を隠す
            authenticate(root)
        }
    }

    private fun authenticate(root: View) {
        val authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL

        // 生体認証も画面ロックも未設定の端末では、認証せずに開く
        val canAuth = BiometricManager.from(this).canAuthenticate(authenticators)
        if (canAuth != BiometricManager.BIOMETRIC_SUCCESS) {
            unlock(root)
            return
        }

        val prompt = BiometricPrompt(
            this,
            ContextCompat.getMainExecutor(this),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    unlock(root)
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    // 原因確認用のToast。うまく動いたら、削除してよい
                    Toast.makeText(this@MainActivity, "認証エラー($errorCode): $errString", Toast.LENGTH_LONG).show()
                    finish()
                }
            }
        )

        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("SavingMoneyapp")
            .setSubtitle("ロックを解除してください")
            .setAllowedAuthenticators(authenticators)
            .build()

        prompt.authenticate(info)
    }

    private fun unlock(root: View) {
        viewModel.isUnlocked = true
        root.visibility = View.VISIBLE
    }
}