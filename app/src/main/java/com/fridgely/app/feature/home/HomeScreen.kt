package com.fridgely.app.feature.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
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
import com.fridgely.app.core.theme.Frost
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
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    modifier = Modifier.weight(1f),
                    color = Olive,
                    style = MaterialTheme.typography.titleLarge
                )
                HeaderAction(
                    label = stringResource(R.string.home_suggestions),
                    onClick = onOpenSuggestions,
                    drawIcon = { drawSparkle(this, Olive) }
                )
                Spacer(Modifier.width(4.dp))
                HeaderAction(
                    label = stringResource(R.string.home_account),
                    onClick = onOpenAccount,
                    drawIcon = { drawAccount(this, Olive) }
                )
            }

            Spacer(Modifier.height(18.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = true)
                    .aspectRatio(0.72f)
                    .align(Alignment.CenterHorizontally)
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.2.dp, Olive.copy(alpha = 0.68f), RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                CompartmentPanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.39f),
                    label = stringResource(R.string.home_freezer),
                    accessibilityLabel = stringResource(R.string.home_freezer_action),
                    background = Frost,
                    onClick = onOpenFreezer,
                    shelfCount = 1
                )
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Olive.copy(alpha = 0.42f))
                )
                CompartmentPanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.61f),
                    label = stringResource(R.string.home_fridge),
                    accessibilityLabel = stringResource(R.string.home_fridge_action),
                    background = MaterialTheme.colorScheme.surface,
                    onClick = onOpenFridge,
                    shelfCount = 2
                )
            }

            Text(
                text = stringResource(R.string.home_open_hint),
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 16.dp, bottom = 8.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
            )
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
private fun CompartmentPanel(
    modifier: Modifier,
    label: String,
    accessibilityLabel: String,
    background: Color,
    onClick: () -> Unit,
    shelfCount: Int
) {
    val olive = Olive
    val density = LocalDensity.current
    val swipeThreshold = with(density) { 56.dp.toPx() }

    Box(
        modifier = modifier
            .background(background)
            .drawBehind {
                val inset = size.width * 0.09f
                val shelfStep = size.height * 0.27f
                repeat(shelfCount) { index ->
                    val y = size.height * 0.52f + shelfStep * index
                    if (y < size.height - 18.dp.toPx()) {
                        drawLine(
                            color = olive.copy(alpha = 0.19f),
                            start = Offset(inset, y),
                            end = Offset(size.width - inset, y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }
                }
                val handleX = size.width * 0.88f
                drawLine(
                    color = olive.copy(alpha = 0.55f),
                    start = Offset(handleX, size.height * 0.28f),
                    end = Offset(handleX, size.height * 0.66f),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
            .clickable(onClick = onClick)
            .pointerInput(onClick, swipeThreshold) {
                var leftDrag = 0f
                detectHorizontalDragGestures(
                    onHorizontalDrag = { change, dragAmount ->
                        if (dragAmount < 0) leftDrag += -dragAmount
                        change.consume()
                    },
                    onDragEnd = {
                        if (leftDrag >= swipeThreshold) onClick()
                        leftDrag = 0f
                    },
                    onDragCancel = { leftDrag = 0f }
                )
            }
            .semantics { contentDescription = accessibilityLabel },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.headlineSmall,
                color = Olive
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.home_compartment_open),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
            )
        }
    }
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
