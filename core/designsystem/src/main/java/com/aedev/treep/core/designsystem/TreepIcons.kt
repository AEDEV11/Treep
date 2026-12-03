package com.aedev.treep.core.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Clean 24dp rounded-stroke vector icons matching the Lucide visual language
 * used in Treep Public and Treep Super Admin, without external icon library bloat.
 */
object TreepIcons {
    private fun strokeVector(
        name: String,
        builder: ImageVector.Builder.() -> Unit,
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply(builder).build()

    private fun ImageVector.Builder.strokePath(block: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit) {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = block,
        )
    }

    val ArrowBack: ImageVector by lazy {
        strokeVector("ArrowBack") {
            strokePath {
                moveTo(19f, 12f)
                lineTo(5f, 12f)
                moveTo(12f, 19f)
                lineTo(5f, 12f)
                lineTo(12f, 5f)
            }
        }
    }

    val ArrowForward: ImageVector by lazy {
        strokeVector("ArrowForward") {
            strokePath {
                moveTo(5f, 12f)
                lineTo(19f, 12f)
                moveTo(12f, 5f)
                lineTo(19f, 12f)
                lineTo(12f, 19f)
            }
        }
    }

    val ChevronRight: ImageVector by lazy {
        strokeVector("ChevronRight") {
            strokePath {
                moveTo(9f, 18f)
                lineTo(15f, 12f)
                lineTo(9f, 6f)
            }
        }
    }

    val Close: ImageVector by lazy {
        strokeVector("Close") {
            strokePath {
                moveTo(18f, 6f)
                lineTo(6f, 18f)
                moveTo(6f, 6f)
                lineTo(18f, 18f)
            }
        }
    }

    val Check: ImageVector by lazy {
        strokeVector("Check") {
            strokePath {
                moveTo(20f, 6f)
                lineTo(9f, 17f)
                lineTo(4f, 12f)
            }
        }
    }

    val CheckCircle: ImageVector by lazy {
        strokeVector("CheckCircle") {
            strokePath {
                moveTo(22f, 11.08f)
                verticalLineTo(12f)
                arcTo(10f, 10f, 0f, true, true, 16.07f, 2.86f)
                moveTo(22f, 4f)
                lineTo(12f, 14.01f)
                lineTo(9f, 11.01f)
            }
        }
    }

    val Clock: ImageVector by lazy {
        strokeVector("Clock") {
            strokePath {
                moveTo(22f, 12f)
                arcTo(10f, 10f, 0f, true, true, 2f, 12f)
                arcTo(10f, 10f, 0f, true, true, 22f, 12f)
                moveTo(12f, 6f)
                verticalLineTo(12f)
                lineTo(16f, 14f)
            }
        }
    }

    val AlertCircle: ImageVector by lazy {
        strokeVector("AlertCircle") {
            strokePath {
                moveTo(22f, 12f)
                arcTo(10f, 10f, 0f, true, true, 2f, 12f)
                arcTo(10f, 10f, 0f, true, true, 22f, 12f)
                moveTo(12f, 8f)
                verticalLineTo(12f)
                moveTo(12f, 16f)
                horizontalLineTo(12.01f)
            }
        }
    }

    val Info: ImageVector by lazy {
        strokeVector("Info") {
            strokePath {
                moveTo(22f, 12f)
                arcTo(10f, 10f, 0f, true, true, 2f, 12f)
                arcTo(10f, 10f, 0f, true, true, 22f, 12f)
                moveTo(12f, 16f)
                verticalLineTo(12f)
                moveTo(12f, 8f)
                horizontalLineTo(12.01f)
            }
        }
    }

    val ShieldCheck: ImageVector by lazy {
        strokeVector("ShieldCheck") {
            strokePath {
                moveTo(12f, 22f)
                curveTo(12f, 22f, 20f, 18f, 20f, 12f)
                verticalLineTo(5f)
                lineTo(12f, 2f)
                lineTo(4f, 5f)
                verticalLineTo(12f)
                curveTo(4f, 18f, 12f, 22f, 12f, 22f)
                close()
                moveTo(9f, 12f)
                lineTo(11f, 14f)
                lineTo(15f, 10f)
            }
        }
    }

    val ShieldAlert: ImageVector by lazy {
        strokeVector("ShieldAlert") {
            strokePath {
                moveTo(12f, 22f)
                curveTo(12f, 22f, 20f, 18f, 20f, 12f)
                verticalLineTo(5f)
                lineTo(12f, 2f)
                lineTo(4f, 5f)
                verticalLineTo(12f)
                curveTo(4f, 18f, 12f, 22f, 12f, 22f)
                close()
                moveTo(12f, 8f)
                verticalLineTo(12f)
                moveTo(12f, 16f)
                horizontalLineTo(12.01f)
            }
        }
    }

