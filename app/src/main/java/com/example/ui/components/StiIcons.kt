package com.example.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.NightShelter
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.Umbrella
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Wc
import androidx.compose.material.icons.rounded.WbCloudy
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.example.data.model.NearestPoiCategory

/**
 * Style batch S3: icons instead of emoji on screen (emoji render differently on every phone and
 * clash with the Material icons around them). Emoji stay in shared texts such as GPX summaries.
 */
object StiIcons {
    /** The weather service still describes codes with an emoji; map it to an icon for the UI. */
    fun weather(emoji: String?): ImageVector = when (emoji?.trim()) {
        "☀️", "☀" -> Icons.Rounded.WbSunny
        "🌤️", "🌤", "⛅" -> Icons.Rounded.WbCloudy
        "☁️", "☁", "🌫️", "🌫" -> Icons.Rounded.Cloud
        "🌦️", "🌦" -> Icons.Rounded.Grain
        "🌧️", "🌧" -> Icons.Rounded.Umbrella
        "❄️", "❄" -> Icons.Rounded.AcUnit
        "⛈️", "⛈" -> Icons.Rounded.Thunderstorm
        else -> Icons.Rounded.WbCloudy
    }

    fun nearestPoi(category: NearestPoiCategory): ImageVector = when (category) {
        NearestPoiCategory.SHELTER -> Icons.Rounded.NightShelter
        NearestPoiCategory.WATER -> Icons.Rounded.WaterDrop
        NearestPoiCategory.TOILET -> Icons.Rounded.Wc
        NearestPoiCategory.SHOP -> Icons.Rounded.ShoppingBasket
    }
}

/** A small icon followed by its label, in one colour. */
@Composable
fun IconLabel(
    icon: ImageVector,
    text: String,
    modifier: Modifier = Modifier,
    color: Color = LocalContentColor.current,
    style: TextStyle = MaterialTheme.typography.labelSmall
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(text, style = style, color = color)
    }
}
