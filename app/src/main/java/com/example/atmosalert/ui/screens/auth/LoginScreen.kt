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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.atmosalert.ui.components.atmosGlowBackground
import com.example.atmosalert.ui.theme.OutlineSubtle
import com.example.atmosalert.ui.theme.PureWhite
import com.example.atmosalert.ui.theme.TextDark

private val LoginBrandTint = Color(0xFF7CC5D3)
private val LoginSubtitleLight = Color(0xFFB7D3DC)
private val LoginAccentTeal = Color(0xFF106A80)
private val LoginHeadingDark = Color(0xFF0B2E3A)
private val LoginBodyMuted = Color(0xFF5A6B77)
private val LoginInputBackground = Color(0xFFEDF2F7)
private val LoginIconMuted = Color(0xFF64748B)
private val LoginPlaceholderMuted = Color(0xFF94A3B8)
private val LoginCloudFill = Color(0xFFF1F3F8)
private val LoginCloudOutline = Color(0xFF0A2A35)
private val LoginErrorBg = Color(0xFFFEE2E2)
private val LoginErrorText = Color(0xFFB91C1C)

@Composable
fun LoginScreen(
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onLoginClick: (email: String, password: String, rememberMe: Boolean) -> Unit = { _, _, _ -> },
    onBackClick: () -> Unit = {},
    onForgotPasswordClick: () -> Unit = {},
    onCreateAccountClick: () -> Unit = {},
    onClearError: () -> Unit = {},
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(value = false) }
    var rememberMe by rememberSaveable { mutableStateOf(value = true) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = TextDark,
        unfocusedTextColor = TextDark,
        focusedBorderColor = LoginAccentTeal,
        unfocusedBorderColor = OutlineSubtle,
        focusedContainerColor = LoginInputBackground,
        unfocusedContainerColor = LoginInputBackground,
        cursorColor = LoginAccentTeal,
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .atmosGlowBackground()
            .imePadding(),
    ) {
        LoginHeroHeader(
            onBackClick = onBackClick,
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = PureWhite,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 26.dp, vertical = 26.dp),
            ) {
                Text(
                    text = "BIENVENIDO DE NUEVO",
                    color = LoginAccentTeal,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.1.sp,
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Inicia sesión",
                    color = LoginHeadingDark,
                    fontSize = 27.sp,
                    lineHeight = 32.sp,
                    fontWeight = FontWeight.Bold,
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Accede para guardar tus lugares y recibir alertas.",
                    color = LoginBodyMuted,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                )

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = "Correo electrónico",
                    color = TextDark,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        onClearError()
                    },
                    enabled = !isLoading,
                    placeholder = {
                        Text(
                            text = "tucorreo@ejemplo.com",
                            color = LoginPlaceholderMuted,
                        )
                    },
                    leadingIcon = { MailIcon() },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                    ),
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Contraseña",
                    color = TextDark,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        onClearError()
                    },
                    enabled = !isLoading,
                    placeholder = {
                        Text(
                            text = "••••••••••••",
                            color = LoginPlaceholderMuted,
                        )
                    },
                    leadingIcon = { LockIcon() },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            EyeIcon(visible = passwordVisible)
                        }
                    },
                    singleLine = true,
                    visualTransformation = if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                    ),
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(role = Role.Checkbox) { rememberMe = !rememberMe }
                            .padding(vertical = 4.dp, horizontal = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        LoginCheckbox(checked = rememberMe)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Recordarme",
                            color = TextDark,
                            fontSize = 14.sp,
                        )
                    }

                    Text(
                        text = "¿Olvidaste tu contraseña?",
                        color = LoginAccentTeal,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onForgotPasswordClick)
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                    )
                }

                if (!errorMessage.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Surface(
                        color = LoginErrorBg,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = errorMessage,
                            color = LoginErrorText,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                Button(
                    onClick = { onLoginClick(email, password, rememberMe) },
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LoginAccentTeal,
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
                            text = "Entrar",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        ArrowRightIcon(color = PureWhite)
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "¿No tienes cuenta? ",
                        color = LoginBodyMuted,
                        fontSize = 14.sp,
                    )
                    Text(
                        text = "Crear una cuenta",
                        color = LoginAccentTeal,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onCreateAccountClick)
                            .padding(horizontal = 2.dp, vertical = 2.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun LoginHeroHeader(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(PureWhite)
                    .clickable(role = Role.Button, onClick = onBackClick),
                contentAlignment = Alignment.Center,
            ) {
                ArrowLeftIcon(color = LoginAccentTeal)
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                SparkleBrandIcon(color = LoginBrandTint)
                Text(
                    text = "ATMOSALERT",
                    color = LoginBrandTint,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.6.sp,
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        LoginRainCloudIllustration()

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "El clima a tu favor,\ntodos los días.",
            color = PureWhite,
            fontSize = 27.sp,
            lineHeight = 33.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Crea tu cuenta y recibe información del clima\npensada para tus planes.",
            color = LoginSubtitleLight,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(14.dp))
    }
}

@Composable
private fun LoginRainCloudIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(width = 132.dp, height = 104.dp)) {
        val unit = size.width / 160f
        scale(scale = unit, pivot = Offset.Zero) {
            val outline = 3.2f
            val offset = Offset(20f, 6f)
            val circles = listOf(
                Offset(28f, 46f) to 20f,
                Offset(58f, 32f) to 29f,
                Offset(90f, 48f) to 20f,
            )
            val rectTopLeft = offset + Offset(8f, 40f)
            val rectSize = Size(102f, 32f)
            val corner = 16f

            circles.forEach { (c, r) -> drawCircle(LoginCloudOutline, r + outline, offset + c) }
            drawRoundRect(
                color = LoginCloudOutline,
                topLeft = rectTopLeft - Offset(outline, outline),
                size = Size(rectSize.width + (outline * 2), rectSize.height + (outline * 2)),
                cornerRadius = CornerRadius(corner + outline),
            )

            circles.forEach { (c, r) -> drawCircle(LoginCloudFill, r, offset + c) }
            drawRoundRect(
                color = LoginCloudFill,
                topLeft = rectTopLeft,
                size = rectSize,
                cornerRadius = CornerRadius(corner),
            )

            // 4 trazos verticales de lluvia bajo la nube
            drawLine(
                color = PureWhite.copy(alpha = 0.65f),
                start = Offset(52f, 94f),
                end = Offset(52f, 108f),
                strokeWidth = 4.5f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = PureWhite.copy(alpha = 0.55f),
                start = Offset(70f, 90f),
                end = Offset(70f, 108f),
                strokeWidth = 4.5f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = PureWhite.copy(alpha = 0.25f),
                start = Offset(88f, 104f),
                end = Offset(88f, 118f),
                strokeWidth = 4.5f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = PureWhite.copy(alpha = 0.95f),
                start = Offset(106f, 92f),
                end = Offset(106f, 110f),
                strokeWidth = 4.5f,
                cap = StrokeCap.Round,
            )
        }
    }
}