    val Lock: ImageVector by lazy {
        strokeVector("Lock") {
            strokePath {
                moveTo(5f, 11f)
                horizontalLineTo(19f)
                curveTo(20.1f, 11f, 21f, 11.9f, 21f, 13f)
                verticalLineTo(20f)
                curveTo(21f, 21.1f, 20.1f, 22f, 19f, 22f)
                horizontalLineTo(5f)
                curveTo(3.9f, 22f, 3f, 21.1f, 3f, 20f)
                verticalLineTo(13f)
                curveTo(3f, 11.9f, 3.9f, 11f, 5f, 11f)
                close()
                moveTo(7f, 11f)
                verticalLineTo(7f)
                arcTo(5f, 5f, 0f, false, true, 17f, 7f)
                verticalLineTo(11f)
            }
        }
    }

    val Home: ImageVector by lazy {
        strokeVector("Home") {
            strokePath {
                moveTo(3f, 9.5f)
                lineTo(12f, 3f)
                lineTo(21f, 9.5f)
                verticalLineTo(20f)
                curveTo(21f, 20.55f, 20.55f, 21f, 20f, 21f)
                horizontalLineTo(4f)
                curveTo(3.45f, 21f, 3f, 20.55f, 3f, 20f)
                close()
                moveTo(9f, 21f)
                verticalLineTo(13f)
                horizontalLineTo(15f)
                verticalLineTo(21f)
            }
        }
    }

    val Compass: ImageVector by lazy {
        strokeVector("Compass") {
            strokePath {
                moveTo(22f, 12f)
                arcTo(10f, 10f, 0f, true, true, 2f, 12f)
                arcTo(10f, 10f, 0f, true, true, 22f, 12f)
                moveTo(16.24f, 7.76f)
                lineTo(14.12f, 14.12f)
                lineTo(7.76f, 16.24f)
                lineTo(9.88f, 9.88f)
                close()
            }
        }
    }

    val MapPin: ImageVector by lazy {
        strokeVector("MapPin") {
            strokePath {
                moveTo(20f, 10f)
                curveTo(20f, 16f, 12f, 22f, 12f, 22f)
                curveTo(12f, 22f, 4f, 16f, 4f, 10f)
                arcTo(8f, 8f, 0f, true, true, 20f, 10f)
                close()
                moveTo(15f, 10f)
                arcTo(3f, 3f, 0f, true, true, 9f, 10f)
                arcTo(3f, 3f, 0f, true, true, 15f, 10f)
            }
        }
    }

    val Navigation: ImageVector by lazy {
        strokeVector("Navigation") {
            strokePath {
                moveTo(3f, 11f)
                lineTo(22f, 2f)
                lineTo(13f, 21f)
                lineTo(11f, 13f)
                close()
            }
        }
    }

    val Ticket: ImageVector by lazy {
        strokeVector("Ticket") {
            strokePath {
                moveTo(2f, 9f)
                arcTo(3f, 3f, 0f, false, true, 2f, 15f)
                verticalLineTo(19f)
                curveTo(2f, 20.1f, 2.9f, 21f, 4f, 21f)
                horizontalLineTo(20f)
                curveTo(21.1f, 21f, 22f, 20.1f, 22f, 19f)
                verticalLineTo(15f)
                arcTo(3f, 3f, 0f, false, true, 22f, 9f)
                verticalLineTo(5f)
                curveTo(22f, 3.9f, 21.1f, 3f, 20f, 3f)
                horizontalLineTo(4f)
                curveTo(2.9f, 3f, 2f, 3.9f, 2f, 5f)
                close()
                moveTo(13f, 5f)
                verticalLineTo(7f)
                moveTo(13f, 11f)
                verticalLineTo(13f)
                moveTo(13f, 17f)
                verticalLineTo(19f)
            }
        }
    }

    val Bell: ImageVector by lazy {
        strokeVector("Bell") {
            strokePath {
                moveTo(18f, 8f)
                arcTo(6f, 6f, 0f, false, false, 6f, 8f)
                curveTo(6f, 15f, 3f, 17f, 3f, 17f)
                horizontalLineTo(21f)
                curveTo(21f, 17f, 18f, 15f, 18f, 8f)
                moveTo(13.73f, 21f)
                arcTo(2f, 2f, 0f, false, true, 10.27f, 21f)
            }
        }
    }

