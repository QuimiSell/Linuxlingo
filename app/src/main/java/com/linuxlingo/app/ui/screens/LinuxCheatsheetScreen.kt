package com.linuxlingo.app.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.widget.Toast
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.linuxlingo.app.ui.components.Panel
import com.linuxlingo.app.ui.components.ResponsiveContainer
import com.linuxlingo.app.ui.components.Tux
import com.linuxlingo.app.ui.components.TuxMood
import com.linuxlingo.app.ui.theme.GreenSuccess
import com.linuxlingo.app.ui.theme.JetBrainsMono
import com.linuxlingo.app.ui.theme.LinuxAccent
import com.linuxlingo.app.ui.theme.LinuxCard
import com.linuxlingo.app.ui.theme.LinuxPurple
import com.linuxlingo.app.ui.theme.LinuxPurpleLight
import com.linuxlingo.app.ui.theme.TerminalBackground
import com.linuxlingo.app.ui.theme.TerminalText
import com.linuxlingo.app.ui.theme.TextPrimary
import com.linuxlingo.app.ui.theme.TextSecondary
import com.linuxlingo.app.ui.util.WindowInfo

data class CheatsheetCommand(
    val name: String,
    val category: String,
    val description: String,
    val syntax: String,
    val flags: List<Pair<String, String>>,
    val examples: List<Pair<String, String>>
)

