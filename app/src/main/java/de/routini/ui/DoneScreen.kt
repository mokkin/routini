package de.routini.ui

import android.content.res.Configuration
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.routini.R
import de.routini.ui.theme.RoutiniTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Abschluss-Bildschirm: Kreis „ploppt“ auf, Haken zeichnet sich. Kurze Animation, keine Töne. */
@Composable
fun DoneScreen(
    personName: String,
    doneText: String,
    onBackToList: () -> Unit,
    onRestart: () -> Unit,
    animate: Boolean = true,
) {
    val scale = remember { Animatable(if (animate) 0f else 1f) }
    val check = remember { Animatable(if (animate) 0f else 1f) }
    LaunchedEffect(Unit) {
        launch { scale.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessLow)) }
        launch {
            delay(250)
            check.animateTo(1f, tween(durationMillis = 600))
        }
    }
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(180.dp)
                .graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                }
                .background(colors.primary, CircleShape),
        ) {
            Canvas(Modifier.fillMaxSize()) {
                drawCheckMark(colors.onPrimary, strokeWidth = 16.dp.toPx(), progress = check.value)
            }
        }
        Spacer(Modifier.height(32.dp))
        Column(
            modifier = Modifier.semantics(mergeDescendants = true) {},
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = if (personName.isBlank()) {
                    stringResource(R.string.done_title)
                } else {
                    stringResource(R.string.done_title_name, personName)
                },
                textAlign = TextAlign.Center,
                color = colors.onBackground,
                fontSize = 44.sp,
                lineHeight = 52.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = doneText,
                color = colors.onBackground,
                fontSize = 26.sp,
                lineHeight = 34.sp,
                textAlign = TextAlign.Center,
            )
        }
        Spacer(Modifier.height(48.dp))
        Button(
            onClick = onBackToList,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp),
        ) { Text(stringResource(R.string.done_back_to_list), fontSize = 20.sp) }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = onRestart,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp),
        ) { Text(stringResource(R.string.restart), fontSize = 20.sp) }
    }
}

@Preview(name = "Fertig – hell", showBackground = true, widthDp = 380, heightDp = 800)
@Composable
private fun DoneScreenPreview() {
    RoutiniTheme(darkTheme = false) {
        Box(Modifier.background(MaterialTheme.colorScheme.background)) {
            DoneScreen(
                personName = "Lena",
                doneText = stringResource(R.string.done_text_schultag),
                onBackToList = {},
                onRestart = {},
                animate = false,
            )
        }
    }
}

@Preview(
    name = "Fertig – dunkel",
    showBackground = true,
    widthDp = 380,
    heightDp = 800,
    uiMode = Configuration.UI_MODE_NIGHT_YES or Configuration.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun DoneScreenDarkPreview() {
    RoutiniTheme(darkTheme = true) {
        Box(Modifier.background(MaterialTheme.colorScheme.background)) {
            DoneScreen(
                personName = "Lena",
                doneText = stringResource(R.string.done_text_schultag),
                onBackToList = {},
                onRestart = {},
                animate = false,
            )
        }
    }
}