    val User: ImageVector by lazy {
        strokeVector("User") {
            strokePath {
                moveTo(20f, 21f)
                verticalLineTo(19f)
                curveTo(20f, 16.79f, 18.21f, 15f, 16f, 15f)
                horizontalLineTo(8f)
                curveTo(5.79f, 15f, 4f, 16.79f, 4f, 19f)
                verticalLineTo(21f)
                moveTo(16f, 7f)
                arcTo(4f, 4f, 0f, true, true, 8f, 7f)
                arcTo(4f, 4f, 0f, true, true, 16f, 7f)
            }
        }
    }

    val Users: ImageVector by lazy {
        strokeVector("Users") {
            strokePath {
                moveTo(17f, 21f)
                verticalLineTo(19f)
                curveTo(17f, 16.79f, 15.21f, 15f, 13f, 15f)
                horizontalLineTo(5f)
                curveTo(2.79f, 15f, 1f, 16.79f, 1f, 19f)
                verticalLineTo(21f)
                moveTo(13f, 7f)
                arcTo(4f, 4f, 0f, true, true, 5f, 7f)
                arcTo(4f, 4f, 0f, true, true, 13f, 7f)
                moveTo(23f, 21f)
                verticalLineTo(19f)
                curveTo(23f, 17.13f, 21.73f, 15.57f, 20f, 15.13f)
                moveTo(16f, 3.13f)
                arcTo(4f, 4f, 0f, false, true, 16f, 10.87f)
            }
        }
    }

    val Phone: ImageVector by lazy {
        strokeVector("Phone") {
            strokePath {
                moveTo(22f, 16.92f)
                verticalLineTo(19.92f)
                curveTo(22f, 21.02f, 21.1f, 21.94f, 20f, 21.92f)
                curveTo(10.6f, 21.1f, 2.9f, 13.4f, 2.08f, 4f)
                curveTo(2.06f, 2.9f, 2.98f, 2f, 4.08f, 2f)
                horizontalLineTo(7.08f)
                curveTo(8f, 2f, 8.8f, 2.66f, 8.98f, 3.57f)
                lineTo(9.72f, 7.25f)
                curveTo(9.88f, 8.05f, 9.57f, 8.87f, 8.92f, 9.35f)
                lineTo(7.15f, 10.68f)
                curveTo(8.57f, 13.26f, 10.74f, 15.43f, 13.32f, 16.85f)
                lineTo(14.65f, 15.08f)
                curveTo(15.13f, 14.43f, 15.95f, 14.12f, 16.75f, 14.28f)
                lineTo(20.43f, 15.02f)
                curveTo(21.34f, 15.2f, 22f, 16f, 22f, 16.92f)
                close()
            }
        }
    }

    val Mail: ImageVector by lazy {
        strokeVector("Mail") {
            strokePath {
                moveTo(4f, 4f)
                horizontalLineTo(20f)
                curveTo(21.1f, 4f, 22f, 4.9f, 22f, 6f)
                verticalLineTo(18f)
                curveTo(22f, 19.1f, 21.1f, 20f, 20f, 20f)
                horizontalLineTo(4f)
                curveTo(2.9f, 20f, 2f, 19.1f, 2f, 18f)
                verticalLineTo(6f)
                curveTo(2f, 4.9f, 2.9f, 4f, 4f, 4f)
                close()
                moveTo(22f, 6f)
                lineTo(12f, 13f)
                lineTo(2f, 6f)
            }
        }
    }

    val Settings: ImageVector by lazy {
        strokeVector("Settings") {
            strokePath {
                moveTo(15f, 12f)
                arcTo(3f, 3f, 0f, true, true, 9f, 12f)
                arcTo(3f, 3f, 0f, true, true, 15f, 12f)
                moveTo(12f, 2f)
                verticalLineTo(4f)
                moveTo(12f, 20f)
                verticalLineTo(22f)
                moveTo(4.93f, 4.93f)
                lineTo(6.34f, 6.34f)
                moveTo(17.66f, 17.66f)
                lineTo(19.07f, 19.07f)
                moveTo(2f, 12f)
                horizontalLineTo(4f)
                moveTo(20f, 12f)
                horizontalLineTo(22f)
                moveTo(4.93f, 19.07f)
                lineTo(6.34f, 17.66f)
                moveTo(17.66f, 6.34f)
                lineTo(19.07f, 4.93f)
            }
        }
    }

