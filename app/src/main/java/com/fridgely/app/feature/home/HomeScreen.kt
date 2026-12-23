package com.fridgely.app.feature.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.fridgely.app.FridgelyApplication
import com.fridgely.app.R
import com.fridgely.app.core.theme.FridgelyTheme
import com.fridgely.app.core.theme.FridgeOlive
import com.fridgely.app.core.theme.Olive
import com.fridgely.app.domain.rules.genitive
import com.fridgely.app.navigation.Routes

@Composable
fun HomeRoute(nav: NavHostController) {
    val context = LocalContext.current
    val application = context.applicationContext as FridgelyApplication
    val user by application.appContainer.authRepository.currentUser.collectAsState(initial = null)
    val firstName = user?.fullName?.trim()?.split(Regex("\\s+"))?.firstOrNull().orEmpty()
    val title = if (firstName.isEmpty()) {
        stringResource(R.string.home_title_default)
    } else {
        stringResource(R.string.home_title, genitive(firstName))
    }

    HomeScreen(
        title = title,
        onOpenFreezer = { nav.navigate(Routes.FREEZER) { launchSingleTop = true } },
        onOpenFridge = { nav.navigate(Routes.FRIDGE) { launchSingleTop = true } },
        onOpenSuggestions = { nav.navigate(Routes.SUGGESTIONS) { launchSingleTop = true } },
        onOpenAccount = { nav.navigate(Routes.ACCOUNT) { launchSingleTop = true } }
    )
}

@Composable
private fun HomeScreen(
    title: String,
    onOpenFreezer: () -> Unit,
    onOpenFridge: () -> Unit,
    onOpenSuggestions: () -> Unit,
    onOpenAccount: () -> Unit
) {
    Surface(color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().height(56.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title.replaceFirstChar {
                        it.uppercase(java.util.Locale.forLanguageTag("tr-TR"))
                    },
                    modifier = Modifier.weight(1f),
                    color = Olive,
                    style = MaterialTheme.typography.titleLarge
                )
                HeaderAction(stringResource(R.string.home_suggestions), onOpenSuggestions) {
                    drawSparkle(this, Olive)
                }
                Spacer(Modifier.width(4.dp))
                HeaderAction(stringResource(R.string.home_account), onOpenAccount) {
                    drawAccount(this, Olive)
                }
            }

            Spacer(Modifier.height(18.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .aspectRatio(0.72f)
                    .align(Alignment.CenterHorizontally)
            ) {
                Canvas(Modifier.fillMaxSize()) { drawCartoonFridge() }
                Column(Modifier.fillMaxSize()) {
                    FridgeDoor(
                        Modifier.weight(0.39f).fillMaxWidth(),
                        stringResource(R.string.home_freezer_action),
                        onOpenFreezer
                    )
                    FridgeDoor(
                        Modifier.weight(0.61f).fillMaxWidth(),
                        stringResource(R.string.home_fridge_action),
                        onOpenFridge
                    )
                }
            }
        }
    }
}

@Composable
private fun HeaderAction(
    label: String,
    onClick: () -> Unit,
    drawIcon: androidx.compose.ui.graphics.drawscope.DrawScope.() -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(44.dp)
            .semantics { contentDescription = label }
    ) {
        Canvas(Modifier.size(23.dp), onDraw = drawIcon)
    }
}

