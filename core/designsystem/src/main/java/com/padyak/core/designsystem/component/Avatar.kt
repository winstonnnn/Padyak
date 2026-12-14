package com.padyak.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.padyak.core.designsystem.theme.PadyakColors

/** A round avatar that shows the rider's initials. */
@Composable
fun PadyakAvatar(
    initials: String,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    background: Color = PadyakColors.Forest,
    textColor: Color = Color.White,
    borderColor: Color? = null,
) {
    val base = modifier
        .size(size)
        .background(background, CircleShape)
    Box(
        modifier = if (borderColor != null) base.border(2.dp, borderColor, CircleShape) else base,
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initials,
            color = textColor,
            fontWeight = FontWeight.SemiBold,
            fontSize = (size.value * 0.34f).sp,
        )
    }
}