object LinuxCheatsheetData {
    val commands: List<CheatsheetCommand> = listOf(
        CheatsheetCommand(
            name = "ls",
            category = "Archivos",
            description = "Lista los archivos y directorios del directorio actual o especificado.",
            syntax = "ls [opciones] [ruta]",
            flags = listOf("-l" to "Formato largo con permisos, tamaño y fecha", "-a" to "Incluye archivos ocultos (.bashrc)", "-h" to "Tamaños en formato humano (MB, GB)"),
            examples = listOf("ls -la" to "Listado completo con ocultos", "ls -lh /var/log" to "Listado con tamaños legibles")
        ),
        CheatsheetCommand(
            name = "grep",
            category = "Texto",
            description = "Busca patrones o cadenas de texto dentro de archivos o salidas de tuberías.",
            syntax = "grep [opciones] 'patrón' [archivo]",
            flags = listOf("-i" to "Ignora mayúsculas y minúsculas", "-v" to "Invierte coincidencia (líneas que NO coinciden)", "-r" to "Búsqueda recursiva en subdirectorios", "-n" to "Muestra el número de línea"),
            examples = listOf("grep -i 'error' app.log" to "Busca errores sin importar mayúsculas", "ps aux | grep nginx" to "Filtra procesos de Nginx")
        ),
        CheatsheetCommand(
            name = "chmod",
            category = "Seguridad",
            description = "Modifica los permisos de acceso de lectura, escritura y ejecución.",
            syntax = "chmod [modo] [archivo]",
            flags = listOf("755" to "rwxr-xr-x (dueño total, otros leen y ejecutan)", "644" to "rw-r--r-- (dueño lee y escribe, otros solo leen)", "600" to "rw------- (privado absoluto, ej. claves SSH)", "+x" to "Otorga permiso de ejecución a todos"),
            examples = listOf("chmod +x script.sh" to "Hace ejecutable un script", "chmod 600 ~/.ssh/id_rsa" to "Blinda la clave SSH privada")
        ),
        CheatsheetCommand(
            name = "ps",
            category = "Procesos",
            description = "Informa el estado de los procesos en ejecución en el sistema.",
            syntax = "ps [opciones]",
            flags = listOf("aux" to "Muestra todos los procesos de todos los usuarios con CPU y memoria", "-ef" to "Sintaxis estándar para listar procesos"),
            examples = listOf("ps aux | grep python" to "Encuentra scripts python corriendo")
        ),
        CheatsheetCommand(
            name = "kill",
            category = "Procesos",
            description = "Envía señales de terminación a procesos por su identificador (PID).",
            syntax = "kill [-señal] [PID]",
            flags = listOf("-15 (SIGTERM)" to "Terminación limpia (por defecto)", "-9 (SIGKILL)" to "Terminación forzada e inmediata"),
            examples = listOf("kill 1234" to "Termina el proceso 1234 limpiamente", "kill -9 1234" to "Fuerza el cierre inmediato")
        ),
        CheatsheetCommand(
            name = "find",
            category = "Archivos",
            description = "Busca archivos en el árbol de directorios según múltiples criterios.",
            syntax = "find [ruta] [criterio] [acción]",
            flags = listOf("-name" to "Busca por nombre con patrones", "-type f/d" to "Filtra por archivo (f) o directorio (d)", "-size +100M" to "Archivos mayores a 100 megabytes", "-perm" to "Filtra por permisos exactos u octales"),
            examples = listOf("find /var/log -name '*.log'" to "Encuentra todos los logs", "find . -type f -size +50M" to "Busca archivos grandes")
        ),
        CheatsheetCommand(
            name = "tar",
            category = "Archivos",
            description = "Empaqueta y comprime o descomprime colecciones de archivos.",
            syntax = "tar [opciones] [archivo.tar] [directorios]",
            flags = listOf("-c" to "Crear archivo", "-x" to "Extraer archivo", "-z" to "Comprimir con gzip (.tar.gz)", "-v" to "Modo detallado (muestra archivos)", "-f" to "Especifica el nombre del archivo"),
            examples = listOf("tar -czvf backup.tar.gz /home" to "Crea un comprimido", "tar -xzvf backup.tar.gz" to "Descomprime el archivo")
        ),
        CheatsheetCommand(
            name = "systemctl",
            category = "Sistema",
            description = "Controla el sistema de inicio systemd y la gestión de servicios en segundo plano.",
            syntax = "systemctl [comando] [servicio]",
            flags = listOf("status" to "Muestra estado y últimos logs del servicio", "start / stop" to "Inicia o detiene el servicio", "restart" to "Reinicia el servicio", "enable" to "Habilita arranque automático al encender"),
            examples = listOf("systemctl status nginx" to "Ver estado del servidor web", "sudo systemctl restart sshd" to "Reinicia servicio SSH")
        ),
        CheatsheetCommand(
            name = "curl",
            category = "Red",
            description = "Transfiere datos desde o hacia servidores usando protocolos HTTP, HTTPS, FTP.",
            syntax = "curl [opciones] [URL]",
            flags = listOf("-I" to "Muestra solo las cabeceras HTTP (HEAD)", "-o [archivo]" to "Guarda la salida en un archivo", "-X POST" to "Envía petición HTTP POST"),
            examples = listOf("curl -I https://google.com" to "Ver estado y headers HTTP", "curl -O https://sitio.com/app.tar.gz" to "Descarga un archivo")
        ),
        CheatsheetCommand(
            name = "df / free",
            category = "Sistema",
            description = "Monitorea el espacio de almacenamiento y el uso de memoria RAM / Swap.",
            syntax = "df -h  /  free -h",
            flags = listOf("-h" to "Legible para humanos (GB, MB)", "-m" to "Muestra valores en megabytes"),
            examples = listOf("df -h" to "Espacio libre en todas las particiones", "free -h" to "RAM disponible y en uso")
        )
    )
}

