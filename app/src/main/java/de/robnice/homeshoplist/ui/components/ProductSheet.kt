package de.robnice.homeshoplist.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Title
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Sell
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Refresh
import kotlinx.coroutines.launch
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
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
    onAssignBarcode: () -> Unit,
    /** Uncropped photo of the product (may ask Open Food Facts); null if there is none. */
    loadPhoto: suspend () -> File? = { null },
    /** The same photo in full size, for the large view. */
    loadLargePhoto: suspend () -> File? = { null },
    /**
     * Asks Open Food Facts again for this product; returns the category now suggested, null if
     * that did not work. The new data itself arrives through [details].
     */
    onRefresh: (suspend () -> ShoppingArea?)? = null,
    /** Opens the search at Open Food Facts with the current title; null without consent. */
    onSearchOff: ((String) -> Unit)? = null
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
    val product = details?.product
    val hasOffData = product?.hasOffData == true
    val title = titleValue.text.trim()

    // The title field gets no focus on its own, so the keyboard only opens when the user taps it
    // The alias of the item's title links the item to its product; it cannot be deleted here
    val linkedAlias = (mode as? ProductSheetMode.Edit)?.let {
        de.robnice.homeshoplist.data.product.ScannedProductRepository.normalizeTitle(initialTitle)
    }
    var showLargeImage by remember(sheetKey) { mutableStateOf(false) }
    var refreshing by remember(sheetKey) { mutableStateOf(false) }
    // Files keep their names when refreshed; this makes the pictures load again
    var refreshCount by remember(sheetKey) { mutableStateOf(0) }
    val sheetScope = androidx.compose.runtime.rememberCoroutineScope()
    val frontImage = product?.imagePath?.let { File(it) }?.takeIf { it.exists() }
    // The cropped front image until the uncropped photo is there
    val photo by androidx.compose.runtime.produceState<File?>(null, sheetKey, frontImage, refreshCount) {
        // Also without a front image: it may have failed to download, loadPhoto tries again
        if (hasOffData) value = loadPhoto()
    }
    val imageFile = photo ?: frontImage

    fun setTitle(text: String) {
        titleValue = TextFieldValue(text, TextRange(text.length))
    }

    fun confirm(scanNext: Boolean) {
        if (title.isNotEmpty()) onConfirm(title, area.takeIf { showCategory }, scanNext)
    }

    if (showLargeImage && imageFile != null) {
        val largePhoto by androidx.compose.runtime.produceState<File?>(null, sheetKey, refreshCount) {
            value = loadLargePhoto()
        }
        var largeLoading by remember(sheetKey) { mutableStateOf(true) }
        LaunchedEffect(largePhoto) { if (largePhoto != null) largeLoading = false }
        LaunchedEffect(sheetKey) {
            // Give up waiting visibly after a while; the smaller photo stays
            kotlinx.coroutines.delay(15_000)
            largeLoading = false
        }
        LargeProductImage(
            file = imageFile,
            largeFile = largePhoto,
            loading = largePhoto == null && largeLoading,
            onDismiss = { showLargeImage = false }
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        // The sheet's own back handling comes before the keyboard's: the arrow that closes the
        // keyboard would close the sheet as well. The keyboard takes the back press first like this
        properties = androidx.compose.material3.ModalBottomSheetProperties(shouldDismissOnBackPress = false)
    ) {
        androidx.activity.compose.BackHandler(onBack = onDismiss)
        Column(
            modifier = Modifier
                // The sheet is a window of its own: the tag is visible to the screenshot tools only like this
                .semantics { testTagsAsResourceId = true }
                .testTag("product_sheet")
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 16.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ProductHeader(
                mode = mode,
                product = product,
                hasOffData = hasOffData,
                imageFile = imageFile,
                area = area.takeIf { showCategory && hasOffData },
                refreshing = refreshing,
                onImageClick = { showLargeImage = true },
                // Load the product data again (picture, name, category)
                onRefresh = if (onRefresh != null && product != null) {
                    {
                        refreshing = true
                        sheetScope.launch {
                            val newArea = onRefresh()
                            if (newArea != null) {
                                area = newArea
                                refreshCount++
                            }
                            refreshing = false
                        }
                    }
                } else null
            )

            OutlinedTextField(
                value = titleValue,
                onValueChange = { titleValue = it },
                label = { Text(t(R.string.product_title_label)) },
                leadingIcon = { Icon(Icons.Default.Title, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { confirm(scanNext = false) })
            )

            val suggestions = details?.offTitleSuggestions.orEmpty()
            if (suggestions.isNotEmpty()) {
                ChipBox(label = t(R.string.product_suggestions), icon = Icons.Outlined.AutoAwesome) {
                    suggestions.forEach { suggestion ->
                        SuggestionChip(
                            onClick = { setTitle(suggestion) },
                            label = { Text(suggestion) },
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            }

            if (aliases.isNotEmpty() || lastDeleted != null) {
                ChipBox(label = t(R.string.product_aliases), icon = Icons.Outlined.Sell) {
                    aliases.forEach { alias ->
                        InputChip(
                            selected = alias.normalized == de.robnice.homeshoplist.data.product.ScannedProductRepository.normalizeTitle(title),
                            onClick = { setTitle(alias.text) },
                            label = { Text(alias.text) },
                            shape = RoundedCornerShape(12.dp),
                            trailingIcon = if (alias.normalized == linkedAlias) {
                                null
                            } else {
                                {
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

            val canSearch = mode is ProductSheetMode.Edit && canAssignBarcode
            if (canSearch || showCategory) {
                androidx.compose.material3.HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant
                )
                Text(
                    text = t(R.string.product_more_actions),
                    style = MaterialTheme.typography.titleMedium
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (canSearch) {
                        // Link the item to a product, or to another one: by scanning, or by searching its name
                        ActionRow(
                            icon = BarcodeScannerIcon,
                            text = t(R.string.product_assign_barcode),
                            onClick = onAssignBarcode
                        )
                        if (onSearchOff != null) {
                            ActionRow(
                                icon = Icons.Default.Search,
                                text = t(R.string.off_search_button),
                                onClick = { onSearchOff(title) }
                            )
                        }
                    }
                    if (showCategory) {
                        CategoryRow(
                            selected = area,
                            areas = areas,
                            onSelected = { area = it }
                        )
                    }
                }
            }

            if (hasOffData && product != null) {
                var showOffPage by remember(sheetKey) { mutableStateOf(false) }
                // Non-food products come from the other databases of the association
                val project = de.robnice.homeshoplist.data.product.OffProject.of(product.productType)
                if (showOffPage) {
                    OffProductPage(
                        url = project.productPage(product.barcode),
                        title = project.displayName,
                        onDismiss = { showOffPage = false }
                    )
                }
                Text(
                    // The barcode identifies the product in the database
                    text = t(R.string.product_off_attribution).replace("Open Food Facts", project.displayName) +
                        " #" + product.barcode,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.clickable { showOffPage = true }
                )
            }

            if (mode is ProductSheetMode.Scan) {
                OutlinedButton(
                    onClick = { confirm(scanNext = true) },
                    enabled = title.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(26.dp)
                ) {
                    Icon(BarcodeScannerIcon, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(t(R.string.product_scan_next))
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(26.dp)
                ) {
                    Text(t(R.string.clear_completed_confirm_btn_cancel))
                }
                Button(
                    onClick = { confirm(scanNext = false) },
                    enabled = title.isNotEmpty(),
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(26.dp)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(t(if (mode is ProductSheetMode.Scan) R.string.add else R.string.product_apply))
                }
            }
        }
    }
}

/** Picture, name, brand and quantity from Open Food Facts, the category and the refresh button. */
@Composable
private fun ProductHeader(
    mode: ProductSheetMode,
    product: de.robnice.homeshoplist.data.product.ScannedProductEntity?,
    hasOffData: Boolean,
    imageFile: File?,
    area: ShoppingArea?,
    refreshing: Boolean,
    onImageClick: () -> Unit,
    onRefresh: (() -> Unit)?
) {
    val message = when {
        hasOffData -> null
        mode is ProductSheetMode.Scan && mode.status == ScanLookupResult.Status.UNAVAILABLE ->
            t(R.string.scan_lookup_failed)
        mode is ProductSheetMode.Scan -> t(R.string.scan_product_not_found)
        else -> null
    }
    // Nothing to show: an item without a product and without a refresh
    if (!hasOffData && message == null && imageFile == null && onRefresh == null) return
    androidx.compose.material3.Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // No picture: nothing in its place
            if (imageFile != null) {
                ProductImage(file = imageFile, onClick = onImageClick)
                Spacer(Modifier.width(16.dp))
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (hasOffData) {
                    Text(
                        text = product?.offName.orEmpty(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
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
                    if (area != null && area != ShoppingArea.OTHER) {
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(MaterialTheme.colorScheme.surface)
                                .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(50))
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CategoryIcon(area = area, iconSize = 16.dp, style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = area.label(),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                message?.let { InfoText(it) }
            }
            if (onRefresh != null) {
                Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                    if (refreshing) {
                        androidx.compose.material3.CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        androidx.compose.material3.IconButton(onClick = onRefresh) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = t(R.string.product_refresh)
                            )
                        }
                    }
                }
            }
        }
    }
}

/** A frame with a label in its border, like an outlined text field, around chips. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChipBox(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable () -> Unit
) {
    Box(modifier = Modifier.fillMaxWidth()) {
        FlowRow(
            modifier = Modifier
                .padding(top = 10.dp)
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
                .padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            content()
        }
        // The label sits on the border and hides it behind itself
        Row(
            modifier = Modifier
                .padding(start = 12.dp)
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** A row of the further actions: icon, text and an arrow. */
@Composable
private fun ActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    onClick: () -> Unit
) {
    androidx.compose.material3.Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(16.dp))
            Text(text = text, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ProductImage(file: File, onClick: () -> Unit) {
    // White frame with padding, so the rounded corners never cut into the picture
    Box(
        modifier = Modifier
            .size(88.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(androidx.compose.ui.graphics.Color.White)
            .clickable(onClick = onClick)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = file,
            contentDescription = t(R.string.product_image),
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )
    }
}

/** The product picture as large as the screen allows; a tap anywhere closes it. */
@Composable
private fun LargeProductImage(file: File, largeFile: File?, loading: Boolean, onDismiss: () -> Unit) {
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(androidx.compose.ui.graphics.Color.White)
                .clickable(onClick = onDismiss)
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            // The smaller photo gives the size; the full size is drawn over it once loaded, so the
            // window never goes empty and opens a second time
            AsyncImage(
                model = file,
                contentDescription = t(R.string.product_image),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 520.dp)
            )
            if (largeFile != null) {
                AsyncImage(
                    model = largeFile,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.matchParentSize()
                )
            }
            if (loading) {
                androidx.compose.material3.CircularProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(24.dp),
                    strokeWidth = 2.dp
                )
            }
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
    androidx.compose.material3.Surface(
        onClick = { expanded = true },
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.AutoMirrored.Filled.FormatListBulleted,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.width(16.dp))
            // The label keeps its line; the chosen category gets the rest of the row and shortens if needed
            Text(
                text = t(R.string.product_category),
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                softWrap = false
            )
            Spacer(Modifier.width(12.dp))
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(50))
                        .clickable { expanded = true }
                        .padding(start = 12.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CategoryIcon(area = selected, iconSize = 18.dp)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = (selected ?: ShoppingArea.OTHER).label(),
                        style = MaterialTheme.typography.bodyLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = null)
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    // A category turned off in the market can be the suggestion; it stays choosable
                    (listOfNotNull(selected?.takeIf { it !in areas && it != ShoppingArea.OTHER }) + areas).forEach { area ->
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CategoryIcon(area = area, iconSize = 18.dp)
                                    Spacer(Modifier.width(10.dp))
                                    Text(area.label())
                                }
                            },
                            onClick = {
                                expanded = false
                                onSelected(area)
                            }
                        )
                    }
                }
            }
        }
    }
}


/** Small picture of a scanned product, for lists and suggestions. */
@Composable
fun ProductThumbnail(imagePath: String, size: androidx.compose.ui.unit.Dp, modifier: Modifier = Modifier) {
    AsyncImage(
        model = File(imagePath),
        contentDescription = t(R.string.product_image),
        contentScale = ContentScale.Fit,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(6.dp))
            .background(androidx.compose.ui.graphics.Color.White)
    )
}

/**
 * Icon of a category. Without a category ("Other" counts as none) an empty label instead of the
 * question mark, so it is clear that nothing is assigned yet and where to tap to assign one.
 */
@Composable
fun CategoryIcon(
    area: ShoppingArea?,
    modifier: Modifier = Modifier,
    style: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.titleMedium,
    iconSize: androidx.compose.ui.unit.Dp = 22.dp
) {
    if (area == null || area == ShoppingArea.OTHER) {
        Icon(
            painter = androidx.compose.ui.res.painterResource(R.drawable.ic_no_category),
            contentDescription = t(R.string.no_category),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = modifier.size(iconSize)
        )
    } else {
        Text(text = area.emoji, style = style, modifier = modifier)
    }
}
