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
import androidx.compose.animation.slideInVertically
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
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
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
import androidx.compose.ui.focus.FocusDirection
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.farmerdegital.R
import kotlinx.coroutines.delay

@Composable
private fun formatLoginError(rawError: String): String {
    val cleaned = rawError
        .replace(Regex("""[\{\}\[\]"]"""), " ")
        .replace(Regex("""\b(error|detail|message|non_field_errors)\s*:""", RegexOption.IGNORE_CASE), "")
        .replace(Regex("""\s+"""), " ")
        .trim()

    return when {
        cleaned.contains("Invalid credentials", ignoreCase = true) ||
                cleaned.contains("Unable to log in", ignoreCase = true) ||
                cleaned.contains("incorrect", ignoreCase = true) ->
            stringResource(id = R.string.login_error_invalid)

        cleaned.contains("Network", ignoreCase = true) ||
                cleaned.contains("Unable to resolve host", ignoreCase = true) ||
                cleaned.contains("Connection refused", ignoreCase = true) ||
                cleaned.contains("timeout", ignoreCase = true) ->
            stringResource(id = R.string.login_error_network)

        cleaned.isBlank() -> stringResource(id = R.string.login_error_default)
        else -> cleaned
    }
}

@Composable
fun LoginScreen(
    onLoginClick: (String, String, Boolean) -> Unit = { _, _, _ -> },
    onSignupClick: () -> Unit = {},
    onForgotPasswordClick: () -> Unit = {},
    errorMessage: String? = null,
    isLoading: Boolean = false,
    onClearError: () -> Unit = {}
) {
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()
    val errorUsernameRequired = stringResource(id = R.string.login_error_username_required)
    val errorPasswordRequired = stringResource(id = R.string.login_error_password_required)

    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var rememberMe by remember { mutableStateOf(true) }

    var localError by remember { mutableStateOf<String?>(null) }
    val activeError = errorMessage ?: localError

    // State for card slide/switch animation when clicking "ចុះឈ្មោះ"
    var isExitingToSignup by remember { mutableStateOf(false) }

    LaunchedEffect(isExitingToSignup) {
        if (isExitingToSignup) {
            delay(320)
            onSignupClick()
            // Reset if user comes back to LoginScreen later
            delay(200)
            isExitingToSignup = false
        }
    }

    fun handleSignupPress() {
        if (!isLoading && !isExitingToSignup) {
            focusManager.clearFocus()
            isExitingToSignup = true
        }
    }

    fun handleForgotPasswordPress() {
        if (!isLoading && !isExitingToSignup) {
            focusManager.clearFocus()
            localError = null
            onClearError()
            onForgotPasswordClick()
        }
    }

    // Trigger staggered entrance animation
    var showContent by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(80)
        showContent = true
    }

    // Trigger shake animation whenever activeError appears or changes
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
        label = "errorShake"
    )

    // Card switch-out animation values (slide left + subtle tilt + fade)
    val cardExitAlpha by animateFloatAsState(
        targetValue = if (isExitingToSignup) 0f else 1f,
        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
        label = "cardExitAlpha"
    )
    val cardExitTranslationX by animateFloatAsState(
        targetValue = if (isExitingToSignup) -260f else 0f,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "cardExitTranslationX"
    )
    val cardExitRotationZ by animateFloatAsState(
        targetValue = if (isExitingToSignup) -6f else 0f,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "cardExitRotationZ"
    )
    val cardExitScale by animateFloatAsState(
        targetValue = if (isExitingToSignup) 0.94f else 1f,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "cardExitScale"
    )

    // Infinite subtle animations for background & badge
    val infiniteTransition = rememberInfiniteTransition(label = "ambientMotion")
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

    // Button press scale
    val buttonInteractionSource = remember { MutableInteractionSource() }
    val isButtonPressed by buttonInteractionSource.collectIsPressedAsState()
    val buttonScale by animateFloatAsState(
        targetValue = if (isButtonPressed && !isLoading) 0.965f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 450f),
        label = "buttonScale"
    )

    fun submitLogin() {
        focusManager.clearFocus()
        when {
            username.isBlank() -> {
                localError = errorUsernameRequired
                shakeTrigger++
            }
            password.isBlank() -> {
                localError = errorPasswordRequired
                shakeTrigger++
            }
            else -> {
                localError = null
                onClearError()
                onLoginClick(username.trim(), password, rememberMe)
            }
        }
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

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // Animated Background Image
        Image(
            painter = painterResource(id = R.drawable.img_2),
            contentDescription = "Background",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .scale(bgScale)
        )

        // Subtle dark scrim for stronger contrast and readability
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.30f),
                            Color.Black.copy(alpha = 0.56f)
                        )
                    )
                )
        )

        // Centered Glassmorphism Card (scrollable on small screens / keyboard open)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(scrollState)
                .padding(horizontal = 22.dp, vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            AnimatedVisibility(
                visible = showContent,
                enter = fadeIn(animationSpec = tween(550)) +
                        slideInVertically(
                            initialOffsetY = { it / 6 },
                            animationSpec = spring(dampingRatio = 0.8f, stiffness = 260f)
                        )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 460.dp)
                        .graphicsLayer {
                            translationX = if (shakeTrigger > 0 && activeError != null) {
                                shakeOffset
                            } else {
                                cardExitTranslationX
                            }
                            rotationZ = cardExitRotationZ
                            scaleX = cardExitScale
                            scaleY = cardExitScale
                            alpha = cardExitAlpha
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
                                    Color.Black.copy(alpha = 0.52f)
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
                    Column(
                        horizontalAlignment = Alignment.Start
                    ) {
                        // Floating App Brand Pill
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
                                text = stringResource(id = R.string.login_badge),
                                color = Color.White,
                                fontSize = 12.5.sp,
                                lineHeight = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.4.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Title & Subtitle
                        Text(
                            text = stringResource(id = R.string.login_title),
                            color = Color.White,
                            fontSize = 32.sp,
                            lineHeight = 42.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.4).sp
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = stringResource(id = R.string.login_subtitle),
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 14.5.sp,
                            lineHeight = 22.sp
                        )

                        Spacer(modifier = Modifier.height(28.dp))

                        // Username / Email Field
                        OutlinedTextField(
                            value = username,
                            onValueChange = {
                                username = it
                                localError = null
                                onClearError()
                            },
                            placeholder = {
                                Text(
                                    stringResource(id = R.string.login_username_hint),
                                    color = Color.White.copy(alpha = 0.65f),
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Email,
                                    contentDescription = "User Icon",
                                    tint = Color.White.copy(alpha = 0.85f)
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Text,
                                imeAction = ImeAction.Next
                            ),
                            keyboardActions = KeyboardActions(
                                onNext = { focusManager.moveFocus(FocusDirection.Down) }
                            ),
                            colors = fieldColors,
                            shape = fieldShape,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        // Password Field
                        OutlinedTextField(
                            value = password,
                            onValueChange = {
                                password = it
                                localError = null
                                onClearError()
                            },
                            isError = activeError != null,
                            placeholder = {
                                Text(
                                    stringResource(id = R.string.login_password_hint),
                                    color = Color.White.copy(alpha = 0.65f),
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Lock Icon",
                                    tint = Color.White.copy(alpha = 0.85f)
                                )
                            },
                            visualTransformation = if (isPasswordVisible) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { submitLogin() }
                            ),
                            trailingIcon = {
                                IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                                    Icon(
                                        imageVector = if (isPasswordVisible) {
                                            Icons.Default.Visibility
                                        } else {
                                            Icons.Default.VisibilityOff
                                        },
                                        contentDescription = "Toggle Password Visibility",
                                        tint = Color.White.copy(alpha = 0.85f)
                                    )
                                }
                            },
                            singleLine = true,
                            colors = fieldColors,
                            shape = fieldShape,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                        )

                        // Forgot Password Button
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Text(
                                text = stringResource(id = R.string.login_forgot_password),
                                color = Color(0xFFD4E157),
                                fontSize = 13.5.sp,
                                lineHeight = 20.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(enabled = !isLoading && !isExitingToSignup) {
                                        handleForgotPasswordPress()
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        // Animated Error Message Banner
                        AnimatedVisibility(
                            visible = activeError != null,
                            enter = fadeIn(animationSpec = tween(220)) +
                                    expandVertically(animationSpec = tween(260)) +
                                    slideInVertically(initialOffsetY = { -it / 2 }),
                            exit = fadeOut(animationSpec = tween(180)) +
                                    shrinkVertically(animationSpec = tween(200))
                        ) {
                            val displayError = activeError?.let { formatLoginError(it) } ?: ""
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp)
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
                                    text = displayError,
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    lineHeight = 20.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(26.dp))

                        // Animated Gradient Login Button
                        Button(
                            onClick = { submitLogin() },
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
                                    text = stringResource(id = R.string.login_button),
                                    color = Color.White,
                                    fontSize = 17.sp,
                                    lineHeight = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.4.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        HorizontalDivider(
                            thickness = 0.8.dp,
                            color = Color.White.copy(alpha = 0.14f)
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        // Signup Footer Row with animated switch trigger
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(id = R.string.login_no_account),
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 14.sp,
                                lineHeight = 20.sp
                            )
                            AnimatedContent(
                                targetState = isExitingToSignup,
                                transitionSpec = {
                                    (slideInHorizontally { it / 2 } + fadeIn()) togetherWith
                                            (slideOutHorizontally { -it / 2 } + fadeOut())
                                },
                                label = "signupTextSwitch"
                            ) { switching ->
                                Text(
                                    text = if (switching) stringResource(id = R.string.login_switching) else stringResource(id = R.string.login_signup),
                                    color = Color(0xFFD4E157),
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { handleSignupPress() }
                                        .padding(horizontal = 6.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Subtle Credit
                        Text(
                            text = stringResource(id = R.string.login_credit),
                            color = Color.White.copy(alpha = 0.65f),
                            fontSize = 13.5.sp,
                            lineHeight = 20.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}