@Composable
private fun FridgeDoor(modifier: Modifier, label: String, onClick: () -> Unit) {
    val density = LocalDensity.current
    val swipeThreshold = with(density) { 56.dp.toPx() }
    Box(
        modifier = modifier
            .pointerInput(onClick, swipeThreshold) {
                var leftDrag = 0f
                detectHorizontalDragGestures(
                    onHorizontalDrag = { change, amount ->
                        if (amount < 0) leftDrag += -amount
                        change.consume()
                    },
                    onDragEnd = {
                        if (leftDrag >= swipeThreshold) onClick()
                        leftDrag = 0f
                    },
                    onDragCancel = { leftDrag = 0f }
                )
            }
            .clickable(onClick = onClick)
            .semantics { contentDescription = label }
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCartoonFridge() {
    val w = size.width
    val h = size.height
    val outline = Color(0xFF29291F)
    val base = FridgeOlive
    val light = Color(0xFF858C4E)
    val edge = w * 0.12f
    val right = w * 0.87f
    val top = h * 0.07f
    val bottom = h * 0.94f
    val split = h * 0.405f
    val radius = w * 0.055f

    drawRoundRect(
        color = base,
        topLeft = Offset(edge, top),
        size = Size(right - edge, split - top),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius)
    )
    drawRoundRect(
        color = base,
        topLeft = Offset(edge, split - h * 0.012f),
        size = Size(right - edge, bottom - split + h * 0.012f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius)
    )
    drawRoundRect(
        color = light.copy(alpha = 0.55f),
        topLeft = Offset(edge + w * 0.025f, top + h * 0.012f),
        size = Size(w * 0.035f, bottom - top - h * 0.025f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.02f)
    )
    drawRoundRect(
        color = light.copy(alpha = 0.42f),
        topLeft = Offset(w * 0.72f, top + h * 0.02f),
        size = Size(w * 0.09f, split - top - h * 0.04f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.045f)
    )

    val stroke = w * 0.012f
    drawRoundRect(
        color = outline,
        topLeft = Offset(edge, top),
        size = Size(right - edge, split - top),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius),
        style = Stroke(stroke)
    )
    drawRoundRect(
        color = outline,
        topLeft = Offset(edge, split),
        size = Size(right - edge, bottom - split),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius),
        style = Stroke(stroke)
    )
    drawRect(
        color = base,
        topLeft = Offset(right - stroke, top + radius),
        size = Size(stroke * 2f, bottom - top - radius * 2f)
    )
    drawLine(outline, Offset(edge + stroke, split), Offset(right - stroke, split), stroke)
    drawLine(
        light,
        Offset(edge + stroke * 2, split + h * 0.008f),
        Offset(right - stroke * 2, split + h * 0.008f),
        stroke * 0.45f
    )

    val handleX = edge + w * 0.09f
    drawRoundRect(
        outline,
        Offset(handleX, top + h * 0.055f),
        Size(w * 0.06f, h * 0.19f),
        androidx.compose.ui.geometry.CornerRadius(w * 0.025f)
    )
    drawRoundRect(
        light,
        Offset(handleX + w * 0.012f, top + h * 0.065f),
        Size(w * 0.012f, h * 0.17f),
        androidx.compose.ui.geometry.CornerRadius(w * 0.006f)
    )
    drawRoundRect(
        outline,
        Offset(handleX, split + h * 0.045f),
        Size(w * 0.06f, h * 0.24f),
        androidx.compose.ui.geometry.CornerRadius(w * 0.025f)
    )
    drawRoundRect(
        light,
        Offset(handleX + w * 0.012f, split + h * 0.058f),
        Size(w * 0.012f, h * 0.21f),
        androidx.compose.ui.geometry.CornerRadius(w * 0.006f)
    )

    drawLine(
        light.copy(alpha = 0.48f),
        Offset(w * 0.48f, top + h * 0.08f),
        Offset(w * 0.65f, top + h * 0.23f),
        w * 0.008f,
        StrokeCap.Round
    )
    drawLine(
        light.copy(alpha = 0.48f),
        Offset(w * 0.43f, split + h * 0.12f),
        Offset(w * 0.67f, split + h * 0.34f),
        w * 0.008f,
        StrokeCap.Round
    )
    drawLine(
        light.copy(alpha = 0.38f),
        Offset(w * 0.56f, split + h * 0.43f),
        Offset(w * 0.76f, split + h * 0.52f),
        w * 0.007f,
        StrokeCap.Round
    )
}

private fun drawSparkle(
    scope: androidx.compose.ui.graphics.drawscope.DrawScope,
    color: Color
) = with(scope) {
    val centerX = size.width * 0.47f
    val centerY = size.height * 0.48f
    val star = Path().apply {
        moveTo(centerX, size.height * 0.06f)
        lineTo(size.width * 0.59f, centerY * 0.82f)
        lineTo(size.width * 0.94f, centerY)
        lineTo(size.width * 0.59f, centerY * 1.18f)
        lineTo(centerX, size.height * 0.94f)
        lineTo(size.width * 0.35f, centerY * 1.18f)
        lineTo(size.width * 0.02f, centerY)
        lineTo(size.width * 0.35f, centerY * 0.82f)
        close()
    }
    drawPath(star, color, style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round))
    drawCircle(color, radius = 1.2.dp.toPx(), center = Offset(size.width * 0.88f, size.height * 0.16f))
}

private fun drawAccount(
    scope: androidx.compose.ui.graphics.drawscope.DrawScope,
    color: Color
) = with(scope) {
    val stroke = 1.8.dp.toPx()
    drawCircle(
        color = color,
        radius = size.minDimension * 0.17f,
        center = Offset(size.width / 2f, size.height * 0.32f),
        style = Stroke(width = stroke)
    )
    drawArc(
        color = color,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(size.width * 0.16f, size.height * 0.45f),
        size = Size(size.width * 0.68f, size.height * 0.48f),
        style = Stroke(width = stroke, cap = StrokeCap.Round)
    )
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    FridgelyTheme {
        HomeScreen(
            title = stringResource(R.string.home_title, genitive("Ahmet")),
            onOpenFreezer = {},
            onOpenFridge = {},
            onOpenSuggestions = {},
            onOpenAccount = {}
        )
    }
}
