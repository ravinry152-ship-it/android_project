package com.example.farmerdegital.uiscreen.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.farmerdegital.R
import kotlinx.coroutines.delay

private enum class OtpStep {
    EMAIL_INPUT,
    OTP_VERIFY
}

@Composable
fun ForgotPassWordScreen(
    onSendOtpClick: (String, () -> Unit) -> Unit = { _, onSuccess -> onSuccess() },
    onVerifyOtpLoginClick: (String, String) -> Unit = { _, _ -> },
    onBackToLoginClick: () -> Unit = {},
    errorMessage: String? = null,
    isLoading: Boolean = false,
    onClearError: () -> Unit = {}
) {
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()
    val errorInvalidEmail = stringResource(id = R.string.forgot_error_invalid_email)
    val errorOtpRequired = stringResource(id = R.string.forgot_error_otp_required)

    var currentStep by remember { mutableStateOf(OtpStep.EMAIL_INPUT) }
    var email by remember { mutableStateOf("") }
    var otpCode by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }
    var resendCountdown by remember { mutableIntStateOf(0) }

    val activeError = errorMessage ?: localError

    // Countdown timer for Resend OTP
    LaunchedEffect(resendCountdown) {
        if (resendCountdown > 0) {
            delay(1000L)
            resendCountdown--
        }
    }

    // Shake animation on error
    var shakeTrigger by remember { mutableIntStateOf(0) }
    LaunchedEffect(activeError) {
        if (activeError != null) {
            shakeTrigger++
        }
    }

    val shakeOffset by animateFloatAsState(
        targetValue = 0f,
        animationSpec = keyframes {
            durationMillis = 420
            0f at 0
            -14f at 60
            14f at 130
            -10f at 200
            10f at 270
            -5f at 340
            0f at 420
        },
        label = "otpErrorShake"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "forgotAmbientMotion")
    val bgScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bgScale"
    )
    val badgeFloatY by infiniteTransition.animateFloat(
        initialValue = -2.5f,
        targetValue = 2.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "badgeFloatY"
    )

    val buttonInteractionSource = remember { MutableInteractionSource() }
    val isButtonPressed by buttonInteractionSource.collectIsPressedAsState()
    val buttonScale by animateFloatAsState(
        targetValue = if (isButtonPressed && !isLoading) 0.965f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 450f),
        label = "otpButtonScale"
    )

    fun isValidEmail(value: String): Boolean {
        val trimmed = value.trim()
        return trimmed.isNotEmpty() &&
                trimmed.contains("@") &&
                trimmed.substringAfter("@", "").contains(".")
    }

    fun sendOtp() {
        focusManager.clearFocus()
        val cleanEmail = email.trim()
        if (!isValidEmail(cleanEmail)) {
            localError = errorInvalidEmail
            shakeTrigger++
            return
        }
        localError = null
        onClearError()
        onSendOtpClick(cleanEmail) {
            currentStep = OtpStep.OTP_VERIFY
            resendCountdown = 120
        }
    }

    fun verifyOtpAndLogin() {
        focusManager.clearFocus()
        val cleanOtp = otpCode.trim()
        if (cleanOtp.length < 3) {
            localError = errorOtpRequired
            shakeTrigger++
            return
        }
        localError = null
        onClearError()
        onVerifyOtpLoginClick(email.trim(), cleanOtp)
    }

    val cardShape = RoundedCornerShape(30.dp)
    val fieldShape = RoundedCornerShape(18.dp)
    val buttonGradient = Brush.horizontalGradient(
        colors = listOf(
            Color(0xFFAFB42B),
            Color(0xFF388E3C),
            Color(0xFF1B5E20)
        )
    )
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = Color.White.copy(alpha = 0.14f),
        unfocusedContainerColor = Color.White.copy(alpha = 0.08f),
        errorContainerColor = Color(0xFFD32F2F).copy(alpha = 0.18f),
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedBorderColor = Color(0xFFD4E157),
        unfocusedBorderColor = Color.White.copy(alpha = 0.35f),
        errorBorderColor = Color(0xFFFF6B6B),
        cursorColor = Color(0xFFD4E157)
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Background Image
        Image(
            painter = painterResource(id = R.drawable.img_2),
            contentDescription = "Background",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .scale(bgScale)
        )

        // Dark Scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.32f),
                            Color.Black.copy(alpha = 0.58f)
                        )
                    )
                )
        )

        // Centered Glassmorphism Form Card
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(scrollState)
                .padding(horizontal = 22.dp, vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .graphicsLayer {
                        translationX = if (shakeTrigger > 0 && activeError != null) shakeOffset else 0f
                    }
                    .shadow(
                        elevation = 22.dp,
                        shape = cardShape,
                        ambientColor = Color.Black.copy(alpha = 0.42f),
                        spotColor = Color.Black.copy(alpha = 0.52f)
                    )
                    .clip(cardShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.22f),
                                Color.Black.copy(alpha = 0.54f)
                            )
                        )
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.65f),
                                Color.White.copy(alpha = 0.16f)
                            )
                        ),
                        shape = cardShape
                    )
                    .padding(horizontal = 28.dp, vertical = 36.dp)
            ) {
                Column(horizontalAlignment = Alignment.Start) {
                    // Top Bar: Brand Badge + Back Button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .offset(y = badgeFloatY.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF2E7D32).copy(alpha = 0.56f))
                                .border(1.dp, Color(0xFFD4E157).copy(alpha = 0.38f), CircleShape)
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Eco,
                                contentDescription = "Farmer Digital",
                                tint = Color(0xFFD4E157),
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(id = R.string.forgot_badge),
                                color = Color.White,
                                fontSize = 12.5.sp,
                                lineHeight = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.4.sp
                            )
                        }

                        IconButton(
                            onClick = {
                                if (!isLoading) {
                                    localError = null
                                    onClearError()
                                    if (currentStep == OtpStep.OTP_VERIFY) {
                                        currentStep = OtpStep.EMAIL_INPUT
                                    } else {
                                        onBackToLoginClick()
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    AnimatedContent(
                        targetState = currentStep,
                        transitionSpec = {
                            (slideInHorizontally { it / 2 } + fadeIn(tween(260))) togetherWith
                                    (slideOutHorizontally { -it / 2 } + fadeOut(tween(200)))
                        },
                        label = "otpStepTransition"
                    ) { step ->
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.Start
                        ) {
                            when (step) {
                                OtpStep.EMAIL_INPUT -> {
                                    Text(
                                        text = stringResource(id = R.string.forgot_title),
                                        color = Color.White,
                                        fontSize = 30.sp,
                                        lineHeight = 40.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text(
                                        text = stringResource(id = R.string.forgot_subtitle),
                                        color = Color.White.copy(alpha = 0.85f),
                                        fontSize = 14.5.sp,
                                        lineHeight = 22.sp
                                    )

                                    Spacer(modifier = Modifier.height(26.dp))

                                    OutlinedTextField(
                                        value = email,
                                        onValueChange = {
                                            email = it
                                            localError = null
                                            onClearError()
                                        },
                                        isError = activeError != null,
                                        placeholder = {
                                            Text(
                                                stringResource(id = R.string.forgot_email_hint),
                                                color = Color.White.copy(alpha = 0.65f),
                                                fontSize = 14.sp,
                                                lineHeight = 20.sp
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.Email,
                                                contentDescription = "Email Icon",
                                                tint = Color.White.copy(alpha = 0.85f)
                                            )
                                        },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Email,
                                            imeAction = ImeAction.Done
                                        ),
                                        keyboardActions = KeyboardActions(
                                            onDone = { sendOtp() }
                                        ),
                                        colors = fieldColors,
                                        shape = fieldShape,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 56.dp)
                                    )

                                    Spacer(modifier = Modifier.height(24.dp))

                                    Button(
                                        onClick = { sendOtp() },
                                        enabled = !isLoading,
                                        interactionSource = buttonInteractionSource,
                                        shape = fieldShape,
                                        contentPadding = PaddingValues(),
                                        elevation = ButtonDefaults.buttonElevation(
                                            defaultElevation = 6.dp,
                                            pressedElevation = 2.dp
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(56.dp)
                                            .scale(buttonScale)
                                            .background(brush = buttonGradient, shape = fieldShape)
                                    ) {
                                        if (isLoading) {
                                            CircularProgressIndicator(
                                                color = Color.White,
                                                strokeWidth = 2.5.dp,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        } else {
                                            Text(
                                                text = stringResource(id = R.string.forgot_send_otp),
                                                color = Color.White,
                                                fontSize = 16.5.sp,
                                                lineHeight = 24.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                OtpStep.OTP_VERIFY -> {
                                    Text(
                                        text = stringResource(id = R.string.forgot_otp_title),
                                        color = Color.White,
                                        fontSize = 30.sp,
                                        lineHeight = 40.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.MarkEmailRead,
                                            contentDescription = "Sent Email",
                                            tint = Color(0xFFD4E157),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = stringResource(id = R.string.forgot_otp_sent, email.trim()),
                                            color = Color.White.copy(alpha = 0.88f),
                                            fontSize = 14.sp,
                                            lineHeight = 20.sp
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(24.dp))

                                    OutlinedTextField(
                                        value = otpCode,
                                        onValueChange = { input ->
                                            val digitsOnly = input.filter { it.isDigit() }.take(6)
                                            otpCode = digitsOnly
                                            localError = null
                                            onClearError()
                                        },
                                        isError = activeError != null,
                                        placeholder = {
                                            Text(
                                                stringResource(id = R.string.forgot_otp_hint),
                                                color = Color.White.copy(alpha = 0.65f),
                                                fontSize = 14.sp,
                                                lineHeight = 20.sp
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.Pin,
                                                contentDescription = "OTP Icon",
                                                tint = Color.White.copy(alpha = 0.85f)
                                            )
                                        },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.NumberPassword,
                                            imeAction = ImeAction.Done
                                        ),
                                        keyboardActions = KeyboardActions(
                                            onDone = { verifyOtpAndLogin() }
                                        ),
                                        colors = fieldColors,
                                        shape = fieldShape,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 56.dp)
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Resend OTP & Change Email Row
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = stringResource(id = R.string.forgot_change_email),
                                            color = Color.White.copy(alpha = 0.8f),
                                            fontSize = 13.5.sp,
                                            lineHeight = 20.sp,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable(enabled = !isLoading) {
                                                    localError = null
                                                    onClearError()
                                                    currentStep = OtpStep.EMAIL_INPUT
                                                }
                                                .padding(horizontal = 6.dp, vertical = 4.dp)
                                        )

                                        Text(
                                            text = if (resendCountdown > 0) {
                                                stringResource(id = R.string.forgot_resend_countdown, resendCountdown)
                                            } else {
                                                stringResource(id = R.string.forgot_resend_otp)
                                            },
                                            color = if (resendCountdown > 0) {
                                                Color.White.copy(alpha = 0.55f)
                                            } else {
                                                Color(0xFFD4E157)
                                            },
                                            fontSize = 13.5.sp,
                                            lineHeight = 20.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable(enabled = !isLoading && resendCountdown == 0) {
                                                    sendOtp()
                                                }
                                                .padding(horizontal = 6.dp, vertical = 4.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(22.dp))

                                    Button(
                                        onClick = { verifyOtpAndLogin() },
                                        enabled = !isLoading,
                                        interactionSource = buttonInteractionSource,
                                        shape = fieldShape,
                                        contentPadding = PaddingValues(),
                                        elevation = ButtonDefaults.buttonElevation(
                                            defaultElevation = 6.dp,
                                            pressedElevation = 2.dp
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(56.dp)
                                            .scale(buttonScale)
                                            .background(brush = buttonGradient, shape = fieldShape)
                                    ) {
                                        if (isLoading) {
                                            CircularProgressIndicator(
                                                color = Color.White,
                                                strokeWidth = 2.5.dp,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        } else {
                                            Text(
                                                text = stringResource(id = R.string.forgot_verify_button),
                                                color = Color.White,
                                                fontSize = 16.5.sp,
                                                lineHeight = 24.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Animated Error Banner
                    AnimatedVisibility(
                        visible = activeError != null,
                        enter = fadeIn(animationSpec = tween(220)) +
                                expandVertically(animationSpec = tween(260)),
                        exit = fadeOut(animationSpec = tween(180)) +
                                shrinkVertically(animationSpec = tween(200))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 14.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFFB71C1C).copy(alpha = 0.42f))
                                .border(
                                    width = 1.dp,
                                    color = Color(0xFFFF8A80).copy(alpha = 0.65f),
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ErrorOutline,
                                contentDescription = "Error",
                                tint = Color(0xFFFF8A80),
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = activeError.orEmpty(),
                                color = Color.White,
                                fontSize = 13.sp,
                                lineHeight = 20.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    HorizontalDivider(
                        thickness = 0.8.dp,
                        color = Color.White.copy(alpha = 0.14f)
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // Footer: Back to Login
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(id = R.string.forgot_remember_password),
                            color = Color.White.copy(alpha = 0.78f),
                            fontSize = 13.5.sp,
                            lineHeight = 20.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(id = R.string.forgot_login),
                            color = Color(0xFFD4E157),
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(enabled = !isLoading) {
                                    localError = null
                                    onClearError()
                                    onBackToLoginClick()
                                }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}