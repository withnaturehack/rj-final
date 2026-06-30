package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import com.example.ui.theme.DensityMode
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.em
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.Caveat
import com.example.ui.theme.CormorantGaramond
import com.example.ui.theme.EbGaramond
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalDensitySpecs
import androidx.compose.ui.zIndex
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import com.example.data.UserProfile
import com.example.data.MatchInfo
import com.example.data.AppNotification
import com.example.data.ChatMessage
import kotlin.random.Random
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.ui.draw.alpha

@Composable
fun AppNavigationRoot(viewModel: MainViewModel) {
    val myProfile by viewModel.myProfile.collectAsState()
    val isProfileLoaded by viewModel.isProfileLoaded.collectAsState()
    val isConnecting by viewModel.isConnecting.collectAsState()
    val toastMsg by viewModel.toastMessage.collectAsState()
    val toastSuccess by viewModel.toastIsSuccess.collectAsState()
    val showCelebration by viewModel.showCelebration.collectAsState()
    val splashMessage by viewModel.splashMessage.collectAsState()
    val showGoogleChooser by viewModel.showGoogleChooser.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        if (!isProfileLoaded) {
            // Elegant Medieval Verona Loading Screen
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .paperNoise(0.04f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    WaxSeal(size = 80.dp, pulsing = true)
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = splashMessage,
                        fontFamily = EbGaramond,
                        fontSize = 16.sp,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                    )
                }
            }
        } else {
            val phase = myProfile?.phase ?: "WELCOME"

            val phaseOrder = listOf(
                "WELCOME", "REFERRAL", "PROFILE", "PENDING_APPROVAL",
                "APPROVED", "QUESTIONNAIRE_DONE", "WAITING", "LETTER_READY", "COMPLETE", "REJECTED"
            )

            androidx.compose.animation.AnimatedContent(
                targetState = phase,
                transitionSpec = {
                    val initialIdx = phaseOrder.indexOf(initialState).takeIf { it >= 0 } ?: 0
                    val targetIdx = phaseOrder.indexOf(targetState).takeIf { it >= 0 } ?: 0
                    val isForward = targetIdx >= initialIdx
                    if (isForward) {
                        androidx.compose.animation.ContentTransform(
                            targetContentEnter = androidx.compose.animation.slideInHorizontally(animationSpec = androidx.compose.animation.core.tween(300, easing = androidx.compose.animation.core.EaseOut)) { it } + androidx.compose.animation.fadeIn(animationSpec = androidx.compose.animation.core.tween(300)),
                            initialContentExit = androidx.compose.animation.slideOutHorizontally(animationSpec = androidx.compose.animation.core.tween(300, easing = androidx.compose.animation.core.EaseOut)) { -it } + androidx.compose.animation.fadeOut(animationSpec = androidx.compose.animation.core.tween(300))
                        )
                    } else {
                        androidx.compose.animation.ContentTransform(
                            targetContentEnter = androidx.compose.animation.slideInHorizontally(animationSpec = androidx.compose.animation.core.tween(300, easing = androidx.compose.animation.core.EaseOut)) { -it } + androidx.compose.animation.fadeIn(animationSpec = androidx.compose.animation.core.tween(300)),
                            initialContentExit = androidx.compose.animation.slideOutHorizontally(animationSpec = androidx.compose.animation.core.tween(300, easing = androidx.compose.animation.core.EaseOut)) { it } + androidx.compose.animation.fadeOut(animationSpec = androidx.compose.animation.core.tween(300))
                        )
                    }
                },
                label = "PhaseTransition"
            ) { targetPhase ->
                when (targetPhase) {
                    "WELCOME" -> WelcomeScreen(viewModel)
                    "REFERRAL" -> ReferralScreen(viewModel)
                    "PROFILE" -> ProfileSetupScreen(viewModel)
                    "PENDING_APPROVAL" -> PendingApprovalScreen(viewModel)
                    "APPROVED" -> InterviewScreen(viewModel)
                    "QUESTIONNAIRE_DONE" -> ArchetypeRevealScreen(viewModel)
                    "WAITING" -> WaitingForMatchScreen(viewModel)
                    "LETTER_READY" -> EnvelopeArrivalScreen(viewModel)
                    "COMPLETE" -> MainAppLayout(viewModel)
                    "REJECTED" -> RejectedScreen(viewModel)
                    else -> WelcomeScreen(viewModel)
                }
            }
        }

        // Global sliding toast banner
        AnimatedVisibility(
            visible = toastMsg != null,
            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .zIndex(99f)
                .padding(top = 24.dp, start = 16.dp, end = 16.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (toastSuccess) Color(0xFF2E4A12) else Color(0xFF8B2E2E)
                ),
                elevation = CardDefaults.cardElevation(8.dp),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.clickable { viewModel.dismissToast() }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (toastSuccess) Icons.Default.Check else Icons.Default.Close,
                        contentDescription = null,
                        tint = Color(0xFFFAF5EB),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = toastMsg ?: "",
                        color = Color(0xFFFAF5EB),
                        fontFamily = EbGaramond,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Match Celebration Full-screen Overlay
        AnimatedVisibility(
            visible = showCelebration,
            enter = fadeIn(animationSpec = androidx.compose.animation.core.tween(400)),
            exit = fadeOut(animationSpec = androidx.compose.animation.core.tween(400)),
            modifier = Modifier.zIndex(100f)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF181510)) // Ink-on-night backdrop
                    .paperNoise(0.06f),
                contentAlignment = Alignment.Center
            ) {
                // Glittering Starlit Sky Background
                val infiniteTransition = rememberInfiniteTransition(label = "Stars")
                val starAlpha1 by infiniteTransition.animateFloat(
                    initialValue = 0.2f, targetValue = 1.0f,
                    animationSpec = infiniteRepeatable(tween(1000, easing = androidx.compose.animation.core.EaseInOut), RepeatMode.Reverse),
                    label = "Star1"
                )
                val starAlpha2 by infiniteTransition.animateFloat(
                    initialValue = 1.0f, targetValue = 0.3f,
                    animationSpec = infiniteRepeatable(tween(1400, easing = androidx.compose.animation.core.EaseInOut), RepeatMode.Reverse),
                    label = "Star2"
                )

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    drawCircle(Color(0xFFD4B98A).copy(alpha = starAlpha1), radius = 8f, center = androidx.compose.ui.geometry.Offset(w * 0.15f, h * 0.2f))
                    drawCircle(Color(0xFFD4B98A).copy(alpha = starAlpha2), radius = 5f, center = androidx.compose.ui.geometry.Offset(w * 0.85f, h * 0.15f))
                    drawCircle(Color(0xFFD4B98A).copy(alpha = starAlpha1), radius = 10f, center = androidx.compose.ui.geometry.Offset(w * 0.3f, h * 0.75f))
                    drawCircle(Color(0xFFD4B98A).copy(alpha = starAlpha2), radius = 6f, center = androidx.compose.ui.geometry.Offset(w * 0.75f, h * 0.8f))
                    drawCircle(Color(0xFFD4B98A).copy(alpha = starAlpha1), radius = 9f, center = androidx.compose.ui.geometry.Offset(w * 0.5f, h * 0.1f))
                    drawCircle(Color(0xFFD4B98A).copy(alpha = starAlpha2), radius = 5f, center = androidx.compose.ui.geometry.Offset(w * 0.2f, h * 0.6f))
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    WaxSeal(
                        size = 120.dp,
                        pulsing = true,
                        text = "R&J"
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    Text(
                        text = "Mutual Devotion Confirmed",
                        fontFamily = CormorantGaramond,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFD4B98A), // Gold
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Your unhurried letters have aligned with destiny.\nThy correspondence scroll is now sealed forever.",
                        fontFamily = EbGaramond,
                        fontSize = 15.sp,
                        color = Color(0xFFC8BAA0),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 32.dp)
                    )
                }
            }
        }

        // Global Connecting/Syncing Indicator
        if (isConnecting) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.25f))
                    .zIndex(98f),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(8.dp),
                    modifier = Modifier.padding(24.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Syncing with live parchment...",
                            fontFamily = CormorantGaramond,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        if (showGoogleChooser) {
            GoogleChooserDialog(
                onDismiss = { viewModel.setGoogleChooserVisible(false) },
                onAccountSelected = { email -> viewModel.selectGoogleAccount(email) }
            )
        }
    }
}

