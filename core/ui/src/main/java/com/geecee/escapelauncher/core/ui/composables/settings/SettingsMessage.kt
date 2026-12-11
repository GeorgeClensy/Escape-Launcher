package com.geecee.escapelauncher.core.ui.composables.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.geecee.escapelauncher.core.ui.composables.AutoResizingText

@Composable
fun SettingsMessage(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    iconContentDescription: String,
    title: String,
    message: String,
    onClick: () -> Unit,
) {
    Card(
        modifier = modifier
            .padding(vertical = 1.dp)
            .fillMaxWidth()
            .clickable(onClick = {
                onClick()
            }),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    ) {
        Row(
            Modifier
                .padding(top = 24.dp, start = 12.dp, end = 24.dp, bottom = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                iconContentDescription,
                Modifier
                    .padding(3.dp)
                    .size(60.dp)
            )

            Spacer(
                Modifier.width(10.dp)
            )

            Column {
                AutoResizingText(
                    text = title,
                    modifier = Modifier,
                    color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.W600)
                )

                Spacer(Modifier.height(5.dp))

                AutoResizingText(
                    text = message,
                    modifier = Modifier,
                    color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Start,
                    maxLines = 100,
                    singleLine = false
                )
            }
        }
    }
}
