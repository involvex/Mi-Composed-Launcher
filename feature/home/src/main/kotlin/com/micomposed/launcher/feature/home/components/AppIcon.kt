package com.micomposed.launcher.feature.home.components

import android.graphics.drawable.Drawable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.micomposed.launcher.core.model.IconShape

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppIcon(
    label: String,
    iconDrawable: Drawable?,
    iconSizeDp: Int,
    iconShape: IconShape,
    showLabel: Boolean,
    isEditMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    wiggleInEditMode: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val wiggleTransition = rememberInfiniteTransition(label = "wiggle")
    val wiggleRotation by wiggleTransition.animateFloat(
        initialValue = -2.5f,
        targetValue = 2.5f,
        animationSpec =
            infiniteRepeatable(
                animation = tween(140, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
            ),
        label = "wiggle_rotation",
    )
    val shape =
        when (iconShape) {
            IconShape.Circle -> CircleShape
            IconShape.RoundedSquare -> RoundedCornerShape(16.dp)
            IconShape.Squircle -> RoundedCornerShape(22.dp)
        }
    Column(
        modifier =
            modifier
                .graphicsLayer {
                    if (wiggleInEditMode) {
                        rotationZ = wiggleRotation
                    }
                }
                .then(
                    if (wiggleInEditMode) {
                        Modifier.clickable(onClick = onClick)
                    } else {
                        Modifier.combinedClickable(onClick = onClick, onLongClick = onLongClick)
                    },
                )
                .semantics { contentDescription = label },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (iconDrawable != null) {
            Image(
                bitmap = iconDrawable.toBitmap(iconSizeDp, iconSizeDp).asImageBitmap(),
                contentDescription = null,
                modifier =
                    Modifier
                        .size(iconSizeDp.dp)
                        .clip(shape),
            )
        }
        if (showLabel) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.size(width = (iconSizeDp + 16).dp, height = 20.dp),
            )
        }
        if (isEditMode) {
            Text(
                text = "···",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}