// --- WELCOME SCREEN ---
@Composable
fun WelcomeScreen(viewModel: MainViewModel) {
    var isRegistering by remember { mutableStateOf(false) }
    val specs = LocalDensitySpecs.current
    val email by viewModel.emailInput.collectAsState()
    val password by viewModel.passwordInput.collectAsState()
    val confirmPassword by viewModel.passwordConfirmInput.collectAsState()
    val error by viewModel.formError.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .paperNoise(0.04f)
            .padding(specs.padding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Column(
            modifier = Modifier.widthIn(max = 480.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Verona Balcony Hero Illustration
            Card(
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .padding(bottom = 20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Image(
                    painter = painterResource(id = com.example.R.drawable.img_verona_balcony_1782813690913),
                    contentDescription = "Verona Balcony Illustration",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            // Animated Seal Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Card(
                    shape = CircleShape,
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFFAE8A4A)),
                    modifier = Modifier.size(64.dp),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Image(
                        painter = painterResource(id = com.example.R.drawable.img_app_icon_1782813705052),
                        contentDescription = "R&J Logo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                WaxSeal(
                    size = 64.dp,
                    pulsing = true
                )
            }

            Text(
                text = "Romeo & Juliet",
                fontFamily = CormorantGaramond,
                fontSize = specs.heroTextSize,
                lineHeight = 1.15.em,
                fontWeight = FontWeight.Bold,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )

            Text(
                text = "An unhurried sanctuary for kindred souls.",
                fontFamily = EbGaramond,
                fontSize = 15.sp,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            OrnamentDivider(modifier = Modifier.padding(bottom = 24.dp))

            if (!isRegistering) {
                // SIGN IN
                Text(
                    text = "Sign in to your letters",
                    fontFamily = CormorantGaramond,
                    fontSize = specs.headlineTextSize,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { viewModel.emailInput.value = it },
                    label = { Text("Email Address", fontFamily = CormorantGaramond) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .testTag("email_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.secondary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { viewModel.passwordInput.value = it },
                    label = { Text("Secret Password", fontFamily = CormorantGaramond) },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .testTag("password_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.secondary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )

                if (error != null) {
                    Text(
                        text = error ?: "",
                        color = MaterialTheme.colorScheme.error,
                        fontFamily = EbGaramond,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }

                PrimaryButton(
                    text = "Sign In",
                    onClick = { viewModel.signInWithEmail() },
                    modifier = Modifier.testTag("signin_button")
                )

                Spacer(modifier = Modifier.height(12.dp))

                SecondaryButton(
                    text = "Continue with Google",
                    onClick = { viewModel.simulateGoogleSignIn() }
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "First time at the gates? ",
                        fontFamily = EbGaramond,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )
                    TextLink(
                        text = "Request Entry",
                        onClick = {
                            isRegistering = true
                            viewModel.formError.value = null
                        }
                    )
                }
            } else {
                // REGISTER
                Text(
                    text = "Apply for an Invitation",
                    fontFamily = CormorantGaramond,
                    fontSize = specs.headlineTextSize,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { viewModel.emailInput.value = it },
                    label = { Text("Email Address", fontFamily = CormorantGaramond) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.secondary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { viewModel.passwordInput.value = it },
                    label = { Text("Secret Password (min 8 chars)", fontFamily = CormorantGaramond) },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.secondary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )

                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { viewModel.passwordConfirmInput.value = it },
                    label = { Text("Confirm Secret Password", fontFamily = CormorantGaramond) },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.secondary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )

                if (error != null) {
                    Text(
                        text = error ?: "",
                        color = MaterialTheme.colorScheme.error,
                        fontFamily = EbGaramond,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }

                PrimaryButton(
                    text = "Create Account",
                    onClick = { viewModel.registerWithEmail() }
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Already have an invitation? ",
                        fontFamily = EbGaramond,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )
                    TextLink(
                        text = "Sign In",
                        onClick = {
                            isRegistering = false
                            viewModel.formError.value = null
                        }
                    )
                }
            }
        }
    }
}

// --- REFERRAL CODE ENTRY ---
@Composable
fun ReferralScreen(viewModel: MainViewModel) {
    val specs = LocalDensitySpecs.current
    val referralCode by viewModel.referralInput.collectAsState()
    val error by viewModel.formError.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .paperNoise(0.04f)
            .padding(specs.padding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Column(
            modifier = Modifier.widthIn(max = 440.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            WaxSeal(size = 72.dp, pulsing = false, modifier = Modifier.padding(bottom = 16.dp))

            Text(
                text = "Enter Referral Invitation",
                fontFamily = CormorantGaramond,
                fontSize = specs.headlineTextSize,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Romeo & Juliet is an invite-only parchment. To enter, please present your family seal or a validation referral token.",
                fontFamily = EbGaramond,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            OutlinedTextField(
                value = referralCode,
                onValueChange = { viewModel.referralInput.value = it },
                label = { Text("Invitation / Referral Code", fontFamily = CormorantGaramond) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .testTag("referral_input"),
                placeholder = { Text("e.g. MONTAGUE, VERONA, or REJECT", fontSize = 13.sp) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.secondary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )

            if (error != null) {
                Text(
                    text = error ?: "",
                    color = MaterialTheme.colorScheme.error,
                    fontFamily = EbGaramond,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }

            PrimaryButton(
                text = "Present Seal",
                onClick = { viewModel.submitReferralCode() },
                modifier = Modifier.testTag("submit_referral")
            )

            Spacer(modifier = Modifier.height(24.dp))
            TextLink(text = "Rejoin Waitlist", onClick = { viewModel.resetProfileData() })
        }
    }
}

// --- PROFILE SETUP SCREEN ---
@Composable
fun ProfileSetupScreen(viewModel: MainViewModel) {
    val specs = LocalDensitySpecs.current
    val nickname by viewModel.nameInput.collectAsState()
    val handle by viewModel.handleInput.collectAsState()
    val error by viewModel.formError.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .paperNoise(0.04f)
            .padding(specs.padding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        item {
            Column(
                modifier = Modifier.widthIn(max = 460.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Craft Your Profile",
                    fontFamily = CormorantGaramond,
                    fontSize = specs.heroTextSize,
                    lineHeight = 1.15.em,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Text(
                    text = "How shall the courier address your correspondence?",
                    fontFamily = EbGaramond,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 24.dp)
                )

                // 3 Mock Photo slots as requested
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    for (i in 1..3) {
                        Box(
                            modifier = Modifier
                                .size(90.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "Upload slot",
                                    tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Photo $i",
                                    fontFamily = JetBrainsMono,
                                    fontSize = 8.sp,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = nickname,
                    onValueChange = { viewModel.nameInput.value = it },
                    label = { Text("Your First Name or Nickname", fontFamily = CormorantGaramond) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .testTag("name_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.secondary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )

                OutlinedTextField(
                    value = handle,
                    onValueChange = { viewModel.handleInput.value = it },
                    label = { Text("Social/Messenger Handle", fontFamily = CormorantGaramond) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .testTag("handle_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.secondary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )

                if (error != null) {
                    Text(
                        text = error ?: "",
                        color = MaterialTheme.colorScheme.error,
                        fontFamily = EbGaramond,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }

                PrimaryButton(
                    text = "Deliver Details",
                    onClick = { viewModel.submitProfileSetup() },
                    modifier = Modifier.testTag("submit_profile")
                )
            }
        }
    }
}

// --- PENDING APPROVAL SCREEN ---
@Composable
fun PendingApprovalScreen(viewModel: MainViewModel) {
    val specs = LocalDensitySpecs.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .paperNoise(0.04f)
            .padding(specs.padding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Column(
            modifier = Modifier.widthIn(max = 420.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            WaxSeal(size = 110.dp, pulsing = true, modifier = Modifier.padding(bottom = 24.dp))

            Text(
                text = "Your Letter Has Been Sent",
                fontFamily = CormorantGaramond,
                fontSize = specs.headlineTextSize,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Our courier is riding to Verona's high council. Your invitation request is being carefully read by the admin.",
                fontFamily = EbGaramond,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            // Live status indicators
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Awaiting Council Signoff...",
                    fontFamily = JetBrainsMono,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            Spacer(modifier = Modifier.height(48.dp))
            // Quick preview simulation skip button
            TextLink(text = "Simulate Instant Approval", onClick = { viewModel.forceSetPhase("APPROVED") })
        }
    }
}

// --- VOICE & CHAT INTERVIEW SCREEN ---
@Composable
fun InterviewScreen(viewModel: MainViewModel) {
    val specs = LocalDensitySpecs.current
    val currentQuestionIdx by viewModel.currentInterviewerQuestionIndex.collectAsState()
    val isRecording by viewModel.isRecordingVoice.collectAsState()
    val textInput = remember { mutableStateOf("") }

    val currentPair = viewModel.questions[currentQuestionIdx]
    val questionText = currentPair.first
    val options = currentPair.second

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .paperNoise(0.04f)
            .padding(specs.padding)
    ) {
        // Upper Progress
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MonoLabel(text = "INTERVIEW WITH JULIET")
                Text(
                    text = "${currentQuestionIdx + 1} of ${viewModel.questions.size}",
                    fontFamily = JetBrainsMono,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Smooth linear progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            ) {
                val progress = (currentQuestionIdx + 1).toFloat() / viewModel.questions.size
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                )
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 500.dp)
                .align(Alignment.CenterHorizontally),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Chat Bubble - Juliet Asking
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(2.dp),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.padding(bottom = 32.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Juliet says:",
                        fontFamily = JetBrainsMono,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    Text(
                        text = questionText,
                        fontFamily = CormorantGaramond,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium,
                        fontStyle = FontStyle.Italic,
                        lineHeight = 26.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // User Answer Section
            if (options.size > 1) {
                // Choice Pills
                Text(
                    text = "Select your heart's answer:",
                    fontFamily = EbGaramond,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                options.forEach { option ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .clickable {
                                viewModel.submitInterviewAnswer(option)
                            },
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Pill icon",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = option,
                                fontFamily = EbGaramond,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            } else {
                // Free Text Input + simulated push-to-talk microphone
                OutlinedTextField(
                    value = textInput.value,
                    onValueChange = { textInput.value = it },
                    label = { Text("Write your response...", fontFamily = CormorantGaramond) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .testTag("free_text_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.secondary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Push to Talk Button
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(
                                if (isRecording) MaterialTheme.colorScheme.error.copy(alpha = 0.2f)
                                else MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                            )
                            .clickable {
                                viewModel.isRecordingVoice.value = !isRecording
                                if (!isRecording) {
                                    // Start simulation
                                    textInput.value = "A gentle breeze and quiet reading, together with someone who understands."
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(24.dp)) {
                            drawCircle(
                                color = if (isRecording) Color.Red else Color.Gray,
                                radius = size.minDimension / if (isRecording) 3.5f else 2.5f
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    PrimaryButton(
                        text = "Submit Answer",
                        onClick = {
                            val ans = textInput.value.trim()
                            if (ans.isNotEmpty()) {
                                viewModel.submitInterviewAnswer(ans)
                                textInput.value = ""
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("submit_answer")
                    )
                }

                if (isRecording) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Juliet is listening... Speak your heart.",
                        fontFamily = JetBrainsMono,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

// --- ARCHETYPE REVEAL SCREEN ---
@Composable
fun ArchetypeRevealScreen(viewModel: MainViewModel) {
    val specs = LocalDensitySpecs.current
    val myProfile by viewModel.myProfile.collectAsState()
    val archetype = myProfile?.archetype ?: "The Romantic Idealist"

    // Find archetype details
    val info = ARCHETYPES.find { it.name == archetype } ?: ARCHETYPES[5]

    var showCard by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(400)
        showCard = true
    }

    val cardScale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (showCard) 1f else 0.85f,
        animationSpec = androidx.compose.animation.core.spring(
            dampingRatio = androidx.compose.animation.core.Spring.DampingRatioMediumBouncy,
            stiffness = androidx.compose.animation.core.Spring.StiffnessLow
        ),
        label = "ArchetypeCardScale"
    )
    val cardAlpha by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (showCard) 1f else 0f,
        animationSpec = androidx.compose.animation.core.tween(400),
        label = "ArchetypeCardAlpha"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .paperNoise(0.04f)
            .padding(specs.padding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Column(
            modifier = Modifier.widthIn(max = 480.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MonoLabel(text = "ARCHETYPE UNVEILING", color = MaterialTheme.colorScheme.secondary)

            Spacer(modifier = Modifier.height(16.dp))

            // Postmark Stamp Accent
            PostmarkStamp(archetype = archetype, rotation = -5f)

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        scaleX = cardScale
                        scaleY = cardScale
                        alpha = cardAlpha
                    }
                    .padding(bottom = 24.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = info.name,
                        fontFamily = CormorantGaramond,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Text(
                        text = "Traits: ${info.traits}",
                        fontFamily = JetBrainsMono,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), modifier = Modifier.padding(bottom = 12.dp))

                    Text(
                        text = info.description,
                        fontFamily = EbGaramond,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    Text(
                        text = "Core Desire: ${info.desire}",
                        fontFamily = EbGaramond,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = info.lightAndShadow,
                        fontFamily = EbGaramond,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Harmonizes with: ${info.harmonizesWith}",
                        fontFamily = JetBrainsMono,
                        fontSize = 9.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            PrimaryButton(
                text = "Enter the Waitlist",
                onClick = { viewModel.revealArchetypeCompleted() }
            )
        }
    }
}

// --- WAITING FOR MATCH SCREEN ---
@Composable
fun WaitingForMatchScreen(viewModel: MainViewModel) {
    val specs = LocalDensitySpecs.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .paperNoise(0.04f)
            .padding(specs.padding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Column(
            modifier = Modifier.widthIn(max = 440.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            WaxSeal(size = 96.dp, pulsing = true, modifier = Modifier.padding(bottom = 24.dp))

            Text(
                text = "Romeo is reading your letter...",
                fontFamily = CormorantGaramond,
                fontSize = specs.headlineTextSize,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Verona's courier channels are actively looking for matches matching your archetype. You will receive a notification the moment your match responds.",
                fontFamily = EbGaramond,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Matching engine humming...",
                    fontFamily = JetBrainsMono,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(48.dp))
            // Skip match simulation
            TextLink(text = "Force Simulate Match Found", onClick = { viewModel.forceSetPhase("LETTER_READY") })
        }
    }
}

// --- ENVELOPE ARRIVAL & DECISION ---
@Composable
fun EnvelopeArrivalScreen(viewModel: MainViewModel) {
    val specs = LocalDensitySpecs.current
    var isOpened by remember { mutableStateOf(false) }
    val myProfile by viewModel.myProfile.collectAsState()
    val matchRecord by viewModel.matches.collectAsState()
    val currentMatch = matchRecord.firstOrNull()

    var responseNote by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .paperNoise(0.04f)
            .padding(specs.padding)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 500.dp)
                .align(Alignment.CenterHorizontally),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (!isOpened) {
                Text(
                    text = "A Sealed Letter Arrived",
                    fontFamily = CormorantGaramond,
                    fontSize = specs.heroTextSize,
                    lineHeight = 1.15.em,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Text(
                    text = "Tap the seal to crack it open and read.",
                    fontFamily = EbGaramond,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 32.dp)
                )

                EnvelopeOpeningAnimation(
                    onAnimationComplete = { isOpened = true },
                    letterText = currentMatch?.letterText ?: "Poetic greetings...",
                    nickname = myProfile?.nickname ?: "Kindred Spirit"
                )
            } else {
                // Read Letter & Match Profile Setup
                Text(
                    text = "The Romeo Match",
                    fontFamily = CormorantGaramond,
                    fontSize = specs.headlineTextSize,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // Parchment Paper Letter Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFAF5EB)),
                    elevation = CardDefaults.cardElevation(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 20.dp),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Column(modifier = Modifier.padding(24.dp).paperNoise(0.05f)) {
                        Text(
                            text = "A Handwritten Epistle",
                            fontFamily = JetBrainsMono,
                            fontSize = 9.sp,
                            color = Color(0xFFAE8A4A),
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        Text(
                            text = currentMatch?.letterText ?: "Poetic words...",
                            fontFamily = EbGaramond,
                            fontSize = 15.sp,
                            lineHeight = 22.sp,
                            color = Color(0xFF2A2518),
                            fontStyle = FontStyle.Italic
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Your prospective match: ${currentMatch?.userBName ?: "Lord Montague"}",
                            fontFamily = CormorantGaramond,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2A2518)
                        )
                        Text(
                            text = "Archetype: ${currentMatch?.userBArchetype ?: "The Grounded Builder"}",
                            fontFamily = JetBrainsMono,
                            fontSize = 10.sp,
                            color = Color(0xFF52493A)
                        )
                    }
                }

                // Decision Form
                OutlinedTextField(
                    value = responseNote,
                    onValueChange = { responseNote = it },
                    label = { Text("Write your unhurried response note...", fontFamily = CormorantGaramond) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.secondary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { viewModel.respondToMatch(false, responseNote) },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Decline", fontFamily = CormorantGaramond, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { viewModel.respondToMatch(true, responseNote) },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("Accept Match", fontFamily = CormorantGaramond, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// --- MAIN PORTAL SCREEN (Home, Journal, Settings) ---
@Composable
fun MainAppLayout(viewModel: MainViewModel) {
    var selectedTab by remember { mutableStateOf(0) }
    
    // Internal Stack Overlay Navigation States
    var currentHomeOverlay by remember { mutableStateOf<String?>(null) } // "NOTIFICATIONS"
    var currentChatsOverlay by remember { mutableStateOf<String?>(null) } // "CHAT_DETAIL", "BLOCK_REPORT"
    var currentProfileOverlay by remember { mutableStateOf<String?>(null) } // "EDIT_PHOTOS"
    var currentSettingsOverlay by remember { mutableStateOf<String?>(null) } // "SUPPORT", "ABOUT", "DELETE_ACCOUNT"

    val notifications by viewModel.notifications.collectAsState()
    val unreadNotifs = notifications.any { !it.read }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0 && currentHomeOverlay == null,
                    onClick = { 
                        selectedTab = 0
                        currentHomeOverlay = null 
                    },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Stoop", fontFamily = JetBrainsMono, fontSize = 9.sp) }
                )
                NavigationBarItem(
                    selected = selectedTab == 1 && currentChatsOverlay == null,
                    onClick = { 
                        selectedTab = 1
                        currentChatsOverlay = null 
                    },
                    icon = { 
                        Box {
                            Icon(Icons.Default.Home, contentDescription = "Chats") // We will use Home as base fallback for chats
                            val matchesRecord by viewModel.matches.collectAsState()
                            val unreadChats = matchesRecord.any { it.unreadCount > 0 }
                            if (unreadChats) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(Color(0xFFAE8A4A), CircleShape)
                                        .align(Alignment.TopEnd)
                                )
                            }
                        }
                    },
                    label = { Text("Chats", fontFamily = JetBrainsMono, fontSize = 9.sp) }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Journal") },
                    label = { Text("Journal", fontFamily = JetBrainsMono, fontSize = 9.sp) }
                )
                NavigationBarItem(
                    selected = selectedTab == 3 && currentProfileOverlay == null,
                    onClick = { 
                        selectedTab = 3
                        currentProfileOverlay = null 
                    },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                    label = { Text("Profile", fontFamily = JetBrainsMono, fontSize = 9.sp) }
                )
                NavigationBarItem(
                    selected = selectedTab == 4 && currentSettingsOverlay == null,
                    onClick = { 
                        selectedTab = 4
                        currentSettingsOverlay = null 
                    },
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                    label = { Text("Settings", fontFamily = JetBrainsMono, fontSize = 9.sp) }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> {
                    if (currentHomeOverlay == "NOTIFICATIONS") {
                        NotificationsCenterScreen(viewModel, onBack = { currentHomeOverlay = null })
                    } else if (currentHomeOverlay == "VOICE_SANCTUARY") {
                        JulietVoiceSanctuaryScreen(viewModel, onBack = { currentHomeOverlay = null })
                    } else {
                        HomeScreen(
                            viewModel = viewModel,
                            onOpenNotifications = { currentHomeOverlay = "NOTIFICATIONS" },
                            onGoToChats = { selectedTab = 1 },
                            onEnterVoiceSanctuary = { currentHomeOverlay = "VOICE_SANCTUARY" }
                        )
                    }
                }
                1 -> {
                    if (currentChatsOverlay == "CHAT_DETAIL") {
                        val matchesRecord by viewModel.matches.collectAsState()
                        val activeMatch = matchesRecord.firstOrNull()
                        if (activeMatch != null) {
                            ChatDetailScreen(
                                viewModel = viewModel,
                                match = activeMatch,
                                onBack = { currentChatsOverlay = null },
                                onBlockReport = { currentChatsOverlay = "BLOCK_REPORT" }
                            )
                        } else {
                            currentChatsOverlay = null
                        }
                    } else if (currentChatsOverlay == "BLOCK_REPORT") {
                        val matchesRecord by viewModel.matches.collectAsState()
                        val activeMatch = matchesRecord.firstOrNull()
                        if (activeMatch != null) {
                            BlockOrReportScreen(
                                viewModel = viewModel,
                                matchId = activeMatch.matchId,
                                onBack = { currentChatsOverlay = null }
                            )
                        } else {
                            currentChatsOverlay = null
                        }
                    } else {
                        ChatsTabScreen(
                            viewModel = viewModel,
                            onOpenChat = { currentChatsOverlay = "CHAT_DETAIL" }
                        )
                    }
                }
                2 -> JournalScreen(viewModel)
                3 -> {
                    if (currentProfileOverlay == "EDIT_PHOTOS") {
                        EditProfilePhotosScreen(viewModel, onBack = { currentProfileOverlay = null })
                    } else {
                        ProfileTabScreen(
                            viewModel = viewModel,
                            onEditPhotos = { currentProfileOverlay = "EDIT_PHOTOS" }
                        )
                    }
                }
                4 -> {
                    when (currentSettingsOverlay) {
                        "SUPPORT" -> HelpAndSupportScreen(viewModel, onBack = { currentSettingsOverlay = null })
                        "ABOUT" -> AboutAndStoryScreen(onBack = { currentSettingsOverlay = null })
                        "DELETE_ACCOUNT" -> DeleteAccountConfirmationScreen(viewModel, onBack = { currentSettingsOverlay = null })
                        else -> SettingsTabScreen(
                            viewModel = viewModel,
                            onNavigate = { screen -> currentSettingsOverlay = screen }
                        )
                    }
                }
            }
        }
    }
}

// --- THE HOME SCREEN (STOOP) ---
@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    onOpenNotifications: () -> Unit,
    onGoToChats: () -> Unit,
    onEnterVoiceSanctuary: () -> Unit
) {
    val specs = LocalDensitySpecs.current
    val myProfile by viewModel.myProfile.collectAsState()
    val matchesRecord by viewModel.matches.collectAsState()
    val activeMatch = matchesRecord.firstOrNull()
    val notifications by viewModel.notifications.collectAsState()
    val unreadNotifs = notifications.any { !it.read }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .paperNoise(0.04f)
            .padding(specs.padding)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Card(
                    shape = CircleShape,
                    modifier = Modifier.size(40.dp),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFFAE8A4A))
                ) {
                    Image(
                        painter = painterResource(id = com.example.R.drawable.img_app_icon_1782813705052),
                        contentDescription = "R&J Mini Logo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Welcome, ${myProfile?.nickname ?: "Kindred Spirit"}",
                        fontFamily = CormorantGaramond,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(top = 1.dp)
                    ) {
                        val infiniteTransition = rememberInfiniteTransition(label = "SyncPulsing")
                        val dotAlpha by infiniteTransition.animateFloat(
                            initialValue = 0.4f,
                            targetValue = 1.0f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(1200, easing = androidx.compose.animation.core.EaseInOut),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "DotAlpha"
                        )
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .alpha(dotAlpha)
                                .background(Color(0xFF2E7D32), CircleShape)
                        )
                        Text(
                            text = "Verona Archives Live Synced",
                            fontFamily = JetBrainsMono,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                        )
                    }
                }
            }

            IconButton(onClick = onOpenNotifications) {
                Box {
                    Icon(
                        imageVector = Icons.Default.Home,
                        contentDescription = "Notifications",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    if (unreadNotifs) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(Color(0xFF8B2E2E), CircleShape)
                                .border(1.5.dp, MaterialTheme.colorScheme.background, CircleShape)
                                .align(Alignment.TopEnd)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Verona Balcony Card
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = com.example.R.drawable.img_verona_balcony_1782813690913),
                            contentDescription = "Verona Balcony Illustration",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f))
                                    )
                                )
                        )
                        Text(
                            text = "Starlit Verona",
                            fontFamily = CormorantGaramond,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp)
                        )
                    }
                }
            }

            // Matching status or dynamic correspondence banner
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (activeMatch != null) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                        else MaterialTheme.colorScheme.surfaceVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = if (activeMatch != null) "A Celestial Correspondence is Active" else "Awaiting the Alignment of Stars",
                            fontFamily = CormorantGaramond,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (activeMatch != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (activeMatch != null) "Thy starlit letters with ${activeMatch.userBName} are active. Open thy correspondence scroll to reply."
                            else "Thy profile is approved and registered with the High Council. We are currently searching the city's courier channels for thy matched stars.",
                            fontFamily = EbGaramond,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )
                        if (activeMatch != null) {
                            Spacer(modifier = Modifier.height(12.dp))
                            PrimaryButton(
                                text = "Open Correspondence Scroll",
                                onClick = onGoToChats
                            )
                        }
                    }
                }
            }

            // Juliet's Voice Sanctuary Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("juliet_voice_card"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MicIcon(
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = "Juliet's Live Balcony Sanctuary",
                                fontFamily = CormorantGaramond,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Whisper thy thoughts aloud or ask Juliet for poetic advice. She listens and replies in real-time like a celestial spirit.",
                            fontFamily = EbGaramond,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        PrimaryButton(
                            text = "Enter Balcony Sanctuary",
                            onClick = { onEnterVoiceSanctuary() },
                            modifier = Modifier.testTag("enter_voice_sanctuary_button")
                        )
                    }
                }
            }

            // Unhurried Matchmaker Guides
            item {
                Text(
                    text = "Unhurried Correspondence Guides",
                    fontFamily = CormorantGaramond,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Let Letters Breathe",
                                fontFamily = CormorantGaramond,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Do not reply instantly. Sleep under the starlit canopy first.",
                                fontFamily = EbGaramond,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Speak in Deep Truth",
                                fontFamily = CormorantGaramond,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "The matching council values poetry and unhurried sincerity.",
                                fontFamily = EbGaramond,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }
        }
    }
}

// --- CHATS TAB SCREEN ---
@Composable
fun ChatsTabScreen(
    viewModel: MainViewModel,
    onOpenChat: () -> Unit
) {
    val specs = LocalDensitySpecs.current
    val matchesRecord by viewModel.matches.collectAsState()
    val activeMatch = matchesRecord.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .paperNoise(0.04f)
            .padding(specs.padding)
    ) {
        Text(
            text = "Your Correspondence Scrolls",
            fontFamily = CormorantGaramond,
            fontSize = specs.heroTextSize,
            lineHeight = 1.15.em,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 4.dp)
        )

        Text(
            text = "Unhurried, deliberate letters exchanged with thy kindred stars.",
            fontFamily = EbGaramond,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (activeMatch == null || activeMatch.status == "BLOCKED") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                    WaxSeal(size = 64.dp, pulsing = false)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Thy correspondence scroll is empty.",
                        fontFamily = CormorantGaramond,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Verona's courier system will bring thy match's wax-sealed envelope here as soon as they reply.",
                        fontFamily = EbGaramond,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { 
                        viewModel.markMessagesAsRead(activeMatch.matchId)
                        viewModel.loadMessagesForMatch(activeMatch.matchId)
                        onOpenChat() 
                    }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Card(
                        shape = CircleShape,
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFFAE8A4A)),
                        modifier = Modifier.size(52.dp)
                    ) {
                        Image(
                            painter = painterResource(id = com.example.R.drawable.img_app_icon_1782813705052),
                            contentDescription = "Partner Avatar",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = activeMatch.userBName,
                                fontFamily = CormorantGaramond,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            val timeText = if (activeMatch.lastMessageAt != null) {
                                val date = java.util.Date(activeMatch.lastMessageAt!!)
                                val sdf = java.text.SimpleDateFormat("h:mm a", java.util.Locale.getDefault())
                                sdf.format(date)
                            } else {
                                "Yesterday"
                            }
                            Text(
                                text = timeText,
                                fontFamily = JetBrainsMono,
                                fontSize = 9.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = activeMatch.lastMessage ?: "Open thy scroll to start writing.",
                            fontFamily = EbGaramond,
                            fontSize = 13.sp,
                            maxLines = 1,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }

                    if (activeMatch.unreadCount > 0) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .background(Color(0xFFAE8A4A), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = activeMatch.unreadCount.toString(),
                                color = Color.White,
                                fontFamily = JetBrainsMono,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

// --- CHAT DETAIL SCREEN ---
@Composable
fun ChatDetailScreen(
    viewModel: MainViewModel,
    match: MatchInfo,
    onBack: () -> Unit,
    onBlockReport: () -> Unit
) {
    val messages by viewModel.chatMessages.collectAsState()
    val isPartnerTyping by viewModel.isPartnerTyping.collectAsState()
    var chatTextInput by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    var showMenu by remember { mutableStateOf(false) }

    LaunchedEffect(messages.size, isPartnerTyping) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .paperNoise(0.04f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
                Card(
                    shape = CircleShape,
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFFAE8A4A)),
                    modifier = Modifier.size(36.dp)
                ) {
                    Image(
                        painter = painterResource(id = com.example.R.drawable.img_app_icon_1782813705052),
                        contentDescription = "Avatar",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = match.userBName,
                        fontFamily = CormorantGaramond,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Starlit Alignment",
                        fontFamily = JetBrainsMono,
                        fontSize = 8.sp,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            Box {
                IconButton(onClick = { showMenu = !showMenu }) {
                    Icon(Icons.Default.Settings, contentDescription = "More options", tint = Color.Gray)
                }
                androidx.compose.animation.AnimatedVisibility(
                    visible = showMenu,
                    enter = fadeIn() + slideInVertically(),
                    exit = fadeOut() + slideOutVertically(),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 40.dp)
                        .width(180.dp)
                        .zIndex(10f)
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(8.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        showMenu = false
                                        onBlockReport()
                                    }
                                    .padding(14.dp)
                            ) {
                                Text(
                                    text = "Block or Report User",
                                    fontFamily = EbGaramond,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            Divider()
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        showMenu = false
                                        viewModel.resetProfileData()
                                    }
                                    .padding(14.dp)
                            ) {
                                Text(
                                    text = "Dissolve Match",
                                    fontFamily = EbGaramond,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages) { msg ->
                val isMe = msg.senderId == match.userAId
                val bg = if (isMe) Color(0xFF2A2518) else Color(0xFFFAF5EB)
                val textCol = if (isMe) Color(0xFFFAF5EB) else Color(0xFF2A2518)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
                ) {
                    Column(horizontalAlignment = if (isMe) Alignment.End else Alignment.Start) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = bg),
                            shape = RoundedCornerShape(
                                topStart = 12.dp,
                                topEnd = 12.dp,
                                bottomStart = if (isMe) 12.dp else 0.dp,
                                bottomEnd = if (isMe) 0.dp else 12.dp
                            ),
                            modifier = Modifier.widthIn(max = 280.dp),
                            elevation = CardDefaults.cardElevation(1.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = msg.text,
                                    fontFamily = EbGaramond,
                                    fontSize = 14.sp,
                                    color = textCol
                                )
                            }
                        }
                        
                        if (isMe) {
                            Row(
                                modifier = Modifier.padding(top = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "delivered & read",
                                    fontFamily = JetBrainsMono,
                                    fontSize = 8.sp,
                                    color = Color(0xFFAE8A4A)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color(0xFFAE8A4A),
                                    modifier = Modifier.size(10.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (isPartnerTyping) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFAF5EB)),
                            shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomEnd = 12.dp),
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${match.userBName} is writing... ",
                                    fontFamily = EbGaramond,
                                    fontSize = 11.sp,
                                    color = Color(0xFF52493A)
                                )
                                TypingIndicator()
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = chatTextInput,
                onValueChange = { chatTextInput = it },
                placeholder = { Text("Speak with modern devotion...", fontSize = 13.sp, fontFamily = EbGaramond) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.secondary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                ),
                shape = RoundedCornerShape(24.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = {
                    if (chatTextInput.trim().isNotEmpty()) {
                        viewModel.sendChatMessage(chatTextInput)
                        chatTextInput = ""
                    }
                },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send Message",
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}

// --- NOTIFICATIONS CENTER SCREEN ---
@Composable
fun NotificationsCenterScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val specs = LocalDensitySpecs.current
    val notifications by viewModel.notifications.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .paperNoise(0.04f)
            .padding(specs.padding)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = "Epistles & Alerts",
                fontFamily = CormorantGaramond,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            TextLink(text = "Clear All", onClick = { viewModel.clearNotifications() })
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (notifications.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Thy scroll of alerts is currently unblemished.",
                    fontFamily = EbGaramond,
                    fontSize = 15.sp,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(notifications) { alert ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.markNotificationAsRead(alert.id)
                                alert.deepLinkPhase?.let { phase ->
                                    viewModel.forceSetPhase(phase)
                                }
                            }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = alert.title,
                                    fontFamily = CormorantGaramond,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (!alert.read) Color(0xFFAE8A4A) else MaterialTheme.colorScheme.onSurface
                                )
                                if (!alert.read) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .background(Color(0xFFAE8A4A), CircleShape)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = alert.body,
                                fontFamily = EbGaramond,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }
        }
    }
}

// --- EDIT PROFILE PHOTOS SCREEN ---
@Composable
fun EditProfilePhotosScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val specs = LocalDensitySpecs.current
    val myProfile by viewModel.myProfile.collectAsState()
    
    var slot1 by remember { mutableStateOf(myProfile?.photoUrl1 ?: "https://images.unsplash.com/photo-1544005313-94ddf0286df2") }
    var slot2 by remember { mutableStateOf(myProfile?.photoUrl2 ?: "https://images.unsplash.com/photo-1506794778202-cad84cf45f1d") }
    var slot3 by remember { mutableStateOf(myProfile?.photoUrl3 ?: "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .paperNoise(0.04f)
            .padding(specs.padding)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Reorder Photo Scrolls",
                fontFamily = CormorantGaramond,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Your portrait gallery represents thy presence. Drag and interchange thy portraits, or input custom links below.",
            fontFamily = EbGaramond,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        val portraitSlots = listOf(
            Triple("Primary Portrait Scroll", slot1) { value: String -> slot1 = value },
            Triple("Secondary Gaze Scroll", slot2) { value: String -> slot2 = value },
            Triple("Verona Balcony Glimpse", slot3) { value: String -> slot3 = value }
        )

        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            portraitSlots.forEachIndexed { idx, item ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Swap icon",
                            tint = Color(0xFFAE8A4A),
                            modifier = Modifier
                                .size(24.dp)
                                .clickable {
                                    val temp = slot1
                                    slot1 = slot2
                                    slot2 = slot3
                                    slot3 = temp
                                    viewModel.showToast("Portraits reordered successfully!")
                                }
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.first,
                                fontFamily = CormorantGaramond,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = item.second,
                                onValueChange = item.third,
                                label = { Text("Canvas URL", fontSize = 11.sp, fontFamily = JetBrainsMono) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                textStyle = TextStyle(fontSize = 11.sp, fontFamily = JetBrainsMono)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        PrimaryButton(
            text = "Seal Portrait Changes",
            onClick = {
                viewModel.updateProfilePhotos(slot1, slot2, slot3)
                onBack()
            }
        )
    }
}

// --- BLOCK / REPORT USER SCREEN ---
@Composable
fun BlockOrReportScreen(viewModel: MainViewModel, matchId: String, onBack: () -> Unit) {
    val specs = LocalDensitySpecs.current
    var selectedReason by remember { mutableStateOf("Unsolicited haste & pressure") }
    var detailText by remember { mutableStateOf("") }
    val reasons = listOf(
        "Unsolicited haste & pressure",
        "Inappropriate language or letters",
        "Pretentious or unoriginal poetry",
        "Suspicious courier profile (scam)",
        "Other conflict of stars"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .paperNoise(0.04f)
            .padding(specs.padding)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Report Correspondence",
                fontFamily = CormorantGaramond,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Verona's Matchmaker Council guarantees safety. If thy partner has breached the unhurried etiquette, declare thy reason below.",
            fontFamily = EbGaramond,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(reasons) { reason ->
                val selected = reason == selectedReason
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedReason = reason },
                    border = if (selected) androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (selected) Icons.Default.Check else Icons.Default.Close,
                            contentDescription = null,
                            tint = if (selected) MaterialTheme.colorScheme.primary else Color.Gray,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = reason,
                            fontFamily = EbGaramond,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = detailText,
            onValueChange = { detailText = it },
            label = { Text("Declaration to Council (Optional)", fontFamily = CormorantGaramond) },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.weight(1f))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SecondaryButton(
                text = "Block User",
                onClick = {
                    viewModel.blockOrReportUser(matchId, selectedReason, isBlock = true)
                    onBack()
                },
                modifier = Modifier.weight(1f)
            )
            PrimaryButton(
                text = "Report User",
                onClick = {
                    viewModel.blockOrReportUser(matchId, selectedReason + ": " + detailText, isBlock = false)
                    onBack()
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

// --- DISSOLVE ACCOUNT SCREEN ---
@Composable
fun DeleteAccountConfirmationScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val specs = LocalDensitySpecs.current
    var confirmText by remember { mutableStateOf("") }
    val isMatch = confirmText.trim().uppercase() == "DISSOLVE"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1C1313))
            .paperNoise(0.06f)
            .padding(specs.padding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Column(
            modifier = Modifier.widthIn(max = 440.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            WaxSeal(
                size = 80.dp,
                pulsing = false,
                text = "VOID"
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Dissolve Account permanently",
                fontFamily = CormorantGaramond,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFE47E7E),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Warning: Thy correspondence logs, matching alignments, and records with Verona Council will be permanently dissolved into the river of Lethe. This action is absolutely irreversible.",
                fontFamily = EbGaramond,
                fontSize = 14.sp,
                color = Color(0xFFDFC7C7),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            Text(
                text = "Type \"DISSOLVE\" to confirm your intent:",
                fontFamily = JetBrainsMono,
                fontSize = 11.sp,
                color = Color(0xFFAFAFAF),
                modifier = Modifier.padding(bottom = 8.dp)
            )

            OutlinedTextField(
                value = confirmText,
                onValueChange = { confirmText = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("DISSOLVE", color = Color.Gray, fontFamily = JetBrainsMono) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Color(0xFFE47E7E),
                    unfocusedBorderColor = Color.Gray
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            PrimaryButton(
                text = "Dissolve All Correspondence",
                enabled = isMatch,
                onClick = {
                    viewModel.deleteAccountConfirmed()
                    onBack()
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            TextLink(
                text = "Retain My Devotion (Cancel)",
                onClick = onBack
            )
        }
    }
}

// --- SUPPORT EPISTLES SCREEN ---
@Composable
fun HelpAndSupportScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val specs = LocalDensitySpecs.current
    var email by remember { mutableStateOf("") }
    var epistleContent by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .paperNoise(0.04f)
            .padding(specs.padding)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Support Epistles",
                fontFamily = CormorantGaramond,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Submit a help request or query to Verona's Matchmaking High Council. We answer all epistles in an unhurried, starlit cadence.",
            fontFamily = EbGaramond,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Your Epistle Return Address (Email)", fontFamily = CormorantGaramond) },
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        )

        OutlinedTextField(
            value = epistleContent,
            onValueChange = { epistleContent = it },
            label = { Text("Thy Message to the Council", fontFamily = CormorantGaramond) },
            modifier = Modifier.fillMaxWidth().weight(1f),
            maxLines = 10
        )

        Spacer(modifier = Modifier.height(16.dp))

        PrimaryButton(
            text = "Seal & Send Epistle",
            enabled = email.trim().isNotEmpty() && epistleContent.trim().isNotEmpty(),
            onClick = {
                viewModel.submitSupportTicket(email, epistleContent)
                onBack()
            }
        )
    }
}

// --- ABOUT & STORIES SCREEN ---
@Composable
fun AboutAndStoryScreen(onBack: () -> Unit) {
    val specs = LocalDensitySpecs.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .paperNoise(0.04f)
            .padding(specs.padding)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Verona Matchmaker Story",
                fontFamily = CormorantGaramond,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "The Unhurried Lore",
                            fontFamily = CormorantGaramond,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        Text(
                            text = "In the year 1597, Lord Shakespeare transcribed the classic tragedy of our city's feuding houses. Juliet, seeking a peaceful haven away from familial pride, established the Verona High Matchmaker Council.",
                            fontFamily = EbGaramond,
                            fontSize = 15.sp,
                            lineHeight = 22.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "This app is our digital parchment scroll—built to keep matching unhurried, mindful, and incredibly romantic. There are no instant swipings, no rush, and no game mechanics. We read your voices, wait starlit nights, and write long devotionals.",
                            fontFamily = EbGaramond,
                            fontSize = 15.sp,
                            lineHeight = 22.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Rules of modern Devotion",
                            fontFamily = CormorantGaramond,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFAE8A4A)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "1. Let each letter breathe like fine wine.\n2. Do not rush the interview—speak thy deep truth.\n3. Respect thy counterpart's silence—perhaps they are strolling in sycamore groves.",
                            fontFamily = JetBrainsMono,
                            fontSize = 11.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }
    }
}

// --- PROFILE TAB SCREEN ---
@Composable
fun ProfileTabScreen(
    viewModel: MainViewModel,
    onEditPhotos: () -> Unit
) {
    val specs = LocalDensitySpecs.current
    val myProfile by viewModel.myProfile.collectAsState()
    val archetype = myProfile?.archetype ?: "The Romantic Idealist"
    val info = ARCHETYPES.find { it.name == archetype } ?: ARCHETYPES[5]

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .paperNoise(0.04f)
            .padding(specs.padding),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Your Verona Profile",
                fontFamily = CormorantGaramond,
                fontSize = specs.heroTextSize,
                lineHeight = 1.15.em,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Thy Correspondence Gallery",
                        fontFamily = CormorantGaramond,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf(
                            myProfile?.photoUrl1 ?: "https://images.unsplash.com/photo-1544005313-94ddf0286df2",
                            myProfile?.photoUrl2 ?: "https://images.unsplash.com/photo-1506794778202-cad84cf45f1d",
                            myProfile?.photoUrl3 ?: "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d"
                        ).forEach { url ->
                            Card(
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(110.dp),
                                elevation = CardDefaults.cardElevation(2.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = com.example.R.drawable.img_app_icon_1782813705052),
                                    contentDescription = "Gallery portrait",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    PrimaryButton(
                        text = "Rearrange Gaze Portraits",
                        onClick = onEditPhotos
                    )
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Kindred Credentials",
                        fontFamily = CormorantGaramond,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Devotional Handle:", fontFamily = JetBrainsMono, fontSize = 11.sp, color = Color.Gray)
                        Text(text = "@${myProfile?.socialHandle ?: "kindred_spirit"}", fontFamily = JetBrainsMono, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Honorific Greeting:", fontFamily = JetBrainsMono, fontSize = 11.sp, color = Color.Gray)
                        Text(text = myProfile?.nickname ?: "Kindred Soul", fontFamily = CormorantGaramond, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = info.name,
                        fontFamily = CormorantGaramond,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    Text(
                        text = "Traits: ${info.traits}",
                        fontFamily = JetBrainsMono,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), modifier = Modifier.padding(bottom = 12.dp))
                    Text(
                        text = info.description,
                        fontFamily = EbGaramond,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

// --- JOURNAL SCREEN ---
@Composable
fun JournalScreen(viewModel: MainViewModel) {
    val specs = LocalDensitySpecs.current
    val matchesRecord by viewModel.matches.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .paperNoise(0.04f)
            .padding(specs.padding)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            Text(
                text = "The Journal",
                fontFamily = CormorantGaramond,
                fontSize = specs.heroTextSize,
                lineHeight = 1.15.em,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 4.dp)
            )

            Text(
                text = "A historical register of your romance coordinates and matching milestones.",
                fontFamily = EbGaramond,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                modifier = Modifier.padding(bottom = 16.dp)
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (matchesRecord.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Text(
                                text = "Your love register is currently empty. Complete onboarding and receive your first matches to begin log.",
                                fontFamily = EbGaramond,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(16.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    items(matchesRecord) { match ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Milestone with ${match.userBName}",
                                        fontFamily = CormorantGaramond,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(
                                                if (match.status == "ACCEPTED") MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                                else MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
                                            )
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = match.status,
                                            fontFamily = JetBrainsMono,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (match.status == "ACCEPTED") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = match.letterText,
                                    fontFamily = EbGaramond,
                                    fontSize = 13.sp,
                                    fontStyle = FontStyle.Italic,
                                    maxLines = 3,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- SETTINGS & ADMIN CONTROL PANEL ---
@Composable
fun SettingsTabScreen(viewModel: MainViewModel, onNavigate: (String) -> Unit) {
    val specs = LocalDensitySpecs.current
    val darkTheme by viewModel.isDarkTheme.collectAsState()
    val activeDensity by viewModel.densityMode.collectAsState()

    var showAdminPanel by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .paperNoise(0.04f)
            .padding(specs.padding)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            Text(
                text = "The Settings",
                fontFamily = CormorantGaramond,
                fontSize = specs.heroTextSize,
                lineHeight = 1.15.em,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Dark Mode Toggle
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Dark Cinematic Palette",
                            fontFamily = CormorantGaramond,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Switch to an ink-on-night aesthetic.",
                            fontFamily = EbGaramond,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }

                    Switch(
                        checked = darkTheme,
                        onCheckedChange = { viewModel.setDarkTheme(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.colorScheme.primary,
                            checkedTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                        )
                    )
                }
            }

            // Density Mode Toggle
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Correspondence Density",
                        fontFamily = CormorantGaramond,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Adjust letter padding, font sizes, and gaps.",
                        fontFamily = EbGaramond,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        val modes = listOf(DensityMode.COMPACT, DensityMode.COMFORTABLE, DensityMode.SPACIOUS)
                        modes.forEach { mode ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (activeDensity == mode) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                    )
                                    .clickable { viewModel.setDensityMode(mode) }
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = mode.name,
                                    fontFamily = JetBrainsMono,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (activeDensity == mode) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            SecondaryButton(
                text = "Sign out of Letters",
                onClick = { viewModel.resetProfileData() }
            )

            Spacer(modifier = Modifier.height(12.dp))

            SecondaryButton(
                text = "Support Epistles",
                onClick = { onNavigate("SUPPORT") }
            )

            Spacer(modifier = Modifier.height(12.dp))

            SecondaryButton(
                text = "Verona Story & Lore",
                onClick = { onNavigate("ABOUT") }
            )

            Spacer(modifier = Modifier.height(12.dp))

            SecondaryButton(
                text = "Dissolve Account permanently",
                onClick = { onNavigate("DELETE_ACCOUNT") }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Discreet Admin Portal Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                TextLink(
                    text = "Verona Admin Control Panel",
                    onClick = { showAdminPanel = !showAdminPanel }
                )
            }

            // Hidden Admin Portal
            if (showAdminPanel) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Admin Phase Force Override",
                            fontFamily = JetBrainsMono,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(bottom = 10.dp)
                        )

                        val phases = listOf(
                            "WELCOME", "REFERRAL", "PROFILE", "PENDING_APPROVAL",
                            "APPROVED", "QUESTIONNAIRE_DONE", "WAITING", "LETTER_READY", "COMPLETE", "REJECTED"
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            phases.chunked(3).forEach { chunk ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    chunk.forEach { ph ->
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f))
                                                .clickable { viewModel.forceSetPhase(ph) }
                                                .padding(6.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = ph,
                                                fontSize = 8.sp,
                                                fontFamily = JetBrainsMono,
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        PrimaryButton(
                            text = "Reset All Data",
                            onClick = { viewModel.resetProfileData() }
                        )
                    }
                }
            }
        }
    }
}

// --- EMPATHETIC REJECTION SCREEN ---
@Composable
fun RejectedScreen(viewModel: MainViewModel) {
    val specs = LocalDensitySpecs.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .paperNoise(0.04f)
            .padding(specs.padding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Column(
            modifier = Modifier.widthIn(max = 440.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            WaxSeal(
                size = 80.dp,
                pulsing = false,
                text = "R&J"
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "A Gentle Departure",
                fontFamily = CormorantGaramond,
                fontSize = specs.headlineTextSize,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Dear friend, with great care and heavy hearts, Verona's High Council has read your correspondence. At this current season, we are unable to accept your referral request.\n\nLove has its own seasons and paces. We wish you an unhurried journey and beautiful crossings on other paths.",
                fontFamily = EbGaramond,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.75f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            PrimaryButton(
                text = "Contact Support Council",
                onClick = { }
            )

            Spacer(modifier = Modifier.height(16.dp))

            TextLink(
                text = "Rejoin Waiting List",
                onClick = { viewModel.resetProfileData() }
            )
        }
    }
}

// --- GOOGLE ACCOUNTS CHOOSER DIALOG ---
@Composable
fun GoogleChooserDialog(
    onDismiss: () -> Unit,
    onAccountSelected: (String) -> Unit
) {
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .background(Color(0xFFF2F2F2), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "G",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF4285F4),
                            fontSize = 14.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Sign in with Google",
                        fontFamily = CormorantGaramond,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color(0xFF202124)
                    )
                }

                Text(
                    text = "Choose an account to continue to Romeo & Juliet",
                    fontSize = 13.sp,
                    fontFamily = EbGaramond,
                    color = Color(0xFF5F6368),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 20.dp)
                )

                GoogleAccountItem(
                    email = "withnaturehack@gmail.com",
                    name = "Nature Hack",
                    initial = "N",
                    avatarBg = Color(0xFF8B2E2E),
                    onClick = { onAccountSelected("withnaturehack@gmail.com") }
                )

                Spacer(modifier = Modifier.height(12.dp))

                GoogleAccountItem(
                    email = "kindred.spirit@gmail.com",
                    name = "Kindred Spirit",
                    initial = "K",
                    avatarBg = Color(0xFFAE8A4A),
                    onClick = { onAccountSelected("kindred.spirit@gmail.com") }
                )

                Spacer(modifier = Modifier.height(20.dp))

                Box(
                    modifier = Modifier
                        .clickable(onClick = onDismiss)
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .align(Alignment.End)
                ) {
                    Text(
                        text = "Cancel",
                        color = Color(0xFF1A73E8),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

@Composable
fun GoogleAccountItem(
    email: String,
    name: String,
    initial: String,
    avatarBg: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .border(1.dp, Color(0xFFDADCE0), RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(avatarBg, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initial,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = name,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Color(0xFF3C4043)
            )
            Text(
                text = email,
                fontSize = 12.sp,
                color = Color(0xFF5F6368)
            )
        }
    }
}

// --- JULIET'S LIVE BALCONY VOICE SANCTUARY ---
@Composable
fun JulietVoiceSanctuaryScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val voiceState by viewModel.julietVoiceState.collectAsState()
    val responseText by viewModel.julietResponseText.collectAsState()
    val userSpokenText by viewModel.userSpokenText.collectAsState()
    val myProfile by viewModel.myProfile.collectAsState()
    val nickname = myProfile?.nickname ?: "Kindred Spirit"

    var customInputText by remember { mutableStateOf("") }

    // Reset voice session state when opening or closing
    LaunchedEffect(Unit) {
        viewModel.resetJulietVoice()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0F0B1E),
                        Color(0xFF1B1233),
                        Color(0xFF05030A)
                    )
                )
            )
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        viewModel.stopJulietSpeech()
                        onBack()
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back to Stoop",
                        tint = Color(0xFFAE8A4A)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Juliet's Balcony Sanctuary",
                        fontFamily = CormorantGaramond,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFAE8A4A)
                    )
                    Text(
                        text = "Live Voice Companion",
                        fontFamily = JetBrainsMono,
                        fontSize = 9.sp,
                        color = Color.White.copy(alpha = 0.5f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Pulse Wave Canvas Container
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF231B3A).copy(alpha = 0.4f)),
                border = BorderStroke(1.dp, Color(0xFFAE8A4A).copy(alpha = 0.25f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    JulietVoiceWaveform(voiceState = voiceState)

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    when (voiceState) {
                                        "LISTENING" -> Color(0xFF2E7D32).copy(alpha = 0.2f)
                                        "THINKING" -> Color(0xFF8E24AA).copy(alpha = 0.2f)
                                        "SPEAKING" -> Color(0xFFC2185B).copy(alpha = 0.2f)
                                        else -> Color.White.copy(alpha = 0.08f)
                                    }
                                )
                                .border(
                                    width = 1.dp,
                                    color = when (voiceState) {
                                        "LISTENING" -> Color(0xFF4CAF50)
                                        "THINKING" -> Color(0xFFBA68C8)
                                        "SPEAKING" -> Color(0xFFF06292)
                                        else -> Color.White.copy(alpha = 0.2f)
                                    },
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = when (voiceState) {
                                    "LISTENING" -> "JULIET IS LISTENING..."
                                    "THINKING" -> "JULIET IS TRANSLATING..."
                                    "SPEAKING" -> "JULIET IS SPEAKING..."
                                    else -> "BALCONY SANCTUARY IDLE"
                                },
                                fontFamily = JetBrainsMono,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = when (voiceState) {
                                    "LISTENING" -> Color(0xFF81C784)
                                    "THINKING" -> Color(0xFFE1BEE7)
                                    "SPEAKING" -> Color(0xFFF8BBD0)
                                    else -> Color.White.copy(alpha = 0.7f)
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Juliet Dialog Cards
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF17112B)),
                border = BorderStroke(1.dp, Color(0xFFAE8A4A).copy(alpha = 0.15f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (userSpokenText.isNotEmpty()) {
                        item {
                            Text(
                                text = "Thy whisper:",
                                fontFamily = JetBrainsMono,
                                fontSize = 10.sp,
                                color = Color(0xFFAE8A4A).copy(alpha = 0.7f)
                            )
                            Text(
                                text = "“$userSpokenText”",
                                fontFamily = EbGaramond,
                                fontSize = 14.sp,
                                fontStyle = FontStyle.Italic,
                                color = Color.White.copy(alpha = 0.75f),
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                        item {
                            Divider(color = Color(0xFFAE8A4A).copy(alpha = 0.15f))
                        }
                    }

                    item {
                        Text(
                            text = "Juliet Capulet:",
                            fontFamily = JetBrainsMono,
                            fontSize = 10.sp,
                            color = Color(0xFFAE8A4A)
                        )
                        Text(
                            text = responseText,
                            fontFamily = CormorantGaramond,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFFF1E9D2),
                            lineHeight = 24.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Preset Quick Whistling triggers
            if (voiceState == "LISTENING") {
                Text(
                    text = "Suggested Whispers (Tap to speak to Juliet):",
                    fontFamily = JetBrainsMono,
                    fontSize = 9.sp,
                    color = Color.White.copy(alpha = 0.4f),
                    modifier = Modifier.align(Alignment.Start).padding(bottom = 6.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "“Tell me a sonnet.”" to "Juliet, tell me a love sonnet.",
                        "“Where are the stars?”" to "Will we meet under the stars tonight?",
                        "“How do I find my match?”" to "Give me advice on finding my soulmate."
                    ).forEach { (label, query) ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF2C224A))
                                .clickable {
                                    viewModel.submitSpokenQuery(query)
                                }
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontFamily = EbGaramond,
                                fontSize = 11.sp,
                                color = Color(0xFFE1DCC5),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Controls input row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = customInputText,
                    onValueChange = { customInputText = it },
                    placeholder = { Text("Whisper custom message...", fontFamily = CormorantGaramond, color = Color.White.copy(alpha = 0.4f)) },
                    textStyle = TextStyle(fontFamily = CormorantGaramond, color = Color.White, fontSize = 15.sp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("juliet_whisper_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFAE8A4A),
                        unfocusedBorderColor = Color(0xFFAE8A4A).copy(alpha = 0.3f),
                        focusedContainerColor = Color(0xFF140E24),
                        unfocusedContainerColor = Color(0xFF140E24)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    trailingIcon = {
                        if (customInputText.isNotEmpty()) {
                            IconButton(onClick = {
                                viewModel.submitSpokenQuery(customInputText)
                                customInputText = ""
                            }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "Whisper to Juliet",
                                    tint = Color(0xFFAE8A4A)
                                )
                            }
                        }
                    }
                )

                val infiniteTransition = rememberInfiniteTransition(label = "MicPulsing")
                val pulseScale by if (voiceState == "LISTENING") {
                    infiniteTransition.animateFloat(
                        initialValue = 0.95f,
                        targetValue = 1.25f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(1000, easing = androidx.compose.animation.core.EaseInOut),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "PulseScale"
                    )
                } else {
                    remember { mutableStateOf(1.0f) }
                }

                IconButton(
                    onClick = {
                        if (voiceState == "LISTENING") {
                            if (customInputText.isNotEmpty()) {
                                viewModel.submitSpokenQuery(customInputText)
                                customInputText = ""
                            } else {
                                viewModel.submitSpokenQuery("Juliet, speak to me of love.")
                            }
                        } else {
                            viewModel.startListeningToUser()
                        }
                    },
                    modifier = Modifier
                        .scale(pulseScale)
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(
                            if (voiceState == "LISTENING") Color(0xFF8B2E2E) else Color(0xFFAE8A4A)
                        )
                        .testTag("voice_sanctuary_mic_button")
                ) {
                    if (voiceState == "LISTENING") {
                        PlayIcon(color = Color.White, modifier = Modifier.size(20.dp))
                    } else {
                        MicIcon(color = Color.White, modifier = Modifier.size(24.dp))
                    }
                }
            }

            if (voiceState != "IDLE") {
                TextButton(
                    onClick = { viewModel.resetJulietVoice() },
                    modifier = Modifier.testTag("reset_juliet_button")
                ) {
                    Text(
                        text = "Reset Balcony Session / Silence",
                        fontFamily = JetBrainsMono,
                        fontSize = 10.sp,
                        color = Color(0xFFAE8A4A)
                    )
                }
            }
        }
    }
}

@Composable
fun JulietVoiceWaveform(voiceState: String) {
    val infiniteTransition = rememberInfiniteTransition(label = "WaveAnim")
    
    val amplitudeFactor by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = androidx.compose.animation.core.EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "Amplitude"
    )

    val waveShift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = androidx.compose.animation.core.LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "WaveShift"
    )

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
    ) {
        val width = size.width
        val height = size.height
        val centerY = height / 2

        val waveColor1: Color
        val waveColor2: Color
        val activeAmplitude: Float

        when (voiceState) {
            "LISTENING" -> {
                waveColor1 = Color(0xFF81C784)
                waveColor2 = Color(0xFFFFF176)
                activeAmplitude = 45f * amplitudeFactor
            }
            "THINKING" -> {
                waveColor1 = Color(0xFFBA68C8)
                waveColor2 = Color(0xFF81D4FA)
                activeAmplitude = 20f * amplitudeFactor
            }
            "SPEAKING" -> {
                waveColor1 = Color(0xFFF06292)
                waveColor2 = Color(0xFFFFB74D)
                activeAmplitude = 60f * amplitudeFactor
            }
            else -> {
                waveColor1 = Color(0xFFAE8A4A).copy(alpha = 0.4f)
                waveColor2 = Color.White.copy(alpha = 0.15f)
                activeAmplitude = 5f
            }
        }

        val path1 = Path()
        val path2 = Path()

        path1.moveTo(0f, centerY)
        path2.moveTo(0f, centerY)

        for (x in 0..width.toInt() step 4) {
            val relativeX = x.toFloat() / width
            val envelope = Math.sin(relativeX * Math.PI).toFloat()

            val y1 = centerY + (activeAmplitude * envelope * Math.sin(relativeX * 3.5 * Math.PI + waveShift).toFloat())
            path1.lineTo(relativeX * width, y1)

            val y2 = centerY + (activeAmplitude * 0.7f * envelope * Math.sin(relativeX * 5.0 * Math.PI - waveShift + 1.2).toFloat())
            path2.lineTo(relativeX * width, y2)
        }

        drawPath(
            path = path1,
            color = waveColor1,
            style = Stroke(width = 3.dp.toPx())
        )

        drawPath(
            path = path2,
            color = waveColor2,
            style = Stroke(width = 1.5.dp.toPx())
        )
    }
}

@Composable
fun MicIcon(modifier: Modifier = Modifier, color: Color = Color.White) {
    Canvas(modifier = modifier.size(24.dp)) {
        val w = size.width
        val h = size.height
        
        drawRoundRect(
            color = color,
            topLeft = androidx.compose.ui.geometry.Offset(w * 0.35f, h * 0.15f),
            size = androidx.compose.ui.geometry.Size(w * 0.3f, h * 0.4f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.15f, w * 0.15f)
        )
        
        drawPath(
            path = Path().apply {
                moveTo(w * 0.25f, h * 0.35f)
                arcTo(
                    rect = androidx.compose.ui.geometry.Rect(
                        left = w * 0.25f,
                        top = h * 0.15f,
                        right = w * 0.75f,
                        bottom = h * 0.55f
                    ),
                    startAngleDegrees = 0f,
                    sweepAngleDegrees = 180f,
                    forceMoveTo = false
                )
            },
            color = color,
            style = Stroke(width = 2.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
        )
        
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(w * 0.5f, h * 0.55f),
            end = androidx.compose.ui.geometry.Offset(w * 0.5f, h * 0.8f),
            strokeWidth = 2.dp.toPx()
        )
        
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(w * 0.35f, h * 0.8f),
            end = androidx.compose.ui.geometry.Offset(w * 0.65f, h * 0.8f),
            strokeWidth = 2.dp.toPx(),
            cap = androidx.compose.ui.graphics.StrokeCap.Round
        )
    }
}

@Composable
fun PlayIcon(modifier: Modifier = Modifier, color: Color = Color.White) {
    Canvas(modifier = modifier.size(24.dp)) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.35f, h * 0.25f)
            lineTo(w * 0.75f, h * 0.5f)
            lineTo(w * 0.35f, h * 0.75f)
            close()
        }
        drawPath(path = path, color = color)
    }
}

