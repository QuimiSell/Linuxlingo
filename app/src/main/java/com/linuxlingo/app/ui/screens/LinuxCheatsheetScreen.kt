package com.linuxlingo.app.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.linuxlingo.app.ui.components.ResponsiveContainer
import com.linuxlingo.app.ui.theme.BlueXp
import com.linuxlingo.app.ui.theme.LinuxAccent
import com.linuxlingo.app.ui.theme.LinuxCard
import com.linuxlingo.app.ui.theme.LinuxPurple
import com.linuxlingo.app.ui.theme.LinuxPurpleLight
import com.linuxlingo.app.ui.theme.TerminalBackground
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
        Toast.makeText(context, "Copiado: $text", Toast.LENGTH_SHORT).show()
    }

    ResponsiveContainer(windowInfo = windowInfo, modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = windowInfo.horizontalPadding, vertical = 16.dp)
        ) {
            Text(
                "Manual de Bolsillo 📚",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                "Chuletario interactivo de comandos esenciales con ejemplos prácticos.",
                fontSize = 13.sp,
                color = TextSecondary,
                modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
            )

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Buscar comando, flag o ejemplo...", color = TextSecondary) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = LinuxAccent) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = LinuxAccent,
                    unfocusedBorderColor = Color(0xFF2E2E3A),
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
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isSelected) LinuxPurple else LinuxCard)
                            .border(1.dp, if (isSelected) LinuxPurpleLight else Color(0xFF2E2E3A), RoundedCornerShape(20.dp))
                            .clickable { selectedCategory = cat }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = cat,
                            color = if (isSelected) Color.White else TextSecondary,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Command Cards List
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(filteredCommands) { cmd ->
                    CheatsheetCard(cmd = cmd, onCopy = { copyToClipboard(it) })
                }
            }
        }
    }
}

@Composable
private fun CheatsheetCard(cmd: CheatsheetCommand, onCopy: (String) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = LinuxCard),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2E2E3A))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = cmd.name,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = LinuxAccent,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(LinuxPurple.copy(alpha = 0.2f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(cmd.category, color = LinuxPurpleLight, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                IconButton(
                    onClick = { onCopy(cmd.name) },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Copiar", tint = TextSecondary, modifier = Modifier.size(18.dp))
                }
            }

            Text(cmd.description, fontSize = 13.5.sp, color = TextPrimary, modifier = Modifier.padding(vertical = 6.dp))

            // Syntax Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TerminalBackground, RoundedCornerShape(8.dp))
                    .padding(8.dp)
            ) {
                Text(
                    text = "$ ${cmd.syntax}",
                    color = Color(0xFF22D3EE),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 13.sp
                )
            }

            // Flags
            if (cmd.flags.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Banderas más usadas:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TextSecondary)
                cmd.flags.forEach { (flag, desc) ->
                    Row(modifier = Modifier.padding(top = 2.dp)) {
                        Text(flag, color = BlueXp, fontFamily = FontFamily.Monospace, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(70.dp))
                        Text(desc, color = TextSecondary, fontSize = 12.sp)
                    }
                }
            }

            // Examples
            if (cmd.examples.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text("Ejemplos prácticos:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TextSecondary)
                cmd.examples.forEach { (code, desc) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF13131A))
                            .clickable { onCopy(code) }
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(code, color = Color(0xFF10B981), fontFamily = FontFamily.Monospace, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                            Text(desc, color = TextSecondary, fontSize = 11.5.sp)
                        }
                        Icon(Icons.Default.ContentCopy, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}
