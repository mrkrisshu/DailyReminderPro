package com.dailyreminderpro.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.dailyreminderpro.domain.model.Category
import com.dailyreminderpro.presentation.ui.theme.*

/**
 * Category selection chip component.
 */
@Composable
fun CategoryChip(
    category: Category,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (isSelected) {
        getCategoryColor(category)
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    
    val contentColor = if (isSelected) {
        Color.White
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    
    Surface(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        color = backgroundColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = getCategoryIcon(category),
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = category.displayName,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor
            )
        }
    }
}

/**
 * Category badge for displaying category in lists.
 */
@Composable
fun CategoryBadge(
    category: Category,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = getCategoryColor(category).copy(alpha = 0.15f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = getCategoryIcon(category),
                contentDescription = null,
                tint = getCategoryColor(category),
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = category.displayName,
                style = MaterialTheme.typography.labelSmall,
                color = getCategoryColor(category)
            )
        }
    }
}

/**
 * Get the color associated with a category.
 */
fun getCategoryColor(category: Category): Color {
    return when (category) {
        Category.STUDY -> CategoryStudy
        Category.GYM -> CategoryGym
        Category.MEDICINE -> CategoryMedicine
        Category.PERSONAL -> CategoryPersonal
        Category.OTHERS -> CategoryOthers
    }
}

/**
 * Get the icon associated with a category.
 */
fun getCategoryIcon(category: Category): ImageVector {
    return when (category) {
        Category.STUDY -> Icons.Default.School
        Category.GYM -> Icons.Default.FitnessCenter
        Category.MEDICINE -> Icons.Default.Medication
        Category.PERSONAL -> Icons.Default.Person
        Category.OTHERS -> Icons.Default.MoreHoriz
    }
}
