package de.robnice.homeshoplist.ui.screens

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mikepenz.aboutlibraries.Libs
import com.mikepenz.aboutlibraries.entity.License
import de.robnice.homeshoplist.R
import de.robnice.homeshoplist.ui.util.t
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val OFF_URL = "https://world.openfoodfacts.org"

/** A project and its modules (AndroidX alone has more than a hundred), shown as one entry. */
private data class LicenseGroup(
    val name: String,
    val website: String?,
    val licenses: List<License>,
    val moduleCount: Int
)

/** Projects by Maven group prefix; anything else is shown under its own name. */
private val PROJECTS = listOf(
    Triple("Android Jetpack (AndroidX, Compose, Material)", "https://developer.android.com/jetpack",
        listOf("androidx.", "com.google.android.material", "com.google.accompanist", "org.jetbrains.compose.", "org.jetbrains.androidx.")),
    Triple("Kotlin", "https://kotlinlang.org", listOf("org.jetbrains.kotlin", "org.jetbrains.kotlinx", "org.jetbrains:")),
    Triple("Google Play Services", "https://developers.google.com/android", listOf("com.google.android.gms")),
    Triple("Guava, Dagger & Java annotations", "https://github.com/google/guava",
        listOf("com.google.guava", "com.google.auto.", "com.google.code.findbugs", "com.google.dagger", "com.google.errorprone",
            "com.google.j2objc", "jakarta.inject", "javax.inject", "org.checkerframework", "org.jspecify")),
    Triple("OkHttp, Retrofit, Moshi, Okio", "https://square.github.io", listOf("com.squareup.")),
    Triple("Coil", "https://coil-kt.github.io/coil/", listOf("io.coil-kt")),
    Triple("zxing-cpp", "https://github.com/zxing-cpp/zxing-cpp", listOf("io.github.zxing-cpp")),
    Triple("AboutLibraries", "https://github.com/mikepenz/AboutLibraries", listOf("com.mikepenz"))
)

/**
 * Open source licenses: Open Food Facts first (data and pictures), then the libraries of the app
 * as the AboutLibraries plugin lists them at build time, grouped by project. A tap shows the
 * license text.
 */
@Composable
internal fun LicensesView(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val groups by produceState<List<LicenseGroup>?>(initialValue = null) {
        value = withContext(Dispatchers.IO) { loadLicenseGroups(context) }
    }
    var expanded by rememberSaveable { mutableStateOf<String?>(null) }
    val uriHandler = LocalUriHandler.current

    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { uriHandler.openUri(OFF_URL) }
                    .padding(vertical = 8.dp)
            ) {
                Text(
                    text = "Open Food Facts",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = t(R.string.licenses_off_text),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            HorizontalDivider()
            Text(
                text = t(R.string.licenses_intro),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        items(groups.orEmpty(), key = { it.name }) { group ->
            LicenseGroupRow(
                group = group,
                expanded = expanded == group.name,
                onClick = {
                    expanded = if (expanded == group.name) null else group.name
                },
                onOpenUrl = { uriHandler.openUri(it) }
            )
        }
    }
}

@Composable
private fun LicenseGroupRow(
    group: LicenseGroup,
    expanded: Boolean,
    onClick: () -> Unit,
    onOpenUrl: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp)
    ) {
        Text(
            text = group.name,
            style = MaterialTheme.typography.titleSmall
        )
        Text(
            text = group.licenses.joinToString(", ") { it.name },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (expanded) {
            group.licenses.forEach { license ->
                val content = license.licenseContent?.takeIf { it.isNotBlank() }
                if (content != null) {
                    Text(
                        text = content.trim(),
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                } else {
                    // Without a text (e.g. Android SDK License) only the address of the license
                    license.url?.let { url ->
                        Text(
                            text = url,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .padding(top = 8.dp)
                                .clickable { onOpenUrl(url) }
                        )
                    }
                }
            }
            group.website?.let { url ->
                Text(
                    text = url,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .clickable { onOpenUrl(url) }
                )
            }
        }
    }
}

private fun loadLicenseGroups(context: Context): List<LicenseGroup> =
    runCatching {
        val json = context.resources.openRawResource(R.raw.aboutlibraries)
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText() }
        Libs.Builder().withJson(json).build().libraries
            .groupBy { library ->
                PROJECTS.firstOrNull { (_, _, prefixes) ->
                    prefixes.any { library.uniqueId.startsWith(it) }
                }
            }
            .flatMap { (project, libraries) ->
                if (project != null) {
                    listOf(
                        LicenseGroup(
                            name = project.first,
                            website = project.second,
                            licenses = libraries.flatMap { it.licenses }.distinctBy { it.hash },
                            moduleCount = libraries.size
                        )
                    )
                } else {
                    libraries.map { library ->
                        LicenseGroup(
                            name = library.name,
                            website = library.website ?: library.scm?.url,
                            licenses = library.licenses.toList(),
                            moduleCount = 1
                        )
                    }
                }
            }
            .sortedBy { it.name.lowercase() }
    }.getOrDefault(emptyList())
