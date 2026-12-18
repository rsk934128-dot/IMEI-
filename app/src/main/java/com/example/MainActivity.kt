package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.ui.MainScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.theme.ImeiCheckerTheme
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ImeiCheckerTheme {
                val isFirebaseReady = remember { FirebaseApp.getApps(this@MainActivity).isNotEmpty() }
                if (!isFirebaseReady) {
                    AuthScreen(onAuthSuccess = {})
                } else {
                    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

                    DisposableEffect(Unit) {
                        val listener = FirebaseAuth.AuthStateListener { auth ->
                            currentUser = auth.currentUser
                        }
                        Firebase.auth.addAuthStateListener(listener)
                        onDispose { Firebase.auth.removeAuthStateListener(listener) }
                    }

                    val user = currentUser
                    if (user == null) {
                        AuthScreen(
                            onAuthSuccess = { currentUser = Firebase.auth.currentUser }
                        )
                    } else {
                        // Key composition by uid so account switches cleanly tear down listeners & state
                        key(user.uid) {
                            MainScreen(
                                currentUserId = user.uid,
                                userEmail = user.email.orEmpty(),
                                onSignedOut = { currentUser = null }
                            )
                        }
                    }
                }
            }
        }
    }
}
