package com.example.layer.features.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.GetCredentialProviderConfigurationException
import androidx.credentials.exceptions.GetCredentialUnsupportedException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.example.layer.design.components.GoogleBrandLogo
import com.example.layer.design.logo.LayerWordmark
import com.example.layer.design.v4.Layer4Asset
import com.example.layer.design.v4.Layer4Object
import com.example.layer.design.v4.Layer4Playback
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import com.example.ui.theme.BrandInk
import com.example.ui.theme.BrandWhite
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkTextSecondary
import com.example.ui.theme.SemanticErrorDark
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicBoolean

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private val isAuthInFlight = AtomicBoolean(false)

private fun isPlayServicesAvailable(context: Context): Boolean = try {
    GoogleApiAvailability.getInstance()
        .isGooglePlayServicesAvailable(context) == ConnectionResult.SUCCESS
} catch (_: Exception) {
    true
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    if (!isPlayServicesAvailable(context)) {
        Log.w("Auth", "stage=auto_play_services_unavailable")
        onUnauthenticated()
        return
    }
    val activity = context.findActivity() ?: run {
        onUnauthenticated()
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        Log.w("Auth", "stage=auto_missing_web_client_id")
        onUnauthenticated()
        return
    }
    if (!isAuthInFlight.compareAndSet(false, true)) return

    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder().addCredentialOption(googleIdOption).build()
    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                if (Firebase.auth.currentUser != null) {
                    Log.i("Auth", "stage=auto_success")
                    onAuthSuccess()
                } else {
                    onUnauthenticated()
                }
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.i("Auth", "stage=auto_skipped type=${e.javaClass.simpleName}")
            onUnauthenticated()
        } finally {
            isAuthInFlight.set(false)
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String, Boolean) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: (String?) -> Unit = {}
) {
    if (!isPlayServicesAvailable(context)) {
        onAuthError(context.getString(R.string.auth_play_services_missing), true)
        return
    }
    val activity = context.findActivity() ?: run {
        onAuthError("ログイン画面を開けませんでした。", false)
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        Log.e("Auth", "stage=missing_web_client_id")
        onAuthError(context.getString(R.string.auth_config_error), true)
        return
    }
    if (!isAuthInFlight.compareAndSet(false, true)) return

    val startMs = System.currentTimeMillis()
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder().addCredentialOption(signInOption).build()

    scope.launch {
        try {
            Log.i("Auth", "stage=get_credential_start")
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Log.i("Auth", "stage=firebase_sign_in_start")
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                if (Firebase.auth.currentUser != null) {
                    Log.i("Auth", "stage=firebase_sign_in_ok")
                    onAuthSuccess()
                } else {
                    onAuthError("ログイン状態を確認できませんでした。", false)
                }
            } else {
                onAuthError("別のアカウントでもう一度お試しください。", false)
            }
        } catch (e: GetCredentialCancellationException) {
            val elapsedMs = System.currentTimeMillis() - startMs
            Log.w("Auth", "stage=cancelled elapsedMs=$elapsedMs type=${e.javaClass.simpleName}")
            val hint = if (elapsedMs < 700L) {
                "端末の署名（SHA-1 / SHA-256）設定がFirebaseに登録されているか確認してください。"
            } else null
            onAuthCancelled(hint)
        } catch (e: NoCredentialException) {
            Log.w("Auth", "stage=no_credential type=${e.javaClass.simpleName}")
            onAuthError("利用可能なGoogleアカウントが見つかりませんでした。", true)
        } catch (e: GetCredentialProviderConfigurationException) {
            Log.e("Auth", "stage=provider_config_error type=${e.javaClass.simpleName}")
            onAuthError(context.getString(R.string.auth_config_error), true)
        } catch (e: GetCredentialUnsupportedException) {
            Log.e("Auth", "stage=credential_unsupported type=${e.javaClass.simpleName}")
            onAuthError("Google Play開発者サービスの更新が必要です。", true)
        } catch (e: GetCredentialException) {
            Log.e("Auth", "stage=credential_error type=${e.javaClass.simpleName}")
            onAuthError("通信状態または署名設定を確認してください。", true)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "stage=firebase_error type=${e.javaClass.simpleName}")
            onAuthError("ログインに失敗しました。", false)
        } finally {
            isAuthInFlight.set(false)
        }
    }
}