    val FileText: ImageVector by lazy {
        strokeVector("FileText") {
            strokePath {
                moveTo(14f, 2f)
                horizontalLineTo(6f)
                curveTo(4.9f, 2f, 4f, 2.9f, 4f, 4f)
                verticalLineTo(20f)
                curveTo(4f, 21.1f, 4.9f, 22f, 6f, 22f)
                horizontalLineTo(18f)
                curveTo(19.1f, 22f, 20f, 21.1f, 20f, 20f)
                verticalLineTo(8f)
                close()
                moveTo(14f, 2f)
                verticalLineTo(8f)
                horizontalLineTo(20f)
                moveTo(16f, 13f)
                horizontalLineTo(8f)
                moveTo(16f, 17f)
                horizontalLineTo(8f)
                moveTo(10f, 9f)
                horizontalLineTo(8f)
            }
        }
    }

    val Upload: ImageVector by lazy {
        strokeVector("Upload") {
            strokePath {
                moveTo(21f, 15f)
                verticalLineTo(19f)
                curveTo(21f, 20.1f, 20.1f, 21f, 19f, 21f)
                horizontalLineTo(5f)
                curveTo(3.9f, 21f, 3f, 20.1f, 3f, 19f)
                verticalLineTo(15f)
                moveTo(17f, 8f)
                lineTo(12f, 3f)
                lineTo(7f, 8f)
                moveTo(12f, 3f)
                verticalLineTo(15f)
            }
        }
    }

    val Refresh: ImageVector by lazy {
        strokeVector("Refresh") {
            strokePath {
                moveTo(21f, 2f)
                verticalLineTo(8f)
                horizontalLineTo(15f)
                moveTo(3f, 12f)
                arcTo(9f, 9f, 0f, false, true, 18.36f, 5.64f)
                lineTo(21f, 8f)
                moveTo(3f, 22f)
                verticalLineTo(16f)
                horizontalLineTo(9f)
                moveTo(21f, 12f)
                arcTo(9f, 9f, 0f, false, true, 5.64f, 18.36f)
                lineTo(3f, 16f)
            }
        }
    }

    val Copy: ImageVector by lazy {
        strokeVector("Copy") {
            strokePath {
                moveTo(9f, 9f)
                horizontalLineTo(19f)
                curveTo(20.1f, 9f, 21f, 9.9f, 21f, 11f)
                verticalLineTo(20f)
                curveTo(21f, 21.1f, 20.1f, 22f, 19f, 22f)
                horizontalLineTo(9f)
                curveTo(7.9f, 22f, 7f, 21.1f, 7f, 20f)
                verticalLineTo(11f)
                curveTo(7f, 9.9f, 7.9f, 9f, 9f, 9f)
                close()
                moveTo(5f, 15f)
                horizontalLineTo(4f)
                curveTo(2.9f, 15f, 2f, 14.1f, 2f, 13f)
                verticalLineTo(4f)
                curveTo(2f, 2.9f, 2.9f, 2f, 4f, 2f)
                horizontalLineTo(13f)
                curveTo(14.1f, 2f, 15f, 2.9f, 15f, 4f)
                verticalLineTo(5f)
            }
        }
    }

    val LogOut: ImageVector by lazy {
        strokeVector("LogOut") {
            strokePath {
                moveTo(9f, 21f)
                horizontalLineTo(5f)
                curveTo(3.9f, 21f, 3f, 20.1f, 3f, 19f)
                verticalLineTo(5f)
                curveTo(3.9f, 3f, 3.9f, 3f, 5f, 3f)
                horizontalLineTo(9f)
                moveTo(16f, 17f)
                lineTo(21f, 12f)
                lineTo(16f, 7f)
                moveTo(21f, 12f)
                horizontalLineTo(9f)
            }
        }
    }

    val Trash: ImageVector by lazy {
        strokeVector("Trash") {
            strokePath {
                moveTo(3f, 6f)
                horizontalLineTo(21f)
                moveTo(19f, 6f)
                verticalLineTo(20f)
                curveTo(19f, 21.1f, 18.1f, 22f, 17f, 22f)
                horizontalLineTo(7f)
                curveTo(5.9f, 22f, 5f, 21.1f, 5f, 20f)
                verticalLineTo(6f)
                moveTo(8f, 6f)
                verticalLineTo(4f)
                curveTo(8f, 2.9f, 8.9f, 2f, 10f, 2f)
                horizontalLineTo(14f)
                curveTo(15.1f, 2f, 16f, 2.9f, 16f, 4f)
                verticalLineTo(6f)
            }
        }
    }

