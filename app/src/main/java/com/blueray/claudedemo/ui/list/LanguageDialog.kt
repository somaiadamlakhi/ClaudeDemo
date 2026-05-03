package com.blueray.claudedemo.ui.list

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import com.blueray.claudedemo.R

private enum class LangChoice(val tag: String?, @param:StringRes val labelRes: Int) {
    SYSTEM(null, R.string.language_system_default),
    EN("en", R.string.language_english),
    AR("ar", R.string.language_arabic),
}

private fun currentChoice(): LangChoice {
    val list = AppCompatDelegate.getApplicationLocales()
    if (list.isEmpty) return LangChoice.SYSTEM
    val first = list.toLanguageTags().substringBefore(',').substringBefore('-')
    return LangChoice.entries.firstOrNull { it.tag == first } ?: LangChoice.SYSTEM
}

private fun apply(choice: LangChoice, context: Context) {
    val list = if (choice.tag == null) LocaleListCompat.getEmptyLocaleList()
    else LocaleListCompat.forLanguageTags(choice.tag)
    AppCompatDelegate.setApplicationLocales(list)
    // Belt and braces: explicitly recreate the host activity so the new locale
    // is picked up immediately by Compose's resources, even on API/device
    // combos where AppCompat's auto-recreate misbehaves.
    context.findActivity()?.recreate()
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
fun LanguageDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val current = currentChoice()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.language_dialog_title)) },
        text = {
            Column {
                LangChoice.entries.forEach { choice ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = current == choice,
                                onClick = {
                                    onDismiss()
                                    if (current != choice) apply(choice, context)
                                }
                            )
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RadioButton(selected = current == choice, onClick = null)
                        Text(stringResource(choice.labelRes))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}
