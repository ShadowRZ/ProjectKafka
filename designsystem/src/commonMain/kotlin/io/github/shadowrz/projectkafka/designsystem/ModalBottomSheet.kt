package io.github.shadowrz.projectkafka.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.shadowrz.projectkafka.designsystem.preview.KafkaPreview
import io.github.shadowrz.projectkafka.designsystem.preview.PreviewKafka

/**
 * Custom ModalBottomSheet that:
 * 1. Workarounds [https://issuetracker.google.com/issues/283843380](https://issuetracker.google.com/issues/283843380)
 * 2. If we haven't provided a custom drag handle, use the default drag handle without ripple.
 *
 * @see androidx.compose.material3.ModalBottomSheet
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModalBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden),
    shape: Shape = BottomSheetDefaults.ExpandedShape,
    containerColor: Color = BottomSheetDefaults.ContainerColor,
    contentColor: Color = contentColorFor(containerColor),
    tonalElevation: Dp = if (isSystemInDarkTheme()) BottomSheetDefaults.Elevation else 0.dp,
    scrimColor: Color = BottomSheetDefaults.ScrimColor,
    dragHandle: @Composable (() -> Unit)? = { BottomSheetDefaults.DragHandle() },
    contentWindowInsets: @Composable () -> WindowInsets = { BottomSheetDefaults.modalWindowInsets },
    content: @Composable ColumnScope.() -> Unit,
) {
    val safeSheetState =
        if (LocalInspectionMode.current) {
            SheetState(previewSheetState())
        } else {
            sheetState
        }

    val rippleConfiguration = LocalRippleConfiguration.current

    CompositionLocalProvider(LocalRippleConfiguration provides null) {
        androidx.compose.material3.ModalBottomSheet(
            onDismissRequest = onDismissRequest,
            modifier = modifier,
            sheetState = safeSheetState.inner,
            shape = shape,
            containerColor = containerColor,
            contentColor = contentColor,
            tonalElevation = tonalElevation,
            scrimColor = scrimColor,
            dragHandle = dragHandle,
            contentWindowInsets = contentWindowInsets,
        ) {
            CompositionLocalProvider(LocalRippleConfiguration provides rippleConfiguration) {
                content()
            }
        }
    }
}

/** Possible values of [SheetState]. */
enum class SheetValue {
    /** The sheet is not visible. */
    Hidden,

    /** The sheet is visible at full height. */
    Expanded,

    /** The sheet is partially visible. */
    PartiallyExpanded,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun rememberBottomSheetState(
    initialValue: SheetValue,
    enabledValues: Set<SheetValue> = setOf(SheetValue.Hidden, SheetValue.PartiallyExpanded, SheetValue.Expanded),
    confirmValueChange: (SheetValue) -> Boolean = { true },
): SheetState {
    val inner =
        androidx.compose.material3.rememberBottomSheetState(
            initialValue = initialValue.toAndroidX(),
            enabledValues = enabledValues.map { it.toAndroidX() }.toSet(),
            confirmValueChange = { confirmValueChange(it.toDesignSystem()) },
        )

    return SheetState(inner)
}

/** Wrapped `SheetState`. */
@Stable
@OptIn(ExperimentalMaterial3Api::class)
class SheetState(internal val inner: androidx.compose.material3.SheetState) {
    val currentValue: SheetValue
        get() = inner.currentValue.toDesignSystem()

    val targetValue: SheetValue
        get() = inner.targetValue.toDesignSystem()

    val isVisible: Boolean
        get() = inner.isVisible

    val isAnimationRunning: Boolean
        get() = inner.isAnimationRunning

    fun requireOffset(): Float = inner.requireOffset()

    val hasExpandedState: Boolean
        get() = inner.hasExpandedState

    val hasPartiallyExpandedState: Boolean
        get() = inner.hasPartiallyExpandedState

    suspend fun expand() = inner.expand()

    suspend fun partialExpand() = inner.partialExpand()

    suspend fun show() = inner.show()

    suspend fun hide() = inner.hide()
}

@OptIn(ExperimentalMaterial3Api::class)
private fun androidx.compose.material3.SheetValue.toDesignSystem(): SheetValue =
    when (this) {
        androidx.compose.material3.SheetValue.Hidden -> SheetValue.Hidden
        androidx.compose.material3.SheetValue.Expanded -> SheetValue.Expanded
        androidx.compose.material3.SheetValue.PartiallyExpanded -> SheetValue.PartiallyExpanded
    }

@OptIn(ExperimentalMaterial3Api::class)
private fun SheetValue.toAndroidX(): androidx.compose.material3.SheetValue =
    when (this) {
        SheetValue.Hidden -> androidx.compose.material3.SheetValue.Hidden
        SheetValue.Expanded -> androidx.compose.material3.SheetValue.Expanded
        SheetValue.PartiallyExpanded -> androidx.compose.material3.SheetValue.PartiallyExpanded
    }

@OptIn(ExperimentalMaterial3Api::class)
private fun previewSheetState() =
    androidx.compose.material3.SheetState(
        enabledValues = setOf(androidx.compose.material3.SheetValue.Expanded),
        initialValue = androidx.compose.material3.SheetValue.Expanded,
        positionalThreshold = { 1f },
        velocityThreshold = { 1f },
    )

@OptIn(ExperimentalMaterial3Api::class)
@Composable
@PreviewKafka
internal fun PreviewModalBottomSheet() = KafkaPreview {
    Box(modifier = Modifier.fillMaxSize()) {
        ModalBottomSheet(onDismissRequest = {}) {
            Text(
                "Sheet Content",
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp).background(color = Color.Magenta),
            )
        }
    }
}
