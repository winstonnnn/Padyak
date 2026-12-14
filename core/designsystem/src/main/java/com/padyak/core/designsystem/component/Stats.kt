package com.padyak.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.padyak.core.designsystem.theme.PadyakColors

/** A small label above a big number, e.g. "Distance / 42.6 km". */
@Composable
fun StatBlock(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = PadyakColors.TextSecondary)
        Text(text = value, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
    }
}

/** A [StatBlock] inside a bordered card. Set [highlighted] for records. */
@Composable
fun StatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
) {
    val background = if (highlighted) PadyakColors.MintTint else PadyakColors.Surface
    val border = if (highlighted) Color(0xFFBFE6D3) else PadyakColors.Border
    val textColor = if (highlighted) PadyakColors.EmeraldDeep else PadyakColors.Ink

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = background,
        border = BorderStroke(1.dp, border),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (highlighted) textColor else PadyakColors.TextSecondary,
            )
            Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = textColor)
        }
    }
}
