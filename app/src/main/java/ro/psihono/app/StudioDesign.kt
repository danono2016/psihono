package ro.psihono.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

internal val StudioPalette = darkColorScheme(
    primary = Color(0xFFA8D7C6), onPrimary = Color(0xFF16342F),
    primaryContainer = Color(0xFF264D48), onPrimaryContainer = Color(0xFFD8F4E8),
    secondary = Color(0xFFC9BBE5), onSecondary = Color(0xFF372D4E),
    secondaryContainer = Color(0xFF39374C), onSecondaryContainer = Color(0xFFE9E0F5),
    background = Color(0xFF152A34), onBackground = Color(0xFFF4F8F7),
    surface = Color(0xFF213B46), onSurface = Color(0xFFF4F8F7),
    surfaceVariant = Color(0xFF2B4550), onSurfaceVariant = Color(0xFFC1D3D3),
    outline = Color(0xFF91AAA9), outlineVariant = Color(0xFF47636D)
)

internal val Screen.usesStudioPalette: Boolean
    get() = this == Screen.HOME || this == Screen.CATALOG || this == Screen.RESOURCES

private val Mint = Color(0xFFA8D7C6)
private val Coral = Color(0xFFF0A794)
private val Lilac = Color(0xFFC7B4E9)
private val Gold = Color(0xFFF0C780)
private val Blue = Color(0xFF9DCBDC)
private val Rose = Color(0xFFE4AFCA)

internal enum class StudioGlyph(val tint: Color, val pathData: String) {
    Heart(Coral, "M12 20L4.7 13a4.6 4.6 0 016.5-6.5l.8.8.8-.8a4.6 4.6 0 016.5 6.5Z"),
    Thought(Lilac, "M5 5h14a2 2 0 012 2v8a2 2 0 01-2 2h-7l-4 3v-3H5a2 2 0 01-2-2V7a2 2 0 012-2M7 10h10M7 13h7"),
    Compass(Gold, "M21 12a9 9 0 11-18 0 9 9 0 0118 0M15.5 8.5l-2 5-5 2 2-5Z"),
    Shield(Mint, "M12 3l8 3.5v5c0 3.9-3.2 7.4-8 9.5-4.8-2.1-8-5.6-8-9.5v-5L12 3Zm-3.2 9 2.2 2.2 4.3-4.3"),
    Waves(Blue, "M3 7c3.5 0 3.5-3 6-3 3.5 0 3.5 3 6 3 3.5 0 3.5-3 6-3M3 13c3.5 0 3.5-3 6-3 3.5 0 3.5 3 6 3 3.5 0 3.5-3 6-3M3 19c3.5 0 3.5-3 6-3 3.5 0 3.5 3 6 3 3.5 0 3.5-3 6-3"),
    Moon(Lilac, "M20 15a8.6 8.6 0 01-11-11 8.8 8.8 0 1011 11ZM17 4v5m-2.5-2.5h5"),
    Image(Rose, "M6 4h13a2 2 0 012 2v11M5 8h11a2 2 0 012 2v9a2 2 0 01-2 2H5a2 2 0 01-2-2v-9a2 2 0 012-2Zm-2 10 5-4 3 2 4-4 3 3M7 11h.01"),
    Pencil(Mint, "M14 4H5a2 2 0 00-2 2v13a2 2 0 002 2h13a2 2 0 002-2v-9M9 15l1-4L18 3l3 3-8 8-4 1Zm7-10 3 3"),
    Network(Mint, "M10 3h4v4h-4zM4 17h4v4H4zM16 17h4v4h-4zM12 7v5m-6 5v-5h12v5"),
    People(Coral, "M12 8a3.5 3.5 0 11-7 0 3.5 3.5 0 017 0Zm1 12H3v-2a5 5 0 0110 0Zm2-15a3.5 3.5 0 010 7m1 2a5 5 0 015 5v1h-5"),
    Leaf(Mint, "M20 4c-9 0-15 3-15 9a5 5 0 005 5c6 0 9-6 10-14ZM3 21l11-11"),
    Clipboard(Blue, "M9 4H6a2 2 0 00-2 2v13a2 2 0 002 2h12a2 2 0 002-2V6a2 2 0 00-2-2h-3M9 3h6v4H9Zm-1 9h8m-8 4h6"),
    Trend(Mint, "M3 4v16h18M6 15l5-5 4 3 6-7m0 0h-5m5 0v5"),
    Film(Gold, "M5 4h14a2 2 0 012 2v12a2 2 0 01-2 2H5a2 2 0 01-2-2V6a2 2 0 012-2ZM7 4v16M17 4v16M3 9h4m-4 6h4m10-6h4m-4 6h4m-11-6 4 3-4 3Z"),
    Audio(Lilac, "M4 13v-2a8 8 0 1116 0v2M4 13h3a2 2 0 012 2v3a2 2 0 01-2 2H6a2 2 0 01-2-2Zm16 0h-3a2 2 0 00-2 2v3a2 2 0 002 2h1a2 2 0 002-2Z"),
    Folder(Mint, "M3 8V6a2 2 0 012-2h4l2 2h8a2 2 0 012 2v10a2 2 0 01-2 2H5a2 2 0 01-2-2Zm0 2h18"),
    Grid(Blue, "M4 4h6v6H4zM14 4h6v6h-6zM4 14h6v6H4zM14 14h6v6h-6z"),
    Loop(Lilac, "M20 9a8 8 0 00-14-3L3 9m0 0h5M3 9V4m1 11a8 8 0 0014 3l3-3m0 0h-5m5 0v5"),
    Sun(Gold, "M16 12a4 4 0 11-8 0 4 4 0 018 0ZM12 2v3m0 14v3M2 12h3m14 0h3M5 5l2 2m10 10 2 2M5 19l2-2M17 7l2-2"),
    Anchor(Blue, "M15 5a3 3 0 11-6 0 3 3 0 016 0Zm-3 3v13M8 11h8M4 14v2a8 5 0 0016 0v-2m-16 0-2 2m18-2 2 2")
}