fun signOut(credentialManager: CredentialManager, scope: CoroutineScope) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (_: Exception) {}
            Firebase.auth.signOut()
        }
    }
}

/**
 * LAYER 3.0 — Editorial Full-Bleed Login Screen.
 * Single sculptural 3D hero artwork, clean wordmark, short tagline, official Google Sign-In button,
 * and minimal legal footer. Zero feature lists or technical jargon.
 */
@Composable
fun AuthScreen(onAuthSuccess: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    var isBusy by remember { mutableStateOf(false) }
    var checkingAuto by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showTroubleHint by remember { mutableStateOf(false) }
    var showHintPanel by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = { checkingAuto = false },
            scope = scope
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // Real transparent original art, rendered separately from the UI background.
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val art = minOf(maxWidth * 0.70f, maxHeight * 0.36f, 280.dp)
            val small = art * 0.32f
            Box(Modifier.fillMaxSize()) {
                Layer4Object(Layer4Asset.LOGO, Modifier.align(Alignment.Center).offset(y = -(maxHeight * 0.10f)),
                    art, null, Layer4Playback.LOOP)
                Layer4Object(Layer4Asset.DROP, Modifier.align(Alignment.Center).offset(x = -(art * 0.43f), y = -(maxHeight * 0.22f)),
                    small, null, Layer4Playback.IDLE)
                Layer4Object(Layer4Asset.LINK, Modifier.align(Alignment.Center).offset(x = art * 0.43f, y = maxHeight * 0.01f),
                    small, null, Layer4Playback.IDLE)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 20.dp)
                .widthIn(max = 520.dp)
                .align(Alignment.Center),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Brand Mark
            LayerWordmark(
                markSize = 34.dp,
                fontSize = 32.sp,
                textColor = BrandWhite
            )

            // Bottom Minimal Auth Stack
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "Leave something everywhere.",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        color = BrandWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 30.sp,
                        lineHeight = 36.sp
                    )
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.auth_subhead),
                    style = MaterialTheme.typography.bodyMedium.copy(color = DarkTextSecondary)
                )

                Spacer(Modifier.height(24.dp))

                AnimatedVisibility(visible = errorMessage != null) {
                    Column(modifier = Modifier.padding(bottom = 12.dp)) {
                        Text(
                            text = errorMessage.orEmpty(),
                            style = MaterialTheme.typography.bodySmall.copy(color = SemanticErrorDark)
                        )
                        if (showTroubleHint) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (showHintPanel) "閉じる" else "ログインできない場合",
                                style = MaterialTheme.typography.labelMedium.copy(color = BrandWhite),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { showHintPanel = !showHintPanel }
                                    .padding(vertical = 4.dp)
                            )
                            AnimatedVisibility(visible = showHintPanel) {
                                Text(
                                    text = "Google Play開発者サービスの更新、端末のGoogleアカウント追加、およびFirebase ConsoleへのSHA-1 / SHA-256登録を確認してください。",
                                    style = MaterialTheme.typography.labelSmall.copy(color = DarkTextSecondary),
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }
                }

                // Official Google-branded Sign-In Button
                Surface(
                    onClick = {
                        if (isBusy) return@Surface
                        errorMessage = null
                        showTroubleHint = false
                        isBusy = true
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = {
                                isBusy = false
                                onAuthSuccess()
                            },
                            onAuthError = { msg, suggestHint ->
                                isBusy = false
                                errorMessage = msg
                                showTroubleHint = suggestHint
                            },
                            onAuthCancelled = { hint ->
                                isBusy = false
                                if (hint != null) {
                                    errorMessage = hint
                                    showTroubleHint = true
                                }
                            },
                            scope = scope
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = BrandWhite,
                    contentColor = BrandInk,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("google_sign_in_button")
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (isBusy || checkingAuto) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = BrandInk,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = "接続中...",
                                style = MaterialTheme.typography.labelLarge.copy(color = BrandInk, fontSize = 15.sp)
                            )
                        } else {
                            GoogleBrandLogo(size = 20.dp)
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = "Googleでログイン",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = BrandInk,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp
                                )
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Text(
                    text = "続行することで利用規約およびプライバシーポリシーに同意したものとみなされます。",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = DarkTextSecondary,
                        textAlign = TextAlign.Center
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
