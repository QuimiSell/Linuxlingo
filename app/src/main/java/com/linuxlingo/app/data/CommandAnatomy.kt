package com.linuxlingo.app.data

enum class TokenRole(val label: String) {
    PRIVILEGE("Privilegio Root"),
    COMMAND("Comando"),
    FLAG("Bandera / Opción"),
    OPERATOR("Operador Shell"),
    PATH_OR_ARG("Ruta / Argumento")
}

data class CommandTokenInfo(
    val token: String,
    val role: TokenRole,
    val explanation: String
)

/**
 * Parses a Linux command snippet into interactive, color-coded anatomy tokens
 * so learners can tap any segment to understand its exact purpose.
 */
object CommandAnatomyParser {

    private val operators = setOf("|", ">", ">>", "<", "2>", "2>&1", "&&", "||", ";", "&")

    private val commandDescriptions = mapOf(
        "ls" to "Lista archivos y directorios en la ubicación actual o ruta indicada.",
        "cd" to "Cambia el directorio de trabajo actual (Change Directory).",
        "pwd" to "Imprime la ruta absoluta del directorio actual (Print Working Directory).",
        "cat" to "Muestra o concatena el contenido completo de archivos de texto.",
        "echo" to "Imprime texto o el valor de variables de entorno en la salida estándar.",
        "grep" to "Busca líneas que coincidan con un patrón o texto específico.",
        "chmod" to "Modifica los permisos de lectura, escritura y ejecución de archivos.",
        "chown" to "Cambia el propietario y/o grupo dueño de un archivo o carpeta.",
        "mkdir" to "Crea uno o varios directorios nuevos.",
        "rm" to "Elimina archivos o directorios del sistema de archivos.",
        "cp" to "Copia archivos o directorios hacia una ubicación destino.",
        "mv" to "Mueve o renombra archivos y directorios.",
        "touch" to "Crea un archivo vacío nuevo o actualiza su fecha de modificación.",
        "find" to "Busca archivos y carpetas recursivamente por nombre, tipo o tamaño.",
        "head" to "Muestra las primeras líneas de un archivo o salida.",
        "tail" to "Muestra las últimas líneas de un archivo (ideal para logs en vivo).",
        "less" to "Abre un paginador interactivo para leer archivos largos sin saturar la pantalla.",
        "wc" to "Cuenta líneas, palabras y bytes en un archivo o flujo de texto.",
        "sort" to "Ordena alfabética o numéricamente las líneas de texto.",
        "uniq" to "Filtra o cuenta líneas duplicadas consecutivas.",
        "tee" to "Muestra la salida en pantalla y la guarda en un archivo al mismo tiempo.",
        "awk" to "Procesa y extrae columnas específicas de texto estructurado.",
        "sed" to "Editor de flujo para buscar, reemplazar o transformar texto automáticamente.",
        "uname" to "Muestra información del kernel Linux y arquitectura del sistema.",
        "whoami" to "Imprime el nombre del usuario actualmente activo en la sesión.",
        "id" to "Muestra el UID, GID y los grupos a los que pertenece tu usuario.",
        "env" to "Lista todas las variables de entorno exportadas en la sesión actual.",
        "export" to "Marca una variable para que se herede en subprocesos y scripts.",
        "alias" to "Crea un atajo personalizado para un comando largo.",
        "history" to "Muestra el historial cronológico de comandos ejecutados.",
        "clear" to "Limpia visualmente la pantalla de la terminal.",
        "man" to "Abre el manual oficial detallado del comando indicado.",
        "tldr" to "Muestra ejemplos prácticos y resumidos de uso de un comando.",
        "ps" to "Muestra una instantánea de los procesos en ejecución.",
        "top" to "Monitor interactivo en tiempo real de CPU, RAM y procesos.",
        "htop" to "Monitor visual interactivo avanzado de procesos y recursos.",
        "kill" to "Envía una señal (como SIGTERM o SIGKILL) a un proceso por su PID.",
        "df" to "Reporta el espacio libre y usado en los sistemas de archivos/discos.",
        "du" to "Calcula el espacio en disco ocupado por archivos y carpetas.",
        "free" to "Muestra el uso de memoria RAM y Swap del sistema.",
        "uptime" to "Indica cuánto tiempo lleva encendido el sistema y la carga promedio.",
        "lscpu" to "Muestra detalles de la arquitectura y núcleos del procesador (CPU).",
        "lsblk" to "Lista discos y particiones en forma de árbol.",
        "lspci" to "Lista dispositivos conectados al bus PCI (GPU, red, controladores).",
        "lsusb" to "Lista los dispositivos USB conectados al equipo.",
        "apt" to "Gestor de paquetes de Debian/Ubuntu para instalar y actualizar software.",
        "apt-get" to "Interfaz clásica del gestor de paquetes APT para scripts y servidores.",
        "dpkg" to "Herramienta de bajo nivel para instalar e inspeccionar paquetes .deb.",
        "dnf" to "Gestor de paquetes moderno de Fedora, RHEL y Rocky Linux.",
        "pacman" to "Gestor de paquetes rápido de Arch Linux y derivados.",
        "ping" to "Envía paquetes ICMP para comprobar conectividad y latencia de red.",
        "curl" to "Transfiere datos desde o hacia servidores mediante HTTP, HTTPS y más.",
        "wget" to "Descarga archivos directamente desde URLs en la terminal.",
        "ip" to "Configura e inspecciona interfaces de red, direcciones IP y rutas.",
        "ss" to "Muestra sockets, puertos abiertos y conexiones de red activas.",
        "dig" to "Consulta registros DNS de dominios para diagnóstico de red.",
        "ssh" to "Establece una conexión remota cifrada a otro servidor Linux.",
        "scp" to "Copia archivos de forma segura entre equipos usando el protocolo SSH.",
        "ssh-keygen" to "Genera pares de claves criptográficas (pública/privada) para SSH.",
        "tar" to "Empaqueta y comprime múltiples archivos y carpetas en un archivo .tar.",
        "gzip" to "Comprime archivos reduciendo su tamaño (.gz).",
        "zip" to "Empaqueta y comprime archivos en formato ZIP compatible.",
        "nano" to "Editor de texto amigable directo en la terminal.",
        "vim" to "Editor modal de alto rendimiento presente en casi todo servidor Linux.",
        "systemctl" to "Controla servicios y demonios administrados por systemd.",
        "journalctl" to "Consulta los logs centralizados del sistema generados por systemd.",
        "crontab" to "Programa tareas automáticas periódicas con cron.",
        "docker" to "Construye, ejecuta y administra contenedores de aplicaciones.",
        "kubectl" to "CLI oficial para administrar clústeres y pods de Kubernetes.",
        "ansible" to "Automatiza configuración y despliegue en múltiples servidores.",
        "ansible-playbook" to "Ejecuta recetas declarativas YAML de automatización en Ansible.",
        "iptables" to "Configura reglas de firewall del kernel Linux para filtrar tráfico.",
        "ufw" to "Firewall simplificado (Uncomplicated Firewall) para gestionar puertos.",
        "useradd" to "Crea una nueva cuenta de usuario en el sistema.",
        "usermod" to "Modifica propiedades o grupos de un usuario existente.",
        "passwd" to "Cambia la contraseña de un usuario.",
        "groups" to "Muestra los grupos a los que pertenece un usuario."
    )

