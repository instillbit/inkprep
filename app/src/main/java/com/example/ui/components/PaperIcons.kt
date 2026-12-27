package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Custom flat, uniform-stroke line-art icons crafted for PaperPrep.
 * Strictly zero drop shadows, zero gradients, zero 3D fills.
 */
object PaperIcons {

    private fun lineIcon(
        name: String,
        strokeWidth: Float = 1.7f,
        builder: ImageVector.Builder.() -> Unit
    ): ImageVector = ImageVector.Builder(
        name = "PaperIcons.$name",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply(builder).build()

    private fun ImageVector.Builder.strokePath(
        strokeWidth: Float = 1.7f,
        pathBuilder: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit
    ) {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = strokeWidth,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = pathBuilder
        )
    }

    val Explore: ImageVector by lazy {
        lineIcon("Explore") {
            strokePath {
                // Top-left box
                moveTo(4f, 4f); lineTo(10f, 4f); lineTo(10f, 10f); lineTo(4f, 10f); close()
                // Top-right box
                moveTo(14f, 4f); lineTo(20f, 4f); lineTo(20f, 10f); lineTo(14f, 10f); close()
                // Bottom-left box
                moveTo(4f, 14f); lineTo(10f, 14f); lineTo(10f, 20f); lineTo(4f, 20f); close()
                // Bottom-right box
                moveTo(14f, 14f); lineTo(20f, 14f); lineTo(20f, 20f); lineTo(14f, 20f); close()
            }
        }
    }

    val PyqArchive: ImageVector by lazy {
        lineIcon("PyqArchive") {
            strokePath {
                // Sheet outline with folded top-right corner
                moveTo(6f, 3f); lineTo(15f, 3f); lineTo(19f, 7f); lineTo(19f, 21f)
                lineTo(6f, 21f); close()
                moveTo(15f, 3f); lineTo(15f, 7f); lineTo(19f, 7f)
                // Ruled lines representing exam questions
                moveTo(9.5f, 11.5f); lineTo(15.5f, 11.5f)
                moveTo(9.5f, 15f); lineTo(15.5f, 15f)
                moveTo(9.5f, 18f); lineTo(13f, 18f)
            }
        }
    }

    val GenAiSpark: ImageVector by lazy {
        lineIcon("GenAiSpark") {
            strokePath {
                // Minimal four-point drafting star
                moveTo(12f, 3.5f)
                quadTo(12.6f, 11.4f, 20.5f, 12f)
                quadTo(12.6f, 12.6f, 12f, 20.5f)
                quadTo(11.4f, 12.6f, 3.5f, 12f)
                quadTo(11.4f, 11.4f, 12f, 3.5f)
                close()
                // Small secondary ink tick
                moveTo(18.5f, 4.5f); lineTo(18.5f, 7.5f)
                moveTo(17f, 6f); lineTo(20f, 6f)
            }
        }
    }

    val Bookmark: ImageVector by lazy {
        lineIcon("Bookmark") {
            strokePath {
                moveTo(6.5f, 4f); lineTo(17.5f, 4f); lineTo(17.5f, 20.5f)
                lineTo(12f, 16.5f); lineTo(6.5f, 20.5f); close()
            }
        }
    }

    val BookmarkActive: ImageVector by lazy {
        lineIcon("BookmarkActive") {
            strokePath(strokeWidth = 1.9f) {
                moveTo(6.5f, 4f); lineTo(17.5f, 4f); lineTo(17.5f, 20.5f)
                lineTo(12f, 16.5f); lineTo(6.5f, 20.5f); close()
                // Crisp ink hatch line inside to indicate saved without heavy shading
                moveTo(10f, 8.5f); lineTo(14f, 8.5f)
                moveTo(10f, 12f); lineTo(14f, 12f)
            }
        }
    }

    val Profile: ImageVector by lazy {
        lineIcon("Profile") {
            strokePath {
                // Head circle
                moveTo(12f, 11f)
                arcTo(3.5f, 3.5f, 0f, true, false, 12f, 4f)
                arcTo(3.5f, 3.5f, 0f, true, false, 12f, 11f)
                close()
                // Shoulders arch
                moveTo(5f, 20f)
                quadTo(5f, 14.5f, 12f, 14.5f)
                quadTo(19f, 14.5f, 19f, 20f)
            }
        }
    }

    val Back: ImageVector by lazy {
        lineIcon("Back") {
            strokePath {
                moveTo(19f, 12f); lineTo(5f, 12f)
                moveTo(11f, 6f); lineTo(5f, 12f); lineTo(11f, 18f)
            }
        }
    }

    val Close: ImageVector by lazy {
        lineIcon("Close") {
            strokePath {
                moveTo(6f, 6f); lineTo(18f, 18f)
                moveTo(18f, 6f); lineTo(6f, 18f)
            }
        }
    }

    val Search: ImageVector by lazy {
        lineIcon("Search") {
            strokePath {
                moveTo(11f, 18f)
                arcTo(7f, 7f, 0f, true, false, 11f, 4f)
                arcTo(7f, 7f, 0f, true, false, 11f, 18f)
                close()
                moveTo(16.2f, 16.2f); lineTo(20f, 20f)
            }
        }
    }

    val Flag: ImageVector by lazy {
        lineIcon("Flag") {
            strokePath {
                moveTo(6f, 21f); lineTo(6f, 4f)
                moveTo(6f, 4f); lineTo(18f, 4f); lineTo(15.5f, 8.5f); lineTo(18f, 13f); lineTo(6f, 13f)
            }
        }
    }

