package com.example.stokku.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.stokku.ui.theme.StatusAman
import com.example.stokku.ui.theme.StatusHabis
import com.example.stokku.ui.theme.StatusMenipis

@Composable
fun StockStatusBadge(status: String?) {
    val bgColor = when (status?.lowercase()) {
        "habis" -> StatusHabis
        "menipis" -> StatusMenipis
        else -> StatusAman
    }

    val label = when (status?.lowercase()) {
        "habis" -> "Habis"
        "menipis" -> "Menipis"
        else -> "Aman"
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 12.sp,
            style = MaterialTheme.typography.labelSmall
        )
    }
}
