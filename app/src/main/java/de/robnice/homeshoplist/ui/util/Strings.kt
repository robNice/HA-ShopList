package de.robnice.homeshoplist.ui.util

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

@Composable
fun t(@StringRes id: Int): String {
    return stringResource(id)
}

/** A text with placeholders (%1$s ...). */
@Composable
fun t(@StringRes id: Int, vararg args: Any): String {
    return stringResource(id, *args)
}
