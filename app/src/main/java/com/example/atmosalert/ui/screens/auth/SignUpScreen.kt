package com.example.atmosalert.ui.screens.auth

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.atmosalert.ui.components.OnboardingHeroIllustration
import com.example.atmosalert.ui.components.atmosGlowBackground
import com.example.atmosalert.ui.screens.onboarding.OnboardingIllustration
import com.example.atmosalert.ui.theme.AtmosTealPrimary
import com.example.atmosalert.ui.theme.OutlineSubtle
import com.example.atmosalert.ui.theme.PureWhite
import com.example.atmosalert.ui.theme.TextDark

private val SignUpBrandTint = Color(0xFF8CD0DC)
private val SignUpSubtitleLight = Color(0xFFC2DCE4)
private val SignUpAccentTeal = Color(0xFF0E5A6F)
private val SignUpLabelMuted = Color(0xFF475569)
private val SignUpIconMuted = Color(0xFF64748B)
private val SignUpPlaceholderMuted = Color(0xFF94A3B8)
private val SignUpErrorBg = Color(0xFFFEE2E2)
private val SignUpErrorText = Color(0xFFB91C1C)

@Composable
fun SignUpScreen(
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onRegisterClick: (
        email: String,
        password: String,
        confirmPassword: String,
        acceptedTerms: Boolean,
    ) -> Unit = { _, _, _, _ -> },
    onBackClick: () -> Unit = {},
    onSkipClick: () -> Unit = {},
    onLoginClick: () -> Unit = {},
    onTermsClick: () -> Unit = {},
    onClearError: () -> Unit = {},
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(value = false) }
    var confirmPasswordVisible by rememberSaveable { mutableStateOf(value = false) }
    var acceptedTerms by rememberSaveable { mutableStateOf(value = false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .atmosGlowBackground()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(bottom = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        SignUpTopBar(
            onBackClick = onBackClick,
            onSkipClick = onSkipClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            SignUpSparkleIcon(color = SignUpBrandTint)
            Text(
                text = "ATMOSALERT",
                color = SignUpBrandTint,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.6.sp,
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        OnboardingHeroIllustration(
            illustration = OnboardingIllustration.FORECAST,
            modifier = Modifier.size(width = 160.dp, height = 128.dp),
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Crear cuenta",
            color = PureWhite,
            fontSize = 28.sp,
            lineHeight = 34.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Únete para guardar tus zonas y alertas.",
            color = SignUpSubtitleLight,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp),
        )

        Spacer(modifier = Modifier.height(22.dp))

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(24.dp),
            color = PureWhite,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 22.dp),
            ) {
                SignUpLabeledField(
                    label = "Correo electrónico",
                    value = email,
                    onValueChange = {
                        email = it
                        onClearError()
                    },
                    enabled = !isLoading,
                    placeholder = "correo@ejemplo.com",
                    leadingIcon = { SignUpMailIcon() },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                    ),
                )

                Spacer(modifier = Modifier.height(14.dp))

                SignUpLabeledField(
                    label = "Contraseña",
                    value = password,
                    onValueChange = {
                        password = it
                        onClearError()
                    },
                    enabled = !isLoading,
                    placeholder = "••••••••••••",
                    leadingIcon = { SignUpLockIcon() },
                    trailingIcon = {
                        IconButton(
                            onClick = { passwordVisible = !passwordVisible },
                            enabled = !isLoading,
                            modifier = Modifier.size(32.dp),
                        ) {
                            SignUpEyeIcon(visible = passwordVisible)
                        }
                    },
                    visualTransformation = if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Next,
                    ),
                )

                Spacer(modifier = Modifier.height(14.dp))

                SignUpLabeledField(
                    label = "Confirmar contraseña",
                    value = confirmPassword,
                    onValueChange = {
                        confirmPassword = it
                        onClearError()
                    },
                    enabled = !isLoading,
                    placeholder = "••••••••••••",
                    leadingIcon = { SignUpLockIcon() },
                    trailingIcon = {
                        IconButton(
                            onClick = { confirmPasswordVisible = !confirmPasswordVisible },
                            enabled = !isLoading,
                            modifier = Modifier.size(32.dp),
                        ) {
                            SignUpEyeIcon(visible = confirmPasswordVisible)
                        }
                    },
                    visualTransformation = if (confirmPasswordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                    ),
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SignUpCheckbox(
                        checked = acceptedTerms,
                        onToggle = { acceptedTerms = !acceptedTerms },
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Acepto los ",
                        color = SignUpLabelMuted,
                        fontSize = 13.sp,
                        modifier = Modifier.clickable { acceptedTerms = !acceptedTerms },
                    )
                    Text(
                        text = "términos y políticas de privacidad",
                        color = SignUpAccentTeal,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .clickable(onClick = onTermsClick),
                    )
                }

                if (!errorMessage.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Surface(
                        color = SignUpErrorBg,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = errorMessage,
                            color = SignUpErrorText,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = {
                        onRegisterClick(email, password, confirmPassword, acceptedTerms)
                    },
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(26.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AtmosTealPrimary,
                        contentColor = PureWhite,
                    ),
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = PureWhite,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Text(
                            text = "Registrarse",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        SignUpArrowRightIcon(color = PureWhite)
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "¿Ya tienes cuenta? ",
                        color = SignUpLabelMuted,
                        fontSize = 14.sp,
                    )
                    Text(
                        text = "Iniciar sesión",
                        color = SignUpAccentTeal,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onLoginClick)
                            .padding(horizontal = 2.dp, vertical = 2.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SignUpTopBar(
    onBackClick: () -> Unit,
    onSkipClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable(role = Role.Button, onClick = onBackClick),
            contentAlignment = Alignment.Center,
        ) {
            SignUpArrowLeftIcon(color = PureWhite)
        }

        Text(
            text = "Saltar",
            color = SignUpBrandTint,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onSkipClick)
                .padding(horizontal = 8.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun SignUpLabeledField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    trailingIcon: (@Composable () -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
) {
    var isFocused by remember { mutableStateOf(value = false) }
    val shape = RoundedCornerShape(12.dp)
    val borderColor = if (isFocused) AtmosTealPrimary else OutlineSubtle

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(PureWhite)
            .border(width = 1.dp, color = borderColor, shape = shape)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leadingIcon()
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                color = SignUpLabelMuted,
                fontSize = 12.sp,
                lineHeight = 16.sp,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Box(contentAlignment = Alignment.CenterStart) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        color = SignUpPlaceholderMuted,
                        fontSize = 15.sp,
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    enabled = enabled,
                    singleLine = true,
                    textStyle = TextStyle(
                        color = TextDark,
                        fontSize = 15.sp,
                    ),
                    cursorBrush = SolidColor(AtmosTealPrimary),
                    visualTransformation = visualTransformation,
                    keyboardOptions = keyboardOptions,
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { isFocused = it.isFocused },
                )
            }
        }
        if (trailingIcon != null) {
            Spacer(modifier = Modifier.width(8.dp))
            trailingIcon()
        }
    }
}

@Composable
private fun SignUpCheckbox(
    checked: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(4.dp)
    Box(
        modifier = modifier
            .size(18.dp)
            .clip(shape)
            .background(if (checked) AtmosTealPrimary else PureWhite)
            .border(
                width = 1.5.dp,
                color = if (checked) AtmosTealPrimary else SignUpIconMuted,
                shape = shape,
            )
            .clickable(role = Role.Checkbox, onClick = onToggle),
        contentAlignment = Alignment.Center,
    ) {
        if (checked) {
            Canvas(modifier = Modifier.size(11.dp)) {
                val path = Path().apply {
                    moveTo(size.width * 0.14f, size.height * 0.52f)
                    lineTo(size.width * 0.42f, size.height * 0.80f)
                    lineTo(size.width * 0.88f, size.height * 0.24f)
                }
                drawPath(
                    path = path,
                    color = PureWhite,
                    style = Stroke(
                        width = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    ),
                )
            }
        }
    }
}

@Composable
private fun SignUpSparkleIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(18.dp)) {
        val w = size.width
        val h = size.height
        val star = Path().apply {
            moveTo(w * 0.48f, h * 0.08f)
            quadraticTo(w * 0.50f, h * 0.46f, w * 0.86f, h * 0.50f)
            quadraticTo(w * 0.50f, h * 0.54f, w * 0.48f, h * 0.92f)
            quadraticTo(w * 0.46f, h * 0.54f, w * 0.10f, h * 0.50f)
            quadraticTo(w * 0.46f, h * 0.46f, w * 0.48f, h * 0.08f)
            close()
        }
        drawPath(
            path = star,
            color = color,
            style = Stroke(width = 1.4.dp.toPx(), join = StrokeJoin.Round),
        )
        drawCircle(color = color, radius = 1.2.dp.toPx(), center = Offset(w * 0.82f, h * 0.22f))
        drawCircle(color = color, radius = 1.0.dp.toPx(), center = Offset(w * 0.20f, h * 0.80f))
    }
}

