package de.robnice.homeshoplist.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import de.robnice.homeshoplist.R
import de.robnice.homeshoplist.data.product.ProductAliasEntity
import de.robnice.homeshoplist.data.product.ProductDetails
import de.robnice.homeshoplist.data.product.ScanLookupResult
import de.robnice.homeshoplist.model.ShoppingArea
import de.robnice.homeshoplist.model.label
import de.robnice.homeshoplist.ui.util.t
import java.io.File

/** Why the product dialog is open. */
sealed interface ProductSheetMode {
    /** A barcode was scanned: the dialog adds a new item. */
    data class Scan(val barcode: String, val status: ScanLookupResult.Status) : ProductSheetMode

    /** An item of the list was tapped: the dialog changes it. */
    data class Edit(val itemId: String) : ProductSheetMode
}

/**
 * The product dialog: picture and name from Open Food Facts, the title for the list with the
 * aliases to choose from, and the category. The same dialog after a scan and when tapping an item.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProductSheet(
    mode: ProductSheetMode,
    details: ProductDetails?,
    initialTitle: String,
    initialArea: ShoppingArea?,
    areas: List<ShoppingArea>,
    showCategory: Boolean,
    canAssignBarcode: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (title: String, area: ShoppingArea?, scanNext: Boolean) -> Unit,
    onDeleteAlias: (ProductAliasEntity) -> Unit,
    onRestoreAlias: (ProductAliasEntity) -> Unit,
    onAssignBarcode: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val sheetKey = when (mode) {
        is ProductSheetMode.Scan -> "scan:${mode.barcode}"
        is ProductSheetMode.Edit -> "edit:${mode.itemId}"
    }
    var titleValue by rememberSaveable(sheetKey, stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(initialTitle, TextRange(initialTitle.length)))
    }
    var area by rememberSaveable(sheetKey) { mutableStateOf(initialArea) }
    var aliases by remember(details) { mutableStateOf(details?.aliases.orEmpty()) }
    var lastDeleted by remember(sheetKey) { mutableStateOf<ProductAliasEntity?>(null) }
    val focusRequester = remember { FocusRequester() }
    val product = details?.product
    val hasOffData = product?.hasOffData == true
    val title = titleValue.text.trim()

    LaunchedEffect(sheetKey) {
        focusRequester.requestFocus()
    }

    fun setTitle(text: String) {
        titleValue = TextFieldValue(text, TextRange(text.length))
    }

    fun confirm(scanNext: Boolean) {
        if (title.isNotEmpty()) onConfirm(title, area.takeIf { showCategory }, scanNext)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 16.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Picture and what Open Food Facts calls the product
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProductImage(
                    imagePath = product?.imagePath,
                    placeholder = (area ?: initialArea ?: ShoppingArea.OTHER).emoji
                )
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    when {
                        hasOffData -> {
                            Text(
                                text = product?.offName.orEmpty(),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            val subtitle = listOfNotNull(product?.offBrand, product?.offQuantity)
                                .joinToString(" · ")
                            if (subtitle.isNotEmpty()) {
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        mode is ProductSheetMode.Scan && mode.status == ScanLookupResult.Status.UNAVAILABLE ->
                            InfoText(t(R.string.scan_lookup_failed))

                        mode is ProductSheetMode.Scan ->
                            InfoText(t(R.string.scan_product_not_found))

                        else -> Unit
                    }
                }
            }

            OutlinedTextField(
                value = titleValue,
                onValueChange = { titleValue = it },
                label = { Text(t(R.string.product_title_label)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester),
                shape = MaterialTheme.shapes.large,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { confirm(scanNext = false) })
            )

            val suggestions = details?.offTitleSuggestions.orEmpty()
            if (suggestions.isNotEmpty()) {
                SectionLabel(t(R.string.product_suggestions))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    suggestions.forEach { suggestion ->
                        SuggestionChip(
                            onClick = { setTitle(suggestion) },
                            label = { Text(suggestion) }
                        )
                    }
                }
            }

            if (aliases.isNotEmpty() || lastDeleted != null) {
                SectionLabel(t(R.string.product_aliases))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    aliases.forEach { alias ->
                        InputChip(
                            selected = alias.normalized == title.lowercase(),
                            onClick = { setTitle(alias.text) },
                            label = { Text(alias.text) },
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = t(R.string.product_delete_alias),
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clickable {
                                            aliases = aliases - alias
                                            lastDeleted = alias
                                            onDeleteAlias(alias)
                                        }
                                )
                            }
                        )
                    }
                }
                lastDeleted?.let { deleted ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = t(R.string.product_alias_deleted).format(deleted.text),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = {
                            onRestoreAlias(deleted)
                            aliases = (aliases + deleted).sortedByDescending { it.lastUsedAt }
                            lastDeleted = null
                        }) {
                            Text(t(R.string.product_undo))
                        }
                    }
                }
            }

            if (showCategory) {
                CategoryRow(
                    selected = area,
                    areas = areas,
                    onSelected = { area = it }
                )
            }

            if (mode is ProductSheetMode.Edit && details == null && canAssignBarcode) {
                OutlinedButton(onClick = onAssignBarcode) {
                    Icon(Icons.Default.QrCodeScanner, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(t(R.string.product_assign_barcode))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDismiss) {
                    Text(t(R.string.clear_completed_confirm_btn_cancel))
                }
                if (mode is ProductSheetMode.Scan) {
                    OutlinedButton(onClick = { confirm(scanNext = true) }, enabled = title.isNotEmpty()) {
                        Text(t(R.string.product_scan_next))
                    }
                    Button(onClick = { confirm(scanNext = false) }, enabled = title.isNotEmpty()) {
                        Text(t(R.string.add))
                    }
                } else {
                    Button(onClick = { confirm(scanNext = false) }, enabled = title.isNotEmpty()) {
                        Text(t(R.string.product_apply))
                    }
                }
            }

            if (hasOffData && product != null) {
                val uriHandler = LocalUriHandler.current
                Text(
                    text = t(R.string.product_off_attribution),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.clickable {
                        uriHandler.openUri("https://world.openfoodfacts.org/product/${product.barcode}")
                    }
                )
            }
        }
    }
}

@Composable
private fun ProductImage(imagePath: String?, placeholder: String) {
    val file = imagePath?.let { File(it) }?.takeIf { it.exists() }
    Box(
        modifier = Modifier
            .size(88.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        if (file != null) {
            AsyncImage(
                model = file,
                contentDescription = t(R.string.product_image),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(88.dp)
                    .background(androidx.compose.ui.graphics.Color.White)
            )
        } else {
            Text(text = placeholder, style = MaterialTheme.typography.headlineMedium)
        }
    }
}

@Composable
private fun InfoText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 4.dp)
    )
}

@Composable
private fun CategoryRow(
    selected: ShoppingArea?,
    areas: List<ShoppingArea>,
    onSelected: (ShoppingArea) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        SectionLabel(t(R.string.product_category))
        Spacer(Modifier.width(12.dp))
        Box {
            OutlinedButton(onClick = { expanded = true }) {
                val shown = selected ?: ShoppingArea.OTHER
                Text("${shown.emoji}  ${shown.label()}")
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                areas.forEach { area ->
                    DropdownMenuItem(
                        text = { Text("${area.emoji}  ${area.label()}") },
                        onClick = {
                            expanded = false
                            onSelected(area)
                        }
                    )
                }
            }
        }
    }
    Spacer(Modifier.height(0.dp))
}
