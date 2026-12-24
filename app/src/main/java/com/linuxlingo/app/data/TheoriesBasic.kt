package com.linuxlingo.app.data

import com.linuxlingo.app.data.QuestionBuilders.theory

object TheoriesBasic {
    val catalog: Map<String, List<Question>> = mapOf(
        "basic_intro_1" to listOf(
            theory(
                title = "🐧 ¿Qué es Linux y el Kernel?",
                concept = "Linux no es un sistema operativo completo por sí solo: es el **kernel** (núcleo) creado por Linus Torvalds en 1991. Actúa como el puente directo entre el hardware de la máquina (CPU, memoria, discos) y los programas que utilizas.",
                codeSnippet = "uname -r",
                outputSnippet = "6.8.0-45-generic",
                proTip = "💡 Más del 96% de los servidores web del top 1 millón y el 100% de las 500 supercomputadoras del mundo corren sobre Linux."
            ),
            theory(
                title = "🛡️ GNU/Linux y la Terminal",
                concept = "Para que el kernel sea útil a los humanos, se combina con utilidades del proyecto GNU (compiladores, comandos base). A esta unión la llamamos **GNU/Linux**. Nos comunicamos con él mediante la **terminal** o shell, ejecutando órdenes precisas.",
                codeSnippet = "whoami",
                outputSnippet = "usuario",
                proTip = "💡 Tux, el pingüino emperador, es la mascota oficial elegida por Linus Torvalds porque le fascinan estas aves."
            )
        ),
        "basic_intro_2" to listOf(
            theory(
                title = "📦 ¿Qué es una Distribución (Distro)?",
                concept = "Una **distro** empaqueta el kernel Linux junto con un gestor de paquetes, programas esenciales y entornos gráficos. Las tres familias principales son:\n• **Debian/Ubuntu**: Foco en estabilidad y usabilidad.\n• **Red Hat/Fedora/Rocky**: Estándar en entornos corporativos y bancos.\n• **Arch Linux**: Filosofía Rolling Release ('hazlo tú mismo').",
                codeSnippet = "cat /etc/os-release | grep PRETTY_NAME",
                outputSnippet = "PRETTY_NAME=\"Ubuntu 24.04 LTS\"",
                proTip = "💡 Las versiones LTS (Long Term Support) de Ubuntu reciben parches de seguridad por 5 a 10 años, ideales para producción."
            ),
            theory(
                title = "🚀 Gestores de Paquetes",
                concept = "En lugar de descargar archivos instaladores por internet, en Linux descargas programas desde repositorios oficiales verificados criptográficamente:\n• `apt` en Debian/Ubuntu\n• `dnf` en Fedora/RHEL\n• `pacman` en Arch",
                codeSnippet = "sudo apt update",
                outputSnippet = "Hit:1 http://archive.ubuntu.com/ubuntu noble InRelease\nAll packages are up to date.",
                proTip = "💡 Ejecutar 'apt update' actualiza el catálogo de versiones disponibles, mientras que 'apt upgrade' descarga e instala las actualizaciones."
            )
        ),
        "basic_intro_3" to listOf(
            theory(
                title = "💻 La Terminal: Tu Centro de Mando",
                concept = "La terminal interpreta tus comandos a través de una **shell** (habitualmente Bash o Zsh). El texto que ves esperando tus órdenes se llama **prompt** y suele terminar en '\$' para usuarios normales y '#' para el superusuario root.",
                codeSnippet = "echo \"Hola desde la shell Bash\"",
                outputSnippet = "Hola desde la shell Bash",
                proTip = "💡 Presiona la tecla [Tab] una vez para autocompletar nombres de comandos y archivos; presiónala dos veces para ver todas las opciones."
            ),
            theory(
                title = "⚡ Comandos Esenciales de Supervivencia",
                concept = "• `clear` o Ctrl+L: Limpia la pantalla de texto acumulado.\n• `Ctrl+C`: Envía una interrupción (SIGINT) que cancela cualquier comando atascado.\n• `history`: Muestra tu historial cronológico de comandos ejecutados.",
                codeSnippet = "history | tail -3",
                outputSnippet = "  101  ls -la\n  102  whoami\n  103  history",
                proTip = "💡 Usa las flechas [↑] y [↓] del teclado para desplazarte rápidamente por tus comandos anteriores sin volver a escribirlos."
            )
        ),
        "basic_intro_4" to listOf(
            theory(
                title = "🌐 Variables de Entorno: \$PATH y \$USER",
                concept = "Las variables de entorno almacenan datos de configuración global que la shell y los programas consultan. Las más cruciales son:\n• `\$USER`: Tu nombre de usuario actual.\n• `\$HOME`: La ruta de tu carpeta personal (/home/usuario).\n• `\$PATH`: La lista de directorios donde Linux busca binarios al escribir un comando.",
                codeSnippet = "echo \"Usuario actual: \$USER | Directorio base: \$HOME\"",
                outputSnippet = "Usuario actual: usuario | Directorio base: /home/usuario",
                proTip = "💡 Si instalas un binario en una ruta que no esté dentro de \$PATH, la terminal responderá 'command not found'."
            ),
            theory(
                title = "📌 Crear y Exportar Variables con export",
                concept = "Una variable declarada como `MI_VAR=123` solo vive en la sesión actual. Si usas `export MI_VAR=123`, se propaga a todos los subprocesos y scripts que ejecutes desde esa terminal.",
                codeSnippet = "export APP_ENV=production && env | grep APP_ENV",
                outputSnippet = "APP_ENV=production",
                proTip = "💡 Para que una variable persista al reiniciar la máquina, agrégala al final del archivo '~/.bashrc'."
            )
        ),
                "basic_terminal_1" to listOf(
            theory(
                title = "Navegación Base con pwd, ls y cd",
                concept = "Los tres comandos sagrados de la terminal: 'pwd' imprime la ruta absoluta de tu ubicación actual, 'ls' lista los archivos y carpetas del directorio de trabajo, y 'cd' te permite desplazarte hacia adelante, hacia el directorio padre con 'cd ..', o a tu carpeta personal con 'cd ~'.",
                codeSnippet = "pwd\nls\ncd /var/log\ncd ..",
                outputSnippet = "/home/usuario\nDocumentos Descargas Música\n/var\n/home/usuario",
                proTip = "💡 'cd -' funciona como el botón de retroceso del navegador web: te devuelve de inmediato a la carpeta donde estabas justo antes."
            ),
            theory(
                title = "Atajos de Desplazamiento en la Shell",
                concept = "La tilde '~' es un alias directo hacia tu directorio de usuario ('/home/usuario'). Los dos puntos '..' hacen referencia al directorio padre inmediatamente superior, mientras que un solo punto '.' representa el directorio actual.",
                codeSnippet = "cd ~\ncd -\ncd ../..",
                outputSnippet = "/home/usuario\n/var/log\n/home",
                proTip = "💡 Ejecutar simplemente 'cd' sin argumentos te lleva directamente a tu carpeta personal '~'."
            )
        ),
        "basic_filesystem_2" to listOf(
            theory(
                title = "El Estándar de Jerarquía del Sistema de Archivos (FHS)",
                concept = "En Linux no existen unidades como 'C:' o 'D:'. Todo el almacenamiento cuelga de un único árbol jerárquico que nace en la raíz '/'. El FHS (Filesystem Hierarchy Standard) define exactamente qué se almacena en cada directorio estándar.",
                codeSnippet = "ls -ld /etc /var /tmp /usr /home /dev /proc",
                outputSnippet = "drwxr-xr-x 120 root root 12288 /etc\ndrwxr-xr-x  14 root root  4096 /var\ndrwxrwxrwt  25 root root 20480 /tmp",
                proTip = "💡 '/etc' almacena los archivos de configuración de todo el sistema; '/var' guarda datos variables como logs y bases de datos; y '/tmp' contiene archivos temporales."
            ),
            theory(
                title = "Dispositivos y Procesos Virtuales (/dev y /proc)",
                concept = "Bajo la filosofía UNIX de 'en Linux todo es un archivo', '/dev' contiene nodos que representan dispositivos físicos (discos como /dev/sda, terminales /dev/tty). '/proc' es un sistema de archivos virtual en memoria RAM que expone información del kernel y procesos en tiempo real.",
                codeSnippet = "ls /dev/sd*\ncat /proc/version",
                outputSnippet = "/dev/sda  /dev/sda1  /dev/sda2\nLinux version 6.8.0-generic (buildd@lcy02-amd64-073)",
                proTip = "💡 '/media' y '/mnt' son los puntos de montaje estándar donde se conectan memorias USB y discos duros externos."
            )
        ),
        "basic_nav_1" to listOf(
            theory(
                title = "Archivos Ocultos y Dotfiles en Linux",
                concept = "En Linux, cualquier archivo o directorio cuyo nombre comience con un punto '.' se considera oculto (dotfile). El comando 'ls' normal los omite para no saturar tu vista. La bandera 'ls -a' los revela todos.",
                codeSnippet = "ls -a ~",
                outputSnippet = ".  ..  .bash_history  .bashrc  .config  .profile  Documentos",
                proTip = "💡 Si quieres ver los archivos ocultos sin que aparezcan el '.' y el '..', usa 'ls -A' (almost-all)."
            ),
            theory(
                title = "La Importancia de los Dotfiles",
                concept = "Los dotfiles no son archivos ocultos por seguridad o maliciosos; son los ficheros donde tus aplicaciones y la terminal guardan sus configuraciones personales (como '.bashrc' o '.gitconfig').",
                codeSnippet = "touch .mi_configuracion\nls -a | grep mi_configuracion",
                outputSnippet = ".mi_configuracion",
                proTip = "💡 Puedes editar tu '.bashrc' con nano para crear tus propios alias de comandos."
            )
        ),
        "basic_nav_2" to listOf(
            theory(
                title = "El Formato Largo Detallado: ls -l",
                concept = "'ls -l' activa el formato largo de 7 columnas que expone la metadata POSIX: tipo/permisos, número de enlaces, usuario propietario, grupo propietario, tamaño en bytes, fecha de modificación y nombre.",
                codeSnippet = "ls -l",
                outputSnippet = "-rw-r--r-- 1 usuario usuario 1048576 nov 16 10:00 reporte.pdf\ndrwxr-xr-x 2 usuario usuario    4096 nov 16 10:05 fotos",
                proTip = "💡 Si la primera letra es '-', es un archivo regular. Si es 'd', es un directorio (carpeta). Si es 'l', es un enlace simbólico."
            ),
            theory(
                title = "Tamaños Legibles por Humanos: ls -lh",
                concept = "La bandera '-h' (human-readable) traduce los bytes planos a unidades legibles como K (Kilobytes), M (Megabytes) o G (Gigabytes).",
                codeSnippet = "ls -lh",
                outputSnippet = "-rw-r--r-- 1 usuario usuario 1.0M nov 16 10:00 reporte.pdf\ndrwxr-xr-x 2 usuario usuario 4.0K nov 16 10:05 fotos",
                proTip = "💡 Combina 'ls -lah' para ver archivos ocultos y tamaños legibles en una sola vista."
            )
        ),
        "basic_nav_3" to listOf(
            theory(
                title = "Ordenación Temporal con ls -lt",
                concept = "La bandera '-t' ordena los archivos según su fecha de modificación, mostrando arriba los que fueron editados o creados más recientemente.",
                codeSnippet = "ls -lt",
                outputSnippet = "-rw-r--r-- 1 usuario usuario 120 nov 16 12:00 notas_recientes.txt\n-rw-r--r-- 1 usuario usuario 890 nov 15 18:30 backup.sh",
                proTip = "💡 Añade '-r' para invertir el orden ('ls -ltr'). Así los archivos más nuevos aparecerán al final, pegados a tu línea de comandos."
            ),
            theory(
                title = "Cazar Archivos Pesados con ls -lhS",
                concept = "La bandera '-S' (S mayúscula) reordena los archivos de mayor a menor peso en disco. Combinado con '-lh', te permite detectar en segundos qué fichero se está comiendo tu espacio.",
                codeSnippet = "ls -lhS",
                outputSnippet = "-rw-r--r-- 1 usuario usuario 1.8G nov 10 14:00 video_hd.mp4\n-rw-r--r-- 1 usuario usuario 450M nov 12 11:20 instalador.iso\n-rw-r--r-- 1 usuario usuario 1.2M nov 16 09:00 manual.pdf",
                proTip = "💡 'ls -lhSr' invierte la ordenación, dejando el archivo más grande abajo del todo."
            )
        ),
        "basic_nav_4" to listOf(
            theory(
                title = "Rutas Absolutas: Sin Pérdida desde la Raíz",
                concept = "Una ruta absoluta siempre comienza obligatoriamente con la barra `/`. Describe el camino completo e inequívoco desde la cima del sistema de archivos, funcionando idénticamente sin importar en qué carpeta estés parado.",
                codeSnippet = "cd /etc && pwd",
                outputSnippet = "/etc",
                proTip = "💡 En scripts de Bash o tareas de cron, usa siempre rutas absolutas para evitar que fallen por ejecutarse desde otro directorio."
            ),
            theory(
                title = "Rutas Relativas: Ahorro de Escritura",
                concept = "Una ruta relativa NO empieza con `/`. Se calcula con respecto al directorio donde te encuentras en ese momento. Por ejemplo, si estás en `/var`, la ruta relativa `log` equivale a `/var/log`.",
                codeSnippet = "cd /var\ncd log\npwd",
                outputSnippet = "/var/log",
                proTip = "💡 El prefijo `./` hace referencia explícita a la carpeta actual: `./script.sh`."
            )
        ),
        "basic_nav_5" to listOf(
            theory(
                title = "Subir Niveles con cd ..",
                concept = "`..` representa el directorio padre inmediatamente superior. Puedes encadenar `cd ../..` para subir dos niveles, o `cd ../../..` para subir tres niveles de golpe.",
                codeSnippet = "pwd\ncd ..\npwd",
                outputSnippet = "/home/usuario\n/home",
                proTip = "💡 `cd` a secas o `cd ~` te regresa de inmediato a tu carpeta personal (`\$HOME`)."
            ),
            theory(
                title = "El Botón Atrás: cd -",
                concept = "`cd -` intercambia tu ubicación con la carpeta donde estabas inmediatamente antes, leyendo la variable interna `\$OLDPWD`. Es el equivalente exacto del botón 'Atrás' en un navegador.",
                codeSnippet = "cd /etc\ncd /var/log\ncd -\npwd",
                outputSnippet = "/etc",
                proTip = "💡 `cd -` no solo te mueve al directorio previo, sino que además te permite alternar rapidísimo entre dos carpetas."
            )
        ),
        "basic_nav_6" to listOf(
            theory(
                title = "Localizar Ejecutables con which",
                concept = "Cuando escribes un comando como 'git', la shell recorre los directorios de tu variable \$PATH en busca del ejecutable. 'which git' te devuelve la ruta exacta del archivo binario que se lanzará.",
                codeSnippet = "which python3\nwhich bash",
                outputSnippet = "/usr/bin/python3\n/usr/bin/bash",
                proTip = "💡 Si 'which comando' no devuelve nada, el programa no está instalado o su carpeta no está en tu \$PATH."
            ),
            theory(
                title = "whereis y type: Análisis de Comandos",
                concept = "'whereis' localiza el binario, el código fuente y las páginas de manual ('man'). 'type' te dice si una orden es un archivo en disco, un alias, o una orden interna integrada en la propia shell (builtin).",
                codeSnippet = "whereis grep\ntype cd",
                outputSnippet = "grep: /usr/bin/grep /usr/share/man/man1/grep.1.gz\ncd is a shell builtin",
                proTip = "💡 'type -a comando' muestra todas las posibles definiciones de un comando en caso de que esté sobreescrito por un alias."
            )
        ),
        "basic_nav_7" to listOf(
            theory(
                title = "Búsqueda en Disco con find -name",
                concept = "'find' recorre recursivamente el sistema de archivos buscando coincidencias en tiempo real. La sintaxis básica es 'find <dónde_buscar> -name <patrón>'.",
                codeSnippet = "find . -name \"*.log\"",
                outputSnippet = "./errores.log\n./servidor/access.log",
                proTip = "💡 Entrecomilla siempre los patrones con comodines como \"*.log\" para evitar que la shell los expanda antes de que find los reciba."
            ),
            theory(
                title = "Búsqueda sin Mayúsculas y Silenciar Errores",
                concept = "Usa '-iname' para buscar ignorando mayúsculas y minúsculas. Al buscar desde la raíz '/', añade '2>/dev/null' al final para descartar los mensajes de 'Permission denied' de carpetas protegidas.",
                codeSnippet = "find /etc -iname \"nginx.conf\" 2>/dev/null",
                outputSnippet = "/etc/nginx/nginx.conf",
                proTip = "💡 '2>/dev/null' redirige el descriptor de salida de error estándar (2) hacia el dispositivo nulo, dejando tu pantalla limpia."
            )
        ),
        "basic_nav_8" to listOf(
            theory(
                title = "Filtros por Tipo de Archivo: find -type",
                concept = "Puedes restringir la búsqueda a un tipo concreto de nodo: '-type f' busca solo archivos regulares, '-type d' busca solo directorios (carpetas) y '-type l' busca enlaces simbólicos.",
                codeSnippet = "find /var/www -type d -name \"backup*\"",
                outputSnippet = "/var/www/backups_2026\n/var/www/app/backup_db",
                proTip = "💡 Usar '-type f' evita que coincidan carpetas que por casualidad lleven el mismo nombre."
            ),
            theory(
                title = "Filtros por Tamaño de Archivo: find -size",
                concept = "La bandera '-size' te permite cazar archivos gigantes. '+100M' busca archivos mayores a 100 Megabytes; '+1G' busca archivos de más de 1 Gigabyte.",
                codeSnippet = "find /var/log -type f -size +50M",
                outputSnippet = "/var/log/journal/system.journal\n/var/log/syslog.1",
                proTip = "💡 Combina 'find . -type f -size +100M' para detectar en segundos qué archivos están consumiendo el disco de tu servidor."
            )
        ),
        "basic_file_ops_1" to listOf(
            theory(
                title = "📝 Crear Archivos Vacíos con touch",
                concept = "`touch` crea un archivo de 0 bytes de forma instantánea si no existía previamente en la carpeta. Es el método más rápido para preparar archivos de configuración o scripts.",
                codeSnippet = "touch index.html server.js && ls -l",
                outputSnippet = "-rw-r--r-- 1 usuario usuario 0 Nov 16 09:00 index.html\n-rw-r--r-- 1 usuario usuario 0 Nov 16 09:00 server.js",
                proTip = "💡 Puedes crear decenas de archivos en una sola orden pasando sus nombres separados por espacios."
            ),
            theory(
                title = "⏱️ Actualizar Timestamps sin Tocar Datos",
                concept = "Si el archivo ya existe, `touch` no altera ni borra su contenido: simplemente actualiza su fecha y hora de modificación al instante actual.",
                codeSnippet = "touch existente.txt && ls -l existente.txt",
                outputSnippet = "-rw-r--r-- 1 usuario usuario 1024 Nov 16 09:05 existente.txt",
                proTip = "💡 Las herramientas de compilación como 'make' usan touch para forzar la reconstrucción de dependencias."
            )
        ),
        "basic_file_ops_2" to listOf(
            theory(
                title = "📁 Crear Carpetas con mkdir",
                concept = "`mkdir` (Make Directory) crea directorios para organizar tus proyectos. Si intentas crear una carpeta que ya existe, la terminal te alertará con un error para no sobreescribir nada.",
                codeSnippet = "mkdir proyectos && ls",
                outputSnippet = "Documentos/  notas.txt  proyectos/",
                proTip = "💡 Puedes crear múltiples carpetas a la vez (`mkdir css js img`) o añadir `-v` (`mkdir -v backup`) para ver confirmación en pantalla."
            ),
            theory(
                title = "🌳 Árboles Anidados con mkdir -p",
                concept = "El parámetro `-p` (parents) crea automáticamente toda la cadena de carpetas intermedias faltantes sin quejarse ni arrojar errores.",
                codeSnippet = "mkdir -p app/src/main/kotlin && ls app/src/main",
                outputSnippet = "kotlin/",
                proTip = "💡 Además, si la carpeta ya existía, `mkdir -p` no arrojará error: terminará silenciosamente con éxito."
            )
        ),
        "basic_file_ops_3" to listOf(
            theory(
                title = "📑 Duplicar Archivos con cp",
                concept = "`cp` (copy) copia archivos de un origen a un destino. En Linux estándar, si el destino ya existe, se sobreescribe sin confirmación a menos que uses `-i` (interactive).",
                codeSnippet = "cp /etc/hosts /tmp/hosts.bak && ls /tmp",
                outputSnippet = "hosts.bak",
                proTip = "💡 Usa `cp -i archivo destino` para que la shell te pregunte `y/n` antes de sobreescribir un archivo previo."
            ),
            theory(
                title = "🔄 Copia Recursiva y Archivo con -r y -a",
                concept = "• `cp -r carpeta/ destino/`: Copia directorios enteros y todo su contenido hacia abajo.\n• `cp -a`: Modo archivo, preserva permisos, dueños y timestamps idénticos.",
                codeSnippet = "cp -r Documentos /tmp/backup_docs && ls /tmp",
                outputSnippet = "backup_docs/",
                proTip = "💡 Si olvidas la bandera `-r` al intentar copiar una carpeta, `cp` arrojará el error `omitting directory`."
            )
        ),
        "basic_file_ops_4" to listOf(
            theory(
                title = "🚚 Mover y Renombrar con mv",
                concept = "En Linux no existe un comando 'rename': mover y renombrar son la misma operación. `mv` traslada archivos entre carpetas o les cambia el nombre en el mismo lugar.",
                codeSnippet = "mv nota.txt notas/resumen.txt && ls notas",
                outputSnippet = "resumen.txt",
                proTip = "💡 A diferencia de `cp` y `rm`, `mv` no necesita banderas como `-r` para mover carpetas completas.",
                simulationContext = "file:nota.txt=hola;dir:/home/usuario/notas"
            ),
            theory(
                title = "🛡️ Seguridad y Fuerza con -i y -n",
                concept = "• `mv -i`: Pregunta antes de sobreescribir un archivo existente.\n• `mv -n`: (No-clobber) Impide silenciosamente sobreescribir cualquier archivo previo.\n• `mv -f`: Fuerza el movimiento.",
                codeSnippet = "mv -i app.py /tmp/app.py && ls /tmp",
                outputSnippet = "app.py",
                proTip = "💡 Mover archivos dentro del mismo disco físico es instantáneo porque solo se actualiza el puntero del inodo.",
                simulationContext = "file:app.py=print('ok')"
            )
        ),
        "basic_file_ops_5" to listOf(
            theory(
                title = "🗑️ Eliminación Definitiva con rm",
                concept = "`rm` (remove) borra archivos de forma permanente e inmediata. En la terminal de Linux no existe papelera de reciclaje: una vez borrado, no hay Ctrl+Z.",
                codeSnippet = "rm -v archivo_temporal.txt",
                outputSnippet = "removed 'archivo_temporal.txt'",
                proTip = "💡 Usa siempre `rm -i archivo` para que la terminal te pida confirmación antes de desvincular los datos.",
                simulationContext = "file:archivo_temporal.txt=temporal"
            ),
            theory(
                title = "🎯 Comodines y Verbose con -v",
                concept = "Puedes borrar múltiples archivos coincidentes usando comodines como `rm *.log`. Añade la bandera `-v` (verbose) para ver en pantalla cada archivo eliminado.",
                codeSnippet = "rm -v cache.tmp session.tmp",
                outputSnippet = "removed 'cache.tmp'\nremoved 'session.tmp'",
                proTip = "💡 Puedes definir un alias en tu `~/.bashrc` como `alias rm=\"rm -i\"` para protegerte de borrados por error.",
                simulationContext = "file:cache.tmp=1;file:session.tmp=2"
            )
        ),
        "basic_file_ops_6" to listOf(
            theory(
                title = "🛡️ Borrado Seguro de Carpetas Vacías con rmdir",
                concept = "`rmdir` se diseñó exclusivamente para remover carpetas vacías. Si la carpeta contiene aunque sea un archivo oculto, fallará con `Directory not empty`.",
                codeSnippet = "rmdir carpeta_vacia",
                outputSnippet = "✓ Carpeta vacía 'carpeta_vacia' eliminada.",
                proTip = "💡 `rmdir` es ideal para scripts donde necesitas garantizar que no destruirás datos por equivocación.",
                simulationContext = "dir:/home/usuario/carpeta_vacia"
            ),
            theory(
                title = "⚠️ El Peligro Extremo de rm -rf",
                concept = "`rm -rf` combina recursión (`-r`) y forzado (`-f`), borrando carpetas completas sin preguntar nada. Debe usarse con máxima precaución.",
                codeSnippet = "rm -rf /tmp/cache_vieja",
                outputSnippet = "✓ Comando ejecutado sin errores (exit code: 0)",
                proTip = "💡 Nunca ejecutes `rm -rf /` con permisos de root: las versiones modernas traen `--preserve-root` para frenar ese accidente.",
                simulationContext = "dir:/tmp/cache_vieja"
            )
        ),
        "basic_file_ops_7" to listOf(
            theory(
                title = "🔗 Accesos Directos con Symlinks (ln -s)",
                concept = "Un **enlace simbólico** (`ln -s destino enlace`) es un archivo especial que almacena la ruta de otro. Si borras el destino original, el enlace queda roto (dangling).",
                codeSnippet = "ln -s /var/log/syslog mi_log",
                outputSnippet = "✓ Enlace creado: mi_log -> /var/log/syslog",
                proTip = "💡 En `ls -l`, los symlinks inician con `l` y flecha `->`. Si ya existía un enlace con ese nombre, usa `ln -sf` (`-f` de force) para reemplazarlo."
            ),
            theory(
                title = "🧬 La Verdad de los Inodos: Enlaces Duros (ln)",
                concept = "Un **hard link** (`ln origen enlace`) crea una entrada de directorio adicional que comparte exactamente el mismo inodo físico. Si borras el original, los datos siguen vivos en el otro.",
                codeSnippet = "ln datos.txt backup.txt && ls -l datos.txt backup.txt",
                outputSnippet = "✓ Enlace creado: backup.txt -> datos.txt",
                proTip = "💡 Los hard links solo funcionan dentro de la misma partición y no se permiten sobre directorios.",
                simulationContext = "file:datos.txt=contenido importante"
            )
        ),
        "basic_file_view_1" to listOf(
            theory(
                title = "📄 Visualización Rápida con cat",
                concept = "`cat` imprime en pantalla el contenido íntegro de un archivo de texto. Además, puedes usarlo para unir múltiples archivos en un solo destino usando redirección `>`.",
                codeSnippet = "cat parte1.txt parte2.txt > completo.txt",
                outputSnippet = "",
                proTip = "💡 Usa 'cat -n archivo' para numerar cada línea y facilitar la revisión de scripts."
            ),
            theory(
                title = "🔄 Invertir el Orden con tac",
                concept = "`tac` (el inverso de cat) lee el archivo desde la última línea hasta la primera. Es útil para leer registros cronológicos al revés sin alterar el archivo original.",
                codeSnippet = "tac /var/log/bootstrap.log | head -3",
                outputSnippet = "2026-11-16 08:30:00 Finalizado\n2026-11-16 08:29:50 Instalando paquetes...",
                proTip = "💡 'tac' es perfecto para inspeccionar los últimos eventos si el archivo se escribe en orden ascendente."
            )
        ),
        "basic_file_view_2" to listOf(
            theory(
                title = "📖 Paginación Inteligente con less",
                concept = "Nunca uses `cat` en archivos inmensos: saturarás la consola. `less` carga únicamente las líneas que caben en tu ventana y te permite desplazarte con flechas suavemente.",
                codeSnippet = "less /var/log/syslog",
                outputSnippet = "",
                proTip = "💡 Presiona la tecla 'q' en cualquier momento para salir de less de forma inmediata."
            ),
            theory(
                title = "🔍 Búsqueda Rápida en less con /",
                concept = "Dentro de less, escribe `/` seguido del texto a buscar y presiona Enter. Presiona `n` para saltar a la siguiente coincidencia y `N` para volver a la anterior.",
                codeSnippet = "/error",
                outputSnippet = "",
                proTip = "💡 La tecla de espacio avanza una página entera; la tecla 'b' (back) retrocede una página."
            )
        ),
        "basic_file_view_3" to listOf(
            theory(
                title = "👑 Cabeceras y Primeras Líneas con head",
                concept = "`head` muestra por defecto las primeras 10 líneas de un archivo. Con el parámetro `-n` puedes ajustar exactamente cuántas filas deseas visualizar.",
                codeSnippet = "head -n 5 /etc/passwd",
                outputSnippet = "root:x:0:0:root:/root:/bin/bash\ndaemon:x:1:1:daemon:/usr/sbin:/usr/sbin/nologin...",
                proTip = "💡 En archivos CSV o tablas, 'head -n 1' te permite ver de inmediato los títulos de las columnas."
            ),
            theory(
                title = "🔬 Inspección por Bytes con head -c",
                concept = "Si no trabajas con líneas de texto, puedes pedirle a head que extraiga una cantidad exacta de bytes iniciales con la bandera `-c`.",
                codeSnippet = "head -c 16 /dev/urandom | xxd",
                outputSnippet = "00000000: 4a2b 1f89 e201 9a43 ...",
                proTip = "💡 Es ideal para verificar firmas binarias o magic numbers de archivos desconocidos."
            )
        ),
        "basic_file_view_4" to listOf(
            theory(
                title = "🎯 Inspección Final con tail",
                concept = "`tail` muestra por defecto las últimas 10 líneas de un archivo. Al igual que head, acepta la bandera `-n` para definir cuántas líneas inspeccionar.",
                codeSnippet = "tail -n 20 /var/log/dpkg.log",
                outputSnippet = "",
                proTip = "💡 Es el comando más usado para verificar si una instalación o script terminó con éxito."
            ),
            theory(
                title = "📡 Monitoreo en Tiempo Real: tail -f",
                concept = "La opción `-f` (follow) deja la terminal conectada al archivo en vivo: cualquier nueva línea escrita por un servicio aparecerá instantáneamente en tu pantalla.",
                codeSnippet = "tail -f /var/log/nginx/access.log",
                outputSnippet = "192.168.1.10 - - [16/Nov/2026:09:00:00] \"GET /api/v1 HTTP/1.1\" 200",
                proTip = "💡 Presiona 'Ctrl+C' para detener la escucha en vivo y regresar al prompt de la terminal."
            )
        ),
        "basic_file_view_5" to listOf(
            theory(
                title = "🔢 Métricas de Texto con wc",
                concept = "`wc` (Word Count) calcula líneas (`-l`), palabras (`-w`) y bytes (`-c`). Es imprescindible en tuberías para medir flujos de datos.",
                codeSnippet = "wc /etc/hosts",
                outputSnippet = "  10   25  221 /etc/hosts",
                proTip = "💡 'wc -l archivo' es la forma más rápida de contar cuántos registros o usuarios tiene un archivo."
            ),
            theory(
                title = "⚡ Conteo en Tuberías con Pipes",
                concept = "Combina comandos con `wc -l`: por ejemplo, `ls | wc -l` te dice cuántos archivos hay en la carpeta, y `ps aux | wc -l` cuántos procesos están corriendo.",
                codeSnippet = "ls /etc | wc -l",
                outputSnippet = "185",
                proTip = "💡 En scripts de bash, 'wc -l' suele usarse para validar si un archivo vino vacío."
            )
        ),
        "basic_file_view_6" to listOf(
            theory(
                title = "🕵️‍♂️ Formatos Reales con file",
                concept = "Linux no confía en extensiones como '.txt' o '.jpg': el comando `file` analiza las firmas y números mágicos en el primer sector del archivo.",
                codeSnippet = "file archivo_desconocido",
                outputSnippet = "archivo_desconocido: ELF 64-bit LSB executable, x86-64, version 1 (SYSV)",
                proTip = "💡 Si sospechas de un malware o archivo corrupto, 'file' te dirá exactamente qué es."
            ),
            theory(
                title = "🔬 Radiografía Forense con stat",
                concept = "`stat` expone todos los metadatos de bajo nivel: número de inodo físico, tamaño en bloques, permisos en octal y las tres fechas clave (Access, Modify, Change).",
                codeSnippet = "stat /etc/passwd",
                outputSnippet = "  File: /etc/passwd\n  Size: 2841       Blocks: 8          IO Block: 4096   regular file\nDevice: 801h/2049d Inode: 131102      Links: 1\nAccess: (0644/-rw-r--r--)",
                proTip = "💡 'ctime' se actualiza al cambiar permisos o dueños; 'mtime' solo cuando se edita el contenido."
            )
        ),
        "basic_permissions_1" to listOf(
            theory(
                title = "🛡️ El Modelo de Seguridad: UGO",
                concept = "Linux clasifica los accesos en tres entidades:\n• **User (u)**: El usuario dueño del archivo.\n• **Group (g)**: El grupo de trabajo asignado.\n• **Others (o)**: Cualquier otra persona en el sistema.",
                codeSnippet = "ls -l mi_script.sh",
                outputSnippet = "-rwxr-xr-- 1 juan desarrolladores 1024 Nov 16 09:00 mi_script.sh",
                proTip = "💡 Cada tríada define permisos específicos para cada uno de los tres niveles."
            ),
            theory(
                title = "🔑 Las Tres Llaves: r, w, x",
                concept = "• `r` (read): Leer o abrir el archivo.\n• `w` (write): Modificar, sobreescribir o borrar.\n• `x` (execute): Ejecutarlo como binario o script.\nEn carpetas, `x` permite entrar con `cd`.",
                codeSnippet = "ls -ld /var/log",
                outputSnippet = "drwxr-xr-x 15 root root 4096 Nov 16 08:00 /var/log",
                proTip = "💡 Si una carpeta no tiene el permiso 'x' para tu usuario, no podrás ingresar a ella con 'cd'."
            )
        ),
        "basic_permissions_2" to listOf(
            theory(
                title = "🔢 La Matemática de Permisos: Notación Octal",
                concept = "Cada permiso tiene un valor numérico binario:\n`r = 4` | `w = 2` | `x = 1`\nSumando estos valores obtienes un dígito octal por cada entidad (ej. rwx = 4+2+1 = 7).",
                codeSnippet = "chmod 755 script.sh",
                outputSnippet = "",
                proTip = "💡 755 (rwxr-xr-x) es el estándar para ejecutables y directorios públicos."
            ),
            theory(
                title = "🔒 Los Estándares de Oro en Producción",
                concept = "• `644`: Lectura/escritura para el dueño, solo lectura para los demás (páginas web, configs).\n• `600`: Solo lectura y escritura para el dueño (claves SSH `id_rsa`, contraseñas).\n• `700`: Solo el dueño puede entrar (carpeta `.ssh`).",
                codeSnippet = "chmod 600 ~/.ssh/id_rsa",
                outputSnippet = "",
                proTip = "💡 Evita siempre el modo '777': permite que cualquiera modifique o borre tus archivos."
            )
        ),
        "basic_permissions_3" to listOf(
            theory(
                title = "🎯 Cirugía con Notación Simbólica (u+x, g-w)",
                concept = "En lugar de recalcular números, añade (`+`) o quita (`-`) permisos específicos:\n• `chmod +x run.sh`: Vuelve ejecutable el archivo para todos.\n• `chmod g-w archivo`: Quita la escritura al grupo.",
                codeSnippet = "chmod +x deploy.sh && ls -l deploy.sh",
                outputSnippet = "-rwxr-xr-x 1 usuario usuario 250 Nov 16 09:10 deploy.sh",
                proTip = "💡 El operador '=' fija exactamente el permiso sin importar lo que había antes: 'chmod u=rw file'."
            ),
            theory(
                title = "👥 All y Combinaciones Rápidas",
                concept = "La letra `a` representa a todos (all: ugo simultáneamente):\n• `chmod a+r documento.txt`: Lectura para todo el mundo.\n• `chmod go-rwx privado.txt`: Bloquea completamente el acceso a terceros.",
                codeSnippet = "chmod go-rwx clave.txt",
                outputSnippet = "",
                proTip = "💡 'chmod +x' es el comando más utilizado por desarrolladores para activar un script nuevo."
            )
        ),
        "basic_permissions_4" to listOf(
            theory(
                title = "👑 Cambiar de Dueño con chown",
                concept = "`chown` (Change Owner) transfiere la titularidad de archivos o carpetas a otro usuario. Por razones de seguridad, solo el superusuario root puede regalar archivos.",
                codeSnippet = "sudo chown carlos app.py",
                outputSnippet = "",
                proTip = "💡 Puedes cambiar dueño y grupo al mismo tiempo con la sintaxis 'chown usuario:grupo archivo'."
            ),
            theory(
                title = "🏢 Grupos y Recursión con chgrp y -R",
                concept = "• `chgrp desarrolladores archivo`: Modifica exclusivamente el grupo propietario.\n• `chown -R www-data:www-data /var/www/html`: Propaga la nueva propiedad a todo el subárbol.",
                codeSnippet = "sudo chown -R www-data:www-data /var/www/html",
                outputSnippet = "",
                proTip = "💡 Asignar carpetas web a 'www-data' permite que Nginx o Apache sirvan contenido sin correr como root."
            )
        ),
        "basic_permissions_5" to listOf(
            theory(
                title = "👑 El Poder Supremo: Superusuario root",
                concept = "`root` es el administrador con UID 0. Puede leer, modificar y destruir cualquier archivo del sistema. Operar permanentemente como root es peligroso; por eso se usa `sudo`.",
                codeSnippet = "whoami",
                outputSnippet = "root",
                proTip = "💡 La filosofía de Linux recomienda trabajar como usuario estándar y elevar privilegios solo cuando sea necesario."
            ),
            theory(
                title = "🛡️ Elevación Controlada con sudo y su",
                concept = "• `sudo comando`: Ejecuta una sola orden con privilegios de root pidiendo tu propia contraseña.\n• `su -`: Abre una sesión completa de shell como root pidiendo la contraseña de root.",
                codeSnippet = "sudo apt update",
                outputSnippet = "Hit:1 http://archive.ubuntu.com/ubuntu noble InRelease...",
                proTip = "💡 El archivo '/etc/sudoers' se edita siempre con 'sudo visudo' para prevenir errores que bloqueen el acceso."
            )
        ),
                "basic_network_1" to listOf(
            theory(
                title = "Interfaces de Red y Direcciones IP",
                concept = "En Linux, cada dispositivo de red (tarjeta Ethernet, chip Wi-Fi, loopback) se representa como una interfaz de red. El comando moderno 'ip a' (del paquete iproute2) sustituye al clásico 'ifconfig'. Muestra tu dirección IP local asignada, el estado del enlace (UP/DOWN) y la máscara de subred en formato CIDR (como /24).",
                codeSnippet = "ip a\n# o filtrar por interfaz específica\nip addr show lo",
                outputSnippet = "1: lo: <LOOPBACK,UP,LOWER_UP> mtu 65536 qdisc noqueue state UNKNOWN\n    inet 127.0.0.1/8 scope host lo\n2: eth0: <BROADCAST,MULTICAST,UP,LOWER_UP> mtu 1500 state UP\n    inet 192.168.1.50/24 brd 192.168.1.255 scope global eth0",
                proTip = "💡 '127.0.0.1' (localhost en la interfaz 'lo') es el bucle local para comunicar servicios dentro de la misma máquina sin salir a la red física."
            ),
            theory(
                title = "Notación CIDR y Rangos Privados",
                concept = "El sufijo '/24' indica que los primeros 24 bits pertenecen a la red (máscara 255.255.255.0) y los últimos 8 bits identifican a las máquinas locales (hasta 254 hosts). Los rangos 192.168.x.x, 10.x.x.x y 172.16-31.x.x son direcciones IP privadas no enrutables en internet público.",
                codeSnippet = "ip -br a",
                outputSnippet = "lo               UNKNOWN        127.0.0.1/8 ::1/128\neth0             UP             192.168.1.50/24",
                proTip = "💡 La bandera '-br' (brief) en 'ip -br a' muestra una tabla ultra limpia de 1 línea por interfaz con su estado e IP."
            )
        ),
        "basic_network_2" to listOf(
            theory(
                title = "La Puerta de Enlace (Default Gateway)",
                concept = "Cuando tu máquina quiere enviar un paquete hacia una dirección IP fuera de tu subred local (por ejemplo a internet), recurre a la tabla de rutas. La ruta por defecto ('default via') indica la IP privada del router que se encarga de sacar el tráfico hacia el mundo exterior.",
                codeSnippet = "ip route",
                outputSnippet = "default via 192.168.1.1 dev eth0 proto dhcp src 192.168.1.50 metric 100\n192.168.1.0/24 dev eth0 proto kernel scope link src 192.168.1.50",
                proTip = "💡 Si tienes problemas de conexión a internet pero tu IP local es correcta, verifica que 'ip route' tenga una línea que comience por 'default via'."
            ),
            theory(
                title = "Simular la Ruta de un Paquete",
                concept = "Puedes pedirle al kernel que te diga exactamente por qué interfaz y qué router enviaría un paquete hacia un destino específico utilizando la instrucción 'ip route get <IP>'.",
                codeSnippet = "ip route get 8.8.8.8",
                outputSnippet = "8.8.8.8 via 192.168.1.1 dev eth0 src 192.168.1.50 uid 1000\n    cache",
                proTip = "💡 En sistemas con múltiples interfaces (cable y wifi a la vez), 'ip route get' te confirma cuál de las dos tiene menor 'métrica' y se está usando."
            )
        ),
        "basic_network_3" to listOf(
            theory(
                title = "Diagnóstico de Red con ping",
                concept = "El comando 'ping' envía paquetes ICMP Echo Request al host indicado y mide el tiempo que tarda en recibir la respuesta ICMP Echo Reply (latencia o RTT en milisegundos). En Linux, ping envía paquetes de forma indefinida hasta que lo interrumpas con Ctrl+C.",
                codeSnippet = "ping -c 4 8.8.8.8",
                outputSnippet = "PING 8.8.8.8 (8.8.8.8) 56(84) bytes of data.\n64 bytes from 8.8.8.8: icmp_seq=1 ttl=118 time=14.2 ms\n64 bytes from 8.8.8.8: icmp_seq=2 ttl=118 time=13.8 ms\n\n--- 8.8.8.8 ping statistics ---\n4 packets transmitted, 4 received, 0% packet loss, time 3004ms",
                proTip = "💡 Usa siempre la bandera '-c <número>' para limitar el envío y evitar que el comando se quede bloqueando la terminal indefinidamente."
            ),
            theory(
                title = "Interpretación de Métricas de ping",
                concept = "'0% packet loss' confirma que la conexión física y lógica es perfecta. Si ves '100% packet loss' o 'Destination Host Unreachable', la máquina de destino está apagada, no hay ruta disponible, o un cortafuegos descarta el tráfico ICMP.",
                codeSnippet = "ping -c 1 127.0.0.1",
                outputSnippet = "64 bytes from 127.0.0.1: icmp_seq=1 ttl=64 time=0.038 ms",
                proTip = "💡 Hacer 'ping 127.0.0.1' verifica que la pila de red interna (stack TCP/IP del kernel) funciona, incluso sin cable de red ni Wi-Fi conectado."
            )
        ),
        "basic_network_4" to listOf(
            theory(
                title = "Mapeo de Saltos con traceroute",
                concept = "Para saber qué camino siguen tus paquetes por internet, 'traceroute' incrementa gradualmente el TTL (Time To Live) de cada paquete. Cada router intermedio en la ruta decrementa el TTL a 0 y responde con un mensaje ICMP 'Time Exceeded', revelando su dirección IP.",
                codeSnippet = "traceroute -n google.com",
                outputSnippet = "traceroute to google.com (142.250.190.46), 30 hops max\n 1  192.168.1.1  2.1 ms  1.8 ms  1.9 ms\n 2  10.0.0.1  8.4 ms  7.9 ms  8.1 ms\n 3  142.250.190.46  15.2 ms  14.8 ms  15.0 ms",
                proTip = "💡 La bandera '-n' muestra las IPs directamente sin consultar servidores DNS, acelerando enormemente el rastreo de saltos."
            ),
            theory(
                title = "Interpretar Asteriscos y Cuellos de Botella",
                concept = "Si un salto muestra '* * *', significa que ese router no respondió a tiempo o tiene configuradas reglas de cortafuegos para descartar paquetes de diagnóstico. La utilidad 'tracepath' viene instalada por defecto en la mayoría de distros y no requiere privilegios de root.",
                codeSnippet = "tracepath 1.1.1.1",
                outputSnippet = " 1?: [LOCALHOST]     pmtu 1500\n 1:  router.local    1.240ms\n 2:  one.one.one.one 12.350ms reached",
                proTip = "💡 Si los tiempos saltan de 15 ms a 250 ms en un salto específico, has localizado el enlace saturado o transoceánico."
            )
        ),
        "basic_network_5" to listOf(
            theory(
                title = "Peticiones Web y APIs con curl",
                concept = "curl (Client URL) es la herramienta predilecta de desarrolladores y sysadmins para interactuar con APIs REST y servidores web desde la terminal. Por defecto, imprime en pantalla el contenido devuelto por la URL solicitada.",
                codeSnippet = "curl https://api.github.com/zen",
                outputSnippet = "Favor focus over features.",
                proTip = "💡 Para guardar la respuesta en un fichero en lugar de inundar la pantalla, usa '-o <nombre_archivo>'."
            ),
            theory(
                title = "Inspeccionar Cabeceras HTTP (-I)",
                concept = "La bandera '-I' (o '--head') realiza una petición HEAD para obtener exclusivamente el código de respuesta (200 OK, 301 Redirect, 404 Not Found), el tipo de servidor y las cookies sin descargar el cuerpo de la página.",
                codeSnippet = "curl -I https://google.com",
                outputSnippet = "HTTP/2 301\nlocation: https://www.google.com/\ncontent-type: text/html; charset=UTF-8",
                proTip = "💡 Añade la bandera '-L' a curl para que siga automáticamente redirecciones (código 301/302) hasta el destino final."
            )
        ),
        "basic_network_6" to listOf(
            theory(
                title = "Descarga Automatizada de Ficheros con wget",
                concept = "wget (Web Get) está especializado en descargar archivos pesados (ISOs, paquetes, backups) directamente a disco de forma no interactiva. Si se produce un corte en la conexión, wget es capaz de retomar la descarga exactamente donde quedó.",
                codeSnippet = "wget https://releases.ubuntu.com/noble/ubuntu-24.04-live-server-amd64.iso",
                outputSnippet = "Resolviendo releases.ubuntu.com... 185.125.190.82\nConectando... conectado.\nPetición HTTP enviada, esperando respuesta... 200 OK\nLongitud: 2800000000 (2.6G) [application/x-iso9660-image]\nGrabando a: «ubuntu-24.04-live-server-amd64.iso»",
                proTip = "💡 La bandera '-c' (continue) reanuda descargas pausadas o cortadas: 'wget -c <URL>'."
            ),
            theory(
                title = "Diferencia Clave: curl vs wget",
                concept = "curl imprime en la salida estándar (pantalla/pipe) y admite decenas de protocolos avanzados y métodos HTTP (POST, PUT, DELETE). wget guarda directamente en disco y cuenta con soporte para descargas recursivas (-r) y en segundo plano (-b).",
                codeSnippet = "wget -b https://ejemplo.com/backup.tar.gz",
                outputSnippet = "Continuando en segundo plano, pid 3840.\nLa salida se enviará a «wget-log».",
                proTip = "💡 Usa 'wget -O nuevo_nombre.zip <URL>' para renombrar el archivo descargado sobre la marcha."
            )
        ),
        "basic_network_7" to listOf(
            theory(
                title = "Puertos y Sockets con ss",
                concept = "Un puerto es un punto de conexión lógico (del 1 al 65535) que permite al sistema operativo encaminar el tráfico hacia el programa adecuado. El comando 'ss' (Socket Statistics) reemplaza al obsoleto 'netstat' leyendo directamente la información desde el kernel.",
                codeSnippet = "ss -tuln",
                outputSnippet = "Netid State  Recv-Q Send-Q Local Address:Port  Peer Address:Port\ntcp   LISTEN 0      128          0.0.0.0:22         0.0.0.0:*\ntcp   LISTEN 0      511          0.0.0.0:80         0.0.0.0:*",
                proTip = "💡 Recuerda el acrónimo 'tuln': TCP (-t), UDP (-u), Listening (-l), Numeric (-n)."
            ),
            theory(
                title = "Identificar el Proceso Propietario (-p)",
                concept = "Si un puerto no te permite arrancar tu aplicación (error 'Address already in use'), puedes descubrir qué proceso o PID lo está bloqueando ejecutando 'sudo ss -tulnp'.",
                codeSnippet = "sudo ss -tulpn | grep :80",
                outputSnippet = "tcp   LISTEN 0      511    0.0.0.0:80    0.0.0.0:*    users:((\"nginx\",pid=1024,fd=6))",
                proTip = "💡 Se requieren privilegios de 'sudo' para que la columna 'users:' muestre el nombre del proceso y su PID."
            )
        ),
        "basic_network_8" to listOf(
            theory(
                title = "Resolución de Nombres DNS y /etc/hosts",
                concept = "El sistema DNS traduce nombres amigables (ej. 'google.com') en direcciones IP numéricas. Sin embargo, Linux siempre consulta primero el archivo local '/etc/hosts'. Puedes definir nombres y alias personalizados sin tocar ningún servidor DNS público.",
                codeSnippet = "cat /etc/hosts",
                outputSnippet = "127.0.0.1   localhost\n192.168.1.100 servidor-pruebas.local",
                proTip = "💡 Configurar dominios de desarrollo en '/etc/hosts' es la forma estándar de probar aplicaciones web en local."
            ),
            theory(
                title = "Consultas Profesionales con dig y nslookup",
                concept = "'dig' (Domain Information Groper) es la herramienta predilecta para inspeccionar registros DNS (A, CNAME, MX). Los servidores DNS que utiliza la máquina por defecto se configuran en el archivo '/etc/resolv.conf'.",
                codeSnippet = "dig +short wikipedia.org",
                outputSnippet = "185.15.59.224",
                proTip = "💡 'dig +short dominio' devuelve únicamente la dirección IP limpia, ideal para incrustar en scripts de Bash."
            )
        ),
        "basic_network_9" to listOf(
            theory(
                title = "Acceso Remoto Seguro con SSH",
                concept = "SSH (Secure Shell) permite abrir una sesión de terminal remota cifrada sobre el puerto TCP 22. Toda la información, incluidos comandos y contraseñas, viaja completamente protegida frente a espionaje en la red.",
                codeSnippet = "ssh admin@192.168.1.50\n# o con puerto no estándar\nssh -p 2222 admin@servidor.com",
                outputSnippet = "Welcome to Ubuntu 24.04 LTS (GNU/Linux 6.8.0-generic x86_64)\nadmin@servidor:~\$",
                proTip = "💡 Para acceder sin contraseña de forma ultra segura, genera llaves con 'ssh-keygen' y cópialas con 'ssh-copy-id'."
            ),
            theory(
                title = "Transferencia Segura de Archivos con scp",
                concept = "'scp' (Secure Copy) utiliza el túnel cifrado de SSH para copiar ficheros entre máquinas locales y remotas con la misma sintaxis básica de cp.",
                codeSnippet = "scp reporte.pdf admin@servidor.com:/var/www/html/\n# copiar carpeta remota a tu local\nscp -r admin@servidor.com:/var/log/ ./logs_remotos/",
                outputSnippet = "reporte.pdf                                100% 2450KB   8.2MB/s   00:00",
                proTip = "💡 La bandera '-r' en scp permite transferir carpetas completas de forma recursiva."
            )
        ),
        "basic_processes_1" to listOf(
            theory(
                title = "Anatomía de Procesos y el PID",
                concept = "En Linux, cada comando o programa en ejecución es un proceso con un identificador numérico único llamado PID (Process ID). El proceso padre supremo de todos es systemd (PID 1). Cada proceso conoce quién lo engendró a través del PPID (Parent PID).",
                codeSnippet = "ps aux | head -n 5",
                outputSnippet = "USER       PID %CPU %MEM    VSZ   RSS TTY      STAT START   TIME COMMAND\nroot         1  0.0  0.1 168920 13450 ?        Ss   08:00   0:01 /sbin/init\nroot         2  0.0  0.0      0     0 ?        S    08:00   0:00 [kthreadd]",
                proTip = "💡 La combinación 'ps aux' muestra procesos de todos los usuarios (a), con formato detallado (u) y procesos demonio sin terminal asignada (x)."
            ),
            theory(
                title = "Estados de un Proceso (STAT)",
                concept = "En la columna STAT de ps verás el estado de ejecución: 'R' (Running, ejecutándose o listo en CPU), 'S' (Interruptible sleep, esperando evento o I/O) y 'Z' (Zombie, finalizado pero esperando que su padre recoja su código de salida).",
                codeSnippet = "ps aux | grep nginx",
                outputSnippet = "www-data  1420  0.0  0.2  54120  8912 ?        S    09:15   0:00 nginx: worker process",
                proTip = "💡 Si buscas un proceso en ps y quieres excluir la propia línea del comando grep, usa 'ps aux | grep [n]ginx'."
            )
        ),
        "basic_processes_2" to listOf(
            theory(
                title = "Supervisión Dinámica con top",
                concept = "'top' es el monitor clásico preinstalado en todos los sistemas UNIX. Se actualiza cada 3 segundos mostrando el Load Average, uso de CPU por categorías (%us usuario, %sy sistema, %id ocioso) y la lista de procesos más demandantes.",
                codeSnippet = "top",
                outputSnippet = "top - 12:30:15 up 2 days,  3:12,  1 user,  load average: 0.15, 0.20, 0.18\nTasks: 120 total,   1 running, 119 sleeping,   0 stopped,   0 zombie\n%Cpu(s):  1.5 us,  0.5 sy,  0.0 ni, 97.8 id,  0.2 wa,  0.0 hi,  0.0 si",
                proTip = "💡 Pulsa 'q' para salir de top. Pulsa 'Shift + M' para ordenar por uso de memoria RAM y 'Shift + P' para ordenar por CPU."
            ),
            theory(
                title = "Comprender el Load Average",
                concept = "Los tres valores de Load Average corresponden a la media de carga en los últimos 1, 5 y 15 minutos. En un servidor con 4 núcleos (cores), una carga de 4.0 representa un 100% de ocupación. Valores por encima de 4.0 indican procesos en cola de espera.",
                codeSnippet = "uptime",
                outputSnippet = " 12:35:00 up 2 days,  3:17,  2 users,  load average: 0.42, 0.35, 0.28",
                proTip = "💡 Si la columna '%wa' (I/O wait) en top es alta, el procesador está esperando que discos lentos terminen de leer o escribir."
            )
        ),
        "basic_processes_3" to listOf(
            theory(
                title = "Monitor Moderno con htop",
                concept = "'htop' mejora la experiencia de top ofreciendo una interfaz a color con barras para cada núcleo individual de tu CPU, barras de memoria RAM y Swap, además de soporte para ratón y teclas de función de F1 a F10.",
                codeSnippet = "htop",
                outputSnippet = "  1  [|||||||||               28.5%]   Tasks: 45, 120 thr; 1 running\n  2  [||||                    12.0%]   Load average: 0.32 0.25 0.18\n  Mem[||||||||||||||||   1.20G/7.70G]   Uptime: 2 days, 03:20:10\n  Swp[                     0K/2.00G]",
                proTip = "💡 Pulsa 'F4' para filtrar procesos en tiempo real o 'F3' para buscar por texto."
            ),
            theory(
                title = "Vista en Árbol (Tree View F5)",
                concept = "Al pulsar la tecla 'F5' dentro de htop, los procesos se reorganizan en un árbol jerárquico que permite ver qué procesos secundarios o hilos fueron lanzados por cada servicio.",
                codeSnippet = "# Dentro de htop, pulsa F5\n# Para matar un proceso marcado, pulsa F9",
                outputSnippet = "`- systemd\n   |- systemd-journald\n   |- nginx\n   |   |- nginx (worker)\n   |   `- nginx (worker)",
                proTip = "💡 Pulsa 'F9' en htop para abrir el menú de señales y matar procesos de forma visual sin escribir su PID."
            )
        ),
        "basic_processes_4" to listOf(
            theory(
                title = "Señales UNIX con kill",
                concept = "El comando 'kill' no significa 'matar a secas'; es un emisor de señales POSIX. Por defecto, 'kill PID' envía la señal SIGTERM (15), solicitando amablemente al proceso que guarde archivos, cierre conexiones y termine de forma ordenada.",
                codeSnippet = "kill 1234\n# o especificando la señal formalmente\nkill -15 1234",
                outputSnippet = "# Si el proceso finaliza limpiamente, no devuelve ningún mensaje de error",
                proTip = "💡 Utiliza siempre SIGTERM (15) primero. Dale unos segundos al proceso antes de recurrir a señales destructivas."
            ),
            theory(
                title = "La Señal Implacable: SIGKILL (9)",
                concept = "Cuando un proceso se queda bloqueado o en bucle infinito y no responde a SIGTERM, la señal 'kill -9 PID' (SIGKILL) le ordena al kernel que elimine inmediatamente los recursos del proceso sin darle oportunidad de capturar la señal.",
                codeSnippet = "kill -9 4321",
                outputSnippet = "[1]+  Killed                  ./proceso_bloqueado",
                proTip = "💡 La señal SIGHUP ('kill -1 PID') permite recargar archivos de configuración en servicios como Nginx sin cortar las conexiones de los usuarios."
            )
        ),
        "basic_processes_5" to listOf(
            theory(
                title = "Terminar Procesos por Nombre con killall",
                concept = "'killall' busca todos los procesos cuyo nombre de ejecutable coincida exactamente y les envía la señal deseada, evitándote la molestia de consultar previamente el PID con ps aux.",
                codeSnippet = "killall firefox\n# o forzado con señal 9\nkillall -9 chrome",
                outputSnippet = "# Termina todas las instancias y ventanas abiertas de la aplicación",
                proTip = "💡 Ten cuidado con 'killall': en distros basadas en Red Hat o Debian mata por nombre, pero en Solaris tradicional apagaba la máquina completa."
            ),
            theory(
                title = "Búsqueda Flexible con pkill y pgrep",
                concept = "'pkill' permite matar procesos utilizando patrones parciales o por usuario (-u). Su contraparte 'pgrep' solo imprime los PIDs encontrados, siendo una herramienta vital para scripts de automatización.",
                codeSnippet = "pgrep -l nginx\n# matar procesos de un usuario\npkill -u invitado",
                outputSnippet = "1045 nginx\n1046 nginx",
                proTip = "💡 Antes de ejecutar 'pkill patron', prueba con 'pgrep -l patron' para verificar exactamente qué procesos coinciden con tu búsqueda."
            )
        ),
        "basic_processes_6" to listOf(
            theory(
                title = "Procesos en Segundo Plano (&)",
                concept = "Añadir el símbolo '&' al final de cualquier comando hace que la shell lo ejecute en segundo plano (background), liberando el prompt de inmediato para que continúes trabajando en la misma terminal.",
                codeSnippet = "python3 servidor.py &\n[1] 3421",
                outputSnippet = "# [1] es el número de trabajo (job); 3421 es el PID del proceso",
                proTip = "💡 Pulsa 'Ctrl + Z' para pausar (suspender) un comando pesado que olvidaste enviar al fondo con '&'."
            ),
            theory(
                title = "Gestión de Trabajos: jobs, fg y bg",
                concept = "El comando 'jobs' lista todas las tareas de la sesión. 'bg %1' reanuda una tarea pausada en segundo plano, mientras que 'fg %1' la devuelve al primer plano para que puedas interactuar con ella.",
                codeSnippet = "jobs\nfg %1",
                outputSnippet = "[1]+  Running                 python3 servidor.py &\n[2]-  Stopped                 nano notas.txt",
                proTip = "💡 Si quieres que un proceso sobreviva tras cerrar la ventana de la terminal, antepón 'nohup <comando> &' para ignorar la señal SIGHUP."
            )
        ),
        "basic_processes_7" to listOf(
            theory(
                title = "Diagnóstico de Memoria RAM con free -h",
                concept = "El comando 'free -h' lee '/proc/meminfo' para mostrar la memoria física y swap en unidades legibles (GiB/MiB). En Linux, la memoria no utilizada se aprovecha como caché de disco (buff/cache) para acelerar el sistema.",
                codeSnippet = "free -h",
                outputSnippet = "               total        used        free      shared  buff/cache   available\nMem:           7.7Gi       2.1Gi       1.2Gi       150Mi       4.4Gi       5.3Gi\nSwap:          2.0Gi          0B       2.0Gi",
                proTip = "💡 No te alarmes si 'free' es bajo. La métrica que de verdad importa es 'available', que indica cuánta RAM puede liberarse de inmediato si una app la pide."
            ),
            theory(
                title = "El Rol de la Memoria Swap",
                concept = "La Swap es un espacio en disco que el kernel usa como desborde cuando la RAM física se satura. Si el valor 'Swap: used' sube drásticamente, el sistema sufrirá caídas graves de rendimiento debido a la lentitud del almacenamiento.",
                codeSnippet = "free -m",
                outputSnippet = "               total        used        free      shared  buff/cache   available\nMem:            7920        2150        1240         150        4530        5420\nSwap:           2048           0        2048",
                proTip = "💡 Si la RAM y la Swap se llenan al 100%, interviene el 'OOM Killer' (Out Of Memory) matando el proceso más pesado para evitar que el kernel colapse."
            )
        ),
        "basic_processes_8" to listOf(
            theory(
                title = "Espacio en Particiones con df -h",
                concept = "'df -h' (Disk Free) muestra el porcentaje de espacio ocupado y disponible de cada sistema de archivos montado. La partición más importante es '/', la raíz; si llega al 100%, el sistema no podrá crear archivos temporales ni arrancar.",
                codeSnippet = "df -h",
                outputSnippet = "Filesystem      Size  Used Avail Use% Mounted on\n/dev/sda1        50G   18G   30G  38% /\n/dev/sda2       100G   45G   51G  48% /home\ntmpfs           3.9G     0  3.9G   0% /dev/shm",
                proTip = "💡 La opción 'df -i' te permite verificar si se han agotado los 'inodos', lo cual impediría crear archivos incluso si queda espacio en gigabytes."
            ),
            theory(
                title = "Auditar el Tamaño de Carpetas con du",
                concept = "A diferencia de df (que analiza particiones completas), 'du' (Disk Usage) calcula el tamaño exacto ocupado por una carpeta y sus ficheros. La combinación 'du -sh carpeta' te ofrece el resumen limpio.",
                codeSnippet = "du -sh /var/log\n# encontrar las carpetas más pesadas limitando la profundidad a 1 nivel\ndu -h --max-depth=1 /var | sort -hr | head -n 5",
                outputSnippet = "1.2G    /var/log\n3.4G    /var/lib\n1.2G    /var/log\n4.8G    /var",
                proTip = "💡 Combina 'du -h --max-depth=1' con 'sort -hr' para cazar en segundos qué directorio se está devorando el almacenamiento de tu disco."
            )
        ),
        "basic_packages_1" to listOf(
            theory(
                title = "Repositorios Oficiales y sources.list",
                concept = "En Linux, el software no se descarga de páginas de internet dudosas. Se obtiene de repositorios oficiales centralizados configurados en '/etc/apt/sources.list' y '/etc/apt/sources.list.d/'. Esto garantiza software auditado, seguro y optimizado para tu arquitectura.",
                codeSnippet = "head -n 5 /etc/apt/sources.list",
                outputSnippet = "deb http://archive.ubuntu.com/ubuntu/ noble main restricted\ndeb http://archive.ubuntu.com/ubuntu/ noble-updates main restricted\ndeb http://archive.ubuntu.com/ubuntu/ noble universe",
                proTip = "💡 El formato estándar de paquetes binarios en Debian, Ubuntu y Linux Mint es el archivo '.deb'."
            ),
            theory(
                title = "Firmas Criptográficas GPG",
                concept = "Cada repositorio está firmado digitalmente con una clave criptográfica GPG. Al ejecutar actualizaciones, APT comprueba bit a bit que el software provenga del mantenedor legítimo y no haya sido alterado por intermediarios.",
                codeSnippet = "ls /etc/apt/trusted.gpg.d/ /etc/apt/keyrings/",
                outputSnippet = "ubuntu-keyring-2018-archive.gpg  docker.gpg",
                proTip = "💡 Si un repositorio arroja 'NO_PUBKEY', APT bloqueará la instalación de paquetes de esa fuente como medida de seguridad."
            )
        ),
        "basic_packages_2" to listOf(
            theory(
                title = "La Diferencia: apt update vs upgrade",
                concept = "'sudo apt update' solo descarga las listas y catálogos de paquetes para saber qué versiones nuevas existen (NO instala nada). 'sudo apt upgrade' toma esa información, descarga las nuevas versiones de los programas que ya tienes instalados y aplica los parches.",
                codeSnippet = "sudo apt update\nsudo apt upgrade -y",
                outputSnippet = "Hit:1 http://archive.ubuntu.com/ubuntu noble InRelease\nGet:2 http://archive.ubuntu.com/ubuntu noble-updates InRelease [126 kB]\nFetched 126 kB in 1s (115 kB/s)\nReading package lists... Done\nBuilding dependency tree... Done\n12 packages can be upgraded. Run 'apt list --upgradable' to see them.",
                proTip = "💡 Si ejecutas 'apt upgrade' sin haber hecho 'apt update' primero, el sistema no sabrá de los nuevos parches y no actualizará nada."
            ),
            theory(
                title = "Actualizaciones Inteligentes con full-upgrade",
                concept = "A veces, una actualización de seguridad exige instalar una nueva librería o retirar un paquete obsoleto. 'apt full-upgrade' (antiguo dist-upgrade) tiene la inteligencia necesaria para resolver estas dependencias complejas.",
                codeSnippet = "apt list --upgradable",
                outputSnippet = "curl/noble-updates 8.5.0-2ubuntu10.1 amd64 [upgradable from: 8.5.0-2ubuntu10]\nopenssh-server/noble-updates 1:9.6p1-3ubuntu13.4 amd64 [upgradable from: 1:9.6p1-3ubuntu13.1]",
                proTip = "💡 La bandera '-y' responde 'sí' de forma automática a todas las preguntas de confirmación, ideal para automatizaciones."
            )
        ),
        "basic_packages_3" to listOf(
            theory(
                title = "Instalación de Paquetes con apt",
                concept = "El comando 'sudo apt install <paquete>' busca el software en los repositorios locales, calcula qué dependencias (librerías compartidas) faltan en tu sistema, las descarga en lote y las configura automáticamente.",
                codeSnippet = "sudo apt install htop\n# instalar múltiples herramientas en una línea\nsudo apt install -y git curl tree",
                outputSnippet = "The following NEW packages will be installed:\n  htop\n0 upgraded, 1 newly installed, 0 to remove.\nNeed to get 145 kB of archives.\nUnpacking htop ...\nSetting up htop ...",
                proTip = "💡 Puedes simular una instalación sin tocar nada en el disco usando la bandera 'sudo apt install --dry-run <paquete>'."
            ),
            theory(
                title = "Reinstalar Paquetes Dañados",
                concept = "Si un archivo ejecutable se borró por error o una librería quedó corrupta, puedes reinstalar el paquete original sobreescribiendo sus binarios con la bandera '--reinstall'.",
                codeSnippet = "sudo apt install --reinstall curl",
                outputSnippet = "0 upgraded, 0 newly installed, 1 reinstalled, 0 to remove.",
                proTip = "💡 Los ejecutables instalados por APT se colocan habitualmente en '/usr/bin/', listos para ser invocados directamente desde tu terminal."
            )
        ),
        "basic_packages_4" to listOf(
            theory(
                title = "Desinstalación Limpia: remove vs purge",
                concept = "'sudo apt remove <paquete>' elimina los archivos binarios pero conserva los archivos de configuración en '/etc/'. 'sudo apt purge <paquete>' elimina absolutamente todo: binarios y carpetas de configuración asociadas.",
                codeSnippet = "sudo apt remove apache2\n# o borrado radical al 100%\nsudo apt purge apache2",
                outputSnippet = "The following packages will be REMOVED:\n  apache2*\n(Reading database ... 185000 files and directories currently installed.)\nRemoving apache2 ...\nPurging configuration files for apache2 ...",
                proTip = "💡 Si quieres reinstalar un servicio desde cero porque tu archivo de configuración se dañó, usa 'purge' antes de volver a instalar."
            ),
            theory(
                title = "Limpieza del Sistema con autoremove y clean",
                concept = "'sudo apt autoremove' desinstala librerías que fueron instaladas automáticamente como dependencias de otros programas pero que hoy ya no son requeridas por nadie. 'sudo apt clean' borra los instaladores '.deb' cacheados en disco.",
                codeSnippet = "sudo apt autoremove\nsudo apt clean",
                outputSnippet = "The following packages will be REMOVED:\n  libapr1 libaprutil1\n0 upgraded, 0 newly installed, 2 to remove and 0 not upgraded.\nAfter this operation, 1,250 kB disk space will be freed.",
                proTip = "💡 Ejecutar 'sudo apt autoremove && sudo apt clean' periódicamente libera cientos de megabytes de espacio en disco."
            )
        ),
        "basic_packages_5" to listOf(
            theory(
                title = "Búsqueda en Repositorios con apt search",
                concept = "Si no conoces el nombre exacto de un programa, 'apt search <término>' busca coincidencias en los títulos y descripciones de todos los paquetes indexados. Si un paquete ya está instalado, mostrará la etiqueta '[installed]'.",
                codeSnippet = "apt search nginx | grep -E '^(nginx|  )'",
                outputSnippet = "nginx/noble-updates 1.24.0-2ubuntu7 amd64\n  small, powerful, scalable web/proxy server",
                proTip = "💡 Combina 'apt search' con 'grep' para acotar la búsqueda cuando los resultados son miles."
            ),
            theory(
                title = "Ficha Técnica y Dependencias con apt show",
                concept = "'apt show <paquete>' expone toda la metadata técnica: versión, tamaño de descarga, espacio instalado, mantenedor, dependencias (campo 'Depends:') y descripción oficial completa.",
                codeSnippet = "apt show curl",
                outputSnippet = "Package: curl\nVersion: 8.5.0-2ubuntu10.1\nPriority: optional\nSection: web\nInstalled-Size: 450 kB\nDepends: libc6 (>= 2.38), libcurl4 (= 8.5.0-2ubuntu10.1), zlib1g (>= 1:1.1.4)\nDescription: command line tool for transferring data with URL syntax",
                proTip = "💡 'apt list --installed' te permite obtener el listado completo de todos los paquetes instalados en tu sistema."
            )
        ),
        "basic_packages_6" to listOf(
            theory(
                title = "Instalación de Paquetes .deb con dpkg",
                concept = "'dpkg' es el gestor de bajo nivel en Debian y Ubuntu. Manipula archivos '.deb' descargados manualmente (por ejemplo Discord, Google Chrome o VS Code). La instrucción 'sudo dpkg -i paquete.deb' lo desempaqueta e instala directamente.",
                codeSnippet = "sudo dpkg -i code_amd64.deb",
                outputSnippet = "Selecting previously unselected package code.\n(Reading database ... 185200 files and directories currently installed.)\nPreparing to unpack code_amd64.deb ...\nUnpacking code (1.90.0) ...\nSetting up code (1.90.0) ...",
                proTip = "💡 dpkg no tiene acceso a internet; si faltan dependencias, la instalación fallará. Arréglalo de inmediato con 'sudo apt install -f'."
            ),
            theory(
                title = "Auditoría de Archivos con dpkg -S y -L",
                concept = "¿Quieres saber qué paquete instaló un archivo en tu sistema? Usa 'dpkg -S /ruta/archivo'. ¿Quieres saber qué archivos instaló un paquete específico en tu disco? Usa 'dpkg -L nombre_paquete'.",
                codeSnippet = "dpkg -S /bin/ls\ndpkg -L curl | head -n 5",
                outputSnippet = "coreutils: /bin/ls\n/.\n/usr\n/usr/bin\n/usr/bin/curl\n/usr/share/man/man1/curl.1.gz",
                proTip = "💡 'dpkg -l' muestra el estado de todos los paquetes. Las letras 'ii' al inicio significan 'deseado: install, estado: installed' (instalado correctamente)."
            )
        ),
        "checkpoint_basic" to listOf(
            theory(
                title = "🏆 Checkpoint Nivel Básico: Evaluación de Maestría",
                concept = "¡Has completado los 9 módulos de Fundamentos de Linux! Este examen final integra navegación FHS, permisos octales, inspección de procesos, manipulación de archivos, diagnóstico de redes con ss/curl y gestión de paquetes APT. No hay penalización por intentar, ¡demuestra tu nivel!",
                codeSnippet = "echo \"¡Listo para el Checkpoint de Nivel Básico!\"",
                outputSnippet = "¡Listo para el Checkpoint de Nivel Básico!",
                proTip = "💡 Recuerda leer atentamente si se pide ruta absoluta (/...) o relativa, y las banderas exactas de cada comando."
            )
        )
    ) + TheoriesBasicExtended.catalog
}