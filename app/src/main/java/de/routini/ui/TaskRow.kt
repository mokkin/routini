package de.routini.ui

import android.content.res.Configuration
import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.routini.data.Task
import de.routini.data.routines
import de.routini.ui.theme.RoutiniTheme

private const val DONE_ALPHA = 0.55f

/** Eine Aufgabe: Piktogramm(e) links, Text, großes Ankreuzfeld rechts. Die ganze Zeile ist antippbar. */
@Composable
fun TaskRow(task: Task, done: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(20.dp)
    val contentAlpha by animateFloatAsState(if (done) DONE_ALPHA else 1f, label = "contentAlpha")
    val container by animateColorAsState(
        if (done) MaterialTheme.colorScheme.surfaceContainerLow else MaterialTheme.colorScheme.surfaceContainerHigh,
        label = "container",
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(container)
            .toggleable(value = done, role = Role.Checkbox, onValueChange = { onToggle() })
            .heightIn(min = 104.dp)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // Kachel bleibt weiß, nur das Piktogramm wird bei „erledigt“ blasser.
            task.images.forEach { PictogramTile(it, imageAlpha = contentAlpha) }
        }
        Spacer(Modifier.width(16.dp))
        Text(
            text = stringResource(task.text),
            modifier = Modifier
                .weight(1f)
                .alpha(contentAlpha),
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 22.sp,
            lineHeight = 28.sp,
            fontWeight = FontWeight.Medium,
        )
        Spacer(Modifier.width(8.dp))
        BigCheckbox(checked = done)
    }
}

/**
 * Piktogramm (schwarz auf transparent/weiß) immer auf weißer, abgerundeter Kachel –
 * so bleibt es auch im dunklen Design unverändert gut sichtbar.
 */
@Composable
fun PictogramTile(@DrawableRes image: Int, modifier: Modifier = Modifier, imageAlpha: Float = 1f) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .size(80.dp)
            .clip(shape)
            .background(Color.White)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .padding(4.dp),
    ) {
        Image(
            painter = painterResource(image),
            contentDescription = null, // Der Text daneben beschreibt die Aufgabe.
            modifier = Modifier.fillMaxSize(), // 72 dp
            contentScale = ContentScale.Fit,
            alpha = imageAlpha,
        )
    }
}

/** Großes Ankreuzfeld: 56 dp Fläche, 44 dp Kästchen. Rein optisch – die Zeile übernimmt das Antippen. */
@Composable
fun BigCheckbox(checked: Boolean, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(10.dp)
    val fill by animateColorAsState(if (checked) colors.primary else Color.Transparent, label = "fill")
    Box(modifier = modifier.size(56.dp), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(shape)
                .background(fill)
                .border(3.dp, if (checked) colors.primary else colors.outline, shape),
        ) {
            if (checked) {
                Canvas(Modifier.fillMaxSize()) {
                    drawCheckMark(colors.onPrimary, strokeWidth = 5.dp.toPx())
                }
            }
        }
    }
}

@Preview(name = "Zeile – hell", showBackground = true, widthDp = 380)
@Composable
private fun TaskRowPreview() {
    RoutiniTheme(darkTheme = false) {
        Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TaskRow(previewTasks[0], done = false, onToggle = {})
            TaskRow(previewTasks[1], done = true, onToggle = {})
            TaskRow(previewTasks[14], done = false, onToggle = {})
        }
    }
}

@Preview(
    name = "Zeile – dunkel",
    showBackground = true,
    backgroundColor = 0xFF000000,
    widthDp = 380,
    uiMode = Configuration.UI_MODE_NIGHT_YES or Configuration.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun TaskRowDarkPreview() {
    RoutiniTheme(darkTheme = true) {
        Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TaskRow(previewTasks[0], done = false, onToggle = {})
            TaskRow(previewTasks[1], done = true, onToggle = {})
        }
    }
}

private val previewTasks get() = routines.first().tasks
