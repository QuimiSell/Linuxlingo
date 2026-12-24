package com.linuxlingo.app.data

import com.linuxlingo.app.data.QuestionBuilders.theory

object TheoriesIntermediate {
    val catalog: Map<String, List<Question>> = mapOf(
        "inter_pipes_1" to listOf(
            theory(
                title = "🔗 El Operador Pipe (|): Encadenar el Poder",
                concept = "La tubería o **pipe** (`|`) es una de las mayores innovaciones de la filosofía UNIX. Conecta la salida estándar (stdout) del programa de la izquierda directamente con la entrada estándar (stdin) del programa de la derecha, sin escribir archivos temporales en disco.",
                codeSnippet = "cat /etc/passwd | grep usuario",
                outputSnippet = "usuario:x:1000:1000:Usuario LinuxSellQ,,,:/home/usuario:/bin/bash",
                proTip = "💡 Puedes encadenar múltiples pipes en una sola línea: 'cat logs.txt | grep ERROR | sort | uniq -c'."
            ),
            theory(
                title = "⚡ Filtrado en Cascada",
                concept = "Cada programa en una cadena de pipes actúa como un filtro especializado. Por ejemplo, `cat` lee, `grep` filtra patrones, y `head` limita el resultado.",
                codeSnippet = "ps aux | grep node | head -n 3",
                outputSnippet = "usuario   1520  1.2  3.4 845200 128400 ?  Sl   10:00   0:15 /usr/bin/node server.js",
                proTip = "💡 Filosofía UNIX de Doug McIlroy: 'Escribe programas que hagan una sola cosa bien y que se conecten entre sí mediante flujos de texto'."
            )
        ),
        "inter_pipes_2" to listOf(
            theory(
                title = "📤 Redirección de Salida: > y >>",
                concept = "Por defecto, los comandos escriben en la pantalla. Puedes redirigir su flujo a un archivo en disco:\n• `comando > archivo.txt`: Sobrescribe el archivo por completo (creándolo si no existe).\n• `comando >> archivo.txt`: Añade (append) el texto al final del archivo sin borrar el contenido previo.",
                codeSnippet = "echo \"Servidor iniciado: \$(date)\" >> /var/log/app_audit.log",
                outputSnippet = "",
                proTip = "💡 Cuidado extremo con un solo '>': si el archivo ya contenía 10 GB de datos, los destruirá inmediatamente y los reemplazará."
            ),
            theory(
                title = "🛑 Redirección de Errores: stderr (2>)",
                concept = "Linux maneja 3 descriptores de archivo estándar:\n• `0`: stdin (entrada)\n• `1`: stdout (salida estándar)\n• `2`: stderr (salida de errores)\nPara guardar solo los errores de un comando en un log separado, usa `2> error.log` o descártalos con `2> /dev/null`.",
                codeSnippet = "find /root -name \"*.key\" 2> /dev/null",
                outputSnippet = "",
                proTip = "💡 'comando > salida.log 2>&1' redirige tanto la salida normal como los errores juntos al mismo archivo."
            )
        ),
        "inter_pipes_3" to listOf(
            theory(
                title = "📥 Redirección de Entrada (<) y Herramienta tee",
                concept = "• `comando < archivo.sql`: Alimenta el comando leyendo directamente el archivo como entrada (ej: `mysql -u root db < dump.sql`).\n• `tee`: Actúa como una 'T' de fontanería; muestra la salida en la pantalla de la terminal Y simultáneamente la guarda en un archivo.",
                codeSnippet = "echo \"127.0.0.1 api.local\" | sudo tee -a /etc/hosts",
                outputSnippet = "127.0.0.1 api.local",
                proTip = "💡 'sudo echo ... > /etc/hosts' falla por permisos porque la redirección la hace tu shell no-root. ¡'sudo tee' soluciona este problema clásico!"
            )
        ),
        "inter_search_1" to listOf(
            theory(
                title = "🔍 Buscar Texto como un Profesional: grep",
                concept = "`grep` (Global Regular Expression Print) busca patrones de texto en archivos o flujos:\n• `grep -i \"error\" archivo.log`: Búsqueda insensible a mayúsculas/minúsculas.\n• `grep -v \"debug\" archivo.log`: Invertir coincidencia (muestra todo lo que NO contenga 'debug').\n• `grep -r \"DATABASE_URL\" src/`: Búsqueda recursiva en toda una carpeta de código.\n• `grep -n`: Muestra el número de línea donde ocurrió la coincidencia.",
                codeSnippet = "grep -rn \"FATAL\" /var/log/nginx/",
                outputSnippet = "/var/log/nginx/error.log:42: 2026/10/30 10:12:00 [alert] 1045#1045: FATAL: out of memory",
                proTip = "💡 Con 'grep -E' o 'egrep' puedes usar expresiones regulares extendidas como IPs: 'grep -E \"([0-9]{1,3}\\.){3}[0-9]{1,3}\"'."
            )
        ),
        "inter_search_2" to listOf(
            theory(
                title = "🎯 Localización Exacta en Disco: find con Filtros",
                concept = "A diferencia de `grep` que busca dentro de textos, `find` busca archivos por metadatos del sistema de archivos:\n• `find . -name \"*.log\"`: Coincidencia por patrón de nombre.\n• `find /var/log -mtime -7`: Archivos modificados en los últimos 7 días.\n• `find . -type f -size +100M`: Archivos gigantes de más de 100 Megabytes.",
                codeSnippet = "find /home/usuario -maxdepth 2 -name \"*.sh\"",
                outputSnippet = "/home/usuario/scripts/backup.sh\n/home/usuario/scripts/deploy.sh",
                proTip = "💡 Con '-exec' puedes ejecutar una acción sobre cada archivo encontrado: 'find . -name \"*.tmp\" -exec rm {} \\;'."
            )
        ),
        "inter_search_3" to listOf(
            theory(
                title = "📊 Ordenar y Desduplicar: sort y uniq",
                concept = "• `sort`: Ordena líneas alfabéticamente.\n• `sort -n`: Orden numérico (para que 10 vaya después de 9 y no después de 1).\n• `sort -r`: Orden inverso descendente.\n• `uniq`: Elimina líneas duplicadas consecutivas.\n• `uniq -c`: Cuenta cuántas veces se repite cada línea idéntica.",
                codeSnippet = "cat accesos.log | awk '{print \$1}' | sort | uniq -c | sort -nr | head -3",
                outputSnippet = "   1420 192.168.1.50\n    890 10.0.0.12\n    430 172.16.0.4",
                proTip = "💡 'uniq' SOLO detecta duplicados si están juntos. Por eso la regla de oro de UNIX es siempre: primero 'sort', luego 'uniq'."
            )
        ),
        "inter_editors_1" to listOf(
            theory(
                title = "📝 Edición Ágil en Terminal: nano",
                concept = "`nano` es el editor de texto más directo y amigable para principiantes:\n• `Ctrl+O` (WriteOut): Guarda los cambios en el archivo.\n• `Ctrl+X`: Sale del editor (preguntará si deseas guardar si hay cambios pendientes).\n• `Ctrl+W` (Where Is): Busca una palabra dentro del archivo.\n• `Ctrl+K`: Corta una línea completa.\n• `Ctrl+U`: Pega la línea cortada.",
                codeSnippet = "nano /etc/nginx/sites-available/default",
                outputSnippet = "(Editor GNU nano abierto en la terminal)",
                proTip = "💡 La barra inferior de nano siempre te recuerda los atajos principales; el símbolo '^' representa la tecla Control."
            )
        ),
        "inter_editors_2" to listOf(
            theory(
                title = "⚡ El Estándar Legendario: vim Básico",
                concept = "`vim` está disponible en el 100% de los servidores Linux del mundo. Funciona mediante **modos**:\n• **Modo Normal** (por defecto): Te mueves con `h, j, k, l` o flechas.\n• **Modo Inserción**: Pulsa la tecla `i` para empezar a escribir texto.\n• Para volver al Modo Normal: Pulsa la tecla `Esc`.\n• Comandos desde Modo Normal:\n  - `:w` → Guarda el archivo (write).\n  - `:q` → Cierra vim (quit).\n  - `:wq` → Guarda y sale.\n  - `:q!` → Fuerza la salida descartando todos los cambios.",
                codeSnippet = "vim ~/.bashrc",
                outputSnippet = "(Modo Normal de Vim. Pulsa 'i' para insertar o ':wq' para guardar y salir)",
                proTip = "💡 Si alguna vez te sientes atrapado en vim: pulsa [Esc] varias veces y escribe ':q!' para salir sin romper nada."
            )
        ),
        "inter_users_1" to listOf(
            theory(
                title = "👥 Creación de Usuarios y Grupos: useradd y groups",
                concept = "• `sudo useradd -m -s /bin/bash nuevo_usuario`:\n  - `-m`: Crea su directorio personal en `/home/nuevo_usuario`.\n  - `-s /bin/bash`: Le asigna la shell Bash interactiva.\n• `sudo passwd nuevo_usuario`: Asigna su contraseña cifrada.\n• `sudo usermod -aG docker,sudo nuevo_usuario`: Agrega (append) al usuario a grupos adicionales.",
                codeSnippet = "groups usuario",
                outputSnippet = "usuario : usuario sudo adm docker",
                proTip = "💡 SIEMPRE usa '-aG' en usermod. Si olvidas la '-a' (append), eliminarás al usuario de todos sus otros grupos."
            )
        ),
        "inter_users_2" to listOf(
            theory(
                title = "🛡️ Privilegios y Seguridad: sudo y visudo",
                concept = "`sudo` (SuperUser DO) permite a usuarios autorizados ejecutar tareas de administración sin compartir la contraseña de root:\n• Los permisos se configuran en `/etc/sudoers`.\n• NUNCA edites `/etc/sudoers` con un editor común: usa siempre `sudo visudo`.\n• `visudo` valida la sintaxis antes de guardar; un error tipográfico en sudoers bloquearía el acceso root a todos los administradores.",
                codeSnippet = "sudo -i",
                outputSnippet = "root@linuxsellq:~# (Sesión interactiva de root iniciada)",
                proTip = "💡 Con 'sudo -u www-data comando' puedes ejecutar un comando simulando ser un usuario de servicio específico."
            )
        ),
        "inter_compress_1" to listOf(
            theory(
                title = "📦 Empaquetado y Compresión: tar y gzip",
                concept = "En Linux empaquetar archivos en una sola bolsa y comprimirlos son pasos separados combinados por `tar`:\n• **Comprimir (`-czvf`)**:\n  - `-c`: Create (crear archivo tar)\n  - `-z`: Comprimir con algoritmo gzip (.tar.gz)\n  - `-v`: Verbose (mostrar archivos procesados)\n  - `-f`: File (nombre del archivo final)\n• **Extraer (`-xzvf`)**:\n  - `-x`: Extract (descomprimir y desempaquetar).",
                codeSnippet = "tar -czvf backup_web.tar.gz /var/www/html",
                outputSnippet = "tar: Removing leading '/' from member names\nvar/www/html/\nvar/www/html/index.html\nvar/www/html/style.css",
                proTip = "💡 Para extraer en una carpeta destino específica usa '-C': 'tar -xzvf archivo.tar.gz -C /opt/destino/'."
            )
        ),
        "inter_compress_2" to listOf(
            theory(
                title = "🔗 Enlaces Blandos (Symlinks) en Producción",
                concept = "Los enlaces simbólicos (`ln -s`) son fundamentales para despliegues Zero-Downtime y versionado de software:\n• Creas una carpeta `/app/releases/v1.2` y un enlace `/app/current -> /app/releases/v1.2`.\n• Cuando despliegas la v1.3, solo actualizas el enlace simbólico atómicamente con `ln -sfn` sin detener el servicio.",
                codeSnippet = "ln -s /etc/nginx/sites-available/app.conf /etc/nginx/sites-enabled/app.conf",
                outputSnippet = "",
                proTip = "💡 Usa siempre rutas absolutas al crear symlinks para evitar que queden rotos si el enlace se mueve de ubicación."
            )
        ),
        "checkpoint_intermediate" to listOf(
            theory(
                title = "🏆 Checkpoint Nivel Intermedio: Evaluación de Maestría",
                concept = "¡Felicidades por dominar la línea de comandos intermedia! En este checkpoint evaluarás tu destreza encadenando pipes complejos, filtrando logs con grep y regex, administrando permisos con sudo y empaquetando archivos con tar y gzip.",
                codeSnippet = "echo \"¡Listo para el Checkpoint de Nivel Intermedio!\"",
                outputSnippet = "¡Listo para el Checkpoint de Nivel Intermedio!",
                proTip = "💡 Recuerda: 'cat' alimenta pipes, 'grep' filtra texto, 'sort | uniq -c' cuenta frecuencias, y 'tar -xzvf' extrae compresión gzip."
            )
        )
    )
}
