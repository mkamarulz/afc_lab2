package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.FareCalculationResult
import com.example.domain.MoneyFormatter
import com.example.model.FareType
import com.example.ui.theme.LocalPyExtendedColors

@Composable
fun FareResultTicket(
    result: FareCalculationResult,
    comparisonResults: List<FareCalculationResult>,
    selectedFareType: FareType,
    onSelectFareType: (FareType) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalPyExtendedColors.current
    val backgroundCutoutColor = MaterialTheme.colorScheme.background

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("fare_result_ticket"),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 2.dp,
        shadowElevation = 2.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Golden ticket header bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(extendedColors.lineGold)
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ConfirmationNumber,
                        contentDescription = stringResource(R.string.cd_ticket_icon),
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = stringResource(R.string.result_label_sample_fare).uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }

                when (result) {
                    is FareCalculationResult.Success -> {
                        RouteCodePill(
                            originCode = result.origin.code,
                            destinationCode = result.destination.code,
                        )
                    }
                    is FareCalculationResult.SameStation -> {
                        RouteCodePill(
                            originCode = result.station.code,
                            destinationCode = result.station.code,
                        )
                    }
                    is FareCalculationResult.FareNotFound -> {
                        RouteCodePill(
                            originCode = result.origin.code,
                            destinationCode = result.destination.code,
                        )
                    }
                    is FareCalculationResult.UnknownStation -> Unit
                }
            }

            // Main fare display body
            AnimatedContent(
                targetState = result,
                transitionSpec = {
                    (fadeIn() + slideInVertically { it / 6 }) togetherWith
                        (fadeOut() + slideOutVertically { -it / 6 })
                },
                label = "fare_result_anim",
            ) { currentResult ->
                when (currentResult) {
                    is FareCalculationResult.Success -> {
                        SuccessTicketBody(
                            result = currentResult,
                            comparisonResults = comparisonResults,
                            selectedFareType = selectedFareType,
                            onSelectFareType = onSelectFareType,
                            notchColor = backgroundCutoutColor,
                        )
                    }
                    is FareCalculationResult.SameStation -> {
                        SameStationBody(result = currentResult)
                    }
                    is FareCalculationResult.UnknownStation -> {
                        ErrorTicketBody(
                            title = stringResource(R.string.result_unknown_station_title),
                            message = stringResource(
                                R.string.result_unknown_station_body,
                                currentResult.unknownCodes.joinToString(", "),
                            ),
                        )
                    }
                    is FareCalculationResult.FareNotFound -> {
                        ErrorTicketBody(
                            title = stringResource(R.string.result_fare_not_found_title),
                            message = stringResource(R.string.result_fare_not_found_body),
                        )
                    }
                }
            }

            // Mandatory sample teaching data footer strip inside every result state
            Surface(
                color = extendedColors.warningContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = stringResource(R.string.cd_disclaimer_icon),
                        tint = extendedColors.warningOnContainer,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = stringResource(R.string.ticket_footer_disclaimer),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = extendedColors.warningOnContainer,
                    )
                }
            }
        }
    }
}

@Composable
private fun RouteCodePill(
    originCode: String,
    destinationCode: String,
) {
    Surface(
        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.14f),
        shape = RoundedCornerShape(999.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = originCode,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary,
            )
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(12.dp),
            )
            Text(
                text = destinationCode,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary,
            )
        }
    }
}