    private val flagDescriptions = mapOf(
        "-a" to "Incluye todos los elementos (por ejemplo, archivos ocultos que empiezan con punto).",
        "-l" to "Formato largo/detallado (permisos, dueño, tamaño y fecha) o contar líneas.",
        "-la" to "Combina -l (detalle completo) y -a (archivos ocultos incluidos).",
        "-al" to "Combina -a (archivos ocultos) y -l (formato detallado).",
        "-lh" to "Formato detallado (-l) con tamaños legibles para humanos (-h: KB, MB, GB).",
        "-h" to "Tamaños legibles para humanos (KB, MB, GB) o muestra ayuda.",
        "-r" to "Modo recursivo (entra en subcarpetas) o muestra la versión del kernel.",
        "-rf" to "Recursivo (-r) y forzado (-f) sin pedir confirmación. ¡Úsalo con cuidado!",
        "-i" to "Ignora mayúsculas/minúsculas (case-insensitive) o pide confirmación interactiva.",
        "-v" to "Modo detallado (verbose) o invierte coincidencias en grep.",
        "-n" to "Especifica cantidad de líneas o muestra números de línea.",
        "-p" to "Crea directorios padres faltantes automáticamente o preserva atributos.",
        "-f" to "Fuerza la operación o sigue el archivo en tiempo real (tail -f).",
        "-9" to "Señal SIGKILL: termina el proceso de forma inmediata y forzada.",
        "-15" to "Señal SIGTERM: solicita al proceso cerrarse de forma limpia.",
        "-y" to "Responde 'sí' automáticamente a confirmaciones de instalación.",
        "-c" to "Crea un nuevo archivo empaquetado o especifica cantidad de paquetes (ping).",
        "-x" to "Extrae el contenido de un archivo empaquetado.",
        "-czvf" to "Crear (-c), comprimir gzip (-z), verbose (-v), archivo destino (-f).",
        "-xzvf" to "Extraer (-x), descomprimir gzip (-z), verbose (-v), archivo origen (-f).",
        "-it" to "Modo interactivo (-i) con pseudo-terminal (-t) en contenedores.",
        "-d" to "Ejecuta en segundo plano (detached) o muestra solo el directorio.",
        "-ld" to "Muestra detalles del directorio mismo en lugar de listar su contenido.",
        "--help" to "Muestra la guía rápida de sintaxis y opciones del comando.",
        "aux" to "Muestra todos los procesos de todos los usuarios con uso de CPU y RAM.",
        "755" to "Permisos rwxr-xr-x: dueño con control total; grupo y otros leen y ejecutan.",
        "644" to "Permisos rw-r--r--: dueño lee/escribe; otros solo leen.",
        "600" to "Permisos rw-------: acceso privado exclusivo para el dueño (ideal claves SSH).",
        "+x" to "Agrega permiso de ejecución para poder correr un script o binario."
    )

