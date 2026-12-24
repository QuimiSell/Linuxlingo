package com.linuxlingo.app.data

import com.linuxlingo.app.data.QuestionBuilders.theory

object TheoriesBasicExtended {

    val catalog: Map<String, List<Question>> = mapOf(
        // ==========================================
        // UNIDAD 9: AYUDA Y DOCUMENTACIÓN (basic_docs)
        // ==========================================
        "basic_docs_1" to listOf(
            theory(
                title = "📖 man: Manuales Oficiales del Sistema",
                concept = "Cada comando en Linux incluye una página de manual redactada por sus desarrolladores. Se abre con `man [comando]` y utiliza el paginador `less` internamente. Presiona `/` para buscar texto, `n` para la siguiente coincidencia y `q` para salir.",
                codeSnippet = "man ls",
                outputSnippet = "LS(1)                     User Commands                    LS(1)\n\nNAME\n       ls - list directory contents\n\nSYNOPSIS\n       ls [OPTION]... [FILE]...",
                proTip = "💡 Los manuales se dividen en 8 secciones: Sección 1 para comandos de usuario, 5 para formatos de archivos (ej. man 5 passwd) y 8 para comandos de administración de root."
            ),
            theory(
                title = "🎯 Navegación Eficiente en Páginas man",
                concept = "No leas un manual de 2000 líneas de arriba abajo. Usa atajos ninja:\n• `/palabra`: Busca hacia adelante.\n• `n`: Salta a la siguiente aparición.\n• `N`: Salta a la aparición anterior.\n• `q`: Sale inmediatamente a la terminal.",
                codeSnippet = "man chmod",
                outputSnippet = "CHMOD(1)                 User Commands                 CHMOD(1)\n/octal\n...Octal numbers may be used...",
                proTip = "💡 Si deseas ver la página man directamente en una sola línea o convertirla a texto plano sin códigos de escape, usa 'man comando | col -b'."
            )
        ),
        "basic_docs_2" to listOf(
            theory(
                title = "⚡ --help y -h: Guía Rápida de Opciones",
                concept = "Casi todos los comandos del proyecto GNU implementan la bandera `--help`. Imprime directamente en la terminal un resumen conciso de todas las opciones, argumentos y ejemplos de sintaxis sin entrar a ningún paginador.",
                codeSnippet = "grep --help | head -n 8",
                outputSnippet = "Usage: grep [OPTION]... PATTERNS [FILE]...\nSearch for PATTERNS in each FILE.\nExample: grep -i 'hello world' menu.h main.c\n\nPattern selection and interpretation:\n  -E, --extended-regexp     PATTERNS are extended regular expressions\n  -F, --fixed-strings       PATTERNS are strings\n  -e, --regexp=PATTERNS     use PATTERNS for matching\n  -f, --file=FILE           take PATTERNS from FILE",
                proTip = "💡 Si la salida de '--help' es muy larga y se desborda de tu ventana, conéctala con un pipe a less: 'comando --help | less'."
            ),
            theory(
                title = "🔍 -h vs --help: Diferencias en Distintas Utilidades",
                concept = "Mientras que `--help` es la forma larga universal de GNU, muchas utilidades modernas (como curl, docker, git) admiten `-h` como atajo breve. Sin embargo, en comandos clásicos como `ls`, `-h` significa 'human-readable' (mostrar tamaños en KB/MB).",
                codeSnippet = "curl -h",
                outputSnippet = "Usage: curl [options...] <url>\n -d, --data <data>          HTTP POST data\n -f, --fail                 Fail fast with no output on HTTP errors\n -h, --help <category>      Get help for commands",
                proTip = "💡 Ante la duda en utilidades clásicas de UNIX, usa siempre la bandera completa '--help' para evitar activar opciones inesperadas."
            )
        ),
        "basic_docs_3" to listOf(
            theory(
                title = "🔎 whatis y apropos: Localizar Herramientas",
                concept = "• `whatis [comando]`: Muestra la descripción de una línea del encabezado del manual.\n• `apropos [palabra]`: Busca comandos en la base de datos de manuales por su descripción cuando no recuerdas el nombre exacto.",
                codeSnippet = "whatis cp rm mkdir",
                outputSnippet = "cp (1)               - copy files and directories\nrm (1)               - remove files or directories\nmkdir (1)            - make directories",
                proTip = "💡 'apropos' es idéntico a ejecutar 'man -k'. Si instalaste software nuevo y apropos no lo encuentra, ejecuta 'sudo mandb' para actualizar el índice."
            ),
            theory(
                title = "💡 Descubrimiento de Comandos con apropos",
                concept = "¿Necesitas particionar un disco pero olvidaste con qué herramienta se hace? Ejecuta `apropos partition` o `apropos network` y obtendrás todas las herramientas relacionadas con su sección del manual.",
                codeSnippet = "apropos partition | head -n 4",
                outputSnippet = "fdisk (8)            - manipulate disk partition table\ngdisk (8)            - Interactive GUID partition table (GPT) manipulator\nparted (8)           - a partition manipulation program\nsfdisk (8)           - display or manipulate a disk partition table",
                proTip = "💡 Puedes combinar apropos con grep para afinar búsquedas extensas: 'apropos disk | grep -i format'."
            )
        ),
        "basic_docs_4" to listOf(
            theory(
                title = "🔬 type y which: ¿Qué es realmente tu comando?",
                concept = "En Linux un comando puede ser:\n1. Un binario ejecutable en disco (`/usr/bin/grep`).\n2. Un comando interno de la shell (**builtin** como `cd` o `echo`).\n3. Un **alias** personalizado (`ll`).\n`type` te dice exactamente cuál de ellos es, mientras que `which` localiza binarios en el \$PATH.",
                codeSnippet = "type cd; type ls; which grep",
                outputSnippet = "cd is a shell builtin\nls is aliased to `ls --color=auto'\n/usr/bin/grep",
                proTip = "💡 'cd' tiene que ser obligatoriamente un builtin de la shell porque un subproceso hijo externo no puede modificar el directorio de trabajo (\$PWD) de su proceso padre."
            ),
            theory(
                title = "📍 type -a: Todas las Caras de un Comando",
                concept = "Un mismo nombre de comando puede tener un alias, una función y un binario en `/usr/bin` al mismo tiempo. `type -a [comando]` muestra todas las definiciones en orden de precedencia.",
                codeSnippet = "type -a echo",
                outputSnippet = "echo is a shell builtin\necho is /usr/bin/echo\necho is /bin/echo",
                proTip = "💡 Para forzar la ejecución del binario en disco ignorando cualquier alias o builtin, antepone una barra invertida: '\\ls' o escribe su ruta absoluta '/bin/echo'."
            )
        ),
        "basic_docs_5" to listOf(
            theory(
                title = "🌐 info: Documentación Hipertexto de GNU",
                concept = "El proyecto GNU diseñó `info` como un sistema de documentación más rico y estructurado que `man`. Los manuales se organizan en árboles de **nodos** interconectados mediante enlaces hipertexto navegables con el teclado.",
                codeSnippet = "info coreutils",
                outputSnippet = "File: coreutils.info,  Node: Top,  Next: Common options,  Up: (dir)\n\n* Menu:\n* Introduction::          Caveats, overview, and authors.\n* Common options::        Common options.\n* Output of entire files:: cat, tac, nl, od...",
                proTip = "💡 Teclas clave en info: [Tab] salta al siguiente hiperenlace, [Enter] entra al enlace, [u] (Up) sube al nodo padre y [q] sale a la terminal."
            ),
            theory(
                title = "📚 El Directorio Principal de info (DIR)",
                concept = "Ejecutar `info` a secas abre el menú global `DIR`, un catálogo interactivo de todos los paquetes de software instalados con manuales GNU en tu máquina.",
                codeSnippet = "info --version | head -n 1",
                outputSnippet = "info (GNU texinfo) 7.1",
                proTip = "💡 Aunque las páginas 'man' son más comunes, utilidades complejas de GNU como 'sed', 'awk', 'gdb' y 'tar' tienen sus mejores explicaciones completas dentro de 'info'."
            )
        ),
        "basic_docs_6" to listOf(
            theory(
                title = "🚀 tldr: Cheatsheets Prácticos al Grano",
                concept = "¿Cansado de manuales de 15 páginas cuando solo quieres saber cómo descomprimir un archivo? `tldr` ('Too Long; Didn't Read') provee fichas creadas por la comunidad con los 5 ejemplos más habituales y directos.",
                codeSnippet = "tldr tar",
                outputSnippet = "tar\nArchiving utility. Often combined with a compression method.\n\n- [c]reate an archive and write it to a [f]ile:\n  tar cf target.tar path/to/file1 path/to/file2\n\n- e[x]tract an archive into the current directory:\n  tar xf source.tar\n\n- Create a g[z]ipped archive:\n  tar czf target.tar.gz path/to/folder",
                proTip = "💡 Se instala fácilmente con 'sudo apt install tldr'. La primera vez ejecuta 'tldr --update' para descargar la base de datos de comandos."
            ),
            theory(
                title = "🎯 Ejemplos Reales con tldr",
                concept = "Cada comando en `tldr` incluye los parámetros entre corchetes para que sepas qué sustituir al instante. Es la herramienta de consulta más rápida durante guardias y tareas de administración.",
                codeSnippet = "tldr curl",
                outputSnippet = "curl\nCommand-line tool for transferring data with URLs.\n\n- Download a file:\n  curl -O http://example.com/file\n\n- Send form data (POST request):\n  curl -d 'name=bob' http://example.com/form",
                proTip = "💡 Puedes consultar tldr de otras plataformas añadiendo la bandera correspondiente: 'tldr -p linux [comando]' o 'tldr -p osx [comando]'."
            )
        ),

        // ==========================================
        // UNIDAD 10: HARDWARE Y SISTEMA (basic_hardware)
        // ==========================================
        "basic_hardware_1" to listOf(
            theory(
                title = "🖥️ uname y hostnamectl: Identidad del Sistema",
                concept = "• `uname -a`: Imprime el nombre del SO, hostname, versión y compilación del kernel y la arquitectura del hardware (x86_64, aarch64).\n• `hostnamectl`: Herramienta moderna de systemd que detalla chasis, SO, versión del kernel y nombre del host.",
                codeSnippet = "uname -a; hostnamectl status",
                outputSnippet = "Linux server01 6.8.0-45-generic #45-Ubuntu SMP PREEMPT_DYNAMIC x86_64 GNU/Linux\n   Static hostname: server01\n         Icon name: computer-vm\n  Operating System: Ubuntu 24.04 LTS\n            Kernel: Linux 6.8.0-45-generic\n      Architecture: x86-64",
                proTip = "💡 Para cambiar el nombre del servidor de forma persistente: 'sudo hostnamectl set-hostname nuevo-nombre'. Esto actualiza automáticamente /etc/hostname y /etc/hosts."
            ),
            theory(
                title = "🏷️ Banderas Esenciales de uname",
                concept = "• `uname -r`: Imprime solo el release del kernel (ej. '6.8.0-45-generic'), vital para compilar módulos o verificar parches.\n• `uname -m`: Devuelve la arquitectura del procesador (x86_64 o arm64).\n• `uname -s`: Devuelve el nombre del kernel ('Linux').",
                codeSnippet = "uname -r; uname -m",
                outputSnippet = "6.8.0-45-generic\nx86_64",
                proTip = "💡 Al instalar drivers de tarjetas gráficas (NVIDIA) o cabeceras del kernel, siempre se busca el paquete que coincida con 'linux-headers-\$(uname -r)'."
            )
        ),
        "basic_hardware_2" to listOf(
            theory(
                title = "⚡ lscpu: Radiografía de la CPU",
                concept = "`lscpu` lee información de sysfs y `/proc/cpuinfo` para mostrar una ficha limpia con el modelo de procesador, núcleos físicos, sockets, hilos por núcleo (Hyper-Threading) y flags de virtualización de tu máquina.",
                codeSnippet = "lscpu | head -n 12",
                outputSnippet = "Architecture:             x86_64\n  CPU op-mode(s):         32-bit, 64-bit\n  Address sizes:          39 bits physical, 48 bits virtual\n  Byte Order:             Little Endian\nCPU(s):                   8\n  On-line CPU(s) list:    0-7\nVendor ID:                GenuineIntel\n  Model name:             11th Gen Intel(R) Core(TM) i7-1165G7 @ 2.80GHz\n    CPU family:           6\n    Model:                140\n    Thread(s) per core:   2\n    Core(s) per socket:   4",
                proTip = "💡 'Thread(s) per core: 2' significa que tienes Hyper-Threading activado: 4 núcleos físicos ofrecen 8 procesadores lógicos al sistema operativo."
            ),
            theory(
                title = "🛡️ Flags de Virtualización y Cachés L1/L2/L3",
                concept = "En la salida de `lscpu`, verifica la línea `Virtualization`: si muestra `VT-x` (Intel) o `AMD-V` (AMD), tu servidor puede correr máquinas virtuales en KVM o contenedores con aceleración por hardware.",
                codeSnippet = "lscpu | grep -E 'Virtualization|L3 cache'",
                outputSnippet = "Virtualization:           VT-x\nL3 cache:                 12 MiB (1 instance)",
                proTip = "💡 La caché L3 compartida entre todos los núcleos es el factor determinante para la velocidad de servidores de base de datos y procesamiento en paralelo."
            )
        ),
        "basic_hardware_3" to listOf(
            theory(
                title = "💾 lsblk: Discos, Particiones y Montajes",
                concept = "`lsblk` (list block devices) muestra de forma jerárquica en árbol todos los discos físicos, particiones, volúmenes LVM y unidades NVMe, indicando su tamaño y en qué carpeta del sistema de archivos están montados.",
                codeSnippet = "lsblk",
                outputSnippet = "NAME        MAJ:MIN RM   SIZE RO TYPE MOUNTPOINTS\nsda           8:0    0 465.8G  0 disk \n├─sda1        8:1    0   512M  0 part /boot/efi\n├─sda2        8:2    0     4G  0 part [SWAP]\n└─sda3        8:3    0 461.3G  0 part /\nnvme0n1     259:0    0 953.9G  0 disk \n└─nvme0n1p1 259:1    0 953.9G  0 part /data",
                proTip = "💡 Convenciones de nombres: 'sdX' son discos SATA/SCSI tradicionales; 'nvmeXnYpZ' son discos ultra rápidos de estado sólido NVMe."
            ),
            theory(
                title = "🏷️ lsblk -f: UUIDs y Sistemas de Archivos",
                concept = "Añadir la bandera `-f` (filesystem) muestra el tipo de formato (ext4, xfs, btrfs, vfat) y el código **UUID** de cada partición. El UUID es un identificador único indispensable para configurar `/etc/fstab` de forma segura.",
                codeSnippet = "lsblk -f",
                outputSnippet = "NAME   FSTYPE FSVER LABEL UUID                                 FSAVAIL FSUSE% MOUNTPOINTS\nsda                                                                           \n├─sda1 vfat   FAT32       6A2F-1B3D                               505M     1% /boot/efi\n└─sda3 ext4   1.0         d9e2a8c1-4b12-4e92-9102-fa823d02b812  210.4G    50% /",
                proTip = "💡 Montar particiones por UUID en /etc/fstab evita que el sistema falle si cambias el orden de los cables SATA de tus discos duros."
            )
        ),
        "basic_hardware_4" to listOf(
            theory(
                title = "📑 lshw: Inventario Exhaustivo de Componentes",
                concept = "`lshw` (list hardware) extrae información profunda de las tablas DMI de la BIOS, sysfs y el kernel para generar un inventario técnico completo del hardware: placa madre, memoria RAM, controladoras y adaptadores.",
                codeSnippet = "sudo lshw -short",
                outputSnippet = "H/W path        Device     Class          Description\n=====================================================\n                           system         ProLiant DL380 Gen10\n/0                         bus            System Board\n/0/0                       memory         64GiB System Memory\n/0/1                       processor      Intel(R) Xeon(R) Silver 4210R CPU\n/0/100/1.1/0    sda        disk           1TB HP LOGICAL VOLUME\n/0/100/1c/0     eth0       network        NetXtreme BCM5719 Gigabit Ethernet",
                proTip = "💡 Ejecutar siempre con 'sudo': sin privilegios de root, lshw advierte que los números de serie y detalles profundos están censurados por seguridad."
            ),
            theory(
                title = "🔍 Filtrar Clases de Hardware con lshw -C",
                concept = "No imprimas las 800 líneas de lshw. Usa `-C [clase]` para filtrar exactamente lo que necesitas consultar: `memory`, `network`, `display` o `disk`.",
                codeSnippet = "sudo lshw -C network",
                outputSnippet = "  *-network\n       description: Ethernet interface\n       product: RTL8111/8168/8411 PCI Express Gigabit Ethernet Controller\n       vendor: Realtek Semiconductor Co., Ltd.\n       logical name: eth0\n       serial: 00:e0:4c:68:01:23\n       size: 1Gbit/s\n       capabilities: ethernet physical tp mii 10bt 100bt 1000bt-fd",
                proTip = "💡 Puedes exportar todo el hardware de un servidor a un informe web limpio para auditorías con: 'sudo lshw -html > server_inventory.html'."
            )
        ),
        "basic_hardware_5" to listOf(
            theory(
                title = "🔌 lspci y lsusb: Buses Internos y Periféricos",
                concept = "• `lspci`: Lista todos los dispositivos conectados a los buses PCI y PCI Express (tarjetas gráficas, controladoras RAID, interfaces Ethernet, módulos Wi-Fi).\n• `lsusb`: Muestra concentradores y periféricos conectados a puertos USB (teclados, discos externos, llaves criptográficas).",
                codeSnippet = "lspci | head -n 4; lsusb",
                outputSnippet = "00:00.0 Host bridge: Intel Corporation 11th Gen Core Processor Host Bridge\n00:02.0 VGA compatible controller: Intel Corporation Iris Xe Graphics\n00:14.0 USB controller: Intel Corporation Tiger Lake-LP USB 3.1 xHCI Controller\n00:1f.6 Ethernet: Intel Corporation Ethernet Connection I219-V\nBus 001 Device 002: ID 046d:c52b Logitech, Inc. Unifying Receiver\nBus 001 Device 001: ID 1d6b:0002 Linux Foundation 2.0 root hub",
                proTip = "💡 El identificador 'ID 046d:c52b' en lsusb indica el Vendor ID (046d = Logitech) y el Product ID (c52b). Con estos dos códigos puedes buscar drivers para cualquier dispositivo."
            ),
            theory(
                title = "🚗 lspci -k: Ver los Drivers del Kernel en Uso",
                concept = "La bandera `-k` en `lspci` es crucial para diagnosticar tarjetas de red o gráficas: indica exactamente qué módulo o driver del kernel está controlando el dispositivo ('Kernel driver in use').",
                codeSnippet = "lspci -k | grep -A 3 -i vga",
                outputSnippet = "01:00.0 VGA compatible controller: NVIDIA Corporation GA106 [GeForce RTX 3060]\n\tSubsystem: Micro-Star International Co., Ltd. [MSI] Device 3971\n\tKernel driver in use: nvidia\n\tKernel modules: nvidiafb, nouveau, nvidia",
                proTip = "💡 Si 'Kernel driver in use' no aparece, significa que el hardware no está funcionando porque falta instalar su driver propietario o firmware en Linux."
            )
        ),
        "basic_hardware_6" to listOf(
            theory(
                title = "⏱️ uptime y Load Average: Estabilidad y Carga",
                concept = "`uptime` muestra la hora actual, cuánto tiempo lleva encendido el equipo sin reiniciar, cantidad de usuarios con sesión activa y los tres valores de **Load Average** correspondientes a los últimos 1, 5 y 15 minutos.",
                codeSnippet = "uptime",
                outputSnippet = " 14:32:10 up 45 days,  3:18,  2 users,  load average: 0.15, 0.28, 0.42",
                proTip = "💡 Usa 'uptime -p' (pretty) para una salida amigable: 'up 6 weeks, 3 days, 3 hours'."
            ),
            theory(
                title = "📊 ¿Qué Significa Realmente el Load Average?",
                concept = "El Load Average mide la cantidad promedio de procesos que están usando la CPU o esperando en la cola listos para ejecutarse.\n• En una CPU de **4 núcleos**, una carga de **4.00** significa 100% de utilización ideal.\n• Si la carga supera el número de núcleos (ej. 12.00 en 4 núcleos), hay congestión y procesos en espera.",
                codeSnippet = "lscpu | grep 'CPU(s):'; uptime",
                outputSnippet = "CPU(s):                   4\n 18:00:01 up 12 days, load average: 1.20, 1.05, 0.95",
                proTip = "💡 Si el valor a 1 min es mucho más alto que el de 15 min (ej. 8.5 vs 1.2), tienes un pico repentino de tráfico o un proceso descontrolado."
            )
        ),
        "basic_hardware_7" to listOf(
            theory(
                title = "👥 who, w y last: Auditoría de Sesiones",
                concept = "• `who`: Lista qué usuarios tienen sesión iniciada y en qué terminal (pts/tty).\n• `w`: Muestra usuarios conectados, su IP de origen y **qué comando están ejecutando** en este instante.\n• `last`: Consulta el historial de conexiones y reinicios leyendo `/var/log/wtmp`.",
                codeSnippet = "w",
                outputSnippet = " 15:10:02 up 10 days,  2 users,  load average: 0.04, 0.08, 0.05\nUSER     TTY      FROM             LOGIN@   IDLE   JCPU   PCPU WHAT\nadmin    pts/0    192.168.1.50     14:02    1.00s  0.05s  0.01s w\ndevops   pts/1    10.0.0.12        11:30    2:40m  0.12s  0.12s nano /etc/nginx/nginx.conf",
                proTip = "💡 'pts' (pseudo-terminal) representa conexiones remotas por SSH o terminales gráficas; 'tty1' representa la consola física del servidor."
            ),
            theory(
                title = "🔄 last reboot: ¿Cuándo se reinició el servidor?",
                concept = "Para verificar si hubo un corte de energía o un reinicio no autorizado, ejecuta `last reboot`. Te dará la fecha, hora exacta y duración de cada sesión del kernel.",
                codeSnippet = "last reboot | head -n 3",
                outputSnippet = "reboot   system boot  6.8.0-45-generic Mon Nov  2 08:30   still running\nreboot   system boot  6.8.0-45-generic Sun Oct 18 19:12 - 08:29 (14+13:17)\nreboot   system boot  6.8.0-40-generic Mon Sep 28 09:00 - 19:10 (20+10:10)",
                proTip = "💡 Si sospechas de intrusiones, 'last -i' muestra las direcciones IP de todas las conexiones exitosas pasadas."
            )
        ),
        "basic_hardware_8" to listOf(
            theory(
                title = "🧠 /proc: La Ventana Virtual al Kernel",
                concept = "El directorio `/proc` no ocupa ni un solo byte en tu disco duro: es un pseudo-sistema de archivos generado en memoria RAM por el kernel de Linux. Permite consultar el estado interno del hardware y del sistema mediante simples comandos `cat`.",
                codeSnippet = "cat /proc/version; cat /proc/uptime",
                outputSnippet = "Linux version 6.8.0-45-generic (buildd@lcy02-amd64-070) (gcc version 13.2.0) #45-Ubuntu SMP\n3892841.52 15482910.12",
                proTip = "💡 En /proc/uptime, el primer número indica los segundos totales que el servidor lleva encendido y el segundo el tiempo que los núcleos pasaron en reposo (idle)."
            ),
            theory(
                title = "📊 /proc/meminfo y /proc/cpuinfo",
                concept = "Herramientas como `free`, `top` y `lscpu` extraen sus datos leyendo estos archivos de `/proc`. Por ejemplo, `MemAvailable` en `/proc/meminfo` es la métrica más fidedigna de memoria realmente utilizable sin entrar en swap.",
                codeSnippet = "grep MemAvailable /proc/meminfo",
                outputSnippet = "MemAvailable:    5428932 kB",
                proTip = "💡 Cada proceso activo tiene su propia carpeta en /proc según su PID. Por ejemplo, 'cat /proc/1/cmdline' muestra cómo arrancó el proceso maestro systemd."
            )
        ),

        // ==========================================
        // UNIDAD 11: VARIABLES Y ENTORNO (basic_shell_env)
        // ==========================================
        "basic_env_1" to listOf(
            theory(
                title = "⚙️ Variables de Sesión: \$USER, \$HOME y \$PWD",
                concept = "La shell utiliza variables para recordar tu contexto de trabajo. Para leer el contenido de una variable se antepone el símbolo `\$`:\n• `\$USER`: Tu nombre de usuario.\n• `\$HOME`: La ruta de tu carpeta personal.\n• `\$PWD`: El directorio de trabajo actual.\n• `\$SHELL`: El intérprete asignado a tu cuenta.",
                codeSnippet = "echo \"Hola \$USER, estás en \$PWD y tu home es \$HOME\"",
                outputSnippet = "Hola tux, estás en /var/log y tu home es /home/tux",
                proTip = "💡 Para crear variables locales no dejes espacios alrededor del igual: 'MI_VAR=123' funciona, pero 'MI_VAR = 123' arroja error de comando no encontrado."
            ),
            theory(
                title = "🔒 Comillas Dobles vs Comillas Simples",
                concept = "• **Comillas dobles `\"`**: Permiten la expansión de variables (evalúan el contenido de `\$VAR`).\n• **Comillas simples `'`**: Tratan todo como texto literal estricto protegiendo los signos `\$`, espacios y caracteres especiales.",
                codeSnippet = "echo \"Con dobles: \$USER\"; echo 'Con simples: \$USER'",
                outputSnippet = "Con dobles: tux\nCon simples: \$USER",
                proTip = "💡 Cuando pases contraseñas o patrones de expresiones regulares con signos `\$`, enciérralos siempre entre comillas simples para evitar que Bash intente interpretarlos."
            )
        ),
        "basic_env_2" to listOf(
            theory(
                title = "🗺️ La Variable \$PATH y Resolución de Binarios",
                concept = "¿Cómo sabe la terminal dónde está el comando `ls` cuando lo tecleas? Consulta la variable `\$PATH`, que contiene una lista de directorios separados por dos puntos (`:`). La shell busca en ellos en estricto orden de izquierda a derecha y ejecuta la primera coincidencia.",
                codeSnippet = "echo \$PATH",
                outputSnippet = "/usr/local/sbin:/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin",
                proTip = "💡 Por motivos de seguridad, la carpeta actual '.' NO está en el \$PATH en Linux. Por eso para ejecutar un script local se escribe obligatoriamente './script.sh'."
            ),
            theory(
                title = "➕ Agregar Carpetas al \$PATH con Seguridad",
                concept = "Para que tus propios scripts se puedan ejecutar desde cualquier lugar como si fueran comandos nativos, agrega tu carpeta al `\$PATH` concatenando el valor existente:",
                codeSnippet = "export PATH=\$PATH:/home/usuario/scripts; which miscript",
                outputSnippet = "/home/usuario/scripts/miscript",
                proTip = "💡 ¡Regla de oro! Pon siempre '\$PATH:' al principio o al final al exportar. Si escribes 'export PATH=/otra/carpeta', sobrescribirás la variable y comandos vitales como ls o cat dejarán de funcionar en esa sesión."
            )
        ),
        "basic_env_3" to listOf(
            theory(
                title = "📤 export: Pasar Variables a Procesos Hijos",
                concept = "Cuando defines una variable en la shell (`APP=prod`), es **local** y privada de esa ventana. Si ejecutas un script de Bash o una app de Node.js/Python, no podrán verla a menos que uses `export`. `export` promueve la variable a **Variable de Entorno** heredable por todos los procesos hijos.",
                codeSnippet = "APP=test; export PORT=8080; bash -c 'echo \"APP: \$APP, PORT: \$PORT\"'",
                outputSnippet = "APP: , PORT: 8080",
                proTip = "💡 'APP' no fue vista por el subproceso hijo porque era local, mientras que 'PORT' sí se transmitió exitosamente gracias a 'export'."
            ),
            theory(
                title = "🏷️ Buenas Prácticas al Nombrar Variables",
                concept = "Por convención internacional en Linux:\n• Las variables de entorno exportadas se escriben en **MAYÚSCULAS_CON_GUION_BAJO** (ej. `DATABASE_URL`, `JAVA_HOME`).\n• Las variables internas de tus scripts se escriben en minúsculas (`contador=0`).",
                codeSnippet = "export DB_HOST=\"127.0.0.1\"; export DB_PORT=5432",
                outputSnippet = "",
                proTip = "💡 Para borrar una variable exportada de la memoria de tu shell actual, utiliza el comando 'unset NOMBRE_VAR'."
            )
        ),
        "basic_env_4" to listOf(
            theory(
                title = "📋 env y printenv: Radiografía del Entorno",
                concept = "• `printenv`: Imprime todas las variables exportadas activas en la sesión actual.\n• `printenv [VARIABLE]`: Muestra directamente el valor de esa variable sin necesidad de usar `echo \$`.\n• `env`: Ejecuta comandos en entornos modificados o aislados.",
                codeSnippet = "printenv USER; printenv SHELL",
                outputSnippet = "tux\n/bin/bash",
                proTip = "💡 'printenv' es ideal en scripts para comprobar si una variable existe: si la variable no está definida, printenv finaliza con código de error 1."
            ),
            theory(
                title = "🧼 env -i: Ejecución en Entorno Aislado",
                concept = "La bandera `-i` (ignore-environment) de `env` permite ejecutar un comando en un entorno completamente limpio y vacío, sin heredar ninguna variable de tu sesión. Se utiliza en pruebas de CI/CD para garantizar que los scripts no dependan de configuraciones locales de tu máquina.",
                codeSnippet = "env -i bash -c 'printenv'",
                outputSnippet = "PWD=/home/usuario\nSHLVL=1\n_=/usr/bin/printenv",
                proTip = "💡 Nota cómo desaparecieron \$USER, \$PATH y demás variables heredadas, asegurando máxima reproducibilidad."
            )
        ),
        "basic_env_5" to listOf(
            theory(
                title = "⚡ alias y unalias: Tus Propios Atajos",
                concept = "El comando `alias` te permite inventar atajos cortos para comandos largos o complejos que tecleas a diario. Para ver todos los alias activos, ejecuta `alias` a secas. Para quitar un alias, usa `unalias [nombre]`.",
                codeSnippet = "alias c='clear'; alias ll='ls -la --color=auto'",
                outputSnippet = "",
                proTip = "💡 Escribir 'alias' sin argumentos muestra la lista de todos los atajos configurados en tu terminal actual."
            ),
            theory(
                title = "🛡️ Alias de Protección para Evitar Catástrofes",
                concept = "Una de las prácticas más recomendadas en sysadmin es crear alias protectores que soliciten confirmación interactiva antes de sobrescribir o borrar archivos:",
                codeSnippet = "alias rm='rm -i'; alias cp='cp -i'; alias mv='mv -i'",
                outputSnippet = "",
                proTip = "💡 Si alguna vez necesitas ejecutar el binario real saltándote el alias sin pedir confirmación, antepone una barra invertida: '\\rm archivo.txt'."
            )
        ),
        "basic_env_6" to listOf(
            theory(
                title = "🏠 ~/.bashrc y source: Persistencia Total",
                concept = "Los alias y variables creados en la consola mueren al cerrar la terminal. Para hacerlos permanentes, debes agregarlos al final de tu archivo oculto `~/.bashrc`, que se ejecuta automáticamente cada vez que abres una nueva sesión interactiva de Bash.",
                codeSnippet = "tail -n 4 ~/.bashrc",
                outputSnippet = "# Mis configuraciones personalizadas\nalias c='clear'\nalias ll='ls -la'\nexport PATH=\$PATH:/opt/mis-herramientas",
                proTip = "💡 Los archivos que inician con punto como '.bashrc' son archivos ocultos (dotfiles). Puedes verlos con 'ls -a ~'."
            ),
            theory(
                title = "🔄 source ~/.bashrc: Recargar sin Reiniciar",
                concept = "Tras editar `~/.bashrc`, no necesitas cerrar tu terminal ni reiniciar tu equipo. Usa `source ~/.bashrc` (o su sinónimo estándar POSIX `. ~/.bashrc`) para recargar y aplicar todas las nuevas configuraciones en tu ventana actual al instante.",
                codeSnippet = "source ~/.bashrc",
                outputSnippet = "",
                proTip = "💡 El comando punto '.' seguido de un espacio y la ruta del archivo es idéntico al comando 'source'."
            )
        ),

        // ==========================================
        // UNIDAD 12: EDITOR DE TERMINAL - NANO (basic_nano)
        // ==========================================
        "basic_nano_1" to listOf(
            theory(
                title = "📝 Nano: El Editor Accesible de Terminal",
                concept = "GNU Nano es el editor de texto predeterminado en la mayoría de distros Linux. Es ideal para modificar archivos de configuración o escribir notas rápidamente sin la curva de aprendizaje de Vim.",
                codeSnippet = "nano notas.txt",
                outputSnippet = "  GNU nano 7.2                        notas.txt                                 \n\nEste es un archivo creado en la terminal con Nano.\n\n\n^G Help        ^O WriteOut    ^W Where Is    ^K Cut         ^T Execute     ^C Location\n^X Exit        ^R Read File   ^\\ Replace     ^U Paste       ^J Justify     ^_ Go To Line",
                proTip = "💡 El símbolo '^' en la barra inferior representa la tecla [Control] (Ctrl). Por ejemplo, '^X' significa presionar y mantener Ctrl y luego pulsar X."
            ),
            theory(
                title = "🛠️ Abrir y Editar Archivos del Sistema",
                concept = "Si necesitas modificar un archivo protegido del sistema (como `/etc/hosts` o `/etc/ssh/sshd_config`), debes anteponer `sudo`. De lo contrario, Nano abrirá el archivo en modo de solo lectura y no te permitirá guardar los cambios.",
                codeSnippet = "sudo nano /etc/hosts",
                outputSnippet = "",
                proTip = "💡 Si abres Nano sin especificar un nombre de archivo, abrirá un documento vacío y te pedirá el nombre cuando decidas guardar."
            )
        ),
        "basic_nano_2" to listOf(
            theory(
                title = "💾 Ctrl+O y Ctrl+X: Guardar y Salir sin Pérdidas",
                concept = "• **Ctrl+O (WriteOut)**: Guarda los cambios en el disco. Nano te mostrará el nombre del archivo abajo; presiona [Enter] para confirmar la escritura.\n• **Ctrl+X (Exit)**: Cierra Nano y regresa a la shell. Si hay cambios pendientes, te preguntará si deseas guardarlos.",
                codeSnippet = "# Dentro de nano:\n# Presionas Ctrl+O\nFile Name to Write: notas.txt [Presionas Enter]\n# Presionas Ctrl+X para salir",
                outputSnippet = "",
                proTip = "💡 Si modificaste un archivo sin querer y quieres salir sin guardar absolutamente nada, pulsa Ctrl+X y luego responde con la letra 'N' (No)."
            ),
            theory(
                title = "⚠️ El Asterisco de Archivo Modificado",
                concept = "Presta atención a la barra superior de Nano: si aparece un asterisco `*` junto al nombre del archivo (ej. `*notas.txt`), significa que tienes modificaciones en memoria pendientes de guardar en el disco.",
                codeSnippet = "  GNU nano 7.2                       *notas.txt                                 ",
                outputSnippet = "",
                proTip = "💡 En versiones modernas de Nano también puedes usar el clásico atajo Ctrl+S para guardar directamente sin confirmar el nombre."
            )
        ),
        "basic_nano_3" to listOf(
            theory(
                title = "🔍 Ctrl+W y Ctrl+\\: Búsqueda y Reemplazo",
                concept = "• **Ctrl+W (Where Is)**: Abre el diálogo de búsqueda para localizar cualquier palabra o frase en el documento. Presiona [Enter] para ir a la primera coincidencia y luego [Alt+W] para saltar a la siguiente.\n• **Ctrl+\\ (Replace)**: Busca una palabra y la reemplaza por otra de forma interactiva o global.",
                codeSnippet = "# Presionas Ctrl+W\nSearch: database_port [Enter]",
                outputSnippet = "",
                proTip = "💡 Para buscar hacia atrás (hacia arriba del documento), pulsa Alt+B dentro del diálogo de búsqueda de Ctrl+W."
            ),
            theory(
                title = "🔄 Reemplazo Masivo de Texto con Ctrl+\\",
                concept = "Al pulsar `Ctrl+\\`, Nano te pide primero el término a buscar y luego el término de reemplazo. Luego pregunta confirmación para cada caso: pulsa `Y` para cambiar esa ocurrencia o `A` (All) para cambiar todas de golpe en un segundo.",
                codeSnippet = "# Presionas Ctrl+\\\nSearch (to replace): http://localhost\nReplace with: https://miempresa.com\nReplace this instance? (Y)es, (N)o, (A)ll, (^C)ancel",
                outputSnippet = "",
                proTip = "💡 Presionar Ctrl+C en cualquier momento dentro de los diálogos de Nano actúa como botón 'Cancelar' seguro."
            )
        ),
        "basic_nano_4" to listOf(
            theory(
                title = "✂️ Ctrl+K y Ctrl+U: El Portapapeles de Nano",
                concept = "• **Ctrl+K (Cut)**: Corta la línea entera donde está el cursor y la guarda en el cutbuffer interno de Nano.\n• **Ctrl+U (Uncut / Paste)**: Pega el contenido cortado en la posición actual del cursor tantas veces como desees.",
                codeSnippet = "# Cursor en la línea que deseas mover:\n# 1. Pulsas Ctrl+K (desaparece de la pantalla)\n# 2. Mueves el cursor a la nueva posición\n# 3. Pulsas Ctrl+U (aparece insertada)",
                outputSnippet = "",
                proTip = "💡 Si presionas Ctrl+K tres veces consecutivas, cortarás tres líneas seguidas y al presionar Ctrl+U se pegarán las tres juntas en bloque."
            ),
            theory(
                title = "📐 Selección de Bloques con Alt+A",
                concept = "¿Deseas cortar solo dos palabras o un párrafo en lugar de líneas enteras? Sitúa el cursor al inicio, pulsa `Alt+A` (o `Ctrl+6`) para activar 'Mark Set', mueve las flechas para resaltar el texto y pulsa `Ctrl+K` para cortar.",
                codeSnippet = "# Alt+A (activa marca) -> Flechas (resalta) -> Ctrl+K (corta)",
                outputSnippet = "",
                proTip = "💡 Para copiar un bloque sin borrarlo de su sitio original, resáltalo y presiona Alt+6 (Copy) en lugar de Ctrl+K."
            )
        ),
        "basic_nano_5" to listOf(
            theory(
                title = "🚀 Ctrl+_ : Saltar a Líneas Específicas",
                concept = "Cuando un compilador o log te indica `Error en la línea 148 de server.conf`, no bajes con la flecha una por una. Presiona `Ctrl+_` (o `Alt+G`), escribe `148` y pulsa [Enter] para situarte exactamente en ella en un milisegundo.",
                codeSnippet = "# Presionas Ctrl+_ (Ctrl + Shift + -)\nEnter line number, column number: 148 [Enter]",
                outputSnippet = "",
                proTip = "💡 Para ver en todo momento en qué línea y columna te encuentras, presiona Ctrl+C: la barra inferior te mostrará la posición exacta."
            ),
            theory(
                title = "⚡ Desplazamiento Veloz por el Documento",
                concept = "• `Alt+\\`: Salta al inicio absoluto del documento.\n• `Alt+/`: Salta al final absoluto del documento.\n• `Ctrl+V` / `Ctrl+Y`: Avanza y retrocede una página completa.\n• `Ctrl+A` / `Ctrl+E`: Va al inicio y final de la línea actual.",
                codeSnippet = "",
                outputSnippet = "",
                proTip = "💡 Estos atajos Ctrl+A (inicio) y Ctrl+E (final) son exactamente los mismos que se usan en la terminal Bash de Linux."
            )
        ),
        "basic_nano_6" to listOf(
            theory(
                title = "🔢 Banderas Útiles: Números de Línea y Backups",
                concept = "• `nano -l [archivo]`: Abre Nano mostrando los números de línea fijos en el margen izquierdo.\n• `nano -B [archivo]`: Crea automáticamente una copia de seguridad terminada en `~` (ej. `archivo.txt~`) antes de guardar cambios.",
                codeSnippet = "nano -l deploy.sh",
                outputSnippet = "  1 #!/bin/bash\n  2 echo \"Iniciando despliegue en producción...\"\n  3 docker compose pull\n  4 docker compose up -d",
                proTip = "💡 Para no tener que escribir '-l' cada vez, añade 'set linenumbers' en tu archivo ~/.nanorc y Nano siempre mostrará números de línea."
            ),
            theory(
                title = "⚙️ ~/.nanorc: Configuración Maestra de Nano",
                concept = "Crea el archivo `~/.nanorc` para personalizar tu editor permanentemente:\n• `set linenumbers`: Muestra números de línea.\n• `set tabstospaces`: Convierte tabs a espacios.\n• `set tabsize 4`: Sangría de 4 espacios.\n• `set autoindent`: Sangría automática en nuevas líneas.",
                codeSnippet = "cat << 'EOF' >> ~/.nanorc\nset linenumbers\nset tabstospaces\nset tabsize 4\nset autoindent\nEOF",
                outputSnippet = "",
                proTip = "💡 Nano incluye resaltado de sintaxis para decenas de lenguajes (C, Python, Bash, HTML) en /usr/share/nano/."
            )
        ),

        // ==========================================
        // UNIDAD 13: REDIRECCIONES Y FLUJOS I/O (basic_io)
        // ==========================================
        "basic_io_1" to listOf(
            theory(
                title = "🔀 Los 3 Descriptores Estándar: 0, 1 y 2",
                concept = "Todo proceso en Linux abre automáticamente tres canales de comunicación asignados por el kernel:\n• **0 (stdin)**: Entrada estándar (recibe datos del teclado o archivos).\n• **1 (stdout)**: Salida estándar (emite los resultados regulares).\n• **2 (stderr)**: Salida de error (emite mensajes de fallo y advertencias).",
                codeSnippet = "ls -l /dev/fd",
                outputSnippet = "lrwx------ 1 tux tux 64 Nov 16 19:00 0 -> /dev/pts/0\nlrwx------ 1 tux tux 64 Nov 16 19:00 1 -> /dev/pts/0\nlrwx------ 1 tux tux 64 Nov 16 19:00 2 -> /dev/pts/0",
                proTip = "💡 Separar datos válidos (1) de mensajes de error (2) permite guardar resultados limpios en archivos sin contaminarlos con avisos del sistema."
            ),
            theory(
                title = "🎯 ¿Por qué es Vital Separar stdout de stderr?",
                concept = "Si ejecutas un comando de búsqueda sobre 10,000 archivos donde 500 dan 'Permission denied', la separación de flujos te permite enviar los 500 errores a la basura y quedarte solo con los resultados que sí pudiste leer.",
                codeSnippet = "echo \"Esto es un dato regular (canal 1)\"",
                outputSnippet = "Esto es un dato regular (canal 1)",
                proTip = "💡 Cuando estás en la terminal interactiva, tanto el canal 1 como el 2 se imprimen en tu pantalla a menos que los redirijas con '>' o '2>'."
            )
        ),
        "basic_io_2" to listOf(
            theory(
                title = "📄 Redirección con >: Sobrescribir Archivos",
                concept = "El operador `>` toma la salida estándar (canal 1) de un comando y la guarda en un archivo de texto en lugar de mostrarla en pantalla. **¡Cuidado!** Si el archivo ya existía, se trunca a 0 bytes y se sobrescribe por completo.",
                codeSnippet = "ls -l /etc > inventario_etc.txt; head -n 3 inventario_etc.txt",
                outputSnippet = "total 924\ndrwxr-xr-x  3 root root  4096 Nov 10 12:00 acpi\n-rw-r--r--  1 root root  3028 Oct 15 08:30 adduser.conf",
                proTip = "💡 Puedes vaciar cualquier archivo existente a 0 bytes al instante sin usar rm ejecutando simplemente: '> archivo_grande.log'."
            ),
            theory(
                title = "🛡️ set -o noclobber: Protección contra Sobrescrituras",
                concept = "Para evitar que un descuido con `>` destruya un archivo importante, activa en Bash `set -o noclobber`. La shell emitirá un error si intentas redirigir sobre un archivo que ya existe a menos que uses `>|` deliberadamente.",
                codeSnippet = "set -o noclobber; echo \"nuevo\" > existente.txt",
                outputSnippet = "bash: existente.txt: cannot overwrite existing file",
                proTip = "💡 Para sobrescribir deliberadamente cuando noclobber está activo, usa la sintaxis forzada '>| archivo.txt'."
            )
        ),
        "basic_io_3" to listOf(
            theory(
                title = "📝 Redirección con >>: Modo Append (Añadir)",
                concept = "A diferencia de `>`, el operador `>>` agrega la salida **al final del archivo** sin borrar lo que ya existía. Si el archivo no existe, lo crea automáticamente. Es el operador estándar para bitácoras, registros de auditoría y scripts de cron.",
                codeSnippet = "echo \"Inicio de backup: \$(date)\" >> backup.log\necho \"Backup completado: \$(date)\" >> backup.log\ncat backup.log",
                outputSnippet = "Inicio de backup: Mon Nov 16 19:10:00 CST 2026\nBackup completado: Mon Nov 16 19:10:45 CST 2026",
                proTip = "💡 Usa siempre '>>' en scripts de mantenimiento para conservar el historial cronológico de eventos pasados."
            ),
            theory(
                title = "📋 Acumulación de Errores con 2>>",
                concept = "También puedes aplicar el modo append exclusivamente al canal de errores anteponiendo el descriptor 2: `comando 2>> errores.log`. Así mantendrás un archivo permanente con todas las incidencias históricas.",
                codeSnippet = "ping -c 1 10.255.255.1 2>> ping_fallos.log",
                outputSnippet = "",
                proTip = "💡 '>>' preserva los permisos y el dueño original del archivo al anexar nueva información."
            )
        ),
        "basic_io_4" to listOf(
            theory(
                title = "📥 Redirección con <: Entrada Estándar desde Archivo",
                concept = "El operador `<` canaliza el contenido de un archivo hacia la entrada estándar (stdin, canal 0) de un comando, como si hubieras escrito todo su texto directamente en el teclado.",
                codeSnippet = "wc -l < /etc/passwd",
                outputSnippet = "38",
                proTip = "💡 Compara: 'wc -l /etc/passwd' imprime '38 /etc/passwd'. Pero al usar '<', el comando solo recibe datos puros e imprime '38' sin el nombre del archivo, ideal para asignar a variables en scripts."
            ),
            theory(
                title = "📄 Here-Documents (<<EOF) y Here-Strings (<<<)",
                concept = "• **Heredoc (`<<EOF`)**: Permite escribir bloques de texto de múltiples líneas dentro de un script hasta encontrar la palabra de cierre.\n• **Here-String (`<<<`)**: Pasa una cadena corta de texto directa como entrada estándar sin usar echo.",
                codeSnippet = "bc <<< \"10 * 5 + 2\"",
                outputSnippet = "52",
                proTip = "💡 'bc <<< \"operacion\"' calcula operaciones matemáticas complejas en Bash en una sola línea sin pipes."
            )
        ),
        "basic_io_5" to listOf(
            theory(
                title = "🕳️ 2> y /dev/null: Aislamiento de Errores",
                concept = "Para silenciar advertencias y errores, redirige el canal 2 hacia `/dev/null`. `/dev/null` es un dispositivo especial del kernel que destruye todo lo que recibe sin ocupar espacio en disco.",
                codeSnippet = "find / -name \"*.conf\" 2> /dev/null | head -n 4",
                outputSnippet = "/etc/resolv.conf\n/etc/sysctl.conf\n/etc/adduser.conf\n/etc/deluser.conf",
                proTip = "💡 Sin '2> /dev/null', la pantalla se inundaría con cientos de líneas 'Permission denied' de carpetas protegidas."
            ),
            theory(
                title = "🔇 Silenciamiento Total con &> /dev/null",
                concept = "Si ejecutas un script en segundo plano o una tarea programada y quieres suprimir absolutamente toda salida (tanto datos como fallos), redirige ambos canales a la vez:",
                codeSnippet = "./actualizar_indices.sh &> /dev/null",
                outputSnippet = "",
                proTip = "💡 En shells clásicas que no soportan '&>', la fórmula universal estándar equivalente es '> /dev/null 2>&1'."
            )
        ),
        "basic_io_6" to listOf(
            theory(
                title = "🔗 El Pipe | : El Superpoder de UNIX",
                concept = "El operador pipe `|` (barra vertical) conecta la salida estándar de un comando directamente a la entrada estándar del siguiente en tiempo real. No crea archivos en disco: los datos viajan directamente en la memoria RAM gestionados por el kernel.",
                codeSnippet = "cat /etc/passwd | cut -d: -f1 | sort | head -n 5",
                outputSnippet = "admin\nbackup\nbin\ndaemon\ngames",
                proTip = "💡 Filosofía UNIX: 'Escribe programas que hagan una sola cosa y la hagan bien. Escribe programas que trabajen juntos'."
            ),
            theory(
                title = "🔀 Redirección Combinada &> y 2>&1",
                concept = "Para guardar datos y errores juntos en el mismo archivo de log, usa `&> archivo.log` (sintaxis Bash) o `> archivo.log 2>&1` (sintaxis POSIX). Ambas garantizan que la cronología de eventos quede registrada fielmente.",
                codeSnippet = "make build &> build.log; echo \"Salida guardada en build.log\"",
                outputSnippet = "Salida guardada en build.log",
                proTip = "💡 Al conectar con pipe '|', solo viaja stdout; si quieres canalizar también los errores a través del pipe, usa '|&' (ej. 'comando |& grep error')."
            )
        ),

        // ==========================================
        // UNIDAD 14: FILTROS Y BÚSQUEDA (basic_filters)
        // ==========================================
        "basic_filters_1" to listOf(
            theory(
                title = "🔍 grep: Búsqueda de Texto en Archivos",
                concept = "`grep` (Global Regular Expression Print) busca palabras o patrones dentro de uno o varios archivos y emite las líneas que coinciden. Es la herramienta de filtrado más utilizada en el mundo Linux.",
                codeSnippet = "grep \"root\" /etc/passwd",
                outputSnippet = "root:x:0:0:root:/root:/bin/bash",
                proTip = "💡 Si grep no encuentra nada, no muestra texto y termina con código de salida 1; si encuentra al menos una coincidencia, termina con 0."
            ),
            theory(
                title = "🎨 --color=auto y Comillas en grep",
                concept = "Encierra siempre tu término de búsqueda entre comillas: `grep \"termino de prueba\" archivo.txt`. Esto evita que la shell interprete espacios o caracteres especiales como comodines antes de pasarlos a grep.",
                codeSnippet = "ps aux | grep nginx",
                outputSnippet = "root        1240  0.0  0.1  55216  8120 ?        Ss   10:00   0:00 nginx: master process /usr/sbin/nginx\nwww-data    1241  0.0  0.2  55848 14210 ?        S    10:00   0:01 nginx: worker process",
                proTip = "💡 La mayoría de distros definen el alias 'alias grep=\"grep --color=auto\"' para resaltar las coincidencias en rojo brillante."
            )
        ),
        "basic_filters_2" to listOf(
            theory(
                title = "🔤 grep -i y grep -v: Insensible e Invertido",
                concept = "• **-i (ignore case)**: Ignora mayúsculas y minúsculas (encuentra 'Error', 'ERROR' o 'error').\n• **-v (invert match)**: Invierte la selección: descarta las líneas que contienen el patrón y devuelve todas las demás.",
                codeSnippet = "grep -i \"warning\" /var/log/syslog | head -n 2",
                outputSnippet = "Nov 16 14:02:11 kernel: [Warning] CPU temperature high\nNov 16 14:05:00 systemd[1]: WARNING: Service timeout approaching",
                proTip = "💡 Puedes combinar ambas banderas: 'grep -iv \"debug\" log.txt' descarta todas las líneas de debug sin importar su capitalización."
            ),
            theory(
                title = "🧹 Limpiar Comentarios y Líneas Vacías con grep -v",
                concept = "Para leer un archivo de configuración extenso sin el estorbo de comentarios que inician con `#` o líneas en blanco, usa este combo ninja:",
                codeSnippet = "grep -v '^#' /etc/ssh/sshd_config | grep -v '^\$'",
                outputSnippet = "Port 22\nPermitRootLogin no\nPasswordAuthentication yes\nChallengeResponseAuthentication no",
                proTip = "💡 '^#' significa líneas que inician con '#' y '^\$' significa líneas vacías sin caracteres."
            )
        ),
        "basic_filters_3" to listOf(
            theory(
                title = "🔢 grep -n y grep -r: Líneas y Recursión",
                concept = "• **-n (line number)**: Muestra el número de línea exacto de cada coincidencia.\n• **-r (recursive)**: Busca recursivamente en todos los archivos de un directorio y sus subcarpetas.",
                codeSnippet = "grep -n \"Listen\" /etc/apache2/ports.conf",
                outputSnippet = "5:Listen 80\n8:Listen 443",
                proTip = "💡 Con el número de línea que te da 'grep -n', puedes abrir Nano y saltar directamente a ella con Ctrl+_."
            ),
            theory(
                title = "🗂️ grep -rin: La Tríada Dorada de la Depuración",
                concept = "La combinación `grep -rin \"termino\" /carpeta` busca recursivamente (`-r`), ignorando mayúsculas (`-i`) y mostrando el número de línea (`-n`). Es el primer comando que ejecuta un ingeniero al investigar código ajeno o incidentes.",
                codeSnippet = "grep -rin \"DATABASE_PASSWORD\" /var/www/",
                outputSnippet = "/var/www/app/.env:12:DATABASE_PASSWORD=secreto123\n/var/www/app/config.php:45:    'pass' => env('DATABASE_PASSWORD')",
                proTip = "💡 Si solo quieres saber qué archivos contienen la palabra sin imprimir el código, usa '-l' (files with matches): 'grep -rl \"termino\" .'."
            )
        ),
        "basic_filters_4" to listOf(
            theory(
                title = "🔀 sort: Ordenamiento Alfabético y Numérico",
                concept = "`sort` ordena las líneas de un archivo o flujo de texto. Por defecto lo hace de forma lexicográfica (alfabética). Para ordenar números por su magnitud real, debes usar obligatoriamente la bandera `-n` (numeric).",
                codeSnippet = "cat numeros.txt; echo \"--- sort sin -n ---\"; sort numeros.txt; echo \"--- sort con -n ---\"; sort -n numeros.txt",
                outputSnippet = "10\n2\n1\n25\n--- sort sin -n ---\n1\n10\n2\n25\n--- sort con -n ---\n1\n2\n10\n25",
                proTip = "💡 Sin '-n', el número 10 va antes que el 2 porque el carácter '1' precede al '2' alfabéticamente."
            ),
            theory(
                title = "🔄 sort -r y sort -u: Invertido y Único",
                concept = "• **-r (reverse)**: Invierte el orden (de mayor a menor o de Z a A).\n• **-u (unique)**: Elimina líneas duplicadas directamente durante el ordenamiento.\n• **-k [campo]**: Ordena por una columna específica en tablas delimitadas.",
                codeSnippet = "sort -nr puntajes.txt",
                outputSnippet = "100\n85\n62\n40",
                proTip = "💡 'sort' no modifica el archivo original en el disco; solo emite el resultado ordenado por stdout."
            )
        ),
        "basic_filters_5" to listOf(
            theory(
                title = "🧩 uniq y uniq -c: Duplicados y Frecuencias",
                concept = "`uniq` elimina líneas duplicadas de un flujo, pero **solo si son consecutivas (adyacentes)**. Por eso, casi siempre se utiliza en conjunto con `sort`: `sort archivo.txt | uniq`.",
                codeSnippet = "cat frutas.txt; echo \"--- sort | uniq ---\"; sort frutas.txt | uniq",
                outputSnippet = "manzana\npera\nmanzana\n--- sort | uniq ---\nmanzana\npera",
                proTip = "💡 Si no usas sort antes, uniq no detectará las palabras repetidas que estén separadas por otras líneas."
            ),
            theory(
                title = "📊 uniq -c: Conteo de Frecuencias en Logs",
                concept = "La bandera `-c` (count) antepone a cada línea el número de veces que se repite. Combinado con `sort -nr`, te da el ranking exacto de IPs más activas, errores más comunes o páginas más visitadas.",
                codeSnippet = "cut -d' ' -f1 access.log | sort | uniq -c | sort -nr | head -n 3",
                outputSnippet = "   1420 192.168.1.105\n    890 10.0.0.12\n    215 172.16.0.4",
                proTip = "💡 Este comando de una sola línea es la base del análisis de tráfico y detección de ataques de fuerza bruta en servidores web."
            )
        ),
        "basic_filters_6" to listOf(
            theory(
                title = "🚰 tee: Bifurcación de Flujos (Pantalla y Archivo)",
                concept = "`tee` recibe datos por la entrada estándar y los envía simultáneamente a dos destinos: a la pantalla de la terminal (stdout) y a uno o más archivos en disco. Funciona como una 'T' de fontanería.",
                codeSnippet = "ls -la /etc | tee salida_etc.txt | head -n 4",
                outputSnippet = "total 924\ndrwxr-xr-x 128 root root 12288 Nov 16 18:00 .\ndrwxr-xr-x  19 root root  4096 Oct 15 09:00 ..\n-rw-r--r--   1 root root  3028 Oct 15 08:30 adduser.conf",
                proTip = "💡 Para anexar al archivo sin sobrescribir lo que tenía, usa 'tee -a [archivo]'."
            ),
            theory(
                title = "🛡️ El Truco Maestro: sudo tee",
                concept = "¿Alguna vez intentaste `sudo echo \"linea\" > /etc/archivo` y te dio 'Permission denied'? La redirección `>` la ejecuta tu shell no privilegiada. La solución profesional de todo sysadmin es usar `sudo tee`:",
                codeSnippet = "echo \"nameserver 1.1.1.1\" | sudo tee -a /etc/resolv.conf",
                outputSnippet = "nameserver 1.1.1.1",
                proTip = "💡 Con 'sudo tee', el programa que escribe en el archivo protegido sí corre con permisos de root, resolviendo el problema limpiamente."
            )
        ),

        // ==========================================
        // UNIDAD 15: COMPRESIÓN Y EMPAQUETADO (basic_archive)
        // ==========================================
        "basic_archive_1" to listOf(
            theory(
                title = "📦 Empaquetar vs Comprimir: Filosofía UNIX",
                concept = "En Windows, un archivo .zip hace las dos cosas a la vez. En Linux, las tareas se separan:\n1. **Empaquetar (`tar`)**: Reúne cientos de archivos y carpetas preservando permisos y dueños en un único archivo contenedor `.tar` (sin reducir tamaño).\n2. **Comprimir (`gzip`/`xz`)**: Reduce el tamaño en bytes de un único archivo.",
                codeSnippet = "ls -lh backup.tar; gzip -k backup.tar; ls -lh backup.tar.gz",
                outputSnippet = "-rw-r--r-- 1 tux tux 100M Nov 16 19:20 backup.tar\n-rw-r--r-- 1 tux tux  22M Nov 16 19:20 backup.tar.gz",
                proTip = "💡 Un 'tarball' (.tar.gz) es simplemente un archivo empaquetado con tar y luego comprimido con gzip."
            ),
            theory(
                title = "🎯 Algoritmos Comunes: gzip vs bzip2 vs xz",
                concept = "• **gzip (`.gz`)**: Rápido y universal. El estándar histórico de Linux.\n• **bzip2 (`.bz2`)**: Mayor compresión que gzip a cambio de más uso de CPU.\n• **xz (`.xz`)**: Tasa de compresión extrema. Es el formato oficial de los paquetes del kernel Linux y distribuciones modernas.",
                codeSnippet = "file archivo.tar.gz; file archivo.tar.xz",
                outputSnippet = "archivo.tar.gz: gzip compressed data, from Unix, original size modulo 2^32 104857600\narchivo.tar.xz: XZ compressed data, checksum CRC64",
                proTip = "💡 Usa gzip para backups diarios veloces y xz para distribuir software donde el ancho de banda sea crítico."
            )
        ),
        "basic_archive_2" to listOf(
            theory(
                title = "🗃️ tar -cvf: Creación de Paquetes .tar",
                concept = "Las banderas clásicas de creación son:\n• `-c`: Crear (Create) un nuevo archivo.\n• `-v`: Verbose (mostrar nombres de archivos procesados).\n• `-f`: File (indica el nombre del archivo resultante).",
                codeSnippet = "tar -cvf respaldo.tar proyecto/",
                outputSnippet = "proyecto/\nproyecto/index.html\nproyecto/style.css\nproyecto/app.js",
                proTip = "💡 ¡Regla de sintaxis! El nombre del archivo .tar a crear debe ir inmediatamente después de la bandera 'f': 'tar -cvf nombre.tar carpeta_origen'."
            ),
            theory(
                title = "🤫 tar en Modo Silencioso para Scripts",
                concept = "En scripts de backup automatizados o cron jobs, omite la bandera `v`. Así el comando correrá más rápido sin emitir miles de líneas por la terminal a menos que ocurra un error.",
                codeSnippet = "tar -cf respaldo_silencioso.tar datos/",
                outputSnippet = "",
                proTip = "💡 'tar' no elimina ni modifica la carpeta original; simplemente crea una copia empaquetada de ella."
            )
        ),
        "basic_archive_3" to listOf(
            theory(
                title = "👁️ tar -tvf: Inspeccionar sin Extraer",
                concept = "Antes de abrir un archivo tar desconocido, usa `-t` (Table of contents / list). Te mostrará la lista completa de archivos, dueños y permisos sin extraer absolutamente nada en tu disco.",
                codeSnippet = "tar -tvf respaldo.tar",
                outputSnippet = "drwxr-xr-x tux/tux           0 2026-11-16 19:00 proyecto/\n-rw-r--r-- tux/tux        1200 2026-11-16 18:50 proyecto/index.html\n-rw-r--r-- tux/tux        3400 2026-11-16 18:55 proyecto/style.css",
                proTip = "💡 Esto previene el problema de las 'bombas tar' (archivos que al extraerse esparcen miles de ficheros sueltos ensuciando tu directorio)."
            ),
            theory(
                title = "🔍 Buscar Archivos dentro de un .tar con grep",
                concept = "Para verificar si un respaldo contiene un archivo específico sin descomprimirlo en disco, conecta `tar -tf` con `grep` mediante un pipe:",
                codeSnippet = "tar -tf respaldo.tar | grep \"config.php\"",
                outputSnippet = "proyecto/config/config.php",
                proTip = "💡 'tar -tvf' funciona igual de bien sobre archivos comprimidos .tar.gz en versiones modernas de GNU tar."
            )
        ),
        "basic_archive_4" to listOf(
            theory(
                title = "📂 tar -xvf: Desempaquetar y Extraer",
                concept = "La bandera `-x` (eXtract) restaura los archivos contenidos en el `.tar` devolviéndolos a su estado y estructura original en el sistema de archivos.",
                codeSnippet = "tar -xvf respaldo.tar",
                outputSnippet = "proyecto/\nproyecto/index.html\nproyecto/style.css\nproyecto/app.js",
                proTip = "💡 Si no usas ninguna opción de directorio, los archivos se extraerán exactamente en la carpeta donde estás situado en la terminal."
            ),
            theory(
                title = "🎯 Extraer en otra Carpeta con -C",
                concept = "Para no tener que extraer en tu carpeta actual y luego mover los archivos, usa `-C /ruta/destino`. Tar cambiará a ese directorio antes de comenzar a desempacar.",
                codeSnippet = "tar -xvf sitio_web.tar -C /var/www/html",
                outputSnippet = "index.html\nassets/logo.png",
                proTip = "💡 Para extraer solo un archivo específico del paquete, añade su nombre al final: 'tar -xvf respaldo.tar proyecto/index.html'."
            )
        ),
        "basic_archive_5" to listOf(
            theory(
                title = "🚀 tar -czvf y tar -xzvf: Todo en Uno con gzip",
                concept = "Añadir la bandera `-z` le indica a tar que comprima con gzip al empaquetar o descomprima al extraer. Es el comando más famoso de la historia de UNIX:\n• **Crear .tar.gz**: `tar -czvf paquete.tar.gz carpeta/`\n• **Extraer .tar.gz**: `tar -xzvf paquete.tar.gz`",
                codeSnippet = "tar -czvf app.tar.gz src/ package.json",
                outputSnippet = "src/\nsrc/server.js\npackage.json",
                proTip = "💡 La extensión '.tar.gz' y '.tgz' son exactamente el mismo formato de archivo."
            ),
            theory(
                title = "🧠 GNU tar y la Detección Automática",
                concept = "¿Sabías que en GNU tar moderno no necesitas recordar si un archivo es gzip, bzip2 o xz para extraerlo? `tar -xvf archivo.tar.gz` detecta la compresión automáticamente por los bytes de cabecera y lo descomprime sin necesidad de `-z`.",
                codeSnippet = "tar -xvf archivo.tar.gz",
                outputSnippet = "src/server.js",
                proTip = "💡 Sin embargo, al CREAR el archivo sí debes indicar '-z' (gzip), '-j' (bzip2) o '-J' (xz) para que sepa qué algoritmo aplicar."
            )
        ),
        "basic_archive_6" to listOf(
            theory(
                title = "🌐 zip y unzip: Compatibilidad Universal",
                concept = "Cuando necesitas compartir archivos con usuarios de Windows o macOS, `.zip` es el estándar universal sin necesidad de programas adicionales:\n• `zip -r archivo.zip carpeta/`: Comprime recursivamente.\n• `unzip archivo.zip`: Descomprime en la carpeta actual.",
                codeSnippet = "zip -r proyecto.zip proyecto/",
                outputSnippet = "  adding: proyecto/ (stored 0%)\n  adding: proyecto/index.html (deflated 62%)\n  adding: proyecto/style.css (deflated 71%)",
                proTip = "💡 ¡Cuidado! En zip la bandera '-r' (recursivo) es obligatoria al comprimir carpetas; de lo contrario, creará un zip con la carpeta vacía."
            ),
            theory(
                title = "🔍 Inspeccionar y Extraer con unzip",
                concept = "• `unzip -l archivo.zip`: Lista el contenido sin descomprimir.\n• `unzip archivo.zip -d /carpeta/destino`: Extrae directamente en una ruta específica (equivalente a `-C` de tar).",
                codeSnippet = "unzip -l proyecto.zip",
                outputSnippet = "  Length      Date    Time    Name\n---------  ---------- -----   ----\n        0  2026-11-16 19:30   proyecto/\n     1200  2026-11-16 19:30   proyecto/index.html\n     3400  2026-11-16 19:30   proyecto/style.css\n---------                     -------\n     4600                     3 files",
                proTip = "💡 Si no tienes zip o unzip instalados en tu servidor Debian/Ubuntu mínimo, instálalos con 'sudo apt install zip unzip'."
            )
        )
    )
}
