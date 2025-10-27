package com.dawid.frontend.index.v2.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.dawid.frontend.index.v2.controller.HomeViewModelv2
import com.dawid.frontend.index.v2.controller.WidgetType
import org.burnoutcrew.reorderable.ReorderableItem
import org.burnoutcrew.reorderable.detectReorderAfterLongPress
import org.burnoutcrew.reorderable.rememberReorderableLazyListState
import org.burnoutcrew.reorderable.reorderable

@Composable
fun HomeScreenV2(viewModel: HomeViewModelv2) {
    val widgets = viewModel.widgets.filter { it.isVisible }

    val reorderState = rememberReorderableLazyListState(onMove = { from, to ->
        viewModel.updateOrder(from.index, to.index)
    })

    LazyColumn(
        state = reorderState.listState,
        modifier = Modifier
            .reorderable(reorderState)
            .detectReorderAfterLongPress(reorderState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        itemsIndexed(widgets, key = { _, item -> item.type.name }) { _, config ->
            ReorderableItem(reorderState, key = config.type.name) {
                    isDragging ->
                WidgetCard(
                    title = config.title,
                    onClick = {  },
                    onEdit = { /* otwórz ekran edycji */ },
                    onExpand = { /* fullscreen config */ },
                    onDragHandle = { /* w tym przykładzie drag działa przez long press */ },
                    modifier = Modifier
                ) {
                    when (config.type) {
                        WidgetType.MACROS -> MacroContent()
                        WidgetType.RECENT -> MacroContent()
                        WidgetType.ACTIONS -> MacroContent()
                        WidgetType.RECIPES -> MacroContent()
                        WidgetType.STORAGE -> MacroContent()
                    }
                }
            }
        }
    }
}


@Composable
fun MacroContent() {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        ProgressRow("Białko", 120, 160)
        ProgressRow("Tłuszcze", 60, 100)
        ProgressRow("Węgle", 240, 300)
    }
}

@Composable
fun ProgressRow(label: String, value: Int, goal: Int) {
    val progress = value.toFloat() / goal
    Column {
        Row (
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            androidx.compose.material3.Text(label, color = MaterialTheme.colorScheme.onSurface)
            androidx.compose.material3.Text("$value / $goal g", color = MaterialTheme.colorScheme.onSurface)
        }
        LinearProgressIndicator(
        progress = { progress.coerceIn(0f, 1f) },
        modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp),
        color = MaterialTheme.colorScheme.primary,
        trackColor = ProgressIndicatorDefaults.linearTrackColor,
        strokeCap = ProgressIndicatorDefaults.LinearStrokeCap,
        )
    }
}