package com.tanivest.app.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tanivest.app.ui.theme.*

@Composable
fun CategoryFilterChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FilterChip(
        selected = isSelected,
        onClick  = onClick,
        label    = {
            Text(
                text       = label,
                fontFamily = Poppins,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                fontSize   = 13.sp,
                modifier   = Modifier.padding(vertical = 2.dp)
            )
        },
        modifier = modifier,
        shape    = RoundedCornerShape(50.dp),
        colors   = FilterChipDefaults.filterChipColors(
            selectedContainerColor       = GreenPrimary,
            selectedLabelColor           = White,
            containerColor               = GreenSurface,
            labelColor                   = TextPrimary
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled          = true,
            selected         = isSelected,
            borderColor      = GreenSurface,
            selectedBorderColor = GreenPrimary,
            borderWidth      = 1.dp,
            selectedBorderWidth = 1.dp
        )
    )
}
