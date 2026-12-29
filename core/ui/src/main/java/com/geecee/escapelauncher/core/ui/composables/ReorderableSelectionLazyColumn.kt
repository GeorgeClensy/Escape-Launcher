package com.geecee.escapelauncher.core.ui.composables

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.geecee.escapelauncher.core.ui.R
import com.geecee.escapelauncher.core.ui.composables.settings.SettingsButton
import com.geecee.escapelauncher.core.ui.composables.settings.SettingsSpacer
import com.geecee.escapelauncher.core.ui.utils.conditionalNavigationBarsPadding
import kotlinx.coroutines.delay
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState
import kotlin.time.Duration.Companion.seconds

private val GroupEdgeCornerRadius = 24.dp
private val DefaultCornerRadius = 8.dp

/**
 * A simplified reorderable selection column that recreates BulkManager functionality.
 */
@Composable
fun <T> ReorderableSelectionLazyColumn(
    modifier: Modifier = Modifier,
    items: List<T>,
    selectedItems: List<T>,
    id: (T) -> Any,
    label: (T) -> String,
    onItemSelected: (item: T, isSelected: Boolean) -> Unit,
    onItemMoved: (fromIndex: Int, toIndex: Int) -> Unit,
    onSelectionRestored: ((selectedItems: List<T>) -> Unit)? = null,
    reorderEnabled: Boolean = false,
    searchEnabled: Boolean = true,
    searchPlaceholder: String = stringResource(R.string.search),
    selectedSectionTitle: String? = stringResource(R.string.selected_items),
    unselectedSectionTitle: String? = stringResource(R.string.available),
    title: String? = null,
    onBackClicked: (() -> Unit)? = null,
    hideBack: Boolean = false,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    topPadding: Boolean = true,
    showItemActionButton: Boolean = false,
    lessUndoButtonBottomPadding: Boolean = false,
    noUndoButtonNavigationBarPadding: Boolean = false,
    onItemActionClick: (item: T) -> Unit = {}
) {
    val lazyListState = rememberLazyListState()
    val localSelectedItems = remember { mutableStateListOf<T>() }

    var searchQuery by remember { mutableStateOf("") }
    var undoAction by remember { mutableStateOf<UndoAction<T>?>(null) }
    var undoVisible by remember { mutableStateOf(false) }
    var undoActionId by remember { mutableIntStateOf(0) }
    var dragStartSnapshot by remember { mutableStateOf<List<T>?>(null) }

    val canReorder = reorderEnabled && searchQuery.isBlank()

    fun registerUndo(action: UndoAction<T>) {
        undoAction = action
        undoVisible = true
        undoActionId++
    }

    // Initial and external sync
    LaunchedEffect(selectedItems) {
        if (selectedItems.map(id) != localSelectedItems.map(id)) {
            localSelectedItems.clear()
            localSelectedItems.addAll(selectedItems)
        }
    }

    val displayData by remember(items, selectedSectionTitle, unselectedSectionTitle) {
        derivedStateOf {
            val query = searchQuery.trim()
            val matchesQuery: (T) -> Boolean = {
                query.isEmpty() || label(it).contains(query, ignoreCase = true)
            }

            val selectedIds = localSelectedItems.mapTo(HashSet()) { id(it) }
            val visibleSelected = localSelectedItems.filter(matchesQuery)
            val visibleUnselected = items.filter { id(it) !in selectedIds && matchesQuery(it) }

            val combined = buildList {
                if (visibleSelected.isNotEmpty()) {
                    selectedSectionTitle?.let {
                        add(ListEntry.Subhead(title = it, key = "subhead_selected"))
                    }
                    visibleSelected.forEach {
                        add(ListEntry.Item(it, isSelected = true))
                    }
                }
                if (visibleSelected.isNotEmpty() && visibleUnselected.isNotEmpty()) {
                    add(ListEntry.Spacer)
                }
                if (visibleUnselected.isNotEmpty()) {
                    unselectedSectionTitle?.let {
                        add(ListEntry.Subhead(title = it, key = "subhead_unselected"))
                    }
                    visibleUnselected.forEach {
                        add(ListEntry.Item(it, isSelected = false))
                    }
                }
            }

            val bounds = BoundaryIds(
                firstSelectedId = visibleSelected.firstOrNull()?.let(id),
                lastSelectedId = visibleSelected.lastOrNull()?.let(id),
                firstUnselectedId = visibleUnselected.firstOrNull()?.let(id),
                lastUnselectedId = visibleUnselected.lastOrNull()?.let(id)
            )

            combined to bounds
        }
    }

    val (combinedItems, boundaryIds) = displayData

    val reorderableState = rememberReorderableLazyListState(lazyListState) { from, to ->
        if (!canReorder) return@rememberReorderableLazyListState

        val fromIndex = localSelectedItems.indexOfFirst { selectedKey(id(it)) == from.key }
        val toIndex = localSelectedItems.indexOfFirst { selectedKey(id(it)) == to.key }

        if (fromIndex == -1 || toIndex == -1 || fromIndex == toIndex) {
            return@rememberReorderableLazyListState
        }

        val initialSelection = dragStartSnapshot ?: localSelectedItems.toList().also {
            dragStartSnapshot = it
        }

        val movedItem = localSelectedItems.removeAt(fromIndex)
        localSelectedItems.add(toIndex, movedItem)
        onItemMoved(fromIndex, toIndex)

        val movedId = id(movedItem)
        val startIdx = initialSelection.indexOfFirst { id(it) == movedId }
        val endIdx = localSelectedItems.indexOfFirst { id(it) == movedId }
        if (startIdx != -1 && endIdx != -1 && startIdx != endIdx) {
            registerUndo(
                UndoAction.Move(
                    item = movedItem,
                    selectionBefore = initialSelection,
                    fromIndex = startIdx,
                    toIndex = endIdx
                )
            )
        }
    }

    val isDraggingAny = reorderableState.isAnyItemDragging
    val undoBarVisible = undoVisible && undoAction != null && !isDraggingAny

    LaunchedEffect(isDraggingAny) {
        if (!isDraggingAny) dragStartSnapshot = null
    }

    LaunchedEffect(undoActionId, undoVisible, isDraggingAny) {
        if (undoVisible && !isDraggingAny) {
            delay(4.seconds)
            undoVisible = false
        }
    }

    fun performUndo() {
        val action = undoAction ?: return
        undoVisible = false
        val restoredSelection = action.selectionBefore
        localSelectedItems.clear()
        localSelectedItems.addAll(restoredSelection)

        if (onSelectionRestored != null) {
            onSelectionRestored(restoredSelection)
        } else {
            when (action) {
                is UndoAction.Toggle -> onItemSelected(action.item, !action.wasSelected)
                is UndoAction.Move -> onItemMoved(action.toIndex, action.fromIndex)
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            state = lazyListState,
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.Start
        ) {
            if (title != null && onBackClicked != null) {
                item(key = "header") {
                    EscapeHeader(
                        goBack = onBackClicked,
                        title = title,
                        hideBack = hideBack,
                        color = titleColor,
                        padding = topPadding
                    )
                }
            }

            if (searchEnabled) {
                item(key = "search") {
                    ListSearchBar(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        placeholder = searchPlaceholder,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }
            }

            if (searchQuery.isNotBlank() && combinedItems.isEmpty()) {
                item(key = "empty") {
                    EscapeSubhead(
                        title = stringResource(R.string.no_results),
                        topPadding = 0.dp
                    )
                }
            }

            items(
                items = combinedItems, key = { entry ->
                    when (entry) {
                        is ListEntry.Subhead -> entry.key
                        is ListEntry.Item -> {
                            val entryId = id(entry.item)
                            if (entry.isSelected) selectedKey(entryId) else unselectedKey(entryId)
                        }

                        ListEntry.Spacer -> "spacer"
                    }
                }) { entry ->
                when (entry) {
                    is ListEntry.Subhead -> EscapeSubhead(
                        title = entry.title, topPadding = 0.dp, modifier = Modifier.animateItem()
                    )

                    ListEntry.Spacer -> SettingsSpacer(
                        Modifier.height(16.dp)
                    )

                    is ListEntry.Item -> {
                        val item = entry.item
                        val isSelected = entry.isSelected
                        val itemId = id(item)
                        val itemKey = if (isSelected) selectedKey(itemId) else unselectedKey(itemId)

                        val isTopOfGroup = if (isSelected) {
                            boundaryIds.firstSelectedId == itemId
                        } else {
                            boundaryIds.firstUnselectedId == itemId
                        }
                        val isBottomOfGroup = if (isSelected) {
                            boundaryIds.lastSelectedId == itemId
                        } else {
                            boundaryIds.lastUnselectedId == itemId
                        }

                        val hasDragHandle = canReorder && isSelected
                        val hasTrailingButton = showItemActionButton || hasDragHandle

                        ReorderableItem(reorderableState, key = itemKey) { isDragging ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min)
                                    .then(if (!isDragging) Modifier.animateItem() else Modifier)
                            ) {
                                SettingsButton(
                                    label = label(item),
                                    onClick = {
                                        val selectionBefore = localSelectedItems.toList()
                                        if (isSelected) {
                                            localSelectedItems.removeAll { id(it) == itemId }
                                        } else {
                                            localSelectedItems.add(item)
                                        }
                                        onItemSelected(item, isSelected)
                                        registerUndo(
                                            UndoAction.Toggle(
                                                item = item,
                                                selectionBefore = selectionBefore,
                                                wasSelected = isSelected
                                            )
                                        )
                                    },
                                    isTopOfGroup = isTopOfGroup,
                                    isBottomOfGroup = isBottomOfGroup,
                                    modifier = Modifier.weight(1f),
                                    alwaysHardEndSide = hasTrailingButton
                                )

                                AnimatedVisibility(
                                    visible = showItemActionButton,
                                    enter = expandHorizontally(
                                        animationSpec = tween(200), expandFrom = Alignment.End
                                    ) + fadeIn(animationSpec = tween(200)),
                                    exit = shrinkHorizontally(
                                        animationSpec = tween(200), shrinkTowards = Alignment.End
                                    ) + fadeOut(animationSpec = tween(200)),
                                    modifier = Modifier.fillMaxHeight()
                                ) {
                                    TrailingIconButton(
                                        icon = Icons.AutoMirrored.Rounded.OpenInNew,
                                        contentDescription = stringResource(R.string.action),
                                        roundTopEnd = isTopOfGroup && !hasDragHandle,
                                        roundBottomEnd = isBottomOfGroup && !hasDragHandle,
                                        modifier = Modifier.clickable { onItemActionClick(item) })
                                }

                                AnimatedVisibility(
                                    visible = hasDragHandle,
                                    enter = expandHorizontally(
                                        animationSpec = tween(200), expandFrom = Alignment.End
                                    ) + fadeIn(animationSpec = tween(200)),
                                    exit = shrinkHorizontally(
                                        animationSpec = tween(200), shrinkTowards = Alignment.End
                                    ) + fadeOut(animationSpec = tween(200)),
                                    modifier = Modifier.fillMaxHeight()
                                ) {
                                    TrailingIconButton(
                                        icon = Icons.Rounded.DragHandle,
                                        contentDescription = stringResource(R.string.reorder),
                                        roundTopEnd = isTopOfGroup,
                                        roundBottomEnd = isBottomOfGroup,
                                        modifier = Modifier.draggableHandle(
                                            onDragStarted = {
                                                dragStartSnapshot = localSelectedItems.toList()
                                                undoVisible = false
                                            })
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item(key = "footer_spacer") {
                SettingsSpacer()
            }

            // Lets you get to the bottom ones when the keyboard is open
            item(key = "keyboard_scroll") {
                Spacer(
                    modifier = Modifier.imePadding()
                )
            }
        }

        UndoBar(
            visible = undoBarVisible,
            onUndo = ::performUndo,
            bottomPadding = if (lessUndoButtonBottomPadding) 8.dp else 16.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .conditionalNavigationBarsPadding(enabled = !noUndoButtonNavigationBarPadding)
        )
    }
}

@Composable
private fun ListSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val isImeVisible = WindowInsets.isImeVisible
    LaunchedEffect(isImeVisible) {
        if (!isImeVisible) {
            focusManager.clearFocus()
        }
    }

    TextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text(placeholder) },
        singleLine = true,
        leadingIcon = {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                modifier = Modifier
                    .padding(start = 16.dp, end = 4.dp)
                    .size(32.dp)
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = {
                        onQueryChange("")
                        focusManager.clearFocus()
                    }, modifier = Modifier
                        .padding(start = 4.dp, end = 16.dp)
                        .size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close, contentDescription = stringResource(R.string.clear_search)
                    )
                }
            }
        },
        shape = CircleShape,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent
        ),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
private fun TrailingIconButton(
    icon: ImageVector,
    contentDescription: String,
    roundTopEnd: Boolean,
    roundBottomEnd: Boolean,
    modifier: Modifier = Modifier
) {
    val topEndRadius by animateDpAsState(
        targetValue = if (roundTopEnd) GroupEdgeCornerRadius else DefaultCornerRadius,
        animationSpec = tween(200),
        label = "topEndRadius"
    )
    val bottomEndRadius by animateDpAsState(
        targetValue = if (roundBottomEnd) GroupEdgeCornerRadius else DefaultCornerRadius,
        animationSpec = tween(200),
        label = "bottomEndRadius"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxHeight()
    ) {
        Spacer(modifier = Modifier.width(2.dp))

        Box(
            modifier = Modifier
                .fillMaxHeight()
                .aspectRatio(1f)
                .padding(vertical = 1.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = DefaultCornerRadius,
                        topEnd = topEndRadius,
                        bottomStart = DefaultCornerRadius,
                        bottomEnd = bottomEndRadius
                    )
                )
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .then(modifier),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun UndoBar(
    visible: Boolean, onUndo: () -> Unit, bottomPadding: Dp, modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut(),
        modifier = modifier
    ) {
        Surface(
            modifier = Modifier.padding(
                start = 16.dp, end = 16.dp, top = 12.dp, bottom = bottomPadding
            ),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.inverseSurface,
            contentColor = MaterialTheme.colorScheme.inverseOnSurface,
            shadowElevation = 3.dp
        ) {
            TextButton(
                onClick = onUndo, colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.inversePrimary
                )
            ) {
                Text(
                    text = stringResource(R.string.undo),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(20.dp)
                )
            }
        }
    }
}

private fun selectedKey(id: Any) = "sel_$id"
private fun unselectedKey(id: Any) = "avail_$id"

private sealed interface UndoAction<T> {
    val item: T
    val selectionBefore: List<T>

    data class Toggle<T>(
        override val item: T, override val selectionBefore: List<T>, val wasSelected: Boolean
    ) : UndoAction<T>

    data class Move<T>(
        override val item: T,
        override val selectionBefore: List<T>,
        val fromIndex: Int,
        val toIndex: Int
    ) : UndoAction<T>
}

private sealed interface ListEntry<out T> {
    data class Subhead(val title: String, val key: String) : ListEntry<Nothing>
    data class Item<T>(val item: T, val isSelected: Boolean) : ListEntry<T>
    data object Spacer : ListEntry<Nothing>
}

private data class BoundaryIds(
    val firstSelectedId: Any?,
    val lastSelectedId: Any?,
    val firstUnselectedId: Any?,
    val lastUnselectedId: Any?
)