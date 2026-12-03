package com.example.gamemakermobile

import android.content.Context
import android.net.Uri
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader

data class ProjectInfo(
    val name: String,
    val resources: List<String>,
    val gmlFiles: List<String>
)

object ProjectInspector {
    fun inspectYyp(context: Context, uri: Uri): ProjectInfo {
        val json = context.contentResolver.openInputStream(uri)?.use { input ->
            BufferedReader(InputStreamReader(input)).readText()
        } ?: error("Não foi possível abrir o arquivo selecionado.")

        val root = JSONObject(json)
        val name = root.optString("%Name", root.optString("name", "Projeto GameMaker"))
        val resources = mutableListOf<String>()
        val resourceArray = root.optJSONArray("resources")
        if (resourceArray != null) {
            for (i in 0 until resourceArray.length()) {
                val item = resourceArray.optJSONObject(i) ?: continue
                val id = item.optJSONObject("id")
                val resourceName = id?.optString("name").orEmpty()
                if (resourceName.isNotBlank()) resources += resourceName
            }
        }
        return ProjectInfo(name, resources, emptyList())
    }
}
