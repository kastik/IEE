package com.kastik.apps.core.ui.announcement

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kastik.apps.core.designsystem.component.IeePreview
import com.kastik.apps.core.designsystem.component.IeeTag
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Composable
fun AnnouncementCard(
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    onLonClick: () -> Unit = {},
    publisher: String,
    title: String,
    categories: ImmutableList<String>,
    date: String,
    content: String,
    isPinned: Boolean,
    isBookmarked: Boolean,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by
        animateFloatAsState(
            targetValue = if (isPressed) 0.90f else 1f,
            animationSpec =
                spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow,
                ),
        )

    ElevatedCard(
        modifier =
            modifier
                .fillMaxWidth()
                .scale(scale)
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = LocalIndication.current,
                    onClick = onClick,
                    onLongClick = onLonClick,
                ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors =
            CardDefaults.cardColors(
                containerColor =
                    if (isPinned) MaterialTheme.colorScheme.surfaceContainerHighest
                    else MaterialTheme.colorScheme.surfaceContainer
            ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = publisher,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                )
                Text(
                    text = date,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.tertiary,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = AnnotatedString.fromHtml(title.collapseWhitespace()),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if(isBookmarked){
                    Icon(
                        imageVector = Icons.Filled.Bookmark,
                        contentDescription = "",
                    )
                }
            }


            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = AnnotatedString.fromHtml(content.collapseWhitespace()),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(4.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(vertical = 4.dp).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 2.dp),
            ) {
                items(categories) { category ->
                    IeeTag(text = category)
                }
            }
        }
    }
}

private fun String.collapseWhitespace(): String = replace(Regex("\\s+"), " ").trim()

@Preview
@Composable
private fun PreviewAnnouncementCard() {
    IeePreview {
        AnnouncementCard(
            onClick = {},
            publisher = "Kostas Papastathopoulos",
            title = "The quick brown fox",
            categories = persistentListOf("The", "Quick", "Brown", "Fox"),
            date = "25-1-2019 08:34",
            content = "The quick brown fox jumps over the lazy dog",
            isPinned = false,
            isBookmarked = false
        )
    }
}

@Preview
@Composable
private fun PreviewPinnedAnnouncementCard() {
    IeePreview {
        AnnouncementCard(
            onClick = {},
            publisher = "Kostas Papastathopoulos",
            title = "The quick brown fox",
            categories = persistentListOf("The", "Quick", "Brown", "Fox"),
            date = "25-1-2019 08:34",
            content = "The quick brown fox jumps over the lazy dog",
            isPinned = true,
            isBookmarked = true
        )
    }
}
