package com.example.supabase.ui.auth

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.supabase.data.SupabaseModule
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Facebook
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.compose.auth.composeAuth
import io.github.jan.supabase.compose.auth.composable.NativeSignInResult
import io.github.jan.supabase.compose.auth.composable.rememberSignInWithGoogle
import kotlinx.coroutines.launch

@Composable
fun AuthNavigation() {
    val client = remember { SupabaseModule.client }
    val scope = rememberCoroutineScope()
    val navController = rememberNavController()

    val sessionStatus by client.auth.sessionStatus.collectAsState(initial = SessionStatus.Initializing)

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    when (sessionStatus) {
        is SessionStatus.Initializing -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        is SessionStatus.NotAuthenticated -> {
            NavHost(
                navController = navController,
                startDestination = Screen.SignIn.route,
            ) {
                composable(Screen.SignIn.route) {
                    val googleAction = client.composeAuth.rememberSignInWithGoogle(
                        onResult = { result ->
                            when (result) {
                                is NativeSignInResult.Error -> errorMessage = result.message
                                is NativeSignInResult.NetworkError -> errorMessage = result.message
                                else -> { /* Success or ClosedByUser - session updates automatically */ }
                            }
                        },
                    )

                    SignInScreen(
                        isLoading = isLoading,
                        errorMessage = errorMessage,
                        onSignInClick = { email, password ->
                            scope.launch {
                                isLoading = true
                                errorMessage = null
                                try {
                                    client.auth.signInWith(Email) {
                                        this.email = email
                                        this.password = password
                                    }
                                } catch (e: Exception) {
                                    errorMessage = e.message ?: "Sign in failed"
                                } finally {
                                    isLoading = false
                                }
                            }
                        },
                        onGoogleClick = { googleAction.startFlow() },
                        onFacebookClick = {
                            scope.launch {
                                isLoading = true
                                errorMessage = null
                                try {
                                    client.auth.signInWith(Facebook)
                                } catch (e: Exception) {
                                    errorMessage = e.message ?: "Facebook sign in failed"
                                } finally {
                                    isLoading = false
                                }
                            }
                        },
                        onSignUpNavigate = {
                            errorMessage = null
                            navController.navigate(Screen.SignUp.route)
                        },
                    )
                }

                composable(Screen.SignUp.route) {
                    val googleAction = client.composeAuth.rememberSignInWithGoogle(
                        onResult = { result ->
                            when (result) {
                                is NativeSignInResult.Error -> errorMessage = result.message
                                is NativeSignInResult.NetworkError -> errorMessage = result.message
                                else -> { /* Success or ClosedByUser - session updates automatically */ }
                            }
                        },
                    )

                    SignUpScreen(
                        isLoading = isLoading,
                        errorMessage = errorMessage,
                        onSignUpClick = { name, email, password ->
                            scope.launch {
                                isLoading = true
                                errorMessage = null
                                try {
                                    client.auth.signUpWith(Email) {
                                        this.email = email
                                        this.password = password
                                    }
                                } catch (e: Exception) {
                                    errorMessage = e.message ?: "Sign up failed"
                                } finally {
                                    isLoading = false
                                }
                            }
                        },
                        onGoogleClick = { googleAction.startFlow() },
                        onFacebookClick = {
                            scope.launch {
                                isLoading = true
                                errorMessage = null
                                try {
                                    client.auth.signInWith(Facebook)
                                } catch (e: Exception) {
                                    errorMessage = e.message ?: "Facebook sign in failed"
                                } finally {
                                    isLoading = false
                                }
                            }
                        },
                        onSignInNavigate = {
                            errorMessage = null
                            navController.popBackStack()
                        },
                    )
                }
            }
        }
        is SessionStatus.Authenticated -> {
            val session = (sessionStatus as SessionStatus.Authenticated).session
            WelcomeScreen(
                email = session.user?.email ?: "User",
                onSignOut = {
                    scope.launch {
                        client.auth.signOut()
                    }
                },
            )
        }
        is SessionStatus.RefreshFailure -> {
            WelcomeScreen(
                email = "Session expired",
                onSignOut = {
                    scope.launch {
                        client.auth.signOut()
                    }
                },
            )
        }
    }
}