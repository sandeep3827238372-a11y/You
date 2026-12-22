package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Biotech
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.Subject
import com.example.ui.theme.BotanyColor
import com.example.ui.theme.BotanyContainer
import com.example.ui.theme.BotanyDark
import com.example.ui.theme.BotanyDarkContainer
import com.example.ui.theme.ChemistryColor
import com.example.ui.theme.ChemistryContainer
import com.example.ui.theme.ChemistryDark
import com.example.ui.theme.ChemistryDarkContainer
import com.example.ui.theme.PhysicsColor
import com.example.ui.theme.PhysicsContainer
import com.example.ui.theme.PhysicsDark
import com.example.ui.theme.PhysicsDarkContainer
import com.example.ui.theme.ZoologyColor
import com.example.ui.theme.ZoologyContainer
import com.example.ui.theme.ZoologyDark
import com.example.ui.theme.ZoologyDarkContainer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class SubjectPalette(
    val accent: Color,
    val container: Color,
    val icon: ImageVector,
)

@Composable
fun subjectPalette(subject: Subject): SubjectPalette {
    val dark = isSystemInDarkTheme()
    return when (subject) {
        Subject.BOTANY ->
            SubjectPalette(
                accent = if (dark) BotanyDark else BotanyColor,
                container = if (dark) BotanyDarkContainer else BotanyContainer,
                icon = Icons.Outlined.Eco,
            )
        Subject.ZOOLOGY ->
            SubjectPalette(
                accent = if (dark) ZoologyDark else ZoologyColor,
                container = if (dark) ZoologyDarkContainer else ZoologyContainer,
                icon = Icons.Outlined.Biotech,
            )
        Subject.CHEMISTRY ->
            SubjectPalette(
                accent = if (dark) ChemistryDark else ChemistryColor,
                container = if (dark) ChemistryDarkContainer else ChemistryContainer,
                icon = Icons.Outlined.Science,
            )
        Subject.PHYSICS ->
            SubjectPalette(
                accent = if (dark) PhysicsDark else PhysicsColor,
                container = if (dark) PhysicsDarkContainer else PhysicsContainer,
                icon = Icons.Outlined.Speed,
            )
    }
}

@Composable
fun SubjectBadge(
    subject: Subject,
    modifier: Modifier = Modifier,
    showIcon: Boolean = true,
) {
    val palette = subjectPalette(subject)
    Surface(
        modifier = modifier,
        color = palette.container,
        shape = RoundedCornerShape(8.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (showIcon) {
                Icon(
                    imageVector = palette.icon,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(13.dp),
                )
            }
            Text(
                text = subject.label,
                style = MaterialTheme.typography.labelSmall,
                color = palette.accent,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
fun MetaPill(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    contentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    Surface(
        modifier = modifier,
        color = containerColor,
        shape = RoundedCornerShape(8.dp),
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (trailing != null) {
            Spacer(modifier = Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier =
                    Modifier.size(56.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp),
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

fun formatDuration(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}

fun formatShortDate(millis: Long): String {
    val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
    return sdf.format(Date(millis))
}

fun optionLetter(index: Int): String =
    when (index) {
        0 -> "A"
        1 -> "B"
        2 -> "C"
        3 -> "D"
        else -> "?"
    }
