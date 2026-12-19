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
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.farmerdegital.R
import kotlinx.coroutines.delay

@Composable
fun SignupScreen(
    viewModel: AuthViewModel = viewModel(),
    onLoginClick: () -> Unit = {},
    onSignupSuccess: () -> Unit = {}
) {
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()
    val errorNameRequired = stringResource(id = R.string.signup_error_name_required)
    val errorEmailRequired = stringResource(id = R.string.signup_error_email_required)
    val errorPasswordShort = stringResource(id = R.string.signup_error_password_short)
    val uiState by viewModel.uiState.collectAsState()

    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    val isLoading = uiState is AuthUiState.Loading
    val errorMessage = localError ?: (uiState as? AuthUiState.Error)?.message

    // State for card slide/switch animation when clicking "ចូលប្រើគណនី"
    var isExitingToLogin by remember { mutableStateOf(false) }

    LaunchedEffect(isExitingToLogin) {
        if (isExitingToLogin) {
            delay(320)
            onLoginClick()
            delay(200)
            isExitingToLogin = false
        }
    }

    fun handleLoginPress() {
        if (!isLoading && !isExitingToLogin) {
            focusManager.clearFocus()
            isExitingToLogin = true
        }
    }

    // Trigger staggered entrance animation
    var showContent by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(80)
        showContent = true
    }

    // Trigger shake animation whenever errorMessage appears or changes
    var shakeTrigger by remember { mutableIntStateOf(0) }
    LaunchedEffect(errorMessage) {
        if (errorMessage != null) {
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

    // Card switch-out animation values (slide right + subtle tilt + fade)
    val cardExitAlpha by animateFloatAsState(
        targetValue = if (isExitingToLogin) 0f else 1f,
        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
        label = "cardExitAlpha"
    )
    val cardExitTranslationX by animateFloatAsState(
        targetValue = if (isExitingToLogin) 260f else 0f,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "cardExitTranslationX"
    )
    val cardExitRotationZ by animateFloatAsState(
        targetValue = if (isExitingToLogin) 6f else 0f,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "cardExitRotationZ"
    )
    val cardExitScale by animateFloatAsState(
        targetValue = if (isExitingToLogin) 0.94f else 1f,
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

    LaunchedEffect(uiState) {
        if (uiState is AuthUiState.Success) {
            onSignupSuccess()
        }
    }

    val cardShape = RoundedCornerShape(28.dp)
    val fieldShape = RoundedCornerShape(16.dp)

    val buttonGradient = Brush.horizontalGradient(
        colors = listOf(
            Color(0xFFAFB42B),
            Color(0xFF388E3C),
            Color(0xFF1B5E20)
        )
    )

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = Color.White.copy(alpha = 0.12f),
        unfocusedContainerColor = Color.White.copy(alpha = 0.06f),
        errorContainerColor = Color(0xFFD32F2F).copy(alpha = 0.16f),
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedBorderColor = Color(0xFFD4E157),
        unfocusedBorderColor = Color.White.copy(alpha = 0.35f),
        errorBorderColor = Color(0xFFFF6B6B),
        cursorColor = Color(0xFFD4E157)
    )

    fun submitSignup() {
        localError = null
        val trimmedName = fullName.trim()
        val trimmedPhone = phone.trim()

        when {
            trimmedName.isBlank() -> {
                localError = errorNameRequired
                shakeTrigger++
            }
            trimmedPhone.isBlank() -> {
                localError = errorEmailRequired
                shakeTrigger++
            }
            password.length < 6 -> {
                localError = errorPasswordShort
                shakeTrigger++
            }
            else -> viewModel.signup(
                username = trimmedName,
                email = trimmedPhone, // បើ Django Register ប្រើ phone ឬ username សូមកែ parameter ក្នុង AuthViewModel/Repository
                password = password
            )
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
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
                            Color.Black.copy(alpha = 0.28f),
                            Color.Black.copy(alpha = 0.50f)
                        )
                    )
                )
        )

        // Centered Glassmorphism Card (scrollable on small screens / keyboard open)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 24.dp),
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
                        .widthIn(max = 420.dp)
                        .graphicsLayer {
                            translationX = if (shakeTrigger > 0 && errorMessage != null) {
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
                            elevation = 20.dp,
                            shape = cardShape,
                            ambientColor = Color.Black.copy(alpha = 0.4f),
                            spotColor = Color.Black.copy(alpha = 0.5f)
                        )
                        .clip(cardShape)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.22f),
                                    Color.Black.copy(alpha = 0.48f)
                                )
                            )
                        )
                        .border(
                            width = 1.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.65f),
                                    Color.White.copy(alpha = 0.15f)
                                )
                            ),
                            shape = cardShape
                        )
                        .padding(horizontal = 24.dp, vertical = 28.dp)
                ) {
                    Column(horizontalAlignment = Alignment.Start) {
                        // Floating App Brand Pill
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .offset(y = badgeFloatY.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF2E7D32).copy(alpha = 0.52f))
                                .border(1.dp, Color(0xFFD4E157).copy(alpha = 0.35f), CircleShape)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Eco,
                                contentDescription = "Farmer Digital",
                                tint = Color(0xFFD4E157),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(id = R.string.signup_badge),
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.4.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = stringResource(id = R.string.signup_title),
                            color = Color.White,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = stringResource(id = R.string.signup_subtitle),
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 15.sp,
                            lineHeight = 19.sp
                        )

                        Spacer(modifier = Modifier.height(22.dp))

                        OutlinedTextField(
                            value = fullName,
                            onValueChange = {
                                fullName = it
                                localError = null
                            },
                            placeholder = {
                                Text(
                                    stringResource(id = R.string.signup_name_hint),
                                    color = Color.White.copy(alpha = 0.65f),
                                    fontSize = 14.sp
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "Name Icon",
                                    tint = Color.White.copy(alpha = 0.85f)
                                )
                            },
                            singleLine = true,
                            enabled = !isLoading,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Text,
                                imeAction = ImeAction.Next
                            ),
                            keyboardActions = KeyboardActions(
                                onNext = { focusManager.moveFocus(FocusDirection.Down) }
                            ),
                            colors = fieldColors,
                            shape = fieldShape,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = phone,
                            onValueChange = {
                                phone = it
                                localError = null
                            },
                            placeholder = {
                                Text(
                                    stringResource(id = R.string.signup_email_hint),
                                    color = Color.White.copy(alpha = 0.65f),
                                    fontSize = 14.sp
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
                            enabled = !isLoading,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Next
                            ),
                            keyboardActions = KeyboardActions(
                                onNext = { focusManager.moveFocus(FocusDirection.Down) }
                            ),
                            colors = fieldColors,
                            shape = fieldShape,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = password,
                            onValueChange = {
                                password = it
                                localError = null
                            },
                            isError = errorMessage != null,
                            placeholder = {
                                Text(
                                    stringResource(id = R.string.signup_password_hint),
                                    color = Color.White.copy(alpha = 0.65f),
                                    fontSize = 14.sp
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
                                onDone = {
                                    focusManager.clearFocus()
                                    submitSignup()
                                }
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
                            enabled = !isLoading,
                            colors = fieldColors,
                            shape = fieldShape,
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Animated Error Banner
                        AnimatedVisibility(
                            visible = errorMessage != null,
                            enter = fadeIn(animationSpec = tween(220)) +
                                    expandVertically(animationSpec = tween(260)) +
                                    slideInVertically(initialOffsetY = { -it / 2 }),
                            exit = fadeOut(animationSpec = tween(180)) +
                                    shrinkVertically(animationSpec = tween(200))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 10.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFFB71C1C).copy(alpha = 0.38f))
                                    .border(
                                        width = 1.dp,
                                        color = Color(0xFFFF8A80).copy(alpha = 0.65f),
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ErrorOutline,
                                    contentDescription = "Error",
                                    tint = Color(0xFFFF8A80),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = errorMessage.orEmpty(),
                                    color = Color.White,
                                    fontSize = 12.5.sp,
                                    lineHeight = 17.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(22.dp))

                        // Animated Gradient Signup Button
                        Button(
                            onClick = {
                                focusManager.clearFocus()
                                submitSignup()
                            },
                            enabled = !isLoading,
                            interactionSource = buttonInteractionSource,
                            shape = fieldShape,
//                            colors = ButtonDefaults.buttonColors(
//                                containerColor = Color.Transparent,
//                                disabledContainerColor = Color.Gray.copy(alpha = 0.4f)
//                            ),
                            contentPadding = PaddingValues(),
                            elevation = ButtonDefaults.buttonElevation(
                                defaultElevation = 6.dp,
                                pressedElevation = 2.dp
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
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
                                    text = stringResource(id = R.string.signup_button),
                                    color = Color.White,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(id = R.string.signup_have_account),
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 13.5.sp
                            )
                            AnimatedContent(
                                targetState = isExitingToLogin,
                                transitionSpec = {
                                    (slideInHorizontally { -it / 2 } + fadeIn()) togetherWith
                                            (slideOutHorizontally { it / 2 } + fadeOut())
                                },
                                label = "loginTextSwitch"
                            ) { switching ->
                                Text(
                                    text = if (switching) stringResource(id = R.string.signup_switching) else stringResource(id = R.string.signup_login_button),
                                    color = Color(0xFFD4E157),
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable(enabled = !isLoading) { handleLoginPress() }
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Text(
                            text = stringResource(id = R.string.signup_credit),
                            color = Color.White.copy(alpha = 0.65f),
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}