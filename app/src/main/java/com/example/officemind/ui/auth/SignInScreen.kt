package com.example.officemind.ui.auth

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.officemind.R
import com.example.officemind.ui.components.EmailTextField
import com.example.officemind.ui.components.OrDivider
import com.example.officemind.ui.components.PasswordInputField
import com.example.officemind.ui.components.SocialSignInButton
import kotlinx.coroutines.delay
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.officemind.ui.components.PulsingLoader
import com.example.officemind.utils.Strings


@Composable
fun SignInScreen(
    viewModel: AuthViewModel = hiltViewModel(),
    onSignIn: (email: String, password: String) -> Unit = { _, _ -> },
    onForgotPassword: () -> Unit = {},
    modifier: Modifier = Modifier,
    onSignInSuccess: () -> Unit = {},
    onSignUpClick: () -> Unit
) {
    val state = viewModel.state.collectAsState()
    val context = LocalContext.current

    // form state
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var loading by rememberSaveable { mutableStateOf(false) }
    var showErrors by rememberSaveable { mutableStateOf(false) }
    var showContent by remember { mutableStateOf(false) }

    LaunchedEffect(state.value) {
        if (state.value is AuthState.Loading) {
            loading = true
        }
        if (state.value is AuthState.Success) {
            loading = false
            onSignInSuccess()
        }
        if (state.value is AuthState.Error) {
            loading = false
            Toast.makeText(
                context,
                (state.value as AuthState.Error).message,
                Toast.LENGTH_LONG
            ).show()
        }
    }

    // small entrance animation trigger
    LaunchedEffect(Unit) {
        // slight delay to allow preview to show statically; short delay for animation
        delay(120)
        showContent = true
    }

    // validation helpers
    fun isValidEmail(text: String) = android.util.Patterns.EMAIL_ADDRESS.matcher(text).matches()
    fun isValidPassword(text: String) = text.length >= 6

    Surface(
        modifier = modifier
            .fillMaxSize(),
        tonalElevation = 0.dp,
        color = MaterialTheme.colorScheme.background,

    ) {
        // gradient background
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.04f)
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Illustration + title
                AnimatedVisibility(
                    visible = showContent,
                    enter = fadeIn(animationSpec = tween(500)) + slideInVertically(animationSpec = tween(500)) { it / 2 }
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp, bottom = 8.dp)
                    ) {
                        // Put your drawable in res/drawable/login_illustration.xml or png
                        val painter = runCatching { painterResource(id = R.drawable.login_illustration) }.getOrNull()
                        if (painter != null) {
                            Image(
                                painter = painter,
                                contentDescription = "Login illustration",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .height(160.dp)
                                    .fillMaxWidth()
                            )
                        } else {
                            // fallback small circle
                            Box(
                                modifier = Modifier
                                    .size(108.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(Strings.AUTH_WELCOME_BACK, style = typography.titleMedium, modifier = Modifier.semantics { contentDescription = "welcome" })
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        Text(
                            text = Strings.AUTH_WELCOME_BACK,
                            style = typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = Strings.AUTH_SIGN_IN_CONTINUE,
                            style = typography.bodyMedium.copy(fontSize = 14.sp),
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Card container for form
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Column(modifier = Modifier
                        .padding(18.dp)
                        .fillMaxWidth()
                    ) {
                        AnimatedVisibility(
                            visible = showContent,
                            enter = fadeIn(animationSpec = tween(450)) + slideInVertically(animationSpec = tween(450)) { it / 4 }
                        ) {
                            Column {
                                // Email field
                                EmailTextField(
                                    email = email,
                                    onValueChange = { email = it },
                                    showErrors = showErrors
                                )

                                Spacer(Modifier.height(12.dp))

                                // Password field
                                PasswordInputField(
                                    password = password,
                                    onValueChange = { password = it },
                                    showErrors = showErrors
                                )

                                Spacer(Modifier.height(8.dp))

                                // Forgot password + spacer
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(onClick = onForgotPassword) {
                                        Text(Strings.AUTH_FORGOT_PASSWORD, style = typography.bodySmall)
                                    }
                                }

                                Spacer(Modifier.height(6.dp))

                                // Sign-in button
                                Button(
                                    onClick = {
                                        showErrors = true
                                        if (isValidEmail(email) && isValidPassword(password)) {
                                            viewModel.signIn(email.trim(), password)
                                            onSignIn(email.trim(), password)
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    enabled = !loading
                                ) {
                                    if (loading) {
                                        PulsingLoader(
                                            size = 40.dp
                                        )
                                        Spacer(Modifier.width(8.dp))
                                    }
                                    Text(Strings.AUTH_SIGN_IN, style = typography.labelLarge)
                                }

                                Spacer(Modifier.height(12.dp))

                                // Divider with "or"
                                OrDivider()

                                Spacer(Modifier.height(12.dp))

                                // Social buttons row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    SocialSignInButton(
                                        label = Strings.AUTH_GOOGLE,
                                        icon = null, // replace with painterResource if available
                                        onClick = { /* TODO: Google sign-in */ },
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                Spacer(Modifier.height(14.dp))

                                // Sign up hint
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(Strings.AUTH_NO_ACCOUNT, style = typography.bodyMedium)
                                    TextButton(onClick = onSignUpClick) {
                                        Text(
                                            Strings.AUTH_SIGN_UP,
                                            style = typography.bodyMedium.copy(color = MaterialTheme.colorScheme.primary),
                                        )
                                    }
                                }

                                Spacer(Modifier.height(6.dp))
                            }
                        }
                    }
                }
            }

            // bottom small legal text
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    Strings.AUTH_TERMS_PRIVACY,
                    style = typography.bodySmall.copy(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                )
            }
        }
    }
}
