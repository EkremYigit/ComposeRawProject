package com.example.composerawproject.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.composerawproject.ui.theme.DiscountRed
import com.example.composerawproject.util.formatCountdown
import kotlinx.coroutines.delay

/**
 * Ticks once per second until [endEpochMillis] is reached, recomputing against the wall clock so it
 * stays accurate even if a frame is dropped.
 */
@Composable
fun CountdownTimer(endEpochMillis: Long, modifier: Modifier = Modifier) {
    var remaining by remember(endEpochMillis) {
        mutableLongStateOf(endEpochMillis - System.currentTimeMillis())
    }

    LaunchedEffect(endEpochMillis) {
        while (remaining > 0) {
            delay(1000)
            remaining = endEpochMillis - System.currentTimeMillis()
        }
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(DiscountRed)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Icon(
            imageVector = Icons.Filled.Timer,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(14.dp),
        )
        Text(
            text = if (remaining > 0) formatCountdown(remaining) else "Ended",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
        )
    }
}