    val FlagActive: ImageVector by lazy {
        lineIcon("FlagActive") {
            strokePath(strokeWidth = 1.9f) {
                moveTo(6f, 21f); lineTo(6f, 4f)
                moveTo(6f, 4f); lineTo(18f, 4f); lineTo(15.5f, 8.5f); lineTo(18f, 13f); lineTo(6f, 13f)
                moveTo(9.5f, 8.5f); lineTo(13f, 8.5f)
            }
        }
    }

    val ChevronRight: ImageVector by lazy {
        lineIcon("ChevronRight") {
            strokePath {
                moveTo(9f, 6f); lineTo(15f, 12f); lineTo(9f, 18f)
            }
        }
    }

    val ArrowForward: ImageVector by lazy {
        lineIcon("ArrowForward") {
            strokePath {
                moveTo(5f, 12f); lineTo(19f, 12f)
                moveTo(13f, 6f); lineTo(19f, 12f); lineTo(13f, 18f)
            }
        }
    }

    val Play: ImageVector by lazy {
        lineIcon("Play") {
            strokePath {
                moveTo(7f, 5f); lineTo(19f, 12f); lineTo(7f, 19f); close()
            }
        }
    }

    val Replay: ImageVector by lazy {
        lineIcon("Replay") {
            strokePath {
                moveTo(4.5f, 12f)
                arcTo(7.5f, 7.5f, 0f, true, true, 6.8f, 17.4f)
                moveTo(4.5f, 5f); lineTo(4.5f, 10f); lineTo(9.5f, 10f)
            }
        }
    }

    val Trash: ImageVector by lazy {
        lineIcon("Trash") {
            strokePath {
                moveTo(4f, 7f); lineTo(20f, 7f)
                moveTo(9f, 7f); lineTo(9f, 4.5f); lineTo(15f, 4.5f); lineTo(15f, 7f)
                moveTo(6.5f, 7f); lineTo(7.5f, 20f); lineTo(16.5f, 20f); lineTo(17.5f, 7f)
                moveTo(10f, 11f); lineTo(10f, 16.5f)
                moveTo(14f, 11f); lineTo(14f, 16.5f)
            }
        }
    }

    val SignIn: ImageVector by lazy {
        lineIcon("SignIn") {
            strokePath {
                moveTo(14f, 4f); lineTo(19.5f, 4f); lineTo(19.5f, 20f); lineTo(14f, 20f)
                moveTo(4f, 12f); lineTo(14.5f, 12f)
                moveTo(10.5f, 8f); lineTo(14.5f, 12f); lineTo(10.5f, 16f)
            }
        }
    }

    val SignOut: ImageVector by lazy {
        lineIcon("SignOut") {
            strokePath {
                moveTo(10f, 4f); lineTo(4.5f, 4f); lineTo(4.5f, 20f); lineTo(10f, 20f)
                moveTo(9.5f, 12f); lineTo(20f, 12f)
                moveTo(16f, 8f); lineTo(20f, 12f); lineTo(16f, 16f)
            }
        }
    }

    val Check: ImageVector by lazy {
        lineIcon("Check") {
            strokePath(strokeWidth = 2f) {
                moveTo(5f, 12.5f); lineTo(9.5f, 17f); lineTo(19f, 7f)
            }
        }
    }

    val Booklet: ImageVector by lazy {
        lineIcon("Booklet") {
            strokePath {
                moveTo(4f, 5.5f)
                quadTo(8f, 4f, 12f, 5.5f)
                quadTo(16f, 4f, 20f, 5.5f)
                lineTo(20f, 19f)
                quadTo(16f, 17.5f, 12f, 19f)
                quadTo(8f, 17.5f, 4f, 19f)
                close()
                moveTo(12f, 5.5f); lineTo(12f, 19f)
            }
        }
    }

    val AlertNote: ImageVector by lazy {
        lineIcon("AlertNote") {
            strokePath {
                moveTo(12f, 20f)
                arcTo(8f, 8f, 0f, true, false, 12f, 4f)
                arcTo(8f, 8f, 0f, true, false, 12f, 20f)
                close()
                moveTo(12f, 8f); lineTo(12f, 12.5f)
                moveTo(12f, 16f); lineTo(12f, 16.2f)
            }
        }
    }

    val QuizSheet: ImageVector by lazy {
        lineIcon("QuizSheet") {
            strokePath {
                moveTo(5f, 4f); lineTo(19f, 4f); lineTo(19f, 20f); lineTo(5f, 20f); close()
                moveTo(9f, 9f); lineTo(15f, 9f)
                moveTo(9f, 13f); lineTo(15f, 13f)
                moveTo(9f, 16.5f); lineTo(12.5f, 16.5f)
            }
        }
    }

    val CloudNotice: ImageVector by lazy {
        lineIcon("CloudNotice") {
            strokePath {
                moveTo(7f, 18f); lineTo(17.5f, 18f)
                arcTo(4f, 4f, 0f, false, false, 17f, 10f)
                arcTo(5f, 5f, 0f, false, false, 7.5f, 9.2f)
                arcTo(4.2f, 4.2f, 0f, false, false, 7f, 18f)
                close()
                moveTo(4f, 4f); lineTo(20f, 20f)
            }
        }
    }

    val SearchNone: ImageVector by lazy {
        lineIcon("SearchNone") {
            strokePath {
                moveTo(10.5f, 17f)
                arcTo(6.5f, 6.5f, 0f, true, false, 10.5f, 4f)
                arcTo(6.5f, 6.5f, 0f, true, false, 10.5f, 17f)
                close()
                moveTo(15.2f, 15.2f); lineTo(19.5f, 19.5f)
                moveTo(8.3f, 8.3f); lineTo(12.7f, 12.7f)
                moveTo(12.7f, 8.3f); lineTo(8.3f, 12.7f)
            }
        }
    }
}
