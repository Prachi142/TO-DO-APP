package com.example.to_do_app.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Handcrafted rounded stroke icons (24x24) so the app has a cohesive icon style
 * without needing extra icon-pack Gradle dependencies.
 */
object AppIcons {

    private fun strokedIcon(
        name: String,
        block: ImageVector.Builder.() -> Unit
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        block()
    }.build()

    private val strokeColor = SolidColor(Color.Black)

    val Add: ImageVector by lazy {
        strokedIcon("Add") {
            path(stroke = strokeColor, strokeLineWidth = 2.2f, strokeLineCap = StrokeCap.Round) {
                moveTo(12f, 5f); lineTo(12f, 19f)
                moveTo(5f, 12f); lineTo(19f, 12f)
            }
        }
    }

    val Check: ImageVector by lazy {
        strokedIcon("Check") {
            path(
                stroke = strokeColor,
                strokeLineWidth = 2.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5f, 12.5f); lineTo(9.5f, 17f); lineTo(19f, 7.5f)
            }
        }
    }

    val Close: ImageVector by lazy {
        strokedIcon("Close") {
            path(stroke = strokeColor, strokeLineWidth = 2.1f, strokeLineCap = StrokeCap.Round) {
                moveTo(6f, 6f); lineTo(18f, 18f)
                moveTo(18f, 6f); lineTo(6f, 18f)
            }
        }
    }

    val Search: ImageVector by lazy {
        strokedIcon("Search") {
            path(
                stroke = strokeColor,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(11f, 4f)
                arcToRelative(7f, 7f, 0f, true, false, 0.01f, 0f)
                moveTo(20f, 20f); lineTo(16.2f, 16.2f)
            }
        }
    }

    val Trash: ImageVector by lazy {
        strokedIcon("Trash") {
            path(
                stroke = strokeColor,
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 7f); lineTo(20f, 7f)
                moveTo(9f, 7f); lineTo(9f, 4.5f); lineTo(15f, 4.5f); lineTo(15f, 7f)
                moveTo(6.5f, 7f); lineTo(7.5f, 19.5f); lineTo(16.5f, 19.5f); lineTo(17.5f, 7f)
                moveTo(10f, 11f); lineTo(10f, 16f)
                moveTo(14f, 11f); lineTo(14f, 16f)
            }
        }
    }

    val Sun: ImageVector by lazy {
        strokedIcon("Sun") {
            path(
                stroke = strokeColor,
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 8f)
                arcToRelative(4f, 4f, 0f, true, false, 0.01f, 0f)
                moveTo(12f, 2.5f); lineTo(12f, 4.5f)
                moveTo(12f, 19.5f); lineTo(12f, 21.5f)
                moveTo(2.5f, 12f); lineTo(4.5f, 12f)
                moveTo(19.5f, 12f); lineTo(21.5f, 12f)
                moveTo(5.3f, 5.3f); lineTo(6.7f, 6.7f)
                moveTo(17.3f, 17.3f); lineTo(18.7f, 18.7f)
                moveTo(18.7f, 5.3f); lineTo(17.3f, 6.7f)
                moveTo(6.7f, 17.3f); lineTo(5.3f, 18.7f)
            }
        }
    }

    val Moon: ImageVector by lazy {
        strokedIcon("Moon") {
            path(
                stroke = strokeColor,
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(20f, 14.5f)
                arcTo(8.5f, 8.5f, 0f, true, true, 9.5f, 4f)
                arcTo(6.5f, 6.5f, 0f, false, false, 20f, 14.5f)
                close()
            }
        }
    }

    val Flame: ImageVector by lazy {
        strokedIcon("Flame") {
            path(
                fill = strokeColor
            ) {
                moveTo(12.2f, 2.3f)
                curveTo(12.2f, 2.3f, 17.6f, 6.5f, 17.6f, 12.1f)
                curveTo(17.6f, 16.4f, 15.1f, 20.2f, 11.7f, 20.8f)
                curveTo(8.1f, 21.4f, 5.5f, 18.3f, 5.5f, 14.4f)
                curveTo(5.5f, 11.8f, 6.9f, 9.7f, 8.2f, 8.4f)
                curveTo(8.2f, 8.4f, 8.0f, 10.6f, 9.5f, 11.2f)
                curveTo(9.5f, 11.2f, 8.8f, 7.6f, 12.2f, 2.3f)
                close()
            }
        }
    }

    val Pin: ImageVector by lazy {
        strokedIcon("Pin") {
            path(
                stroke = strokeColor,
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9f, 4f); lineTo(15f, 4f)
                moveTo(10f, 4f); lineTo(9f, 11f); lineTo(6f, 14f); lineTo(18f, 14f); lineTo(15f, 11f); lineTo(14f, 4f)
                moveTo(12f, 14f); lineTo(12f, 21f)
            }
        }
    }

    val PinFilled: ImageVector by lazy {
        strokedIcon("PinFilled") {
            path(fill = strokeColor) {
                moveTo(8.5f, 3.5f); lineTo(15.5f, 3.5f); lineTo(14.5f, 10.5f); lineTo(18f, 13.8f)
                lineTo(18f, 15.2f); lineTo(12.9f, 15.2f); lineTo(12.9f, 20.5f); lineTo(11.1f, 20.5f)
                lineTo(11.1f, 15.2f); lineTo(6f, 15.2f); lineTo(6f, 13.8f); lineTo(9.5f, 10.5f)
                close()
            }
        }
    }

    val Timer: ImageVector by lazy {
        strokedIcon("Timer") {
            path(
                stroke = strokeColor,
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9f, 3f); lineTo(15f, 3f)
                moveTo(12f, 3f); lineTo(12f, 5.5f)
                moveTo(12f, 5.5f)
                arcToRelative(7.5f, 7.5f, 0f, true, false, 0.01f, 0f)
                moveTo(12f, 13f); lineTo(15.5f, 10f)
            }
        }
    }

    val Play: ImageVector by lazy {
        strokedIcon("Play") {
            path(fill = strokeColor) {
                moveTo(7.5f, 5.2f)
                lineTo(18.5f, 12f)
                lineTo(7.5f, 18.8f)
                close()
            }
        }
    }

    val Pause: ImageVector by lazy {
        strokedIcon("Pause") {
            path(fill = strokeColor) {
                moveTo(7f, 5f); lineTo(10.5f, 5f); lineTo(10.5f, 19f); lineTo(7f, 19f); close()
                moveTo(13.5f, 5f); lineTo(17f, 5f); lineTo(17f, 19f); lineTo(13.5f, 19f); close()
            }
        }
    }

    val Reset: ImageVector by lazy {
        strokedIcon("Reset") {
            path(
                stroke = strokeColor,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4.5f, 12f)
                arcTo(7.5f, 7.5f, 0f, true, true, 6.9f, 17.5f)
                moveTo(4.5f, 6.5f); lineTo(4.5f, 12f); lineTo(10f, 12f)
            }
        }
    }

    val Dice: ImageVector by lazy {
        strokedIcon("Dice") {
            path(
                stroke = strokeColor,
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6f, 4f); lineTo(18f, 4f)
                arcToRelative(2f, 2f, 0f, false, true, 2f, 2f)
                lineTo(20f, 18f)
                arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
                lineTo(6f, 20f)
                arcToRelative(2f, 2f, 0f, false, true, -2f, -2f)
                lineTo(4f, 6f)
                arcToRelative(2f, 2f, 0f, false, true, 2f, -2f)
                close()
            }
            path(fill = strokeColor) {
                moveTo(8.5f, 8.5f); arcToRelative(1.3f, 1.3f, 0f, true, false, 0.01f, 0f)
                moveTo(15.5f, 8.5f); arcToRelative(1.3f, 1.3f, 0f, true, false, 0.01f, 0f)
                moveTo(12f, 12f); arcToRelative(1.3f, 1.3f, 0f, true, false, 0.01f, 0f)
                moveTo(8.5f, 15.5f); arcToRelative(1.3f, 1.3f, 0f, true, false, 0.01f, 0f)
                moveTo(15.5f, 15.5f); arcToRelative(1.3f, 1.3f, 0f, true, false, 0.01f, 0f)
            }
        }
    }

    val Checklist: ImageVector by lazy {
        strokedIcon("Checklist") {
            path(
                stroke = strokeColor,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 7f); lineTo(6f, 9f); lineTo(9f, 5.5f)
                moveTo(12f, 7.5f); lineTo(20f, 7.5f)
                moveTo(4f, 14f); lineTo(6f, 16f); lineTo(9f, 12.5f)
                moveTo(12f, 14.5f); lineTo(20f, 14.5f)
                moveTo(12f, 19.5f); lineTo(20f, 19.5f)
            }
        }
    }

    val Sort: ImageVector by lazy {
        strokedIcon("Sort") {
            path(
                stroke = strokeColor,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 7f); lineTo(20f, 7f)
                moveTo(7f, 12f); lineTo(17f, 12f)
                moveTo(10f, 17f); lineTo(14f, 17f)
            }
        }
    }

    val Sparkle: ImageVector by lazy {
        strokedIcon("Sparkle") {
            path(fill = strokeColor) {
                moveTo(12f, 2f)
                lineTo(14.4f, 9.2f)
                lineTo(22f, 12f)
                lineTo(14.4f, 14.8f)
                lineTo(12f, 22f)
                lineTo(9.6f, 14.8f)
                lineTo(2f, 12f)
                lineTo(9.6f, 9.2f)
                close()
            }
        }
    }

    val Bolt: ImageVector by lazy {
        strokedIcon("Bolt") {
            path(fill = strokeColor) {
                moveTo(13.2f, 2.5f)
                lineTo(5.5f, 13.5f)
                lineTo(11.3f, 13.5f)
                lineTo(10.5f, 21.5f)
                lineTo(18.5f, 10.5f)
                lineTo(12.7f, 10.5f)
                close()
            }
        }
    }

    val Expand: ImageVector by lazy {
        strokedIcon("Expand") {
            path(
                stroke = strokeColor,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6f, 14f); lineTo(12f, 8f); lineTo(18f, 14f)
            }
        }
    }

    val Edit: ImageVector by lazy {
        strokedIcon("Edit") {
            path(
                stroke = strokeColor,
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(15.5f, 4.5f); lineTo(19.5f, 8.5f); lineTo(8.5f, 19.5f); lineTo(4f, 20f); lineTo(4.5f, 15.5f); close()
                moveTo(13.5f, 6.5f); lineTo(17.5f, 10.5f)
            }
        }
    }

    val SelectBox: ImageVector by lazy {
        strokedIcon("SelectBox") {
            path(
                stroke = strokeColor,
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7f, 4f); lineTo(17f, 4f)
                arcToRelative(3f, 3f, 0f, false, true, 3f, 3f)
                lineTo(20f, 17f)
                arcToRelative(3f, 3f, 0f, false, true, -3f, 3f)
                lineTo(7f, 20f)
                arcToRelative(3f, 3f, 0f, false, true, -3f, -3f)
                lineTo(4f, 7f)
                arcToRelative(3f, 3f, 0f, false, true, 3f, -3f)
                close()
                moveTo(8f, 12.2f); lineTo(10.8f, 15f); lineTo(16f, 9.5f)
            }
        }
    }
}