    val Globe: ImageVector by lazy {
        strokeVector("Globe") {
            strokePath {
                moveTo(22f, 12f)
                arcTo(10f, 10f, 0f, true, true, 2f, 12f)
                arcTo(10f, 10f, 0f, true, true, 22f, 12f)
                moveTo(2f, 12f)
                horizontalLineTo(22f)
                moveTo(12f, 2f)
                curveTo(14.5f, 4.74f, 15.92f, 8.29f, 16f, 12f)
                curveTo(15.92f, 15.71f, 14.5f, 19.26f, 12f, 22f)
                curveTo(9.5f, 19.26f, 8.08f, 15.71f, 8f, 12f)
                curveTo(8.08f, 8.29f, 9.5f, 4.74f, 12f, 2f)
            }
        }
    }

    val Camera: ImageVector by lazy {
        strokeVector("Camera") {
            strokePath {
                moveTo(23f, 19f)
                curveTo(23f, 20.1f, 22.1f, 21f, 21f, 21f)
                horizontalLineTo(3f)
                curveTo(1.9f, 21f, 1f, 20.1f, 1f, 19f)
                verticalLineTo(8f)
                curveTo(1f, 6.9f, 1.9f, 6f, 3f, 6f)
                horizontalLineTo(7f)
                lineTo(9f, 3f)
                horizontalLineTo(15f)
                lineTo(17f, 6f)
                horizontalLineTo(21f)
                curveTo(22.1f, 6f, 23f, 6.9f, 23f, 8f)
                close()
                moveTo(16f, 13f)
                arcTo(4f, 4f, 0f, true, true, 8f, 13f)
                arcTo(4f, 4f, 0f, true, true, 16f, 13f)
            }
        }
    }

    val Car: ImageVector by lazy {
        strokeVector("Car") {
            strokePath {
                moveTo(5f, 17f)
                horizontalLineTo(3f)
                verticalLineTo(12f)
                lineTo(5f, 6f)
                horizontalLineTo(19f)
                lineTo(21f, 12f)
                verticalLineTo(17f)
                horizontalLineTo(19f)
                moveTo(5f, 12f)
                horizontalLineTo(19f)
                moveTo(9f, 17f)
                horizontalLineTo(15f)
                moveTo(9f, 17f)
                arcTo(2f, 2f, 0f, true, true, 5f, 17f)
                arcTo(2f, 2f, 0f, true, true, 9f, 17f)
                moveTo(19f, 17f)
                arcTo(2f, 2f, 0f, true, true, 15f, 17f)
                arcTo(2f, 2f, 0f, true, true, 19f, 17f)
            }
        }
    }

    val Briefcase: ImageVector by lazy {
        strokeVector("Briefcase") {
            strokePath {
                moveTo(4f, 7f)
                horizontalLineTo(20f)
                curveTo(21.1f, 7f, 22f, 7.9f, 22f, 9f)
                verticalLineTo(19f)
                curveTo(22f, 20.1f, 21.1f, 21f, 20f, 21f)
                horizontalLineTo(4f)
                curveTo(2.9f, 21f, 2f, 20.1f, 2f, 19f)
                verticalLineTo(9f)
                curveTo(2f, 7.9f, 2.9f, 7f, 4f, 7f)
                close()
                moveTo(16f, 21f)
                verticalLineTo(5f)
                curveTo(16f, 3.9f, 15.1f, 3f, 14f, 3f)
                horizontalLineTo(10f)
                curveTo(8.9f, 3f, 8f, 3.9f, 8f, 5f)
                verticalLineTo(21f)
            }
        }
    }
}

@Composable
fun GoogleBrandMark(
    size: Dp = 20.dp,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = this.size.minDimension * 0.20f
        val inset = stroke / 2f + this.size.minDimension * 0.06f
        val arcSize = Size(this.size.width - inset * 2f, this.size.height - inset * 2f)
        val topLeft = Offset(inset, inset)

        // Red top-left arc
        drawArc(
            color = Color(0xFFEA4335),
            startAngle = 215f,
            sweepAngle = 105f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt),
        )
        // Yellow left arc
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 145f,
            sweepAngle = 72f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt),
        )
        // Green bottom arc
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 42f,
            sweepAngle = 105f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt),
        )
        // Blue right arc + crossbar
        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -12f,
            sweepAngle = 56f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt),
        )
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(this.size.width * 0.52f, this.size.height * 0.50f),
            end = Offset(this.size.width - inset * 0.65f, this.size.height * 0.50f),
            strokeWidth = stroke * 0.92f,
            cap = StrokeCap.Butt,
        )
    }
}
