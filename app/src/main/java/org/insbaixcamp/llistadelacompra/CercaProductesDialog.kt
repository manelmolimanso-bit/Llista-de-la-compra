package org.insbaixcamp.llistadelacompra

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.insbaixcamp.llistadelacompra.data.repository.ProducteCataleg
import org.insbaixcamp.llistadelacompra.data.repository.cercaProductes
import org.json.JSONException
import java.io.IOException

@Composable
internal fun CercaProductesDialog(
    cercaInicial: String,
    onDismiss: () -> Unit,
    onSelect: (ProducteCataleg) -> Unit
) {
    val scope = rememberCoroutineScope()
    var consulta by remember { mutableStateOf(cercaInicial) }
    var cercant by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf(false) }
    var productes by remember { mutableStateOf<List<ProducteCataleg>?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.cerca_productes)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = consulta,
                    onValueChange = {
                        consulta = it
                        error = false
                        productes = null
                    },
                    label = { Text(stringResource(R.string.nom_o_marca)) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !cercant,
                    singleLine = true
                )
                when {
                    cercant -> Text(stringResource(R.string.cerca_en_curs))
                    error -> Text(
                        stringResource(R.string.error_cerca),
                        color = MaterialTheme.colorScheme.error
                    )
                    productes?.isEmpty() == true -> Text(stringResource(R.string.cap_resultat))
                    productes != null -> LazyColumn(Modifier.heightIn(max = 240.dp)) {
                        items(productes.orEmpty()) { producte ->
                            val afegir = stringResource(R.string.afegir_resultat)
                            ListItem(
                                headlineContent = { Text(producte.nom) },
                                supportingContent = if (producte.marca.isNotBlank()) {
                                    { Text(producte.marca) }
                                } else {
                                    null
                                },
                                trailingContent = { Text(afegir) },
                                modifier = Modifier.clickable(role = Role.Button) { onSelect(producte) }
                            )
                        }
                    }
                }
                val font = stringResource(R.string.font_cataleg)
                val color = MaterialTheme.colorScheme.primary
                Text(
                    buildAnnotatedString {
                        withLink(
                            LinkAnnotation.Url(
                                "https://world.openfoodfacts.org/terms-of-use",
                                TextLinkStyles(style = SpanStyle(color = color))
                            )
                        ) { append(font) }
                    },
                    style = MaterialTheme.typography.bodySmall
                )
            }
        },
        confirmButton = {
            val focus = LocalFocusManager.current
            TextButton(
                enabled = consulta.isNotBlank() && !cercant,
                onClick = {
                    val terme = consulta.trim()
                    focus.clearFocus()
                    cercant = true
                    error = false
                    productes = null
                    scope.launch {
                        try {
                            productes = cercaProductes(terme)
                        } catch (_: IOException) {
                            error = true
                        } catch (_: JSONException) {
                            error = true
                        } finally {
                            cercant = false
                        }
                    }
                }
            ) {
                Text(stringResource(R.string.cerca))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.tanca_cerca)) }
        }
    )
}
