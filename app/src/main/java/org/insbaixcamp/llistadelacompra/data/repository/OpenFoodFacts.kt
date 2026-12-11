package org.insbaixcamp.llistadelacompra.data.repository

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

internal data class ProducteCataleg(val nom: String, val marca: String)

internal suspend fun cercaProductes(consulta: String): List<ProducteCataleg> =
    withContext(Dispatchers.IO) {
        val cerca = URLEncoder.encode("$consulta countries:\"en:spain\"", "UTF-8")
        val url = URL(
            "https://search.openfoodfacts.org/search?q=$cerca&langs=es,ca" +
                "&fields=product_name,brands&page_size=12"
        )
        val connexio = url.openConnection() as HttpURLConnection
        try {
            connexio.connectTimeout = 5_000
            connexio.readTimeout = 5_000
            connexio.setRequestProperty(
                "User-Agent",
                "LlistaDeLaCompra/1.0 (https://github.com/manelmolimanso-bit/Llista-de-la-compra)"
            )
            val resposta = connexio.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val json = JSONObject(resposta)
            if (json.optBoolean("timed_out")) throw IOException("Temps de cerca esgotat")

            val resultats = json.getJSONArray("hits")
            buildList {
                for (index in 0 until resultats.length()) {
                    val producte = resultats.getJSONObject(index)
                    val nom = (producte.opt("product_name") as? String)?.trim()
                    if (nom.isNullOrBlank()) continue

                    val marca = producte.optJSONArray("brands")?.optString(0, "").orEmpty()
                        .removePrefix("xx:").trim()
                    add(ProducteCataleg(nom, marca))
                }
            }.distinct()
        } finally {
            connexio.disconnect()
        }
    }
