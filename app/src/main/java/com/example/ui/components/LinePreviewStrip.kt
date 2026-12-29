package com.example.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.Station
import com.example.ui.theme.LocalPyExtendedColors

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LinePreviewStrip(
    stations: List<Station>,
    originCode: String,
    destinationCode: String,
    onSetOrigin: (String) -> Unit,
    onSetDestination: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalPyExtendedColors.current
    val originOrder = stations.firstOrNull { it.code == originCode }?.sequenceOrder ?: -1
    val destOrder = stations.firstOrNull { it.code == destinationCode }?.sequenceOrder ?: -1
    val minOrder = minOf(originOrder, destOrder)
    val maxOrder = maxOf(originOrder, destOrder)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 4.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = stringResource(R.string.section_line_preview, stations.size),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = stringResource(R.string.line_preview_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 4.dp),
        ) {
            itemsIndexed(items = stations, key = { _, station -> station.code }) { index, station ->
                val isOrigin = station.code == originCode
                val isDestination = station.code == destinationCode
                val isInSegment = minOrder >= 0 && station.sequenceOrder in minOrder..maxOrder
                val isLeftHighlighted =
                    index > 0 && minOrder >= 0 && station.sequenceOrder in (minOrder + 1)..maxOrder
                val isRightHighlighted =
                    index < stations.lastIndex && minOrder >= 0 && station.sequenceOrder in minOrder until maxOrder
                val roleLabel = when {
                    isOrigin && isDestination -> stringResource(R.string.chip_same_tag)
                    isOrigin -> stringResource(R.string.chip_origin_tag)
                    isDestination -> stringResource(R.string.chip_destination_tag)
                    else -> null
                }

                Column(
                    modifier = Modifier
                        .width(88.dp)
                        .clip(MaterialTheme.shapes.small)
                        .combinedClickable(
                            onClick = { onSetDestination(station.code) },
                            onLongClick = { onSetOrigin(station.code) },
                        )
                        .semantics {
                            contentDescription = "${station.code} ${station.name}"
                        }
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Tag row (fixed height so the rail stays perfectly horizontal)
                    Box(
                        modifier = Modifier.height(18.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (roleLabel != null) {
                            Surface(
                                color = if (isDestination && !isOrigin) {
                                    extendedColors.lineGold
                                } else {
                                    MaterialTheme.colorScheme.onBackground
                                },
                                shape = RoundedCornerShape(4.dp),
                            ) {
                                Text(
                                    text = roleLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDestination && !isOrigin) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.background
                                    },
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Connecting line + station node
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .background(
                                    when {
                                        index == 0 -> MaterialTheme.colorScheme.background
                                        isLeftHighlighted -> extendedColors.lineGold
                                        else -> MaterialTheme.colorScheme.outlineVariant
                                    },
                                ),
                        )
                        Box(
                            modifier = Modifier
                                .size(if (isOrigin || isDestination) 18.dp else 13.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isOrigin || isDestination -> extendedColors.lineGold
                                        isInSegment -> MaterialTheme.colorScheme.surface
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    },
                                )
                                .border(
                                    width = if (isInSegment) 3.dp else 2.dp,
                                    color = if (isInSegment) {
                                        extendedColors.lineGoldDeep
                                    } else {
                                        MaterialTheme.colorScheme.outline
                                    },
                                    shape = CircleShape,
                                ),
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .background(
                                    when {
                                        index == stations.lastIndex -> MaterialTheme.colorScheme.background
                                        isRightHighlighted -> extendedColors.lineGold
                                        else -> MaterialTheme.colorScheme.outlineVariant
                                    },
                                ),
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = station.code,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isOrigin || isDestination) FontWeight.Bold else FontWeight.Medium,
                        color = if (isInSegment) {
                            MaterialTheme.colorScheme.onBackground
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                    Text(
                        text = station.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )
                }
            }
        }
    }
}