internal val ProblemClass.glyph: StudioGlyph
    get() = when (this) {
        ProblemClass.ANXIETY -> StudioGlyph.Waves
        ProblemClass.OCD -> StudioGlyph.Loop
        ProblemClass.ADDICTIONS -> StudioGlyph.Anchor
        ProblemClass.DEPRESSION -> StudioGlyph.Sun
        ProblemClass.FAMILY -> StudioGlyph.Network
        ProblemClass.COUPLE -> StudioGlyph.People
        ProblemClass.IDENTITY -> StudioGlyph.Compass
        ProblemClass.BURNOUT -> StudioGlyph.Moon
        ProblemClass.GRIEF -> StudioGlyph.Heart
        ProblemClass.TRAUMA -> StudioGlyph.Shield
        ProblemClass.MEANING -> StudioGlyph.Leaf
        ProblemClass.REGULATION -> StudioGlyph.Waves
        ProblemClass.BODY -> StudioGlyph.Heart
        ProblemClass.INCLUSION -> StudioGlyph.People
        ProblemClass.COGNITIVE -> StudioGlyph.Thought
    }

@Composable
internal fun StudioHeader(title: String, detail: String) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold,
                modifier = Modifier.semantics { heading() })
            Text(detail, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Box(
            Modifier.size(64.dp).background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(painterResource(R.drawable.psiho_mark), contentDescription = null,
                modifier = Modifier.size(38.dp), tint = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
internal fun StudioTile(
    label: String,
    glyph: StudioGlyph,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    detail: String? = null,
    compact: Boolean = false
) {
    val colors = MaterialTheme.colorScheme
    val darkSurface = colors.background.luminance() < 0.35f
    val iconColor = if (enabled) glyph.tint else colors.onSurfaceVariant
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = if (compact) 86.dp else if (detail == null) 118.dp else 164.dp),
        shape = RoundedCornerShape(20.dp),
        color = if (enabled) colors.surface else colors.background,
        contentColor = if (enabled) colors.onSurface else colors.onSurfaceVariant,
        border = BorderStroke(1.dp, colors.outlineVariant)
    ) {
        Column(
            Modifier.padding(horizontal = 8.dp, vertical = if (compact) 8.dp else 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)
        ) {
            val wellColor = when {
                !enabled -> colors.surfaceVariant
                darkSurface -> iconColor.copy(alpha = 0.12f)
                else -> colors.primaryContainer
            }
            val strokeColor = if (enabled && !darkSurface) colors.primary else iconColor
            Box(
                Modifier.size(if (compact) 32.dp else 50.dp).background(wellColor, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                val path = remember(glyph) { PathParser().parsePathString(glyph.pathData).toPath() }
                Canvas(Modifier.size(if (compact) 20.dp else 29.dp)) {
                    scale(size.width / 24f, size.height / 24f, pivot = Offset.Zero) {
                        drawPath(path, strokeColor, style = Stroke(width = 1.65f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    }
                }
            }
            Text(label, textAlign = TextAlign.Center, fontWeight = FontWeight.SemiBold,
                style = if (compact) MaterialTheme.typography.labelLarge else MaterialTheme.typography.titleMedium)
            detail?.let {
                Text(it, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant)
            }
        }
    }
}
