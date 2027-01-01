/*
 * Unitto is a calculator for Android
 * Copyright (c) 2023-2025 Elshan Agaev
 * Copyright (c) 2027 Bolle (changes) - https://github.com/Bolle1987
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package digital.boll.rechner.feature.timezone

import digital.boll.rechner.core.ui.EditorDialog
import digital.boll.rechner.core.ui.showWholeWhenFocused
import android.icu.text.LocaleDisplayNames
import android.icu.text.TimeZoneNames
import android.icu.util.TimeZone
import android.icu.util.ULocale
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import digital.boll.rechner.core.common.regionName
import digital.boll.rechner.core.designsystem.ExpressivePreview
import digital.boll.rechner.core.designsystem.LocalLocale
import digital.boll.rechner.core.designsystem.icons.symbols.Add
import digital.boll.rechner.core.designsystem.icons.symbols.Delete
import digital.boll.rechner.core.designsystem.icons.symbols.DragHandle
import digital.boll.rechner.core.designsystem.icons.symbols.Symbols
import digital.boll.rechner.core.designsystem.shapes.Sizes
import digital.boll.rechner.core.model.timezone.FavoriteZone
import digital.boll.rechner.core.model.timezone.UTC_TIME_ZONE_IDS
import digital.boll.rechner.core.ui.DrawerButton
import digital.boll.rechner.core.ui.EmptyScreen
import digital.boll.rechner.core.ui.HeaderTitle
import digital.boll.rechner.core.ui.Labelled
import digital.boll.rechner.core.ui.ScaffoldWithTopBar
import digital.boll.rechner.core.ui.SwipeBox
import digital.boll.rechner.core.ui.SwipeSide
import digital.boll.rechner.core.ui.datetimepicker.TimePickerDialog
import digital.boll.rechner.feature.timezone.components.FavoriteTimeZoneItem
import digital.boll.rechner.feature.timezone.components.UserTimeZone
import java.time.ZonedDateTime
import kotlinx.coroutines.android.awaitFrame
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.common_cancel
import rechner.core.common.generated.resources.common_delete
import rechner.core.common.generated.resources.common_label
import rechner.core.common.generated.resources.common_save
import rechner.core.common.generated.resources.reorder_down
import rechner.core.common.generated.resources.reorder_handle
import rechner.core.common.generated.resources.reorder_up
import rechner.core.common.generated.resources.time_zone_add_title
import rechner.core.common.generated.resources.time_zone_deleted
import rechner.core.common.generated.resources.time_zone_title
import rechner.core.common.generated.resources.time_zone_undo

@Composable
internal fun TimeZoneRoute(openDrawer: () -> Unit, navigateToAddTimeZone: (ZonedDateTime) -> Unit) {
  val viewModel: TimeZoneViewModel = koinViewModel()
  when (val uiState = viewModel.uiState.collectAsStateWithLifecycle().value) {
    TimeZoneUIState.Loading -> EmptyScreen()
    is TimeZoneUIState.Ready -> {
      TimeZoneScreen(
        uiState = uiState,
        openDrawer = openDrawer,
        navigateToAddTimeZone = navigateToAddTimeZone,
        setCurrentTime = viewModel::setCurrentTime,
        setSelectedTime = viewModel::setSelectedTime,
        onDragEnd = viewModel::updatePosition,
        delete = viewModel::delete,
        restore = viewModel::restore,
        updateLabel = viewModel::updateLabel,
        selectTimeZone = viewModel::selectTimeZone,
        setDialogState = viewModel::setDialogState,
      )
    }
  }
}

@Composable
private fun TimeZoneScreen(
  uiState: TimeZoneUIState.Ready,
  openDrawer: () -> Unit,
  navigateToAddTimeZone: (ZonedDateTime) -> Unit,
  setCurrentTime: () -> Unit,
  setSelectedTime: (ZonedDateTime) -> Unit,
  onDragEnd: (updatedList: List<FavoriteZone>, tz: FavoriteZone) -> Unit,
  delete: (FavoriteZone) -> Unit,
  restore: (FavoriteZone) -> Unit,
  updateLabel: (FavoriteZone, String) -> Unit,
  selectTimeZone: (FavoriteZone?) -> Unit,
  setDialogState: (TimeZoneDialogState) -> Unit,
) {
  val snackbarHostState = remember { SnackbarHostState() }
  val coroutineScope = rememberCoroutineScope()
  val undoLabel = stringResource(Res.string.time_zone_undo)
  val deleteLabel = stringResource(Res.string.common_delete)
  val deleteWithUndo: (FavoriteZone, String) -> Unit = { item, name ->
    delete(item)
    coroutineScope.launch {
      snackbarHostState.currentSnackbarData?.dismiss()
      val result =
        snackbarHostState.showSnackbar(
          message = getString(Res.string.time_zone_deleted, name),
          actionLabel = undoLabel,
          duration = SnackbarDuration.Short,
        )
      if (result == SnackbarResult.ActionPerformed) restore(item)
    }
  }
  val utcZone =
    remember(uiState.userTimeZone) {
      if (uiState.userTimeZone.id in UTC_TIME_ZONE_IDS) null
      else FavoriteZone(TimeZone.getTimeZone("UTC"), position = -1, label = "")
    }
  val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
  var currentUserTime by
    remember(uiState.customUserTime) {
      mutableStateOf(uiState.customUserTime ?: uiState.userTimeZone.timeNow())
    }

  val locale = ULocale.forLocale(LocalLocale.current)

  val timeZoneNames = remember(locale) { TimeZoneNames.getInstance(locale) }
  val localeDisplayNames = remember(locale) { LocaleDisplayNames.getInstance(locale) }

  LaunchedEffect(uiState.customUserTime) {
    while ((uiState.customUserTime == null) and isActive) {
      currentUserTime = uiState.userTimeZone.timeNow()
      // update time every 5 seconds
      delay(USER_TIME_UPDATE_FREQUENCY_MS)
    }
  }

  var mutableFavorites by
    remember(uiState.favorites) {
      mutableStateOf(uiState.favorites.filter { it.timeZone.id !in UTC_TIME_ZONE_IDS })
    }
  val lazyListState = rememberLazyListState()
  val moveLabel = stringResource(Res.string.reorder_handle)
  val upLabel = stringResource(Res.string.reorder_up)
  val downLabel = stringResource(Res.string.reorder_down)
  val current by rememberUpdatedState(mutableFavorites)
  var dragged by remember { mutableStateOf<String?>(null) }
  var offset by remember { mutableFloatStateOf(0f) }
  fun move(item: FavoriteZone, to: Int) {
    mutableFavorites = mutableFavorites.toMutableList().apply {
      remove(item)
      add(to, item)
    }
  }

  ScaffoldWithTopBar(
    title = { HeaderTitle(stringResource(Res.string.time_zone_title)) },
    navigationIcon = { DrawerButton(openDrawer) },
    floatingActionButton = {
      // Hidden while the snackbar shows, so the snackbar sits at the bottom and not above the button.
      AnimatedVisibility(
        visible = snackbarHostState.currentSnackbarData == null,
        enter = fadeIn(),
        exit = fadeOut(),
      ) {
        val add = stringResource(Res.string.time_zone_add_title)
        Labelled(add) {
          FloatingActionButton(onClick = { navigateToAddTimeZone(currentUserTime) }) {
            Icon(imageVector = Symbols.Add, contentDescription = add)
          }
        }
      }
    },
    floatingActionButtonPosition = FabPosition.End,
    scrollBehavior = scrollBehavior,
    snackbarHost = {
      SnackbarHost(snackbarHostState) {
        Snackbar(
          it,
          containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
          contentColor = MaterialTheme.colorScheme.onSurface,
          actionColor = MaterialTheme.colorScheme.primary,
        )
      }
    },
  ) { padding ->
    LazyColumn(
      state = lazyListState,
      modifier = Modifier.fillMaxSize(),
      contentPadding =
        padding + PaddingValues(start = Sizes.large, end = Sizes.large, bottom = 96.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      item(key = "user time", contentType = ContentType.USER_TIME) {
        Column {
          UserTimeZone(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            userTime = currentUserTime,
            onClick = { setDialogState(TimeZoneDialogState.UserTimePicker(currentUserTime)) },
            onResetClick = setCurrentTime,
            showReset = uiState.customUserTime != null,
          )
          if (utcZone != null) {
            val isSelected = uiState.selectedTimeZone == utcZone
            FavoriteTimeZoneItem(
              modifier = Modifier.clip(TileShape).background(MaterialTheme.colorScheme.surfaceBright),
              item = utcZone,
              fromTime = currentUserTime,
              expanded = isSelected,
              onClick = { selectTimeZone(if (isSelected) null else utcZone) },
              onDelete = {},
              onLabelClick = {},
              onPrimaryClick = { offsetTime ->
                setDialogState(TimeZoneDialogState.FavoriteTimePicker(utcZone, offsetTime, currentUserTime))
              },
              isDragging = false,
              timeZoneNames = timeZoneNames,
              localeDisplayNames = localeDisplayNames,
              removable = false,
            )
          }
        }
      }

      itemsIndexed(
        items = mutableFavorites,
        key = { _, item -> item.timeZone.id },
        contentType = { _, _ -> ContentType.ITEM },
      ) { index, item ->
        var height by remember { mutableIntStateOf(1) }
        val isDragging = dragged == item.timeZone.id
        val isSelected = uiState.selectedTimeZone == item
        val background =
          if (isDragging) MaterialTheme.colorScheme.surfaceContainerHighest
          else MaterialTheme.colorScheme.surfaceBright
        val moved = { onDragEnd(current, item) }
        val name =
          item.label.ifBlank { item.timeZone.regionName(timeZoneNames, localeDisplayNames) }
        SwipeBox(
          toRight =
            SwipeSide(Symbols.Delete, deleteLabel, destructive = true, removes = true) {
              deleteWithUndo(item, name)
            },
          toLeft = null,
          enabled = dragged == null,
          shape = TileShape,
          modifier =
            Modifier.animateItem(
                placementSpec =
                  if (isDragging) null
                  else
                    spring(
                      stiffness = Spring.StiffnessMediumLow,
                      visibilityThreshold = IntOffset.VisibilityThreshold,
                    )
              )
              .zIndex(if (isDragging) 1f else 0f)
              .graphicsLayer {
                translationY = if (isDragging) offset else 0f
                shadowElevation = if (isDragging) 8.dp.toPx() else 0f
                shape = TileShape
                clip = isDragging
              }
              .onSizeChanged { height = it.height },
        ) {
          FavoriteTimeZoneItem(
            modifier = Modifier.clip(TileShape).background(background),
            item = item,
            fromTime = currentUserTime,
            expanded = isSelected,
            onClick = { selectTimeZone(if (isSelected) null else item) },
            onDelete = { deleteWithUndo(item, name) },
            onLabelClick = { setDialogState(TimeZoneDialogState.LabelEditPicker(item)) },
            onPrimaryClick = { offsetTime ->
              setDialogState(TimeZoneDialogState.FavoriteTimePicker(item, offsetTime, currentUserTime))
            },
            isDragging = isDragging,
            timeZoneNames = timeZoneNames,
            localeDisplayNames = localeDisplayNames,
            handle = {
              Box(
                Modifier.size(48.dp)
                  .pointerInput(item.timeZone.id) {
                    detectVerticalDragGestures(
                      onDragStart = {
                        dragged = item.timeZone.id
                        offset = 0f
                      },
                      onDragEnd = {
                        dragged = null
                        offset = 0f
                        moved()
                      },
                      onDragCancel = {
                        dragged = null
                        offset = 0f
                        moved()
                      },
                    ) { change, amount ->
                      change.consume()
                      offset += amount
                      val at = current.indexOf(item)
                      if (offset > height / 2f && at < current.lastIndex) {
                        move(item, at + 1)
                        offset -= height
                      } else if (offset < -height / 2f && at > 0) {
                        move(item, at - 1)
                        offset += height
                      }
                    }
                  }
                  .semantics {
                    contentDescription = moveLabel
                    customActions = buildList {
                      if (index > 0) {
                        add(CustomAccessibilityAction(upLabel) { move(item, index - 1); moved(); true })
                      }
                      if (index < mutableFavorites.lastIndex) {
                        add(CustomAccessibilityAction(downLabel) { move(item, index + 1); moved(); true })
                      }
                    }
                  },
                contentAlignment = Alignment.Center,
              ) {
                Icon(Symbols.DragHandle, null)
              }
            },
          )
        }
      }
    }
  }

  TimeZoneDialog(
    dialogState = uiState.dialogState,
    currentUserTime = currentUserTime,
    setSelectedTime = setSelectedTime,
    setDialogState = setDialogState,
    updateLabel = updateLabel,
  )
}

@Composable
private fun TimeZoneDialog(
  dialogState: TimeZoneDialogState,
  currentUserTime: ZonedDateTime,
  setSelectedTime: (ZonedDateTime) -> Unit,
  setDialogState: (TimeZoneDialogState) -> Unit,
  updateLabel: (FavoriteZone, String) -> Unit,
) {
  when (dialogState) {
    is TimeZoneDialogState.UserTimePicker -> {
      TimePickerDialog(
        hour = currentUserTime.hour,
        minute = currentUserTime.minute,
        onConfirm = { hour, minute ->
          setSelectedTime(currentUserTime.withHour(hour).withMinute(minute))
          setDialogState(TimeZoneDialogState.Nothing)
        },
        onCancel = { setDialogState(TimeZoneDialogState.Nothing) },
      )
    }

    is TimeZoneDialogState.FavoriteTimePicker -> {
      TimePickerDialog(
        hour = dialogState.time.hour,
        minute = dialogState.time.minute,
        onConfirm = { hour, minute ->
          setSelectedTime(
            dialogState.timeZone.timeZone.pickedTime(dialogState.time, hour, minute, dialogState.userTime)
          )
          setDialogState(TimeZoneDialogState.Nothing)
        },
        onCancel = { setDialogState(TimeZoneDialogState.Nothing) },
      )
    }

    is TimeZoneDialogState.LabelEditPicker -> {
      val focusRequester = remember { FocusRequester() }
      val tfv by
        rememberSaveable(dialogState, stateSaver = TextFieldState.Saver) {
          mutableStateOf(
            TextFieldState(dialogState.timeZone.label, TextRange(dialogState.timeZone.label.length))
          )
        }
      EditorDialog(
        title = { Text(text = stringResource(Res.string.common_label)) },
        text = {
          OutlinedTextField(
            state = tfv,
            modifier = Modifier.focusRequester(focusRequester).showWholeWhenFocused(),
          )
          LaunchedEffect(Unit) {
            awaitFrame()
            focusRequester.requestFocus()
          }
        },
        confirmButton = {
          TextButton(
            onClick = {
              setDialogState(TimeZoneDialogState.Nothing)
              updateLabel(dialogState.timeZone, tfv.text.toString())
            },
            content = { Text(text = stringResource(Res.string.common_save)) },
            shapes = ButtonDefaults.shapes(),
          )
        },
        dismissButton = {
          TextButton(
            onClick = { setDialogState(TimeZoneDialogState.Nothing) },
            content = { Text(text = stringResource(Res.string.common_cancel)) },
            shapes = ButtonDefaults.shapes(),
          )
        },
        onDismissRequest = { setDialogState(TimeZoneDialogState.Nothing) },
      )
    }

    TimeZoneDialogState.Nothing -> Unit
  }
}

private val TileShape = RoundedCornerShape(Sizes.large)

private enum class ContentType {
  USER_TIME,
  ITEM,
}

private const val USER_TIME_UPDATE_FREQUENCY_MS = 5_000L

@Preview
@Composable
private fun PreviewTimeZoneScreen() = ExpressivePreview {
  TimeZoneScreen(
    uiState =
      TimeZoneUIState.Ready(
        favorites =
          TimeZone.getAvailableIDs().mapIndexed { index, tz ->
            FavoriteZone(
              timeZone = TimeZone.getTimeZone(tz),
              position = index,
              label = if (tz == "ACT") "label text" else "",
            )
          },
        customUserTime = null,
        userTimeZone = TimeZone.getTimeZone("Africa/Addis_Ababa"),
        selectedTimeZone = null,
        dialogState = TimeZoneDialogState.Nothing,
      ),
    openDrawer = {},
    navigateToAddTimeZone = {},
    setCurrentTime = {},
    setSelectedTime = {},
    onDragEnd = { _, _ -> },
    delete = {},
    restore = {},
    updateLabel = { _, _ -> },
    selectTimeZone = {},
    setDialogState = {},
  )
}