@Composable
private fun SignUpArrowLeftIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(22.dp)) {
        val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawLine(
            color = color,
            start = Offset(size.width * 0.80f, size.height * 0.5f),
            end = Offset(size.width * 0.20f, size.height * 0.5f),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
        val head = Path().apply {
            moveTo(size.width * 0.46f, size.height * 0.24f)
            lineTo(size.width * 0.20f, size.height * 0.5f)
            lineTo(size.width * 0.46f, size.height * 0.76f)
        }
        drawPath(head, color, style = stroke)
    }
}

@Composable
private fun SignUpArrowRightIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(18.dp)) {
        val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawLine(
            color = color,
            start = Offset(size.width * 0.20f, size.height * 0.5f),
            end = Offset(size.width * 0.80f, size.height * 0.5f),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
        val head = Path().apply {
            moveTo(size.width * 0.54f, size.height * 0.24f)
            lineTo(size.width * 0.80f, size.height * 0.5f)
            lineTo(size.width * 0.54f, size.height * 0.76f)
        }
        drawPath(head, color, style = stroke)
    }
}

@Composable
private fun SignUpMailIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(20.dp)) {
        val strokeWidth = 1.6.dp.toPx()
        val halfStroke = strokeWidth * 0.5f
        val rectTop = size.height * 0.20f
        val rectHeight = size.height * 0.60f
        val rectLeft = size.width * 0.10f
        val rectWidth = size.width * 0.80f
        drawRoundRect(
            color = SignUpIconMuted,
            topLeft = Offset(rectLeft, rectTop),
            size = Size(rectWidth, rectHeight),
            cornerRadius = CornerRadius(2.5.dp.toPx()),
            style = Stroke(width = strokeWidth),
        )
        val flap = Path().apply {
            moveTo(rectLeft + halfStroke, rectTop + halfStroke)
            lineTo(size.width * 0.5f, size.height * 0.54f)
            lineTo((rectLeft + rectWidth) - halfStroke, rectTop + halfStroke)
        }
        drawPath(
            path = flap,
            color = SignUpIconMuted,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}

@Composable
private fun SignUpLockIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(20.dp)) {
        val strokeWidth = 1.6.dp.toPx()
        val bodyTop = size.height * 0.44f
        val bodyLeft = size.width * 0.18f
        val bodyWidth = size.width * 0.64f
        val bodyHeight = size.height * 0.44f
        drawRoundRect(
            color = SignUpIconMuted,
            topLeft = Offset(bodyLeft, bodyTop),
            size = Size(bodyWidth, bodyHeight),
            cornerRadius = CornerRadius(3.dp.toPx()),
            style = Stroke(width = strokeWidth),
        )
        val shackle = Path().apply {
            moveTo(size.width * 0.32f, bodyTop)
            lineTo(size.width * 0.32f, size.height * 0.30f)
            cubicTo(
                size.width * 0.32f,
                size.height * 0.12f,
                size.width * 0.68f,
                size.height * 0.12f,
                size.width * 0.68f,
                size.height * 0.30f,
            )
            lineTo(size.width * 0.68f, bodyTop)
        }
        drawPath(
            path = shackle,
            color = SignUpIconMuted,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
        )
        drawCircle(
            color = SignUpIconMuted,
            radius = 1.4.dp.toPx(),
            center = Offset(size.width * 0.5f, bodyTop + (bodyHeight * 0.5f)),
        )
    }
}

@Composable
private fun SignUpEyeIcon(visible: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(20.dp)) {
        val strokeWidth = 1.6.dp.toPx()
        val eye = Path().apply {
            moveTo(size.width * 0.08f, size.height * 0.5f)
            quadraticTo(size.width * 0.5f, size.height * 0.14f, size.width * 0.92f, size.height * 0.5f)
            quadraticTo(size.width * 0.5f, size.height * 0.86f, size.width * 0.08f, size.height * 0.5f)
            close()
        }
        drawPath(
            path = eye,
            color = SignUpIconMuted,
            style = Stroke(width = strokeWidth, join = StrokeJoin.Round),
        )
        drawCircle(
            color = SignUpIconMuted,
            radius = size.width * 0.13f,
            center = Offset(size.width * 0.5f, size.height * 0.5f),
            style = Stroke(width = strokeWidth),
        )
        if (visible) {
            drawLine(
                color = SignUpIconMuted,
                start = Offset(size.width * 0.18f, size.height * 0.82f),
                end = Offset(size.width * 0.82f, size.height * 0.18f),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round,
            )
        }
    }
}
