package com.linuxlingo.app.data

import com.linuxlingo.app.data.QuestionBuilders.cmd
import com.linuxlingo.app.data.QuestionBuilders.fillFlag
import com.linuxlingo.app.data.QuestionBuilders.matchCommand
import com.linuxlingo.app.data.QuestionBuilders.mc
import com.linuxlingo.app.data.QuestionBuilders.predictOutput

object CourseLevelBasicExtendedPart1 {

    val units: List<CourseUnit> = listOf(
        // ==========================================
        // UNIDAD 9: AYUDA, MANUALES Y DOCUMENTACIÓN
        // ==========================================
        CourseUnit(
            id = "basic_docs",
            title = "Ayuda y Documentación",
            emoji = "📖",
            description = "man, --help, whatis, apropos, type, which, info y tldr",
            lessons = listOf(
                Lesson(
                    id = "basic_docs_1",
                    title = "man: Manuales del Sistema",
                    description = "Navegación por las páginas de manual oficiales",
                    xpReward = 15,
                    questions = listOf(
                        mc("¿Qué comando abre el manual oficial de cualquier herramienta en el sistema?", "man", "doc", "help", "manual", "man (manual) es el paginador estándar de documentación en UNIX y Linux."),
                        cmd("Abre el manual oficial del comando ls:", listOf("man ls"), "man ls", "man ls despliega la sintaxis completa, descripción y todas las banderas disponibles."),
                        mc("¿Qué tecla debes presionar dentro de una página de man para salir y volver a la terminal?", "q", "Esc", "Ctrl+C", "x", "La tecla 'q' (quit) cierra el visor less integrado de man inmediatamente."),
                        mc("Dentro de un manual de man, ¿cómo inicias una búsqueda hacia adelante de un término?", "/término", "?término", "Ctrl+F", "f término", "Escribir '/' seguido de la palabra busca hacia adelante; 'n' salta a la siguiente coincidencia."),
                        fillFlag("Abre el manual del comando chmod:", "man ", listOf("chmod"), "chmod", "man chmod muestra la documentación de cambio de permisos."),
                        predictOutput("¿Qué tecla busca la siguiente coincidencia tras iniciar una búsqueda con '/' en man?", "n", "s", "j", "Enter", "La tecla 'n' (next) busca hacia adelante; 'N' (mayúscula) busca en sentido inverso."),
                        mc("¿A qué categoría pertenece la Sección 1 de las páginas man?", "Comandos de usuario generales", "Llamadas al sistema del kernel", "Formatos de archivos de configuración", "Comandos de administración root", "La Sección 1 contiene comandos ejecutables por usuarios comunes como ls, cat y grep."),
                        cmd("Abre la página man del archivo /etc/passwd en la sección 5 (formatos de archivos):", listOf("man 5 passwd"), "man 5 passwd", "man 5 passwd abre la documentación de la estructura del archivo en lugar del comando de cambio de clave."),
                        matchCommand("Visualiza el manual oficial de cualquier comando", "man", "which", "echo", "pwd", "man es la herramienta primordial de referencia técnica."),
                        mc("¿A qué sección de man corresponden los comandos de administración exclusivos de root (ej. iptables, fdisk)?", "Sección 8", "Sección 2", "Sección 4", "Sección 7", "La Sección 8 alberga comandos de administración del sistema y demonios (System Administration).")
                    )
                ),
                Lesson(
                    id = "basic_docs_2",
                    title = "--help y -h: Ayuda Rápida",
                    description = "Consulta veloz de sintaxis y opciones en stdout",
                    xpReward = 15,
                    questions = listOf(
                        mc("¿Cuál es la bandera universal más común para obtener ayuda rápida en casi cualquier comando?", "--help", "--info", "/?", "-help", "--help es el estándar GNU universal para imprimir la guía de opciones en la consola."),
                        cmd("Muestra la ayuda rápida en pantalla del comando grep:", listOf("grep --help"), "grep --help", "grep --help lista todas las banderas de búsqueda y expresiones regulares admitidas."),
                        mc("¿Cuál es la principal ventaja de 'comando --help' frente a 'man comando'?", "Imprime la sintaxis directamente en la salida estándar sin entrar a un paginador", "Explica el código fuente en C", "Requiere privilegios de root", "Funciona solo con internet", "--help devuelve el texto a la terminal y finaliza al instante, ideal para consultas rápidas."),
                        fillFlag("Solicita la ayuda rápida de curl usando la bandera GNU completa:", "curl ", listOf("--help"), "bandera --help", "curl --help resume los parámetros para transferencias web."),
                        cmd("Muestra la ayuda breve del comando mkdir:", listOf("mkdir --help"), "mkdir --help", "mkdir --help muestra cómo crear directorios y rutas intermedias."),
                        predictOutput("¿A qué flujo suele imprimir sus mensajes la opción '--help'?", "stdout (salida estándar)", "stderr", "stdin", "/dev/null", "Normalmente la ayuda estándar se envía al descriptor 1 (stdout)."),
                        mc("¿Qué bandera abreviada de un solo guión suele funcionar como sinónimo de --help en herramientas modernas?", "-h", "-?", "/h", "-a", "Muchas utilidades aceptan '-h' como forma corta de '--help'."),
                        matchCommand("Bandera estándar para consultar parámetros", "--help", "--version", "--verbose", "--quiet", "--help documenta las opciones del comando."),
                        mc("Si la salida de 'comando --help' supera el alto de tu pantalla, ¿cómo la paginas?", "comando --help | less", "man comando --help", "help comando", "cat comando --help", "El operador pipe '|' conectado a less permite navegar por el texto cómodamente."),
                        cmd("Pide la ayuda rápida del comando tar:", listOf("tar --help"), "tar --help", "tar --help muestra opciones para empaquetar y comprimir.")
                    )
                ),
                Lesson(
                    id = "basic_docs_3",
                    title = "whatis y apropos: Búsqueda de Comandos",
                    description = "Localización de herramientas por descripción y palabra clave",
                    xpReward = 15,
                    questions = listOf(
                        mc("¿Qué comando muestra la descripción de una sola línea de una herramienta según su manual?", "whatis", "whois", "describe", "which", "whatis extrae y muestra la línea NAME del encabezado de la página de manual."),
                        cmd("Muestra la descripción en una línea del comando cp:", listOf("whatis cp"), "whatis cp", "whatis cp imprime 'copy files and directories'."),
                        mc("Si olvidaste el nombre de un comando pero recuerdas su función, ¿qué herramienta busca por palabra clave?", "apropos", "findcmd", "search", "locate", "apropos busca términos en todas las descripciones de la base de datos mandb."),
                        cmd("Busca comandos relacionados con 'partition' usando apropos:", listOf("apropos partition"), "apropos partition", "apropos partition lista utilidades como fdisk, parted y gdisk."),
                        fillFlag("Opción de man que equivale exactamente a ejecutar apropos:", "man -", listOf("k"), "bandera k de keyword", "man -k [término] realiza la misma búsqueda por palabra clave que apropos."),
                        mc("¿Qué comando de mantenimiento actualiza la base de datos de índices que utilizan whatis y apropos?", "mandb", "updatedb", "apt update", "makeman", "sudo mandb reconstruye la caché de manuales tras instalar nuevos programas."),
                        matchCommand("Busca comandos por palabras clave en sus descripciones", "apropos", "whatis", "whereis", "which", "apropos es indispensable para descubrir herramientas."),
                        cmd("Muestra el resumen de una línea del comando rm con whatis:", listOf("whatis rm"), "whatis rm", "whatis rm devuelve 'remove files or directories'."),
                        predictOutput("¿Qué muestra 'whatis ls'?", "ls (1) - list directory contents", "Error: command not found", "/bin/ls", "0", "whatis imprime el nombre, la sección del manual y su propósito."),
                        mc("¿Qué opción de 'man' equivale directamente a ejecutar 'whatis comando'?", "man -f", "man -k", "man -a", "man -p", "man -f [comando] consulta la base de datos whatis.")
                    )
                ),
                Lesson(
                    id = "basic_docs_4",
                    title = "type y which: Anatomía de Comandos",
                    description = "Diferenciación entre binarios, builtins, alias y funciones",
                    xpReward = 15,
                    questions = listOf(
                        mc("¿Qué comando te indica si una orden es un alias, una función, un comando interno o un binario en disco?", "type", "which", "whereis", "file", "type inspecciona la tabla interna de la shell e informa la naturaleza exacta del comando."),
                        cmd("Averigua qué tipo de comando es 'cd':", listOf("type cd"), "type cd", "type cd revela que 'cd is a shell builtin'."),
                        mc("¿Por qué el comando 'cd' debe ser obligatoriamente un 'shell builtin'?", "Porque un binario externo no puede cambiar el directorio de trabajo del proceso padre de la shell", "Porque ocupa mucha memoria", "Porque fue escrito en Python", "Por seguridad contra virus", "Un subproceso hijo no puede alterar el estado (\$PWD) del proceso que lo invocó."),
                        cmd("Localiza la ruta absoluta del binario 'grep' en el disco:", listOf("which grep"), "which grep", "which grep busca en los directorios del \$PATH y devuelve por ejemplo /usr/bin/grep."),
                        mc("¿Qué ocurre comúnmente al ejecutar 'which cd' en muchas distribuciones?", "No devuelve nada o da error porque cd no es un archivo ejecutable en disco", "Imprime /bin/cd", "Abre la terminal de root", "Apaga el equipo", "which solo busca archivos ejecutables en el PATH y desconoce los comandos internos de Bash."),
                        fillFlag("Verifica la naturaleza del comando 'ls' con type:", "type ", listOf("ls"), "ls", "type ls suele revelar si ls tiene un alias con colores activados."),
                        predictOutput("¿Qué resultado arroja 'type echo' en una shell Bash moderna?", "echo is a shell builtin", "/bin/echo", "alias echo='echo'", "echo no existe", "echo está integrado en Bash para ejecutarse a máxima velocidad sin llamadas a disco."),
                        matchCommand("Encuentra la ruta absoluta de un archivo ejecutable en \$PATH", "which", "type", "alias", "who", "which localiza el binario en el sistema de archivos."),
                        cmd("Comprueba si 'll' es un alias en tu sesión actual:", listOf("type ll"), "type ll", "type ll indica 'll is aliased to ls -la' o similar."),
                        mc("¿Qué bandera de 'type' muestra todas las posibles ubicaciones y definiciones de un comando?", "-a", "-l", "-v", "-f", "type -a comando lista si existe como alias, builtin y binario en /usr/bin a la vez.")
                    )
                ),
                Lesson(
                    id = "basic_docs_5",
                    title = "info: Documentación Hipertexto GNU",
                    description = "Manuales estructurados en árboles y nodos de navegación",
                    xpReward = 15,
                    questions = listOf(
                        mc("¿Qué sistema de documentación de GNU ofrece manuales más extensos que man organizados en nodos hipertexto?", "info", "docbook", "wiki", "helpdoc", "info fue creado por el proyecto GNU para proveer documentación completa y enlazada."),
                        cmd("Abre la documentación del visor info sobre coreutils:", listOf("info coreutils"), "info coreutils", "info coreutils abre el índice de todas las utilidades esenciales de GNU."),
                        mc("En el visor interactivo de 'info', ¿con qué tecla saltas al siguiente hipervínculo o nodo?", "Tab", "Espacio", "Enter", "Ctrl+N", "La tecla Tab navega de un enlace a otro dentro de la página."),
                        mc("¿Con qué tecla sales de cualquier visor de 'info' para regresar a tu shell?", "q", "Esc", "Ctrl+Q", "Ctrl+D", "Al igual que en less y man, 'q' (quit) finaliza la sesión."),
                        fillFlag("Abre el visor info para el comando tar:", "info ", listOf("tar"), "tar", "info tar presenta opciones y ejemplos detallados del empaquetador."),
                        predictOutput("¿Qué tecla te hace subir al nodo padre (Up) en la jerarquía de info?", "u", "b", "p", "r", "La tecla 'u' (up) regresa al nodo o menú superior."),
                        cmd("Abre las páginas info del comando sed:", listOf("info sed"), "info sed", "info sed explica el editor de flujo de texto con ejemplos completos."),
                        mc("¿Cuál es el nodo raíz donde 'info' muestra la lista de todos los manuales instalados?", "DIR", "ROOT", "TOP", "INDEX", "El menú DIR es el directorio principal de toda la biblioteca info del sistema."),
                        matchCommand("Documentación estructurada en nodos hipertexto del proyecto GNU", "info", "man", "tldr", "apropos", "info profundiza más que los manuales tradicionales."),
                        mc("¿Qué tecla muestra la ayuda de navegación dentro de info?", "H", "?", "F1", "Ctrl+H", "Presionar 'H' (Help) o '?' abre el tutorial de atajos de info.")
                    )
                ),
                Lesson(
                    id = "basic_docs_6",
                    title = "tldr: Ejemplos Prácticos Rápidos",
                    description = "Cheatsheets comunitarios con casos de uso diarios",
                    xpReward = 15,
                    questions = listOf(
                        mc("¿Qué popular herramienta comunitaria ofrece resúmenes basados exclusivamente en ejemplos prácticos de comandos?", "tldr", "quickman", "cheat", "easycmd", "tldr ('Too Long; Didn't Read') resume comandos con 5-6 ejemplos prácticos sin rodeos."),
                        cmd("Muestra ejemplos rápidos de uso del comando tar con tldr:", listOf("tldr tar"), "tldr tar", "tldr tar lista cómo empaquetar, descomprimir y listar archivos directamente."),
                        mc("¿Por qué muchos administradores prefieren 'tldr' para tareas rápidas frente a 'man'?", "Porque muestra directamente la sintaxis exacta para los casos más comunes", "Porque es el único que funciona sin root", "Porque reemplaza a la shell", "Porque traduce a binario", "tldr elimina la teoría densa y te da la receta lista para copiar y adaptar."),
                        fillFlag("Consulta los ejemplos rápidos de find con tldr:", "tldr ", listOf("find"), "find", "tldr find enseña búsquedas por nombre, tamaño y fecha."),
                        cmd("Muestra ejemplos concisos de peticiones con curl usando tldr:", listOf("tldr curl"), "tldr curl", "tldr curl te recuerda cómo descargar archivos o enviar datos POST."),
                        predictOutput("¿Qué estructura presenta cada entrada en una página de tldr?", "Breve viñeta explicativa seguida del comando de ejemplo entre corchetes", "Código C desensamblado", "Una tabla de verdad", "El historial de versiones", "Cada caso de uso tiene una línea explicativa y el comando correspondiente."),
                        mc("¿Cómo se instala la utilidad tldr habitualmente en distribuciones basadas en Debian/Ubuntu?", "sudo apt install tldr", "tldr install", "get tldr", "pip install linux", "tldr se distribuye en los repositorios oficiales de la mayoría de distros."),
                        matchCommand("Visor comunitario de ejemplos prácticos y concisos", "tldr", "man", "info", "whatis", "tldr ahorra tiempo diario en la consola."),
                        cmd("Consulta cómo sincronizar directorios con rsync usando tldr:", listOf("tldr rsync"), "tldr rsync", "tldr rsync resume las combinaciones de banderas más eficaces."),
                        mc("¿Qué comando descarga y actualiza la caché local de páginas de tldr?", "tldr --update", "tldr -u", "tldr update", "tldr -r", "tldr --update descarga las últimas fichas comunitarias desde GitHub.")
                    )
                )
            )
        ),

        // ==========================================
        // UNIDAD 10: INSPECCIÓN DE HARDWARE Y SISTEMA
        // ==========================================
        CourseUnit(
            id = "basic_hardware",
            title = "Hardware y Estado del Sistema",
            emoji = "🖥️",
            description = "lscpu, lsblk, lshw, lspci, lsusb, uptime, who y el sistema /proc",
            lessons = listOf(
                Lesson(
                    id = "basic_hardware_1",
                    title = "uname y hostnamectl: Kernel y Host",
                    description = "Identificación de máquina, sistema y versión del núcleo",
                    xpReward = 15,
                    questions = listOf(
                        mc("¿Qué comando integral de systemd muestra el hostname, chasis, arquitectura y kernel de la máquina?", "hostnamectl", "systemctl", "unamectl", "sysinfo", "hostnamectl muestra un resumen del sistema operativo y permite cambiar el nombre del equipo."),
                        cmd("Muestra toda la información del kernel y arquitectura con uname:", listOf("uname -a"), "uname -a", "uname -a (all) imprime nombre del SO, hostname, kernel release, versión y hardware."),
                        mc("¿Qué bandera de uname devuelve exclusivamente la versión del kernel en ejecución?", "-r", "-v", "-k", "-s", "uname -r (release) imprime versiones como '6.8.0-45-generic'."),
                        cmd("Consulta el estado y configuración del hostname con hostnamectl:", listOf("hostnamectl", "hostnamectl status"), "hostnamectl", "hostnamectl imprime el Static hostname, OS, Kernel y Arquitectura."),
                        fillFlag("Bandera de uname para obtener solo la arquitectura de la máquina (x86_64, aarch64):", "uname -", listOf("m"), "bandera m de machine", "uname -m revela el tipo de arquitectura del procesador."),
                        predictOutput("¿Qué imprime 'hostname' sin argumentos?", "El nombre de red asignado a la máquina local", "La dirección IP pública", "El nombre del usuario root", "Ubuntu 24.04", "hostname imprime la cadena que identifica al host en la red."),
                        mc("¿En qué archivo de /etc reside de forma estática el nombre del equipo?", "/etc/hostname", "/etc/hosts", "/etc/name", "/etc/sysname", "/etc/hostname contiene únicamente el nombre de la máquina."),
                        matchCommand("Muestra información detallada del host y sistema operativo", "hostnamectl", "uname", "whoami", "pwd", "hostnamectl administra la identidad del host."),
                        cmd("Muestra solo el nombre del sistema operativo con uname:", listOf("uname -s"), "uname -s", "uname -s devuelve 'Linux'."),
                        mc("¿Qué comando cambia el nombre de la máquina de forma persistente?", "sudo hostnamectl set-hostname nuevo-nombre", "hostname = nuevo-nombre", "name nuevo-nombre", "sudo setname nuevo-nombre", "set-hostname actualiza tanto el kernel como /etc/hostname.")
                    )
                ),
                Lesson(
                    id = "basic_hardware_2",
                    title = "lscpu: Arquitectura y CPU",
                    description = "Inspección de núcleos, sockets, frecuencias y memoria caché",
                    xpReward = 15,
                    questions = listOf(
                        mc("¿Qué comando recopila y formatea la información de la CPU desde sysfs y /proc/cpuinfo?", "lscpu", "cpustat", "cpuinfo", "showcpu", "lscpu presenta una tabla clara con núcleos, sockets, threads y cachés."),
                        cmd("Ejecuta lscpu para inspeccionar el procesador de tu servidor:", listOf("lscpu"), "lscpu", "lscpu revela el modelo de procesador, arquitectura, flags de virtualización y MHz."),
                        mc("¿Qué indica la línea 'Thread(s) per core: 2' en la salida de lscpu?", "Que cada núcleo físico cuenta con 2 hilos lógicos (Hyper-Threading / SMT)", "Que el procesador tiene 2 núcleos", "Que solo pueden correr 2 procesos", "Que la CPU tiene 2 núcleos de respaldo", "Hyper-Threading permite a un núcleo físico gestionar dos flujos de instrucciones simultáneos."),
                        cmd("Filtra de lscpu el modelo exacto del procesador:", listOf("lscpu | grep 'Model name'", "lscpu | grep Model"), "lscpu | grep 'Model name'", "grep 'Model name' extrae por ejemplo 'Intel(R) Core(TM) i7' o 'AMD Ryzen'."),
                        cmd("Escribe el comando para inspeccionar los bloques de CPU del sistema:", listOf("lscpu"), "lscpu", "lscpu forma parte del paquete util-linux y parsea /sys/devices/system/cpu."),
                        predictOutput("¿Qué indica el campo 'Architecture: x86_64' en lscpu?", "Procesador de 64 bits compatible con Intel/AMD", "Procesador ARM de 32 bits", "Procesador cuántico", "Arquitectura MIPS", "x86_64 es el estándar dominante de 64 bits en PCs y servidores."),
                        mc("¿Qué niveles de memoria caché del procesador informa lscpu?", "L1d, L1i, L2 y L3", "Solo RAM y ROM", "Swap y Buffer", "Disco NVMe", "lscpu detalla la caché de datos (L1d), de instrucciones (L1i) y los niveles L2 y L3."),
                        matchCommand("Inspecciona la configuración del procesador y sus núcleos", "lscpu", "free", "df", "lsblk", "lscpu analiza a fondo el hardware de la CPU."),
                        cmd("Verifica si la CPU tiene soporte para virtualización por hardware:", listOf("lscpu | grep Virtualization", "lscpu | grep -i virt"), "lscpu | grep Virtualization", "La virtualización por hardware (VT-x / AMD-V) es indispensable para KVM y Docker."),
                        mc("¿Qué archivo del pseudo-sistema de archivos contiene los datos brutos que lee lscpu?", "/proc/cpuinfo", "/sys/cpu", "/dev/cpu", "/etc/cpu", "/proc/cpuinfo es generado en tiempo real por el kernel.")
                    )
                ),
                Lesson(
                    id = "basic_hardware_3",
                    title = "lsblk: Discos, Particiones y Montajes",
                    description = "Visualización en árbol de unidades de almacenamiento",
                    xpReward = 15,
                    questions = listOf(
                        mc("¿Qué comando muestra todos los dispositivos de bloques (discos, particiones, NVMe) en forma de árbol?", "lsblk", "fdisk -l", "df", "blkid", "lsblk (list block devices) lista discos duros, SSDs, particiones y dónde están montados."),
                        cmd("Lista todos los dispositivos de almacenamiento con lsblk:", listOf("lsblk"), "lsblk", "lsblk imprime columnas como NAME, MAJ:MIN, RM, SIZE, RO, TYPE y MOUNTPOINTS."),
                        mc("¿Qué prefijo reciben habitualmente las unidades SSD conectadas por bus NVMe en Linux?", "nvme0n1", "sda", "hda", "vda", "Los discos NVMe se identifican como nvmeXnY (ej. nvme0n1) y sus particiones como nvme0n1p1."),
                        mc("¿Qué prefijo reciben los discos SATA o SCSI tradicionales en Linux?", "sd (sda, sdb, sdc)", "hd", "wd", "disk", "sd proviene de SCSI Disk; la primera unidad es sda, la segunda sdb, etc."),
                        fillFlag("Bandera de lsblk para mostrar el sistema de archivos (ext4, xfs, btrfs) de cada partición:", "lsblk -", listOf("f"), "bandera f de filesystem", "lsblk -f muestra FSTYPE, LABEL, UUID y el punto de montaje."),
                        predictOutput("¿Qué indica la columna 'TYPE: part' en la salida de lsblk?", "Que el dispositivo es una partición dentro de un disco físico", "Que el disco está roto", "Que es una partición de swap", "Que es un puerto USB", "'disk' indica el medio físico entero; 'part' indica una partición individual."),
                        cmd("Muestra la información de sistemas de archivos y UUIDs de los discos:", listOf("lsblk -f"), "lsblk -f", "lsblk -f es clave para redactar entradas seguras en /etc/fstab."),
                        matchCommand("Lista dispositivos de bloques y particiones en estructura de árbol", "lsblk", "df", "du", "fdisk", "lsblk ofrece la vista más limpia del almacenamiento."),
                        mc("¿Qué comando complementario requiere sudo para inspeccionar los UUID y etiquetas de particiones?", "blkid", "lsblk", "uuidgen", "mount", "sudo blkid imprime los identificadores universales únicos (UUID) de cada partición."),
                        cmd("Muestra las columnas NAME,RO,SIZE,MOUNTPOINT en lsblk para revisar si un disco es de solo lectura:", listOf("lsblk -o NAME,RO,SIZE,MOUNTPOINT"), "lsblk -o NAME,RO,SIZE,MOUNTPOINT", "La bandera -o personaliza exactamente qué columnas deseas visualizar.")
                    )
                ),
                Lesson(
                    id = "basic_hardware_4",
                    title = "lshw: Inventario Completo de Componentes",
                    description = "Reporte exhaustivo de placa base, memoria, red y buses",
                    xpReward = 15,
                    questions = listOf(
                        mc("¿Qué herramienta genera un informe exhaustivo de todo el hardware (placa madre, RAM, CPU, red) de la máquina?", "lshw", "hwinfo", "hardinfo", "sysreport", "lshw (list hardware) extrae información profunda de DMI, sysfs y el kernel."),
                        cmd("Ejecuta un resumen conciso de hardware de una sola línea por componente:", listOf("lshw -short", "sudo lshw -short"), "lshw -short", "lshw -short genera una tabla clara con Device, Class y Description."),
                        mc("¿Por qué es recomendable ejecutar 'lshw' con privilegios de root (sudo)?", "Para poder leer tablas DMI y números de serie protegidos del hardware", "Porque si no se borran los datos", "Porque lshw modifica la BIOS", "Porque requiere conexión a internet", "Sin sudo, lshw advierte que la información puede estar incompleta o censurada."),
                        cmd("Filtra el reporte de lshw para consultar exclusivamente la memoria RAM:", listOf("sudo lshw -C memory", "lshw -C memory", "lshw -class memory"), "sudo lshw -C memory", "La opción -C (class) filtra por categorías como memory, network, display o disk."),
                        fillFlag("Bandera de lshw para filtrar por clase de componente (ej. network):", "lshw -", listOf("C", "class"), "C o class", "lshw -C network reporta la tarjeta Ethernet y WiFi con sus drivers."),
                        predictOutput("¿Qué tipo de dispositivo reporta 'lshw -C display'?", "La tarjeta gráfica (GPU) y adaptador de video", "La pantalla física táctil", "La memoria RAM", "El teclado", "display agrupa procesadores gráficos Intel, NVIDIA o AMD."),
                        cmd("Inspecciona las interfaces y controladoras de red con lshw:", listOf("sudo lshw -C network", "lshw -C network"), "sudo lshw -C network", "lshw -C network muestra vendor, driver, bus info y dirección MAC."),
                        matchCommand("Genera un inventario completo del hardware del equipo", "lshw", "lsblk", "lscpu", "uname", "lshw es el informe más completo del equipo."),
                        mc("¿En qué formatos estructurados puede exportar lshw su reporte para auditorías?", "HTML, XML, JSON", "Solo MP3", "Solo PDF", "Exclusivamente Word .doc", "lshw -html o lshw -json facilitan la integración en sistemas de inventario."),
                        cmd("Genera el reporte de hardware en formato HTML y guárdalo en 'hardware.html':", listOf("sudo lshw -html > hardware.html", "lshw -html > hardware.html"), "sudo lshw -html > hardware.html", "Exportación directa a archivo web para visualizar en cualquier navegador.")
                    )
                ),
                Lesson(
                    id = "basic_hardware_5",
                    title = "lspci y lsusb: Buses y Periféricos",
                    description = "Inspección de dispositivos conectados por bus PCI y puertos USB",
                    xpReward = 15,
                    questions = listOf(
                        mc("¿Qué comando enumera todos los dispositivos conectados al bus PCI y PCIe (GPU, tarjetas de red, controladoras SATA)?", "lspci", "lsusb", "lscpu", "pcilist", "lspci lista todas las controladoras conectadas a los buses internos de la placa."),
                        cmd("Lista todos los dispositivos conectados al bus PCI:", listOf("lspci"), "lspci", "lspci muestra dirección de bus, clase de dispositivo y fabricante (Vendor ID)."),
                        mc("¿Qué comando enumera los dispositivos y concentradores conectados a los puertos USB?", "lsusb", "lspci", "usblist", "usbinfo", "lsusb escanea el bus USB mostrando teclados, discos externos, modems y cámaras."),
                        cmd("Lista todos los periféricos USB conectados al sistema:", listOf("lsusb"), "lsusb", "lsusb muestra Bus, Device, ID (Vendor:Product) y nombre del periférico."),
                        fillFlag("Bandera de lspci para mostrar detalles verbose sobre drivers y capacidades:", "lspci -", listOf("v", "vv"), "bandera v de verbose", "lspci -v o -vv imprime los módulos del kernel (drivers) en uso."),
                        predictOutput("¿Qué significa la salida 'ID 046d:c52b' en un reporte de lsusb?", "El identificador hexadecimal de fabricante (Vendor) y producto (Product)", "La dirección IP del USB", "La velocidad en Megabytes", "El puerto COM", "El primer valor identifica al fabricante (ej. 046d = Logitech) y el segundo al dispositivo."),
                        cmd("Filtra con grep para encontrar la tarjeta gráfica VGA en lspci:", listOf("lspci | grep -i vga", "lspci | grep VGA"), "lspci | grep -i vga", "lspci | grep -i vga localiza al instante tu GPU."),
                        matchCommand("Lista dispositivos conectados a los puertos USB", "lsusb", "lspci", "lscpu", "lsblk", "lsusb supervisa los buses seriales universales."),
                        mc("¿Qué bandera de lsusb muestra los periféricos organizados en forma de árbol jerárquico?", "lsusb -t", "lsusb -tree", "lsusb -a", "lsusb -l", "lsusb -t muestra puertos, velocidades (480M, 5000M, 10G) y controladores asociados."),
                        cmd("Verifica qué driver del kernel está manejando un dispositivo PCI:", listOf("lspci -k"), "lspci -k", "La bandera -k muestra 'Kernel driver in use' y 'Kernel modules'.")
                    )
                ),
                Lesson(
                    id = "basic_hardware_6",
                    title = "uptime y Load Average: Carga del Sistema",
                    description = "Métricas de tiempo encendido y saturación de CPU",
                    xpReward = 15,
                    questions = listOf(
                        mc("¿Qué comando muestra cuánto tiempo lleva encendido el sistema, usuarios activos y la carga media?", "uptime", "time", "date", "clock", "uptime es la herramienta rápida por excelencia para evaluar la estabilidad y carga."),
                        cmd("Consulta el tiempo de actividad y la carga actual de tu servidor:", listOf("uptime"), "uptime", "uptime devuelve la hora actual, tiempo encendido, número de usuarios y 3 valores de load average."),
                        mc("¿Qué representan los tres números de 'load average' que imprime uptime?", "La carga promedio de trabajo de la CPU en los últimos 1, 5 y 15 minutos", "La memoria usada en GB", "El espacio en tres discos", "Los procesos muertos", "Muestran la tendencia de demanda de CPU en tres ventanas de tiempo."),
                        mc("En un servidor con 4 núcleos de CPU físicos, ¿qué significa un Load Average de 4.00?", "La CPU está al 100% de capacidad perfecta sin procesos en cola de espera", "El servidor está colapsado", "El servidor tiene 4 virus", "La CPU está al 25%", "Una carga igual al número de núcleos significa saturación plena sin retrasos."),
                        fillFlag("Bandera de uptime que muestra de forma bonita y legible el tiempo encendido:", "uptime -", listOf("p"), "bandera p de pretty", "uptime -p imprime por ejemplo: 'up 2 weeks, 3 days, 1 hour'."),
                        predictOutput("Si el Load Average a 1 minuto es 8.0 y a 15 minutos es 1.0 en 2 núcleos:", "La carga aumentó repentinamente en el último minuto (pico de demanda)", "La carga se está reduciendo", "El sistema está inactivo", "No hay procesos corriendo", "Un valor reciente mucho más alto que el de 15 minutos indica una ráfaga súbita de trabajo."),
                        cmd("Consulta la fecha y hora exacta en que arrancó el sistema con uptime:", listOf("uptime -s"), "uptime -s", "uptime -s (since) devuelve la marca de tiempo de arranque."),
                        matchCommand("Muestra el tiempo de actividad continua y promedios de carga", "uptime", "top", "date", "w", "uptime mide la estabilidad temporal del servidor."),
                        mc("¿Qué significa si el Load Average supera con creces el número total de núcleos de CPU?", "Que hay procesos esperando en cola listos para ejecutarse o bloqueados por I/O de disco", "Que la memoria RAM se borró", "Que se quemó el procesador", "Que la red está desconectada", "Cargas muy por encima del conteo de núcleos indican cuello de botella y degradación de rendimiento."),
                        cmd("Supervisa uptime en pantalla cada 2 segundos de forma continua:", listOf("watch uptime", "watch -n 2 uptime"), "watch uptime", "watch ejecuta repetidamente un comando para monitorear en vivo.")
                    )
                ),
                Lesson(
                    id = "basic_hardware_7",
                    title = "who, w y last: Sesiones y Terminales",
                    description = "Monitoreo de usuarios conectados y registro de reinicios",
                    xpReward = 15,
                    questions = listOf(
                        mc("¿Qué comando muestra qué usuarios tienen sesión abierta y exactamente qué comando están ejecutando en este instante?", "w", "who", "users", "ps", "w combina información de uptime, usuarios logueados, tty, IP de origen y proceso actual."),
                        cmd("Ejecuta 'w' para inspeccionar la actividad de los usuarios en el sistema:", listOf("w"), "w", "w imprime USER, TTY, FROM, LOGIN@, IDLE, JCPU, PCPU y WHAT."),
                        mc("¿Qué comando muestra de forma simple quiénes están conectados, sus terminales y la hora de login?", "who", "w", "last", "id", "who es la utilidad tradicional para ver las cuentas activas."),
                        cmd("Muestra la lista de usuarios conectados con el comando who:", listOf("who"), "who", "who imprime una línea por cada sesión activa en el sistema."),
                        mc("¿Qué comando lee /var/log/wtmp para listar los últimos inicios de sesión y reinicios del servidor?", "last", "history", "logins", "past", "last reconstruye la cronología de accesos de usuarios y eventos de reboot."),
                        cmd("Consulta el historial de reinicios del sistema usando el comando last:", listOf("last reboot"), "last reboot", "last reboot filtra únicamente los eventos de arranque del kernel."),
                        fillFlag("Bandera de who que añade encabezados explicativos a cada columna:", "who -", listOf("H"), "bandera H de heading", "who -H facilita entender el significado de cada columna."),
                        predictOutput("¿Qué indica la terminal 'pts/0' en la salida de who o w?", "Una pseudo-terminal abierta vía SSH o emulador gráfico", "La consola física del servidor", "Un puerto USB", "La conexión Bluetooth", "pts (pseudo-terminal slave) representa sesiones remotas SSH o ventanas de terminal en escritorio."),
                        matchCommand("Muestra el historial cronológico de sesiones y reboots", "last", "who", "w", "id", "last es indispensable para auditoría forense básica."),
                        cmd("Muestra los últimos 5 accesos registrados en el sistema con last:", listOf("last -n 5", "last -5"), "last -n 5", "last -n limita el número de entradas para no saturar la pantalla.")
                    )
                ),
                Lesson(
                    id = "basic_hardware_8",
                    title = "/proc: Pseudo-Sistema del Kernel",
                    description = "Acceso en vivo a la memoria, hardware y métricas del núcleo",
                    xpReward = 15,
                    questions = listOf(
                        mc("¿Qué es el directorio /proc en Linux?", "Un pseudo-sistema de archivos en memoria RAM que expone información del kernel en tiempo real", "Una carpeta con instaladores", "El directorio de programas de usuario", "Un disco rígido secundario", "/proc no reside en disco: es una ventana generada dinámicamente por el kernel."),
                        cmd("Lee el archivo de información de memoria RAM del kernel ('/proc/meminfo'):", listOf("cat /proc/meminfo"), "cat /proc/meminfo", "cat /proc/meminfo expone MemTotal, MemFree, MemAvailable, Buffers y Cached."),
                        mc("¿Qué archivo en /proc almacena la información detallada de cada procesador físico y lógico?", "/proc/cpuinfo", "/proc/processors", "/proc/cpu", "/proc/hardware", "/proc/cpuinfo lista flags, velocidad y caché de cada core."),
                        cmd("Comprueba la versión del compilador y kernel en ejecución leyendo /proc/version:", listOf("cat /proc/version"), "cat /proc/version", "cat /proc/version indica el kernel, autor de compilación y versión de GCC."),
                        fillFlag("Lee el tiempo en segundos que el kernel lleva activo desde /proc:", "cat /proc/", listOf("uptime"), "uptime", "/proc/uptime contiene los segundos transcurridos desde el arranque."),
                        predictOutput("¿Ocupa espacio real en el disco duro físico el directorio /proc?", "No, ocupa 0 bytes en disco porque vive en la memoria RAM gestionado por el kernel", "Sí, 100 GB", "Ocupa según el tamaño del swap", "Depende del formateo", "Todos los archivos de /proc tienen tamaño 0 reportado y se calculan al leerse."),
                        cmd("Filtra de /proc/meminfo la memoria disponible para nuevas aplicaciones:", listOf("grep MemAvailable /proc/meminfo"), "grep MemAvailable /proc/meminfo", "MemAvailable es la métrica más precisa de RAM realmente libre sin swap."),
                        matchCommand("Directorio virtual en RAM con métricas del kernel y procesos", "/proc", "/sys", "/dev", "/etc", "/proc es la base de herramientas como ps, top y free."),
                        mc("¿Qué representan las carpetas numéricas (ej. /proc/1, /proc/520) dentro de /proc?", "La información y estado de cada proceso activo según su PID", "Los días del mes", "Copias de seguridad del sistema", "Números de serie de discos", "Cada proceso en ejecución tiene su propio subdirectorio con su mapa de memoria y descriptores."),
                        cmd("Lee el archivo '/proc/1/cmdline' para ver con qué comando arrancó el PID 1 (systemd):", listOf("cat /proc/1/cmdline"), "cat /proc/1/cmdline", "cmdline revela los argumentos exactos con los que fue invocado el proceso.")
                    )
                )
            )
        ),

        // ==========================================
        // UNIDAD 11: VARIABLES Y ENTORNO DE LA SHELL
        // ==========================================
        CourseUnit(
            id = "basic_shell_env",
            title = "Variables y Entorno de Shell",
            emoji = "⚙️",
            description = "\$PATH, export, env, printenv, alias, ~/.bashrc y source",
            lessons = listOf(
                Lesson(
                    id = "basic_env_1",
                    title = "Variables de Sesión Estándar",
                    description = "Uso de \$USER, \$HOME, \$SHELL, \$PWD y creación de variables",
                    xpReward = 15,
                    questions = listOf(
                        mc("¿Qué símbolo debe anteponerse al nombre de una variable para leer su contenido en la shell?", "\$", "@", "&", "#", "El signo de dólar '\$' indica expansión de variable en Bash y shells compatibles."),
                        cmd("Imprime en pantalla la ruta del directorio personal del usuario actual:", listOf("echo \$HOME"), "echo \$HOME", "echo \$HOME devuelve normalmente /home/usuario o /root."),
                        mc("¿Qué variable de entorno contiene el nombre de usuario de la sesión actual?", "\$USER", "\$NAME", "\$LOGIN", "\$ACCOUNT", "\$USER almacena el identificador de la cuenta logueada."),
                        cmd("Muestra qué shell está configurada por defecto para tu usuario:", listOf("echo \$SHELL"), "echo \$SHELL", "echo \$SHELL suele arrojar /bin/bash o /bin/zsh."),
                        fillFlag("Asigna el valor 'produccion' a la variable local ENTORNO sin espacios:", "ENTORNO=", listOf("produccion", "\"produccion\""), "produccion", "En Bash no deben dejarse espacios alrededor del signo igual al asignar variables."),
                        predictOutput("¿Qué imprime 'echo \"Mi usuario es \$USER\"' si estás logueado como 'tux'?", "Mi usuario es tux", "Mi usuario es \$USER", "tux", "Error de sintaxis", "Las comillas dobles permiten la expansión de variables dentro de la cadena."),
                        mc("¿Qué sucede si utilizas comillas simples: echo 'Mi usuario es \$USER'?", "Imprime literalmente 'Mi usuario es \$USER' sin expandir la variable", "Da error", "Borra la variable", "Cambia de usuario", "Las comillas simples protegen el texto e impiden cualquier interpolación o expansión."),
                        matchCommand("Variable que almacena la ruta actual de trabajo", "\$PWD", "\$HOME", "\$USER", "\$PATH", "\$PWD refleja en todo momento la ruta de la terminal."),
                        cmd("Imprime el directorio de trabajo actual usando la variable correspondiente:", listOf("echo \$PWD"), "echo \$PWD", "echo \$PWD es equivalente en valor a ejecutar el comando pwd."),
                        mc("¿Cómo se elimina una variable definida en la sesión actual de la shell?", "unset VARIABLE", "delete VARIABLE", "remove VARIABLE", "kill VARIABLE", "unset limpia la variable liberando su asignación de la memoria de la shell.")
                    )
                ),
                Lesson(
                    id = "basic_env_2",
                    title = "La Variable \$PATH",
                    description = "Resolución de rutas de ejecutables y orden de búsqueda",
                    xpReward = 15,
                    questions = listOf(
                        mc("¿Qué función cumple la variable de entorno \$PATH en Linux?", "Indica a la shell en qué directorios buscar los binarios ejecutables cuando escribes un comando", "Guarda las fotos del usuario", "Configura la ruta de internet", "Almacena contraseñas", "Gracias a \$PATH puedes escribir 'ls' en vez de '/usr/bin/ls'."),
                        cmd("Imprime en pantalla el contenido completo de tu variable \$PATH:", listOf("echo \$PATH"), "echo \$PATH", "echo \$PATH muestra rutas separadas por dos puntos como /usr/local/bin:/usr/bin:/bin."),
                        mc("¿Qué carácter se utiliza como separador entre los distintos directorios dentro de \$PATH?", ": (dos puntos)", "; (punto y coma)", ", (coma)", "/ (barra)", "En UNIX los directorios en \$PATH se delimitan estrictamente con dos puntos ':', a diferencia del punto y coma de Windows."),
                        cmd("Añade la carpeta '/home/usuario/scripts' al final de tu variable \$PATH:", listOf("export PATH=\$PATH:/home/usuario/scripts", "PATH=\$PATH:/home/usuario/scripts"), "export PATH=\$PATH:/home/usuario/scripts", "Concatenar \$PATH con dos puntos preserva todas las rutas anteriores e incorpora la nueva."),
                        fillFlag("Expande la variable PATH existente al modificarla para no borrar los comandos del sistema:", "export PATH=", listOf("\$PATH:"), "\$PATH:", "Omitir \$PATH sobreescribiría la variable dejando inaccesibles comandos básicos como ls o cat."),
                        predictOutput("¿Qué error emite la shell si intentas ejecutar un comando cuyo directorio no está en \$PATH?", "command not found", "access denied", "kernel panic", "segmentation fault", "Si no encuentra el ejecutable en ninguno de los directorios de \$PATH, arroja 'command not found'."),
                        mc("¿En qué orden busca la shell un comando ejecutable según \$PATH?", "De izquierda a derecha; ejecuta la primera coincidencia que encuentre", "De derecha a izquierda", "En orden aleatorio", "Solo en la carpeta actual", "La precedencia de izquierda a derecha permite a /usr/local/bin anular versiones de /usr/bin."),
                        matchCommand("Variable que define las rutas de búsqueda de binarios", "\$PATH", "\$HOME", "\$SHELL", "\$TERM", "\$PATH es el mapa de ejecución de comandos de la shell."),
                        cmd("Ejecuta un script llamado 'script.sh' ubicado en el directorio actual sin agregarlo al PATH:", listOf("./script.sh"), "./script.sh", "Por motivos de seguridad, el directorio actual '.' no está en el PATH; debe indicarse con ./."),
                        mc("¿Por qué el directorio actual (.) no está por defecto en el \$PATH por razones de seguridad?", "Para evitar que un atacante coloque un script malicioso llamado 'ls' en una carpeta compartida y lo ejecutes por error", "Para ahorrar memoria", "Porque rompe el disco", "Por compatibilidad con C", "Es una regla de seguridad fundamental en entornos multiusuario y servidores.")
                    )
                ),
                Lesson(
                    id = "basic_env_3",
                    title = "export: Variables de Entorno",
                    description = "Diferencia entre variables locales y exportadas a subprocesos",
                    xpReward = 15,
                    questions = listOf(
                        mc("¿Qué comando hace que una variable definida en la shell se herede y esté disponible en todos los procesos hijos?", "export", "share", "public", "push", "export promueve una variable local a variable de entorno del sistema."),
                        cmd("Crea y exporta la variable APP_ENV con el valor 'production':", listOf("export APP_ENV=production", "export APP_ENV=\"production\""), "export APP_ENV=production", "export asegura que cualquier script o programa lanzado desde esta shell lea APP_ENV."),
                        mc("Si defines 'MI_VAR=123' sin exportar y ejecutas un script de Bash, ¿podrá el script leer \$MI_VAR?", "No, las variables sin exportar son estrictamente privadas de la instancia actual de la shell", "Sí, siempre", "Solo si es root", "Solo en sistemas Debian", "Los subprocesos hijos solo heredan el entorno exportado; las variables locales se ignoran."),
                        cmd("Exporta la variable de idioma LC_ALL con el valor 'C.UTF-8':", listOf("export LC_ALL=C.UTF-8", "export LC_ALL=\"C.UTF-8\""), "export LC_ALL=C.UTF-8", "LC_ALL define la codificación regional de caracteres para todos los programas."),
                        fillFlag("Comando para exportar una variable previamente creada 'DB_PORT':", "export ", listOf("DB_PORT"), "DB_PORT", "Puedes exportar una variable ya existente por su nombre sin reasignarla."),
                        predictOutput("¿Qué imprime 'export CI=true; bash -c \"echo \$CI\"'?", "true", "vacio", "CI", "false", "El subproceso hijo 'bash -c' hereda la variable CI con su valor 'true'."),
                        mc("Si cierras la terminal, ¿permanecen en memoria las variables exportadas con 'export'?", "No, son efímeras y solo viven mientras dure el proceso de la sesión actual", "Sí, se guardan en el disco", "Permanecen hasta el reinicio", "Se sincronizan con la nube", "Para hacerlas permanentes deben agregarse a archivos de configuración como ~/.bashrc."),
                        matchCommand("Exporta variables hacia procesos y comandos hijos", "export", "set", "alias", "source", "export propaga variables al árbol de procesos."),
                        cmd("Muestra todas las variables de entorno exportadas en la shell actual:", listOf("export -p", "export"), "export -p", "export -p lista todas las variables heredables con la sintaxis de declaración."),
                        mc("¿Cuál es la convención estándar para nombrar variables de entorno en Linux?", "MAYÚSCULAS_CON_GUION_BAJO", "camelCase", "kebab-case", "minúsculas_separadas", "Por convención, las variables exportadas se escriben en mayúsculas para distinguirlas de locales.")
                    )
                ),
                Lesson(
                    id = "basic_env_4",
                    title = "env y printenv: Inspección del Entorno",
                    description = "Consulta y ejecución en entornos limpios",
                    xpReward = 15,
                    questions = listOf(
                        mc("¿Qué comando imprime la lista completa de todas las variables de entorno exportadas en tu sesión?", "printenv", "showenv", "lsenv", "echoenv", "printenv (print environment) lista pares CLAVE=valor de todas las variables exportadas."),
                        cmd("Consulta el valor específico de la variable HOME usando printenv:", listOf("printenv HOME"), "printenv HOME", "printenv acepta el nombre de la variable sin el signo '\$' inicial."),
                        mc("¿Cuál es una función única y poderosa del comando 'env'?", "Permite ejecutar un comando en un entorno modificado o completamente vacío sin alterar la shell actual", "Formatea el disco", "Cierra la sesión", "Crea usuarios", "env -i [comando] ejecuta un programa con un entorno completamente limpio y aislado."),
                        cmd("Ejecuta 'env' para visualizar las variables de entorno activas:", listOf("env"), "env", "env imprime todas las variables exportadas presentes en el entorno."),
                        cmd("Escribe el comando para imprimir variables de entorno sin usar echo:", listOf("printenv"), "printenv", "printenv USER devuelve el valor exacto."),
                        predictOutput("¿Qué imprime 'printenv SHELL' en una instalación común de Ubuntu?", "/bin/bash", "/bin/sh", "bash", "root", "printenv SHELL arroja la ruta absoluta del intérprete predeterminado."),
                        mc("¿Qué bandera de 'env' inicia un entorno completamente vacío (sin ninguna variable heredada)?", "env -i", "env -c", "env -clean", "env -0", "La bandera -i (ignore-environment) descarta todo el entorno previo para máxima reproducibilidad."),
                        matchCommand("Imprime una o todas las variables del entorno", "printenv", "echo", "pwd", "which", "printenv es la forma más limpia de inspeccionar el entorno."),
                        cmd("Busca en la salida de env qué variable define el editor por defecto:", listOf("env | grep EDITOR", "printenv EDITOR"), "env | grep EDITOR", "EDITOR suele apuntar a nano, vim o micro."),
                        mc("¿Qué diferencia hay entre 'echo \$VAR' y 'printenv VAR' si la variable no existe?", "printenv devuelve código de salida 1 (error), mientras que echo devuelve 0 imprimiendo una línea en blanco", "Ninguna", "echo bloquea la terminal", "printenv crea la variable", "printenv es ideal en scripts para validar si una variable fue efectivamente definida.")
                    )
                ),
                Lesson(
                    id = "basic_env_5",
                    title = "alias y unalias: Atajos Personalizados",
                    description = "Creación de atajos de comandos para máxima productividad",
                    xpReward = 15,
                    questions = listOf(
                        mc("¿Qué comando de la shell te permite crear atajos cortos o alias para comandos largos y frecuentes?", "alias", "shortcut", "link", "bind", "alias asigna un nombre personalizado a una secuencia de comandos con opciones."),
                        cmd("Crea un alias llamado 'c' que ejecute el comando 'clear':", listOf("alias c='clear'", "alias c=\"clear\""), "alias c='clear'", "Ahora escribir simplemente 'c' y pulsar Enter limpiará la pantalla al instante."),
                        mc("¿Cómo puedes consultar la lista de todos los alias activos en tu sesión actual?", "Ejecutando 'alias' sin argumentos", "cat /etc/aliases", "type -alias", "show alias", "Ejecutar 'alias' solo imprime todos los atajos configurados en la sesión."),
                        cmd("Crea un alias 'll' que ejecute 'ls -la --color=auto':", listOf("alias ll='ls -la --color=auto'", "alias ll=\"ls -la --color=auto\""), "alias ll='ls -la --color=auto'", "ll es uno de los alias más populares y universales en la comunidad Linux."),
                        fillFlag("Comando para eliminar el alias 'c' configurado previamente:", "unalias ", listOf("c"), "c", "unalias retira la definición del alias restaurando el comportamiento original."),
                        predictOutput("Si creas 'alias rm=\"rm -i\"', ¿qué ocurrirá al ejecutar rm?", "rm pedirá confirmación interactiva antes de borrar cualquier archivo", "Borrará sin preguntar", "Dará error", "Se moverá a la papelera", "Crear alias con -i en rm, cp y mv es una excelente práctica de seguridad para novatos."),
                        mc("¿Cómo puedes ejecutar el comando binario original omitiendo temporalmente un alias del mismo nombre?", "Anteponiendo una barra invertida: \\rm archivo", "Con sudo siempre", "Cerrando la terminal", "Escribiendo 'raw rm'", "La barra invertida '\\' anula cualquier alias y ejecuta directamente el binario subyacente."),
                        matchCommand("Elimina un atajo o alias previamente definido", "unalias", "alias", "unset", "rm", "unalias destruye la asignación del alias."),
                        cmd("Elimina el alias 'll' con el comando unalias:", listOf("unalias ll"), "unalias ll", "unalias ll retira el atajo de la sesión actual."),
                        mc("¿Por qué un alias creado en la terminal desaparece al cerrar la ventana?", "Porque los alias solo se conservan en la memoria volátil de esa sesión específica", "Porque Linux no los soporta", "Por un fallo del kernel", "Porque requieren root", "Para conservarlos permanentemente deben escribirse dentro del archivo ~/.bashrc.")
                    )
                ),
                Lesson(
                    id = "basic_env_6",
                    title = "~/.bashrc y source: Persistencia",
                    description = "Configuración de inicio de sesión y recarga de la shell",
                    xpReward = 15,
                    questions = listOf(
                        mc("¿Qué archivo oculto en el directorio personal (\$HOME) se ejecuta automáticamente cada vez que abres una terminal interactiva en Bash?", "~/.bashrc", "~/.profile", "/etc/bash", "~/.bash_history", "~/.bashrc contiene funciones, alias, colores y configuraciones del entorno del usuario."),
                        cmd("Recarga la configuración de tu archivo ~/.bashrc en la sesión actual sin cerrar la terminal:", listOf("source ~/.bashrc", ". ~/.bashrc"), "source ~/.bashrc", "source (o su sinónimo '.') lee y ejecuta los comandos del archivo en la shell activa."),
                        mc("¿Qué comando es un sinónimo idéntico y estándar POSIX del comando 'source'?", ". (un solo punto)", ": (dos puntos)", "! (signo de exclamación)", "@ (arroba)", "El comando punto '. archivo' ejecuta el archivo en el contexto de la shell actual."),
                        cmd("Abre tu archivo ~/.bashrc con el editor nano para editarlo:", listOf("nano ~/.bashrc"), "nano ~/.bashrc", "nano ~/.bashrc permite agregar alias y variables permanentes al final del documento."),
                        fillFlag("Comando de shell para recargar un script de configuración:", "source ~/", listOf(".bashrc"), ".bashrc", "source aplica inmediatamente los cambios sin necesidad de reiniciar la sesión."),
                        predictOutput("¿Qué archivo se ejecuta principalmente al iniciar sesión por consola o SSH en modo login?", "~/.profile o ~/.bash_profile", "~/.bashrc exclusivamente", "/etc/hosts", "~/.bash_logout", "Las shells de tipo login leen ~/.profile o ~/.bash_profile para inicializar variables maestras."),
                        mc("¿Por qué el archivo .bashrc comienza con un punto en su nombre?", "Porque en Linux los archivos que inician con un punto están ocultos por defecto", "Porque es un archivo ejecutable", "Porque está corrupto", "Porque pertenece a root", "Los archivos y carpetas punto (dotfiles) mantienen limpios los listados habituales de ls."),
                        matchCommand("Recarga y ejecuta un archivo de comandos en la shell actual", "source", "sh", "bash", "exec", "source actualiza el entorno en la misma sesión."),
                        cmd("Verifica si el archivo ~/.bashrc existe en tu home listando con ls -a:", listOf("ls -a ~", "ls -la ~"), "ls -a ~", "La bandera -a revela los archivos ocultos dotfiles de tu cuenta."),
                        mc("¿Qué variable en ~/.bashrc suele personalizar los colores y el texto del prompt de la terminal?", "\$PS1", "\$PROMPT", "\$COLOR", "\$SHELL_UI", "\$PS1 (Prompt String 1) define el formato del prompt (ej. usuario@maquina:~\$).")
                    )
                )
            )
        ),

        // ==========================================
        // UNIDAD 12: EDITOR DE TERMINAL - NANO
        // ==========================================
        CourseUnit(
            id = "basic_nano",
            title = "Editor de Terminal: Nano",
            emoji = "📝",
            description = "Apertura, edición, guardar (Ctrl+O), salir (Ctrl+X), buscar y atajos",
            lessons = listOf(
                Lesson(
                    id = "basic_nano_1",
                    title = "Primeros Pasos con Nano",
                    description = "Apertura, creación de notas y anatomía del editor",
                    xpReward = 15,
                    questions = listOf(
                        mc("¿Qué es GNU Nano en el ecosistema Linux?", "Un editor de texto en terminal intuitivo, ligero y diseñado para ser fácil de usar", "Un reproductor de video", "Un navegador web", "Un gestor de base de datos", "Nano es el editor predeterminado en la mayoría de distros para principiantes y tareas rápidas."),
                        cmd("Abre o crea un archivo de texto llamado 'notas.txt' con nano:", listOf("nano notas.txt"), "nano notas.txt", "Si el archivo notas.txt no existe, nano creará un buffer nuevo en memoria listo para guardar."),
                        mc("¿Qué significa el símbolo caret '^' que acompaña a las opciones en la barra inferior de Nano?", "La tecla Control (Ctrl)", "La tecla Alt", "La tecla Shift", "La tecla Escape", "En las convenciones de terminal UNIX, '^' representa presionar y mantener la tecla Ctrl."),
                        cmd("Abre el archivo de configuración /etc/hosts con nano en modo lectura o edición:", listOf("nano /etc/hosts", "sudo nano /etc/hosts"), "nano /etc/hosts", "Para modificar archivos del sistema en /etc se requiere anteponer sudo."),
                        fillFlag("Comando para abrir el editor nano editando el archivo 'servidor.conf':", "nano ", listOf("servidor.conf"), "servidor.conf", "nano recibe el nombre o ruta del archivo como argumento."),
                        predictOutput("¿Dónde muestra Nano los atajos de teclado más importantes?", "En una barra de ayuda fija en las dos últimas líneas de la parte inferior", "En una ventana emergente", "En el navegador", "No muestra ayuda", "Nano siempre exhibe los atajos principales abajo para no tener que memorizarlos."),
                        mc("¿Qué ocurre si ejecutas 'nano' a secas sin especificar ningún nombre de archivo?", "Abre un documento nuevo vacío con el título 'New Buffer'", "Da error de comando", "Se cierra de inmediato", "Formatea el disco", "Abre un editor limpio y te solicitará el nombre al momento de guardar."),
                        matchCommand("Editor de texto sencillo para terminal con barra de ayuda visible", "nano", "cat", "ls", "grep", "nano es el editor más accesible para usuarios novatos."),
                        cmd("Abre un archivo oculto llamado '.configuracion' con nano:", listOf("nano .configuracion"), "nano .configuracion", "Nano permite crear y editar dotfiles ocultos directamente."),
                        mc("¿Qué biblioteca de terminal utiliza Nano para dibujar su interfaz en pantalla?", "ncurses", "Qt", "GTK", "DirectX", "ncurses permite renderizar interfaces de texto (TUI) interactivas en cualquier consola.")
                    )
                ),
                Lesson(
                    id = "basic_nano_2",
                    title = "Guardar y Salir sin Pérdida",
                    description = "Dominio de Ctrl+O (WriteOut) y Ctrl+X (Exit)",
                    xpReward = 15,
                    questions = listOf(
                        mc("¿Cuál es la combinación de teclas en Nano para guardar (WriteOut) los cambios en disco?", "Ctrl+O", "Ctrl+S", "Ctrl+W", "Ctrl+G", "Ctrl+O (WriteOut) escribe el contenido del buffer en el archivo y pide confirmación."),
                        mc("¿Cuál es la combinación de teclas en Nano para salir del editor y volver a la shell?", "Ctrl+X", "Ctrl+Q", "Ctrl+C", "Esc", "Ctrl+X (Exit) cierra Nano; si hay cambios sin guardar, te preguntará si deseas conservarlos."),
                        cmd("Si Nano te pregunta 'Save modified buffer?' tras presionar Ctrl+X, ¿qué tecla pulsas para confirmar el guardado?", listOf("Y", "y", "s"), "Y o s", "Pulsar 'Y' (Yes) confirma guardar; 'N' descarta los cambios y sale."),
                        mc("Tras presionar Ctrl+O en Nano, ¿qué paso adicional debes realizar para confirmar el nombre del archivo?", "Pulsar la tecla Enter", "Pulsar la barra espaciadora", "Escribir 'yes'", "Reiniciar la PC", "Nano muestra el nombre de archivo sugerido y pulsar Enter consolida la escritura a disco."),
                        fillFlag("Atajo de Nano para solicitar la pantalla de ayuda interactiva completa:", "Ctrl+", listOf("G", "g"), "tecla G", "Ctrl+G abre la guía exhaustiva de comandos y atajos de Nano."),
                        predictOutput("¿Qué sucede si pulsas Ctrl+C mientras Nano te pide confirmar el nombre al guardar?", "Cancela la operación de guardado y regresa a la edición del documento", "Borra el archivo", "Cierra la sesión", "Guarda vacío", "En cualquier prompt de Nano, Ctrl+C actúa como botón 'Cancelar'."),
                        mc("¿Cómo puedes forzar el guardado rápido tradicional similar a otros programas en versiones modernas de Nano?", "Ctrl+S", "Ctrl+P", "Alt+S", "F2", "Las versiones recientes de Nano aceptan Ctrl+S para guardar directamente sin confirmar."),
                        matchCommand("Guarda los cambios del archivo en disco (WriteOut)", "Ctrl+O", "Ctrl+X", "Ctrl+W", "Ctrl+K", "Ctrl+O escribe físicamente en disco."),
                        mc("Si modificaste un archivo sin querer en Nano y quieres salir descartando todo, ¿qué teclas pulsas secuencialmente?", "Ctrl+X y luego N", "Ctrl+O y luego Enter", "Ctrl+X y luego Y", "Ctrl+S y luego Esc", "Ctrl+X detecta cambios y la letra N (No) abandona el buffer sin tocar el disco."),
                        mc("¿Qué indica un asterisco '*' junto al nombre del archivo en el encabezado superior de Nano?", "Que el archivo tiene cambios en memoria pendientes de guardar", "Que el archivo está encriptado", "Que es de solo lectura", "Que pertenece a root", "El asterisco es el indicador visual de archivo 'dirty' (modificado).")
                    )
                ),
                Lesson(
                    id = "basic_nano_3",
                    title = "Búsqueda y Reemplazo de Texto",
                    description = "Uso de Ctrl+W (Where Is) y Ctrl+\\ (Replace)",
                    xpReward = 15,
                    questions = listOf(
                        mc("¿Cuál es el atajo de teclado en Nano para buscar un término dentro del texto ('Where Is')?", "Ctrl+W", "Ctrl+F", "Ctrl+B", "Ctrl+S", "Ctrl+W abre la barra de búsqueda en la parte inferior para ingresar el texto a localizar."),
                        mc("¿Cómo repites la última búsqueda hacia adelante tras haber buscado con Ctrl+W?", "Alt+W", "Ctrl+N", "F3", "Enter", "Alt+W repite la búsqueda previa encontrando la siguiente aparición del término."),
                        cmd("Inicia la función de búsqueda interactiva en Nano:", listOf("Ctrl+W"), "Ctrl+W", "Ctrl+W despliega el diálogo 'Search:'."),
                        mc("¿Cuál es la combinación de teclas en Nano para buscar y reemplazar texto globalmente?", "Ctrl+\\ (o Alt+R)", "Ctrl+R", "Ctrl+H", "Ctrl+P", "Ctrl+\\ (barra invertida) activa el modo de reemplazo interactivo término por término."),
                        fillFlag("Atajo de Nano para buscar hacia adelante:", "Ctrl+", listOf("W", "w"), "tecla W", "Ctrl+W (Where is) es la herramienta fundamental de búsqueda."),
                        predictOutput("Al reemplazar con Ctrl+\\, ¿qué tecla pulsas para confirmar reemplazar todas las ocurrencias?", "A (All)", "Y", "Enter", "Space", "Pulsar 'A' reemplaza instantáneamente todas las coincidencias del documento."),
                        mc("¿Permite la búsqueda de Nano distinguir entre mayúsculas y minúsculas (Case Sensitive)?", "Sí, pulsando Alt+C dentro del prompt de búsqueda", "No, nunca", "Solo si el archivo es .c", "Requiere un plugin", "Alt+C conmuta la sensibilidad a mayúsculas/minúsculas en el diálogo de búsqueda."),
                        matchCommand("Abre la barra de búsqueda interactiva de texto", "Ctrl+W", "Ctrl+O", "Ctrl+K", "Ctrl+U", "Ctrl+W localiza cualquier palabra en el documento."),
                        cmd("Si buscas con Ctrl+W y deseas buscar hacia atrás (hacia arriba del texto), ¿qué combinación activas?", listOf("Alt+B", "Ctrl+R"), "Alt+B", "Alt+B conmuta el sentido de búsqueda hacia atrás (Backwards)."),
                        mc("¿Permite la búsqueda de Nano el uso de expresiones regulares (RegEx)?", "Sí, activando Alt+R en el diálogo de búsqueda", "No, Nano no soporta regex", "Solo en servidores Debian", "Solo con teclado en inglés", "Alt+R habilita expresiones regulares para coincidencias de patrones avanzados.")
                    )
                ),
                Lesson(
                    id = "basic_nano_4",
                    title = "Cortar, Pegar y Selección de Bloques",
                    description = "El cutbuffer de Nano con Ctrl+K (Cut) y Ctrl+U (Uncut)",
                    xpReward = 15,
                    questions = listOf(
                        mc("¿Qué atajo de teclado corta la línea completa actual en Nano y la almacena en el portapapeles interno?", "Ctrl+K", "Ctrl+X", "Ctrl+C", "Ctrl+D", "Ctrl+K corta la línea donde está el cursor; si lo pulsas varias veces, acumula múltiples líneas."),
                        mc("¿Qué atajo de teclado pega (Uncut) el contenido cortado en la posición actual del cursor?", "Ctrl+U", "Ctrl+V", "Ctrl+P", "Ctrl+Y", "Ctrl+U (Uncut) vacía el cutbuffer e inserta el texto cortado tantas veces como desees."),
                        cmd("Corta una línea de texto en Nano:", listOf("Ctrl+K"), "Ctrl+K", "Ctrl+K borra la línea visualmente pero la conserva en el cutbuffer."),
                        cmd("Pega la línea que acabas de cortar en otra parte del archivo:", listOf("Ctrl+U"), "Ctrl+U", "Ctrl+U funciona como la acción 'Paste' universal de Nano."),
                        fillFlag("Atajo para pegar (Uncut) en Nano:", "Ctrl+", listOf("U", "u"), "tecla U", "Ctrl+U restituye el texto previamente cortado."),
                        predictOutput("Si presionas Ctrl+K tres veces consecutivas y luego Ctrl+U una vez:", "Pega las tres líneas completas juntas en la nueva posición", "Pega solo la primera", "Pega solo la última", "No pega nada", "Pulsaciones continuas de Ctrl+K agrupan todo el bloque de líneas en un solo buffer."),
                        mc("¿Cómo seleccionas un bloque de texto arbitrario antes de cortar en Nano?", "Marcando el inicio con Alt+A (o Ctrl+6) y moviendo las flechas", "Con el botón derecho del ratón solamente", "Pulsando Shift+Enter", "No se puede seleccionar texto en Nano", "Alt+A activa el 'Mark Set'; luego mueves el cursor para resaltar y pulsas Ctrl+K."),
                        matchCommand("Corta la línea actual o bloque marcado al portapapeles", "Ctrl+K", "Ctrl+U", "Ctrl+J", "Ctrl+O", "Ctrl+K es el comando 'Cut' de Nano."),
                        cmd("Copia un bloque de texto marcado sin borrarlo de su posición original:", listOf("Alt+6", "Alt+M"), "Alt+6", "Alt+6 copia el texto marcado al cutbuffer sin eliminarlo de la pantalla."),
                        mc("¿Cómo cancelas una marca de selección activa (Mark Set) si te arrepientes?", "Pulsando nuevamente Alt+A", "Cerrando Nano", "Pulsando Ctrl+C", "Presionando Enter", "Volver a presionar Alt+A desactiva la selección sin realizar ninguna acción.")
                    )
                ),
                Lesson(
                    id = "basic_nano_5",
                    title = "Navegación Rápida y Salto de Líneas",
                    description = "Desplazamiento eficiente con Ctrl+_ y atajos de cursor",
                    xpReward = 15,
                    questions = listOf(
                        mc("¿Cuál es el atajo en Nano para saltar directamente a un número específico de línea y columna?", "Ctrl+_ (Ctrl+Shift+- o Alt+G)", "Ctrl+L", "Ctrl+J", "Ctrl+G", "Ctrl+_ solicita el número de línea; al escribir '45' y Enter te posiciona exactamente en ella."),
                        cmd("Salta a la línea 120 de un archivo de configuración en Nano:", listOf("Ctrl+_ 120", "Alt+G 120"), "Ctrl+_ y escribir 120", "Ideal para corregir errores cuando el compilador o log indica 'Error en línea 120'."),
                        mc("¿Cómo puedes ver en todo momento en qué línea y columna se encuentra el cursor en Nano?", "Ctrl+C", "Ctrl+P", "Alt+N", "F5", "Ctrl+C muestra en la barra inferior: 'line X/Y (Z%), col A, char B'."),
                        cmd("Salta directamente al principio absoluto del documento en Nano:", listOf("Alt+\\", "Ctrl+Home"), "Alt+\\", "Alt+\\ sitúa el cursor en la primera línea del archivo."),
                        fillFlag("Atajo de Nano para saltar al final absoluto del archivo (tecla barra /):", "Alt+", listOf("/"), "barra /", "Alt+/ desplaza inmediatamente el cursor a la última línea."),
                        predictOutput("¿Qué combinación de teclas avanza una página completa hacia abajo en Nano?", "Ctrl+V (o AvPág)", "Ctrl+F", "Ctrl+D", "Shift+Enter", "Ctrl+V pagina hacia abajo; Ctrl+Y pagina hacia arriba."),
                        mc("¿Qué combinación de teclas retrocede una página completa hacia arriba en Nano?", "Ctrl+Y (o RePág)", "Ctrl+U", "Alt+P", "Ctrl+B", "Ctrl+Y asciende una pantalla completa."),
                        matchCommand("Salta a un número de línea específico", "Ctrl+_", "Ctrl+W", "Ctrl+O", "Ctrl+K", "Ctrl+_ (Go to line) ahorra tiempo en archivos extensos."),
                        cmd("Avanza palabra por palabra hacia la derecha con el teclado en Nano:", listOf("Ctrl+Right", "Alt+Space"), "Ctrl+Right", "Ctrl con flechas permite saltar palabras completas rápidamente."),
                        mc("¿Qué hace el atajo Ctrl+A dentro de una línea en Nano?", "Mueve el cursor al principio de la línea actual", "Selecciona todo el documento", "Guarda el archivo", "Borra la línea", "Al igual que en la terminal Bash, Ctrl+A va al inicio y Ctrl+E va al final de la línea.")
                    )
                ),
                Lesson(
                    id = "basic_nano_6",
                    title = "Opciones Clave y Buenas Prácticas",
                    description = "Banderas útiles (-l, -B), configuración en ~/.nanorc",
                    xpReward = 15,
                    questions = listOf(
                        mc("¿Qué bandera al invocar nano muestra los números de línea fijos en el margen izquierdo?", "nano -l", "nano -n", "nano --numbers", "nano -num", "nano -l (line numbers) enumera cada línea, esencial para programadores y administradores."),
                        cmd("Abre un archivo de script 'deploy.sh' mostrando números de línea con nano:", listOf("nano -l deploy.sh"), "nano -l deploy.sh", "nano -l facilita ubicar la línea exacta señalada en errores."),
                        mc("¿Qué bandera de nano crea automáticamente una copia de respaldo (terminada en '~') antes de guardar?", "nano -B", "nano -b", "nano --backup-auto", "nano -s", "nano -B (backup) guarda la versión anterior como 'archivo.txt~' protegiéndote de sobrescrituras accidentales."),
                        cmd("Abre el archivo /etc/ssh/sshd_config creando una copia de seguridad previa:", listOf("sudo nano -B /etc/ssh/sshd_config"), "sudo nano -B /etc/ssh/sshd_config", "sshd_config~ mantendrá la configuración intacta si cometes un error."),
                        fillFlag("Bandera de nano para abrir un archivo en modo estrictamente de solo lectura (View mode):", "nano -", listOf("v"), "bandera v de view", "nano -v (view) impide modificar accidentalmente documentos críticos."),
                        predictOutput("¿En qué archivo puedes configurar permanentemente que Nano siempre muestre números de línea y use espacios en vez de tabs?", "~/.nanorc", "~/.bashrc", "/etc/environment", "~/.vimrc", "~/.nanorc es el archivo de preferencias de usuario de GNU Nano."),
                        mc("¿Qué directiva dentro de ~/.nanorc activa de forma permanente los números de línea?", "set linenumbers", "enable lines", "numbers = on", "lines true", "Añadir 'set linenumbers' en ~/.nanorc activa la numeración para siempre."),
                        matchCommand("Abre nano mostrando números de línea en el margen", "nano -l", "nano -v", "nano -B", "nano -c", "nano -l enumera el código verticalmente."),
                        cmd("Abre 'archivo.txt' en modo vista de solo lectura (-v) con nano:", listOf("nano -v archivo.txt"), "nano -v archivo.txt", "nano -v previene modificaciones accidentales."),
                        mc("¿Qué directiva en ~/.nanorc convierte tabulaciones en espacios automáticamente para escribir código limpio?", "set tabstospaces", "tabs = 4", "spaces true", "convert tabs", "set tabstospaces asegura que tu código mantenga la sangría uniforme en cualquier editor.")
                    )
                )
            )
        )
    )
}
