package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.FareType
import com.example.ui.theme.LocalPyExtendedColors

@Composable
fun FareTypeSelector(
    selectedFareType: FareType,
    onFareTypeSelected: (FareType) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalPyExtendedColors.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = stringResource(R.string.section_fare_type),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(horizontal = 4.dp),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            FareTypeOptionCard(
                title = stringResource(R.string.fare_type_cash_token),
                subtitle = stringResource(R.string.fare_type_cash_token_desc),
                selectedIcon = Icons.Rounded.ConfirmationNumber,
                unselectedIcon = Icons.Outlined.ConfirmationNumber,
                isSelected = selectedFareType == FareType.CASH_TOKEN,
                accentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                borderColor = extendedColors.lineGoldDeep,
                onClick = { onFareTypeSelected(FareType.CASH_TOKEN) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("fare_type_cash_token"),
            )

            FareTypeOptionCard(
                title = stringResource(R.string.fare_type_stored_value),
                subtitle = stringResource(R.string.fare_type_stored_value_desc),
                selectedIcon = Icons.Rounded.CreditCard,
                unselectedIcon = Icons.Outlined.CreditCard,
                isSelected = selectedFareType == FareType.STORED_VALUE_CARD,
                accentColor = extendedColors.storedValueAccent,
                selectedContainerColor = extendedColors.storedValueContainer,
                borderColor = extendedColors.storedValueAccent,
                onClick = { onFareTypeSelected(FareType.STORED_VALUE_CARD) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("fare_type_stored_value"),
            )

            FareTypeOptionCard(
                title = stringResource(R.string.fare_type_concession),
                subtitle = stringResource(R.string.fare_type_concession_desc),
                selectedIcon = Icons.Rounded.School,
                unselectedIcon = Icons.Outlined.School,
                isSelected = selectedFareType == FareType.CONCESSION,
                accentColor = extendedColors.concessionAccent,
                selectedContainerColor = extendedColors.concessionContainer,
                borderColor = extendedColors.concessionAccent,
                onClick = { onFareTypeSelected(FareType.CONCESSION) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("fare_type_concession"),
            )
        }
    }
}

@Composable
private fun FareTypeOptionCard(
    title: String,
    subtitle: String,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    isSelected: Boolean,
    accentColor: Color,
    selectedContainerColor: Color,
    borderColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor by animateColorAsState(
        targetValue = if (isSelected) selectedContainerColor else MaterialTheme.colorScheme.surface,
        animationSpec = spring(),
        label = "fare_type_bg",
    )
    val strokeColor by animateColorAsState(
        targetValue = if (isSelected) borderColor else MaterialTheme.colorScheme.outlineVariant,
        animationSpec = spring(),
        label = "fare_type_border",
    )
    val iconTint by animateColorAsState(
        targetValue = if (isSelected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = spring(),
        label = "fare_type_icon",
    )

    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = containerColor,
        border = BorderStroke(if (isSelected) 2.dp else 1.dp, strokeColor),
        tonalElevation = if (isSelected) 2.dp else 0.dp,
        modifier = modifier
            .heightIn(min = 96.dp)
            .semantics { selected = isSelected },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = if (isSelected) selectedIcon else unselectedIcon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                color = if (isSelected) accentColor else MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
