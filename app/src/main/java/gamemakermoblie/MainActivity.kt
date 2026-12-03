package com.example.gamemakermobile

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GameMakerMobileApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameMakerMobileApp() {
    val context = LocalContext.current
    var tab by remember { mutableStateOf("Editor") }
    var projectName by remember { mutableStateOf("Nenhum projeto aberto") }
    var resourceNames by remember { mutableStateOf(listOf<String>()) }
    var code by remember {
        mutableStateOf("// GameMaker Mobile - editor GML inicial\n// Abra um arquivo .gml para editar.")
    }
    var status by remember { mutableStateOf("Pronto") }

    val projectPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val info = ProjectInspector.inspectYyp(context, uri)
                projectName = info.name
                resourceNames = info.resources
                status = "Projeto inspecionado: ${info.resources.size} recursos listados"
            } catch (e: Exception) {
                status = "Falha ao ler .yyp: ${e.message}"
            }
        }
    }

    val gmlPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use {
                    code = it.readText()
                }
                status = "GML carregado. Use Salvar cópia para exportar as alterações."
            } catch (e: Exception) {
                status = "Falha ao abrir GML: ${e.message}"
            }
        }
    }

    val savePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use {
                    it.write(code)
                }
                status = "Cópia GML salva."
            } catch (e: Exception) {
                status = "Falha ao salvar: ${e.message}"
            }
        }
    }

    MaterialTheme(colorScheme = darkColorScheme()) {
        Scaffold(
            topBar = {
                TopAppBar(title = {
                    Column {
                        Text("GameMaker Mobile")
                        Text(
                            projectName,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                })
            },
            bottomBar = {
                NavigationBar {
                    listOf("Editor", "Recursos", "Runtime").forEach { label ->
                        NavigationBarItem(
                            selected = tab == label,
                            onClick = { tab = label },
                            icon = {},
                            label = { Text(label) }
                        )
                    }
                }
            }
        ) { padding ->
            Column(
                Modifier.fillMaxSize().padding(padding).padding(12.dp)
            ) {
                when (tab) {
                    "Editor" -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = {
                                projectPicker.launch(arrayOf("application/json", "*/*"))
                            }) { Text("Abrir .yyp") }
                            OutlinedButton(onClick = {
                                gmlPicker.launch(arrayOf("text/*", "*/*"))
                            }) { Text("Abrir .gml") }
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { savePicker.launch("script.gml") },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Salvar cópia .gml") }
                        Spacer(Modifier.height(10.dp))
                        Text("Editor GML (prévia)", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(6.dp))
                        BasicTextField(
                            value = code,
                            onValueChange = { code = it },
                            modifier = Modifier.fillMaxWidth()
                                .weight(1f)
                                .background(Color(0xFF151922))
                                .padding(12.dp),
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = Color(0xFFE5E7EB),
                                fontFamily = FontFamily.Monospace
                            )
                        )
                    }
                    "Recursos" -> {
                        Text(
                            "Recursos reconhecidos no .yyp",
                            style = MaterialTheme.typography.titleMedium
                        )
                        LazyColumn {
                            items(resourceNames) { name ->
                                Text("• $name", Modifier.padding(6.dp))
                            }
                        }
                    }
                    else -> {
                        Text(
                            "Runtime Android experimental",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            "Esta tela é um host de teste. Ainda não executa projetos GameMaker."
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = {
                            status = "Runtime ainda em desenvolvimento."
                        }) { Text("Iniciar teste") }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(status, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}