    private val operatorDescriptions = mapOf(
        "|" to "Tubería (Pipe): conecta la salida del comando izquierdo como entrada del comando derecho.",
        ">" to "Redirección de salida: guarda el resultado en un archivo (sobrescribiendo su contenido).",
        ">>" to "Redirección incremental: agrega la salida al final del archivo sin borrar lo anterior.",
        "<" to "Redirección de entrada: alimenta al comando usando el contenido de un archivo.",
        "2>" to "Redirección de errores (stderr): envía los mensajes de error a otro destino.",
        "2>&1" to "Combina la salida de errores (stderr) junto con la salida estándar (stdout).",
        "&&" to "Operador AND lógico: ejecuta el siguiente comando solo si el anterior tuvo éxito.",
        "||" to "Operador OR lógico: ejecuta el siguiente comando solo si el anterior falló.",
        ";" to "Separador secuencial: ejecuta los comandos uno tras otro en la misma línea.",
        "&" to "Envía el proceso a ejecutarse en segundo plano (background)."
    )

    fun parse(commandSnippet: String): List<CommandTokenInfo> {
        val primaryLine = commandSnippet
            .lineSequence()
            .map { it.trim() }
            .firstOrNull { it.isNotBlank() && !it.startsWith("#") }
            ?.removePrefix("$")
            ?.trim()
            ?: return emptyList()

        val rawTokens = tokenizePreservingQuotes(primaryLine).take(7)
        if (rawTokens.isEmpty()) return emptyList()

        val result = mutableListOf<CommandTokenInfo>()
        var expectCommand = true

        rawTokens.forEach { token ->
            when {
                token in operators -> {
                    result.add(
                        CommandTokenInfo(
                            token = token,
                            role = TokenRole.OPERATOR,
                            explanation = operatorDescriptions[token] ?: "Operador de control de flujo de la shell."
                        )
                    )
                    expectCommand = token in setOf("|", "&&", "||", ";")
                }

                expectCommand && token == "sudo" -> {
                    result.add(
                        CommandTokenInfo(
                            token = token,
                            role = TokenRole.PRIVILEGE,
                            explanation = "Ejecuta la orden con privilegios de administrador (superusuario root)."
                        )
                    )
                    expectCommand = true
                }

                expectCommand -> {
                    val desc = commandDescriptions[token]
                        ?: "Comando o subcomando principal ejecutado por la shell Bash."
                    result.add(CommandTokenInfo(token, TokenRole.COMMAND, desc))
                    expectCommand = false
                }

                token.startsWith("-") || token in setOf("aux", "755", "644", "600", "+x", "u+x") -> {
                    val desc = flagDescriptions[token]
                        ?: if (token.startsWith("--")) {
                            "Opción larga que ajusta el comportamiento del comando."
                        } else {
                            "Bandera u opción que modifica cómo se ejecuta el comando."
                        }
                    result.add(CommandTokenInfo(token, TokenRole.FLAG, desc))
                }

                else -> {
                    result.add(
                        CommandTokenInfo(
                            token = token,
                            role = TokenRole.PATH_OR_ARG,
                            explanation = describeArgument(token)
                        )
                    )
                }
            }
        }

        return result
    }

