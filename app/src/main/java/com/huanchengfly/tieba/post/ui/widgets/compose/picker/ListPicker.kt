package com.huanchengfly.tieba.post.ui.widgets.compose.picker

import androidx.compose.foundation.background
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material.Text
import com.huanchengfly.tieba.post.ui.theme.flow.FlowDesign
import com.huanchengfly.tieba.post.ui.theme.flow.LocalFlowDesign
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Icon
import androidx.compose.ui.draw.clip
import com.huanchengfly.tieba.post.ui.theme.flow.FlowShapes
import com.huanchengfly.tieba.post.ui.theme.flow.FlowSpacing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.ui.widgets.compose.ProvideContentColor
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentMapOf

@Composable
fun <ItemValue> ListSinglePicker(
    itemTitles: ImmutableList<String>,
    itemValues: ImmutableList<ItemValue>,
    selectedPosition: Int,
    onItemSelected: (position: Int, title: String, value: ItemValue, changed: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    itemIcons: ImmutableMap<ItemValue, @Composable () -> Unit> = persistentMapOf(),
    selectedIndicator: @Composable () -> Unit = {
        if (LocalFlowDesign.current == FlowDesign.Pixel) {
            androidx.compose.material3.RadioButton(selected = true, onClick = null)
        } else Icon(
            imageVector = Icons.Rounded.Check,
            contentDescription = stringResource(id = R.string.desc_checked)
        )
    },
    colors: PickerColors = PickerDefaults.pickerColors(),
    enabled: Boolean = true,
) {
    if (itemTitles.size != itemValues.size) error("titles and values do not match!")
    if (itemTitles.isEmpty()) return
    if (LocalFlowDesign.current == FlowDesign.Glass) {
        Column(modifier.selectableGroup()) {
            itemTitles.forEachIndexed { index, label ->
                val selected = index == selectedPosition
                val value = itemValues[index]
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        .selectable(selected, enabled = enabled, role = androidx.compose.ui.semantics.Role.RadioButton) {
                            onItemSelected(index, label, value, !selected)
                        }.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ProvideContentColor(colors.itemColor(enabled).value) {
                        itemIcons[value]?.invoke()
                        Text(label, Modifier.weight(1f), style = androidx.compose.material3.MaterialTheme.typography.bodyLarge,
                            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal)
                    }
                    if (selected) ProvideContentColor(colors.selectedItemColor(enabled).value) { selectedIndicator() }
                }
            }
        }
        return
    }
    Column(modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(FlowSpacing.small)) {
        itemTitles.forEachIndexed { index, label ->
            val selected = index == selectedPosition
            val value = itemValues[index]
            val tint = colors.selectedItemColor(enabled).value
            Row(Modifier.fillMaxWidth().clip(FlowShapes.item)
                .background(if (selected) androidx.compose.material3.MaterialTheme.colorScheme.secondaryContainer
                    else androidx.compose.ui.graphics.Color.Transparent)
                .selectable(selected, enabled = enabled, role = androidx.compose.ui.semantics.Role.RadioButton) {
                    onItemSelected(index, label, value, !selected)
                }.heightIn(min = FlowSpacing.touch).padding(horizontal = FlowSpacing.gutter, vertical = FlowSpacing.medium),
                horizontalArrangement = Arrangement.spacedBy(FlowSpacing.postPadding),
                verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(FlowSpacing.navHeight), contentAlignment = Alignment.Center) {
                    if (selected) ProvideContentColor(tint) { selectedIndicator() }
                    else androidx.compose.material3.RadioButton(selected = false, onClick = null, enabled = enabled)
                }
                ProvideContentColor(if (selected) tint else colors.itemColor(enabled).value) {
                    itemIcons[value]?.invoke()
                    Text(label, Modifier.weight(1f), style = androidx.compose.material3.MaterialTheme.typography.bodyLarge,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
                }
            }
        }
    }
}
