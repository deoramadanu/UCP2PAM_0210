package com.ternakku.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.ternakku.app.data.local.SessionManager
import com.ternakku.app.data.remote.RetrofitClient
import com.ternakku.app.data.repository.AuthRepository
import com.ternakku.app.data.repository.HewanRepository
import com.ternakku.app.ui.navigation.TernakNavGraph
import com.ternakku.app.ui.theme.TernakKUTheme
import com.ternakku.app.ui.viewmodel.AppViewModelFactory
import com.ternakku.app.ui.viewmodel.AuthViewModel
import com.ternakku.app.ui.viewmodel.HewanViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val sessionManager = SessionManager(applicationContext)
        val retrofitClient = RetrofitClient(sessionManager)
        val authRepository = AuthRepository(retrofitClient, sessionManager)
        val hewanRepository = HewanRepository(retrofitClient)

        val factory = AppViewModelFactory(authRepository, hewanRepository)
        val authViewModel = ViewModelProvider(this, factory)[AuthViewModel::class.java]
        val hewanViewModel = ViewModelProvider(this, factory)[HewanViewModel::class.java]

        setContent {
            TernakKUTheme {
                TernakNavGraph(
                    authViewModel = authViewModel,
                    hewanViewModel = hewanViewModel
                )
            }
        }
    }
}