    private fun describeArgument(token: String): String = when {
        token == "/" -> "Directorio raíz: el punto más alto del árbol de archivos en Linux."
        token == "~" || token.startsWith("~/") -> "Atajo '~' hacia tu carpeta personal (/home/usuario)."
        token == ".." || token.startsWith("../") -> "Referencia al directorio padre inmediatamente superior."
        token.startsWith("/etc") -> "Ruta en /etc: archivos de configuración global del sistema."
        token.startsWith("/var/log") -> "Ruta en /var/log: registros (logs) del sistema y servicios."
        token.startsWith("/var") -> "Ruta en /var: datos variables como logs, colas y bases de datos."
        token.startsWith("/tmp") -> "Ruta en /tmp: directorio para archivos temporales."
        token.startsWith("/proc") -> "Ruta en /proc: sistema de archivos virtual con info del kernel y procesos."
        token.startsWith("/dev") -> "Ruta en /dev: archivos especiales que representan dispositivos de hardware."
        token.startsWith("/home") -> "Ruta en /home: carpetas personales de los usuarios."
        token.startsWith("/usr") -> "Ruta en /usr: binarios, librerías y recursos del sistema."
        token.startsWith("\$") -> "Variable de entorno: la shell la reemplaza por su valor dinámico."
        token.contains("=") -> "Asignación de variable clave=valor en la shell."
        token.startsWith("\"") || token.startsWith("'") -> "Texto literal o patrón pasado como argumento al comando."
        token.startsWith("/") -> "Ruta absoluta que parte desde la raíz '/' del sistema."
        token in setOf("update", "upgrade", "install", "remove", "status", "start", "stop", "restart", "enable", "run", "ps", "get", "pods", "logs", "apply") ->
            "Subcomando o acción específica que le indica al programa qué tarea realizar."
        else -> "Argumento, archivo o parámetro objetivo sobre el que actúa el comando."
    }

    private fun tokenizePreservingQuotes(input: String): List<String> {
        val tokens = mutableListOf<String>()
        val current = StringBuilder()
        var inQuote: Char? = null

        for (ch in input) {
            when {
                inQuote != null -> {
                    current.append(ch)
                    if (ch == inQuote) {
                        inQuote = null
                    }
                }
                ch == '"' || ch == '\'' -> {
                    inQuote = ch
                    current.append(ch)
                }
                ch.isWhitespace() -> {
                    if (current.isNotEmpty()) {
                        tokens.add(current.toString())
                        current.clear()
                    }
                }
                else -> current.append(ch)
            }
        }
        if (current.isNotEmpty()) {
            tokens.add(current.toString())
        }
        return tokens
    }
}
