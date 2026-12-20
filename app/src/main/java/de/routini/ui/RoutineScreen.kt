package de.routini.ui

import android.content.res.Configuration
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import de.routini.R
import de.routini.data.routines
import de.routini.domain.RoutineLogic
import de.routini.ui.theme.RoutiniTheme

@Composable
fun RoutineRoute(viewModel: RoutineViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    RoutineApp(
        state = state,
        onToggle = viewModel::toggle,
        onSelectRoutine = viewModel::selectRoutine,
        onRestart = viewModel::restart,
        onBackToList = viewModel::dismissCelebration,
        onSaveName = viewModel::setPersonName,
    )
}

@Composable
fun RoutineApp(
    state: RoutineUiState,
    onToggle: (String) -> Unit,
    onSelectRoutine: (String) -> Unit,
    onRestart: () -> Unit,
    onBackToList: () -> Unit,
    onSaveName: (String) -> Unit,
    animateCelebration: Boolean = true,
) {
    var confirmRestart by rememberSaveable { mutableStateOf(false) }
    var editName by rememberSaveable { mutableStateOf(false) }
    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        val routine = state.routine
        if (!state.loaded || routine == null) return@Box
        AnimatedContent(
            targetState = state.showCelebration,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "screen",
        ) { celebrate ->
            if (celebrate) {
                DoneScreen(
                    personName = state.personName,
                    doneText = stringResource(routine.doneText),
                    onBackToList = onBackToList,
                    onRestart = { confirmRestart = true },
                    animate = animateCelebration,
                )
            } else {
                RoutineScreen(
                    state = state,
                    onToggle = onToggle,
                    onSelectRoutine = onSelectRoutine,
                    onRestartClick = { confirmRestart = true },
                    onSettingsClick = { editName = true },
                )
            }
        }
        if (confirmRestart) {
            RestartDialog(
                routineTitle = stringResource(routine.title),
                onConfirm = {
                    confirmRestart = false
                    onRestart()
                },
                onDismiss = { confirmRestart = false },
            )
        }
    }
    if (editName) {
        NameDialog(
            initial = state.personName,
            onSave = {
                editName = false
                onSaveName(it)
            },
            onDismiss = { editName = false },
        )
    }
}

@Composable
private fun RoutineScreen(
    state: RoutineUiState,
    onToggle: (String) -> Unit,
    onSelectRoutine: (String) -> Unit,
    onRestartClick: () -> Unit,
    onSettingsClick: () -> Unit,
) {
    val routine = state.routine ?: return
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    Column(
        Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)),
    ) {
        Header(state, onSelectRoutine, onRestartClick, onSettingsClick)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 16.dp + bottomInset),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(routine.tasks, key = { "${routine.id}/${it.id}" }) { task ->
                TaskRow(task = task, done = task.id in state.doneIds, onToggle = { onToggle(task.id) })
            }
        }
    }
}

@Composable
private fun Header(
    state: RoutineUiState,
    onSelectRoutine: (String) -> Unit,
    onRestartClick: () -> Unit,
    onSettingsClick: () -> Unit,
) {
    val routine = state.routine ?: return
    val colors = MaterialTheme.colorScheme
    val animatedProgress by animateFloatAsState(state.progress.fraction, label = "progress")
    val title = if (state.personName.isBlank()) {
        stringResource(R.string.app_name)
    } else {
        stringResource(R.string.greeting, state.personName)
    }
    Column(Modifier.padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = title,
                modifier = Modifier
                    .weight(1f)
                    .semantics { heading() },
                color = colors.onBackground,
                fontSize = 28.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            IconButton(onClick = onSettingsClick, modifier = Modifier.size(56.dp)) {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = stringResource(R.string.settings),
                    modifier = Modifier.size(30.dp),
                    tint = colors.onSurfaceVariant,
                )
            }
        }
        if (state.routines.size > 1) {
            val switcherLabel = stringResource(R.string.routine_switcher)
            Row(
                modifier = Modifier
                    .padding(top = 4.dp, end = 8.dp)
                    .horizontalScroll(rememberScrollState())
                    .selectableGroup()
                    .semantics { contentDescription = switcherLabel },
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                state.routines.forEach { r ->
                    FilterChip(
                        selected = r.id == routine.id,
                        onClick = { onSelectRoutine(r.id) },
                        label = { Text(stringResource(r.title), fontSize = 18.sp) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }
        } else {
            Text(
                text = stringResource(routine.title),
                color = colors.onSurfaceVariant,
                fontSize = 18.sp,
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.padding(end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.progress_text, state.progress.done, state.progress.total),
                modifier = Modifier
                    .weight(1f)
                    .semantics { liveRegion = LiveRegionMode.Polite },
                color = colors.onBackground,
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.width(8.dp))
            OutlinedButton(onClick = onRestartClick, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.restart), fontSize = 18.sp)
            }
        }
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
                .padding(end = 8.dp)
                .fillMaxWidth()
                .height(14.dp),
            color = colors.primary,
            trackColor = colors.surfaceContainerHigh,
            strokeCap = StrokeCap.Round,
            gapSize = 0.dp,
            drawStopIndicator = {},
        )
    }
}

@Composable
private fun RestartDialog(routineTitle: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.restart_dialog_title)) },
        text = { Text(stringResource(R.string.restart_dialog_text, routineTitle), fontSize = 18.sp) },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(stringResource(R.string.restart_confirm), fontSize = 18.sp) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel), fontSize = 18.sp) }
        },
    )
}

@Composable
private fun NameDialog(initial: String, onSave: (String) -> Unit, onDismiss: () -> Unit) {
    // Cursor steht am Ende eines bereits eingetragenen Namens.
    var name by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(initial, selection = TextRange(initial.length)))
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.name_dialog_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.text.length <= RoutineLogic.MAX_NAME_LENGTH) name = it },
                    label = { Text(stringResource(R.string.name_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Done,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(stringResource(R.string.name_dialog_hint), fontSize = 16.sp)
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(name.text) }) { Text(stringResource(R.string.save), fontSize = 18.sp) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel), fontSize = 18.sp) }
        },
    )
}

private fun previewState(doneCount: Int, name: String): RoutineUiState {
    val routine = routines.first()
    val done = routine.tasks.take(doneCount).map { it.id }.toSet()
    return RoutineUiState(
        loaded = true,
        routines = routines,
        routine = routine,
        doneIds = done,
        progress = RoutineLogic.progress(done, routine),
        personName = name,
    )
}

@Preview(name = "Liste – hell", showBackground = true, widthDp = 380, heightDp = 800)
@Composable
private fun RoutinePreview() {
    RoutiniTheme(darkTheme = false) {
        RoutineApp(previewState(7, "Lena"), {}, {}, {}, {}, {})
    }
}

@Preview(
    name = "Liste – dunkel, ohne Namen",
    showBackground = true,
    widthDp = 380,
    heightDp = 800,
    uiMode = Configuration.UI_MODE_NIGHT_YES or Configuration.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun RoutineDarkPreview() {
    RoutiniTheme(darkTheme = true) {
        RoutineApp(previewState(3, ""), {}, {}, {}, {}, {})
    }
}