@Composable
fun LinuxCheatsheetScreen(
    windowInfo: WindowInfo,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Todos") }

    val categories = listOf("Todos", "Archivos", "Texto", "Procesos", "Seguridad", "Sistema", "Red")

    val filteredCommands = remember(searchQuery, selectedCategory) {
        LinuxCheatsheetData.commands.filter { cmd ->
            val matchesCategory = selectedCategory == "Todos" || cmd.category == selectedCategory
            val matchesQuery = searchQuery.isBlank() ||
                    cmd.name.contains(searchQuery, ignoreCase = true) ||
                    cmd.description.contains(searchQuery, ignoreCase = true) ||
                    cmd.examples.any { it.first.contains(searchQuery, ignoreCase = true) }
            matchesCategory && matchesQuery
        }
    }

    fun copyToClipboard(text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Linux Command", text)
        clipboard.setPrimaryClip(clip)
        // Desde Android 13 el sistema ya muestra su propio aviso al copiar
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            Toast.makeText(context, "Copiado: $text", Toast.LENGTH_SHORT).show()
        }
    }

    ResponsiveContainer(windowInfo = windowInfo, modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = windowInfo.horizontalPadding, vertical = 16.dp)
        ) {
            Text(
                "Manual",
                style = MaterialTheme.typography.headlineLarge,
                color = TextPrimary
            )
            Text(
                "Los comandos esenciales, con sus opciones y ejemplos para copiar.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                modifier = Modifier.padding(top = 6.dp, bottom = 16.dp)
            )

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Buscar un comando", color = TextSecondary) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = LinuxPurpleLight,
                    unfocusedBorderColor = Color.Transparent,
                    focusedContainerColor = LinuxCard,
                    unfocusedContainerColor = LinuxCard
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Category Chips
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { cat ->
                    val isSelected = cat == selectedCategory
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isSelected) LinuxPurple else LinuxCard)
                            .selectable(selected = isSelected, role = Role.Tab) { selectedCategory = cat }
                            .padding(horizontal = 16.dp, vertical = 13.dp)
                    ) {
                        Text(
                            text = cat,
                            color = if (isSelected) Color.White else TextPrimary,
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Command Cards List
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                if (filteredCommands.isEmpty()) {
                    item {
                        Column(
                            Modifier.fillMaxWidth().padding(top = 40.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Tux(width = 96.dp, mood = TuxMood.Sad)
                            Spacer(Modifier.height(16.dp))
                            Text("Ningún comando coincide", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("Prueba con otra palabra o cambia de categoría.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                    }
                }
                items(filteredCommands, key = { it.name }) { cmd ->
                    CheatsheetCard(cmd = cmd, onCopy = { copyToClipboard(it) })
                }
            }
        }
    }
}

@Composable
private fun CheatsheetCard(cmd: CheatsheetCommand, onCopy: (String) -> Unit) {
    var expanded by rememberSaveable(cmd.name) { mutableStateOf(false) }
    Panel(Modifier.fillMaxWidth().animateContentSize(), onClick = { expanded = !expanded }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(cmd.name, style = MaterialTheme.typography.headlineSmall, color = LinuxAccent, modifier = Modifier.weight(1f))
            Text(cmd.category, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Icon(
                Icons.Default.KeyboardArrowDown,
                if (expanded) "Contraer" else "Ver opciones y ejemplos",
                tint = TextSecondary,
                modifier = Modifier.padding(start = 8.dp).rotate(if (expanded) 180f else 0f)
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(cmd.description, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
        if (!expanded) return@Panel

        Spacer(Modifier.height(14.dp))
        Text(
            cmd.syntax,
            style = MaterialTheme.typography.bodyMedium,
            fontFamily = JetBrainsMono,
            color = TerminalText,
            modifier = Modifier.fillMaxWidth().background(TerminalBackground, RoundedCornerShape(12.dp)).padding(12.dp)
        )
        Spacer(Modifier.height(16.dp))
        Text("Opciones", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
        cmd.flags.forEach { (flag, desc) ->
            Row(Modifier.padding(top = 8.dp)) {
                Text(flag, style = MaterialTheme.typography.bodyMedium, fontFamily = JetBrainsMono, color = LinuxPurpleLight, modifier = Modifier.width(112.dp).padding(end = 8.dp))
                Text(desc, style = MaterialTheme.typography.bodyMedium, color = TextSecondary, modifier = Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("Ejemplos", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
        cmd.examples.forEach { (code, desc) ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(TerminalBackground)
                    .clickable(onClickLabel = "Copiar") { onCopy(code) }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(code, style = MaterialTheme.typography.bodyMedium, fontFamily = JetBrainsMono, color = GreenSuccess)
                    Text(desc, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                Spacer(Modifier.width(10.dp))
                Icon(Icons.Default.ContentCopy, null, tint = TextSecondary, modifier = Modifier.size(18.dp))
            }
        }
    }
}
