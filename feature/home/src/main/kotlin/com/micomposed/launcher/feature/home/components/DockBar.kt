package com.micomposed.launcher.feature.home.components

import android.graphics.drawable.Drawable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.micomposed.launcher.core.model.DockSlot
import com.micomposed.launcher.core.model.GridSpec
import com.micomposed.launcher.core.model.IconShape

data class DockAppUi(
    val slot: DockSlot,
    val label: String,
    val drawable: Drawable?,
)

@Composable
fun DockBar(
    apps: List<DockAppUi>,
    gridSpec: GridSpec,
    iconShape: IconShape,
    dockAlpha: Float,
    isEditMode: Boolean,
    onAppClick: (DockSlot) -> Unit,
    onAppLongClick: (DockSlot) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color.Black.copy(alpha = dockAlpha))
                .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        apps.forEach { dockApp ->
            if (dockApp.slot.appKey != null && dockApp.drawable != null) {
                AppIcon(
                    label = dockApp.label,
                    iconDrawable = dockApp.drawable,
                    iconSizeDp = gridSpec.iconSizeDp,
                    iconShape = iconShape,
                    showLabel = false,
                    isEditMode = isEditMode,
                    onClick = { onAppClick(dockApp.slot) },
                    onLongClick = { onAppLongClick(dockApp.slot) },
                )
            }
        }
    }
}