@Composable
private fun LoginCheckbox(
    checked: Boolean,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(4.dp)
    Box(
        modifier = modifier
            .size(20.dp)
            .clip(shape)
            .background(if (checked) LoginAccentTeal else PureWhite)
            .border(
                width = 1.5.dp,
                color = if (checked) LoginAccentTeal else OutlineSubtle,
                shape = shape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (checked) {
            Canvas(modifier = Modifier.size(12.dp)) {
                val path = Path().apply {
                    moveTo(size.width * 0.14f, size.height * 0.52f)
                    lineTo(size.width * 0.42f, size.height * 0.80f)
                    lineTo(size.width * 0.88f, size.height * 0.24f)
                }
                drawPath(
                    path = path,
                    color = PureWhite,
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
            }
        }
    }
}

@Composable
private fun SparkleBrandIcon(color: Color, modifier: Modifier = Modifier) {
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
private fun ArrowLeftIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(20.dp)) {
        val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawLine(color, Offset(size.width * 0.78f, size.height * 0.5f), Offset(size.width * 0.22f, size.height * 0.5f), stroke.width, StrokeCap.Round)
        val head = Path().apply {
            moveTo(size.width * 0.48f, size.height * 0.24f)
            lineTo(size.width * 0.22f, size.height * 0.5f)
            lineTo(size.width * 0.48f, size.height * 0.76f)
        }
        drawPath(head, color, style = stroke)
    }
}

@Composable
private fun ArrowRightIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(18.dp)) {
        val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawLine(color, Offset(size.width * 0.2f, size.height * 0.5f), Offset(size.width * 0.8f, size.height * 0.5f), stroke.width, StrokeCap.Round)
        val head = Path().apply {
            moveTo(size.width * 0.54f, size.height * 0.24f)
            lineTo(size.width * 0.8f, size.height * 0.5f)
            lineTo(size.width * 0.54f, size.height * 0.76f)
        }
        drawPath(head, color, style = stroke)
    }
}

@Composable
private fun MailIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(20.dp)) {
        val strokeWidth = 1.6.dp.toPx()
        val rectTop = size.height * 0.20f
        val rectHeight = size.height * 0.60f
        val rectLeft = size.width * 0.10f
        val rectWidth = size.width * 0.80f
        drawRoundRect(
            color = LoginIconMuted,
            topLeft = Offset(rectLeft, rectTop),
            size = Size(rectWidth, rectHeight),
            cornerRadius = CornerRadius(2.5.dp.toPx()),
            style = Stroke(width = strokeWidth),
        )
        val flap = Path().apply {
            val halfStroke = strokeWidth * 0.5f
            moveTo(rectLeft + halfStroke, rectTop + halfStroke)
            lineTo(size.width * 0.5f, size.height * 0.54f)
            lineTo((rectLeft + rectWidth) - halfStroke, rectTop + halfStroke)
        }
        drawPath(
            path = flap,
            color = LoginIconMuted,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}

@Composable
private fun LockIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(20.dp)) {
        val strokeWidth = 1.6.dp.toPx()
        val bodyTop = size.height * 0.44f
        val bodyLeft = size.width * 0.18f
        val bodyWidth = size.width * 0.64f
        val bodyHeight = size.height * 0.44f
        drawRoundRect(
            color = LoginIconMuted,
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
            color = LoginIconMuted,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
        )
        drawCircle(
            color = LoginIconMuted,
            radius = 1.4.dp.toPx(),
            center = Offset(size.width * 0.5f, bodyTop + (bodyHeight * 0.5f)),
        )
    }
}

@Composable
private fun EyeIcon(visible: Boolean, modifier: Modifier = Modifier) {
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
            color = LoginIconMuted,
            style = Stroke(width = strokeWidth, join = StrokeJoin.Round),
        )
        drawCircle(
            color = LoginIconMuted,
            radius = size.width * 0.13f,
            center = Offset(size.width * 0.5f, size.height * 0.5f),
            style = Stroke(width = strokeWidth),
        )
        if (visible) {
            drawLine(
                color = LoginIconMuted,
                start = Offset(size.width * 0.18f, size.height * 0.82f),
                end = Offset(size.width * 0.82f, size.height * 0.18f),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round,
            )
        }
    }
}
