package de.robnice.homeshoplist.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import de.robnice.homeshoplist.R
import de.robnice.homeshoplist.data.product.OffSearch
import de.robnice.homeshoplist.data.product.OffSearchHit
import de.robnice.homeshoplist.ui.util.t
import android.os.SystemClock
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Search at Open Food Facts by name, one page at a time. A request is only sent when the user taps
 * "Search" (or changes the page), never while typing: Open Food Facts allows few searches per
 * minute. Pages already loaded are shown again without asking.
 */
@Composable
fun OffSearchDialog(
    initialQuery: String,
    search: suspend (query: String, page: Int) -> OffSearch,
    /** Why no search can be sent right now (with the time to wait); null if one can. */
    searchBlocked: () -> OffSearch?,
    /** Picture of a result as a local file; null if there is none. */
    loadImage: suspend (OffSearchHit) -> java.io.File?,
    onSelect: (OffSearchHit) -> Unit,
    onDismiss: () -> Unit
) {
    var query by rememberSaveable { mutableStateOf(initialQuery) }
    // What was searched for; the field may already say something else
    var searchedQuery by rememberSaveable { mutableStateOf<String?>(null) }
    var page by rememberSaveable { mutableStateOf(1) }
    val pages = remember { mutableStateMapOf<Pair<String, Int>, OffSearch.Page>() }
    var loading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val listState = rememberLazyListState()
    val failedText = t(R.string.off_search_failed)
    // Waiting time before the next search may be sent: the app's own limit or a busy server
    var blockedUntil by remember { mutableLongStateOf(0L) }
    var serverBusy by remember { mutableStateOf(false) }
    var now by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    val waitSeconds = ((blockedUntil - now + 999) / 1000).coerceAtLeast(0L).toInt()

    fun block(result: OffSearch?) {
        val wait = when (result) {
            is OffSearch.Throttled -> result.waitMillis.also { serverBusy = false }
            is OffSearch.ServerBusy -> result.waitMillis.also { serverBusy = true }
            else -> return
        }
        now = SystemClock.elapsedRealtime()
        blockedUntil = now + wait
    }

    // Already blocked when the dialog opens (searches just before): show the time right away
    LaunchedEffect(Unit) { block(searchBlocked()) }
    LaunchedEffect(blockedUntil) {
        while (true) {
            now = SystemClock.elapsedRealtime()
            if (now >= blockedUntil) break
            delay(250)
        }
    }

    fun load(text: String, number: Int) {
        val terms = text.trim()
        if (terms.isEmpty() || loading) return
        message = null
        if ((terms to number) in pages) {
            searchedQuery = terms
            page = number
            return
        }
        if (SystemClock.elapsedRealtime() < blockedUntil) return
        loading = true
        scope.launch {
            when (val result = search(terms, number)) {
                is OffSearch.Page -> {
                    pages[terms to number] = result
                    searchedQuery = terms
                    page = number
                }
                is OffSearch.Throttled, is OffSearch.ServerBusy -> block(result)
                is OffSearch.Failed -> message = failedText
            }
            loading = false
        }
    }

    val current = searchedQuery?.let { pages[it to page] }
    LaunchedEffect(current) { listState.scrollToItem(0) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxSize(0.92f),
                shape = MaterialTheme.shapes.extraLarge,
                tonalElevation = 6.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp)
                ) {
                    Text(
                        text = t(R.string.off_search_title),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = query,
                            onValueChange = { query = it },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            label = { Text(t(R.string.off_search_hint)) },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = {
                                focusManager.clearFocus()
                                load(query, 1)
                            })
                        )
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = {
                                focusManager.clearFocus()
                                load(query, 1)
                            },
                            enabled = !loading && query.isNotBlank() && waitSeconds == 0
                        ) {
                            Text(
                                if (waitSeconds > 0) stringResource(R.string.off_search_wait, waitSeconds)
                                else t(R.string.off_search_action)
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))

                    when {
                        waitSeconds > 0 -> Text(
                            text = stringResource(
                                if (serverBusy) R.string.off_search_server_busy else R.string.off_search_throttled,
                                waitSeconds
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                        message != null -> Text(
                            text = message.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                        current != null -> Text(
                            text = stringResource(R.string.off_search_count, current.count),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        when {
                            loading -> CircularProgressIndicator()
                            current == null -> Text(
                                text = t(R.string.off_search_intro),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            current.hits.isEmpty() -> Text(
                                text = t(R.string.off_search_empty),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            else -> LazyColumn(
                                state = listState,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(current.hits, key = { it.barcode }) { hit ->
                                    SearchHitRow(hit = hit, loadImage = loadImage, onClick = { onSelect(hit) })
                                    HorizontalDivider()
                                }
                            }
                        }
                    }

                    if (current != null && current.pageCount > 1) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { searchedQuery?.let { load(it, page - 1) } },
                                enabled = !loading && page > 1 &&
                                    (waitSeconds == 0 || searchedQuery?.let { (it to page - 1) in pages } == true)
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                    contentDescription = t(R.string.off_search_previous)
                                )
                            }
                            Text(
                                text = stringResource(R.string.off_search_page, page, current.pageCount),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            IconButton(
                                onClick = { searchedQuery?.let { load(it, page + 1) } },
                                enabled = !loading && page < current.pageCount &&
                                    (waitSeconds == 0 || searchedQuery?.let { (it to page + 1) in pages } == true)
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = t(R.string.off_search_next)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = t(R.string.product_off_attribution),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onDismiss) { Text(t(R.string.close)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchHitRow(
    hit: OffSearchHit,
    loadImage: suspend (OffSearchHit) -> java.io.File?,
    onClick: () -> Unit
) {
    // Loaded when the row comes into view; rows that are never shown cost nothing
    val image by androidx.compose.runtime.produceState<java.io.File?>(null, hit) {
        value = loadImage(hit)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(56.dp), contentAlignment = Alignment.Center) {
            image?.let { ProductThumbnail(imagePath = it.absolutePath, size = 56.dp) }
        }
        Spacer(Modifier.width(12.dp))
        SearchHitText(hit = hit, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun SearchHitText(hit: OffSearchHit, modifier: Modifier) {
    Column(modifier = modifier) {
        Text(
            text = hit.name ?: hit.brand.orEmpty(),
            style = MaterialTheme.typography.titleSmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = listOfNotNull(hit.brand.takeIf { hit.name != null }, hit.quantity, hit.barcode)
                .joinToString(" · "),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