@Composable
private fun SuccessTicketBody(
    result: FareCalculationResult.Success,
    comparisonResults: List<FareCalculationResult>,
    selectedFareType: FareType,
    onSelectFareType: (FareType) -> Unit,
    notchColor: Color,
) {
    val extendedColors = LocalPyExtendedColors.current
    val tokenFareSen = comparisonResults
        .filterIsInstance<FareCalculationResult.Success>()
        .firstOrNull { it.fareType == FareType.CASH_TOKEN }
        ?.amountSen
    val savingsSen = if (tokenFareSen != null && result.amountSen < tokenFareSen) {
        tokenFareSen - result.amountSen
    } else {
        0
    }
    val stopsLabel = if (result.stopsCount == 1) {
        stringResource(R.string.result_stop_singular)
    } else {
        stringResource(R.string.result_stops_plural, result.stopsCount)
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "${result.origin.name} → ${result.destination.name}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        text = result.formattedRm,
                        style = MaterialTheme.typography.displayMedium,
                        color = extendedColors.ticketInk,
                        modifier = Modifier.testTag("fare_result_rm"),
                    )
                    Text(
                        text = stringResource(R.string.result_sen_format, result.amountSen),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("fare_result_sen"),
                    )
                }

                if (savingsSen > 0) {
                    Surface(
                        color = extendedColors.storedValueContainer,
                        shape = RoundedCornerShape(999.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Savings,
                                contentDescription = null,
                                tint = extendedColors.storedValueAccent,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = stringResource(
                                    R.string.result_savings_format,
                                    MoneyFormatter.formatSenAsRm(savingsSen),
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = extendedColors.storedValueAccent,
                            )
                        }
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MetadataPill(label = stopsLabel)
                MetadataPill(
                    label = if (result.isReversedLookup) {
                        stringResource(R.string.result_reversed_lookup)
                    } else {
                        stringResource(R.string.result_direct_lookup)
                    },
                    icon = if (result.isReversedLookup) Icons.Rounded.SwapHoriz else null,
                )
            }
        }

        TicketPerforationDivider(
            notchColor = notchColor,
            dashColor = MaterialTheme.colorScheme.outlineVariant,
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.result_compare_heading),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                comparisonResults.filterIsInstance<FareCalculationResult.Success>().forEach { item ->
                    val isCurrent = item.fareType == selectedFareType
                    val shortTitle = when (item.fareType) {
                        FareType.CASH_TOKEN -> stringResource(R.string.fare_type_cash_token)
                        FareType.STORED_VALUE_CARD -> stringResource(R.string.fare_type_stored_value)
                        FareType.CONCESSION -> stringResource(R.string.fare_type_concession)
                    }
                    Surface(
                        onClick = { onSelectFareType(item.fareType) },
                        shape = MaterialTheme.shapes.small,
                        color = if (isCurrent) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        },
                        border = BorderStroke(
                            width = if (isCurrent) 1.5.dp else 1.dp,
                            color = if (isCurrent) {
                                extendedColors.lineGoldDeep
                            } else {
                                Color.Transparent
                            },
                        ),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = shortTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = item.formattedRm,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SameStationBody(result: FareCalculationResult.SameStation) {
    val extendedColors = LocalPyExtendedColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.LocationOn,
                contentDescription = null,
                tint = extendedColors.lineGoldDeep,
                modifier = Modifier.size(22.dp),
            )
            Text(
                text = stringResource(R.string.result_same_station_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        Text(
            text = result.formattedRm,
            style = MaterialTheme.typography.displayMedium,
            color = extendedColors.ticketInk,
            modifier = Modifier.testTag("fare_result_rm"),
        )
        Text(
            text = stringResource(R.string.result_sen_format, result.amountSen),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.testTag("fare_result_sen"),
        )
        Text(
            text = stringResource(R.string.result_same_station_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ErrorTicketBody(
    title: String,
    message: String,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(22.dp),
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun MetadataPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(999.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(13.dp),
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun TicketPerforationDivider(
    notchColor: Color,
    dashColor: Color,
) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(22.dp),
    ) {
        val midY = size.height / 2f
        val notchRadius = 11.dp.toPx()
        drawLine(
            color = dashColor,
            start = Offset(notchRadius + 6.dp.toPx(), midY),
            end = Offset(size.width - notchRadius - 6.dp.toPx(), midY),
            strokeWidth = 1.5.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f),
        )
        drawCircle(
            color = notchColor,
            radius = notchRadius,
            center = Offset(0f, midY),
        )
        drawCircle(
            color = notchColor,
            radius = notchRadius,
            center = Offset(size.width, midY),
        )
    }
}
