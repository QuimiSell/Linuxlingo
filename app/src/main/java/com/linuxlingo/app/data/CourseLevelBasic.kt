package com.linuxlingo.app.data

import com.linuxlingo.app.data.QuestionBuilders.cmd
import com.linuxlingo.app.data.QuestionBuilders.fillFlag
import com.linuxlingo.app.data.QuestionBuilders.matchCommand
import com.linuxlingo.app.data.QuestionBuilders.mc
import com.linuxlingo.app.data.QuestionBuilders.predictOutput

object CourseLevelBasic {
    val coreUnits: List<CourseUnit> = listOf(
            // ==========================================
            // UNIDAD: FUNDAMENTOS DEL SISTEMA (6 lecciones)
            // ==========================================
            CourseUnit(
                id = "basic_intro",
                title = "Fundamentos del Sistema",
                emoji = "🐧",
                description = "El kernel, distribuciones, terminal, entorno, navegación base y jerarquía FHS",
                lessons = listOf(
                    Lesson(
                        id = "basic_intro_1",
                        title = "¿Qué es Linux?",
                        description = "Conceptos básicos del sistema operativo",
                        xpReward = 10,
                        questions = listOf(
                            mc("¿Qué es Linux?", "Un kernel de código abierto", "Un navegador web", "Un editor de texto", "Un antivirus", "Linux es el kernel creado por Linus Torvalds en 1991. Es el núcleo de muchas distribuciones."),
                            mc("¿Qué significa 'código abierto'?", "Cualquiera puede ver y modificar el código", "El código es gratuito pero secreto", "Solo empresas pueden usarlo", "No se puede distribuir", "El código abierto permite examinar, modificar y distribuir el software libremente."),
                            mc("¿Cuál es el componente central de un sistema operativo Linux?", "El kernel", "El escritorio", "El navegador", "El gestor de archivos", "El kernel gestiona hardware, memoria y procesos. Todo lo demás se construye sobre él."),
                            cmd("Escribe el comando para ver el nombre del kernel del sistema:", listOf("uname -r", "uname -a"), "uname con opción de release", "uname -r muestra la versión del kernel. uname -a muestra información completa del sistema."),
                            mc("¿Quién es el creador principal del kernel Linux?", "Linus Torvalds", "Richard Stallman", "Bill Gates", "Steve Jobs", "Linus Torvalds desarrolló la primera versión de Linux en 1991."),
                            mc("¿Qué es GNU/Linux?", "La combinación del kernel Linux y utilidades GNU", "Un nuevo kernel", "Una interfaz gráfica", "Un juego", "GNU provee muchas de las utilidades básicas del sistema que corren sobre el kernel Linux."),
                            mc("¿Qué representa la mascota oficial de Linux?", "Un pingüino llamado Tux", "Un león", "Un perro", "Un zorro", "Tux es el famoso pingüino que representa a Linux."),
                            predictOutput("¿Qué imprimirá esto?", "echo Linux", "Linux", "echo Linux", "Error", "echo", "echo simplemente repite el texto."),
                            matchCommand("¿Qué término describe el núcleo del SO?", "Kernel", "Shell", "Terminal", "Navegador", "El kernel es el corazón del SO."),
                            fillFlag("Añade la bandera para ver toda la info:", "uname -", listOf("a", "all"), "Usa la 'a' de all", "-a muestra toda la información del sistema."),
                            mc("¿Linux es gratuito?", "Sí, en su gran mayoría", "No, cuesta mucho", "Solo para estudiantes", "Solo el primer mes", "El kernel y la mayoría de distros son gratis."),
                            cmd("Muestra tu usuario actual:", listOf("whoami"), "who am i", "whoami te dice qué usuario eres."),
                            mc("¿Dónde se suelen escribir los comandos?", "En la terminal o shell", "En el explorador de Windows", "En el bloc de notas", "En el navegador", "La terminal interpreta tus comandos."),
                            mc("¿Es Linux seguro?", "Sí, tiene un robusto sistema de permisos", "No, tiene muchos virus", "Igual que Windows", "Solo si no usas internet", "Su arquitectura de usuarios lo hace muy seguro."),
                            mc("¿Qué es una distribución (distro)?", "Una versión completa del SO con Linux", "Un comando", "Una marca de discos", "Un navegador", "Las distros empaquetan todo para facilitar su uso.")
                        )
                    ),
                    Lesson(
                        id = "basic_intro_2",
                        title = "Distribuciones",
                        description = "Conoce las distros más populares",
                        xpReward = 10,
                        questions = listOf(
                            mc("¿Qué es una distribución (distro) de Linux?", "Linux + software + herramientas empaquetadas", "Un tipo de hardware", "Un lenguaje de programación", "Un protocolo de red", "Una distro combina el kernel Linux con gestores de paquetes, escritorio y aplicaciones."),
                            mc("¿Cuál distro es conocida por estabilidad en servidores?", "Debian", "Arch Linux", "Kali Linux", "Pop!_OS", "Debian es famosa por su estabilidad y es la base de Ubuntu y muchas otras distros."),
                            mc("¿Qué distro usa el gestor de paquetes pacman?", "Arch Linux", "Fedora", "Mint", "openSUSE", "Arch Linux usa pacman y sigue un modelo rolling release."),
                            mc("¿Qué gestor de paquetes usa Ubuntu/Debian?", "apt", "dnf", "zypper", "pacman", "apt (y apt-get) gestiona paquetes en sistemas basados en Debian."),
                            cmd("Escribe el comando para actualizar la lista de paquetes en Debian/Ubuntu:", listOf("sudo apt update"), "apt update — actualiza índices de paquetes", "apt update descarga la lista actualizada de paquetes disponibles sin instalar nada."),
                            mc("¿Qué distro está pensada para seguridad y pentesting?", "Kali Linux", "Ubuntu", "CentOS", "Linux Mint", "Kali Linux trae herramientas preinstaladas de hacking ético."),
                            mc("¿Cuál de estas distros es recomendada para principiantes?", "Linux Mint", "Arch Linux", "Gentoo", "Slackware", "Mint tiene una interfaz muy amigable para recién llegados."),
                            mc("¿Qué empresa respalda a la distro Fedora?", "Red Hat", "Canonical", "Google", "Microsoft", "Red Hat patrocina el proyecto Fedora."),
                            predictOutput("¿Qué imprimiría?", "echo Ubuntu", "Ubuntu", "Debian", "Mint", "Error", "Solo repite la palabra Ubuntu."),
                            matchCommand("¿Qué gestor usa Fedora?", "dnf", "apt", "pacman", "zypper", "Fedora y RHEL usan dnf."),
                            mc("¿Qué distro es famosa por su instalación minimalista?", "Arch Linux", "Ubuntu", "Mint", "Fedora", "Arch Linux se instala desde la línea de comandos."),
                            fillFlag("Instala paquetes con APT usando la bandera de confirmación automática:", "sudo apt install -", listOf("y"), "y de yes", "-y responde afirmativamente a todas las preguntas."),
                            mc("¿Qué es CentOS / Rocky Linux / AlmaLinux?", "Distribuciones empresariales basadas en RHEL", "Juegos", "Gestores de ventanas", "Kernels modificados", "Son opciones muy estables y gratuitas para servidores empresariales.")
                        )
                    ),
                    Lesson(
                        id = "basic_intro_3",
                        title = "La Terminal y Shortcuts",
                        description = "Domina la línea de comandos y sus atajos clave",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Qué hace el atajo Ctrl+C en la terminal?", "Cancela o interrumpe el comando en ejecución", "Copia texto al portapapeles", "Cierra la ventana", "Limpia la pantalla", "Ctrl+C envía la señal SIGINT para detener el proceso inmediatamente."),
                            cmd("Escribe el comando para limpiar la pantalla de la terminal:", listOf("clear"), "clear", "clear limpia la pantalla para una vista despejada."),
                            mc("¿Qué hace el atajo Ctrl+L?", "Limpia la pantalla (equivalente al comando clear)", "Bloquea la terminal", "Lista archivos", "Cierra la sesión", "Ctrl+L es un atajo rápido para limpiar la vista sin teclear clear."),
                            cmd("Muestra el historial de comandos ejecutados:", listOf("history"), "history", "history lista los comandos que has tecleado anteriormente."),
                            mc("¿Qué tecla autocompleta nombres de comandos y archivos en la terminal?", "Tab", "Espacio", "Enter", "Shift", "La tecla Tab ahorra tiempo y evita errores tipográficos al autocompletar."),
                            cmd("Sal de la sesión actual de la terminal:", listOf("exit"), "exit", "exit cierra la sesión de shell actual."),
                            fillFlag("Suspende y envía el comando actual al segundo plano con:", "Ctrl+", listOf("Z", "z"), "Z", "Ctrl+Z suspende el proceso actual liberando la terminal."),
                            mc("¿Qué flecha del teclado te permite ver el comando anterior?", "Flecha arriba", "Flecha abajo", "Flecha derecha", "Flecha izquierda", "La flecha arriba navega hacia atrás en el historial de comandos."),
                            matchCommand("Interrumpir un comando en ejecución", "Ctrl+C", "Ctrl+Z", "Ctrl+D", "Ctrl+A", "Ctrl+C envía la señal de interrupción."),
                            predictOutput("¿Qué ocurre tras ejecutar 'clear'?", "clear", "La pantalla queda limpia con el prompt arriba", "Se borran tus archivos", "Se apaga el equipo", "Error", "clear solo despeja la vista de la terminal.")
                        )
                    ),
                    Lesson(
                        id = "basic_intro_4",
                        title = "Variables de Entorno y Configuración",
                        description = "Comprende variables clave como USER, HOME y PATH",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Qué es una variable de entorno en Linux?", "Un valor dinámico que afecta el comportamiento de los programas", "Un archivo de texto", "Un hardware de red", "Un comando reservado", "Las variables de entorno almacenan datos de configuración para shells y procesos."),
                            cmd("Muestra el valor de la variable de entorno USER:", listOf("echo \$USER"), "echo con el signo de dólar y USER", "echo \$USER imprime el nombre del usuario actualmente conectado."),
                            mc("¿Qué símbolo precede al nombre de una variable para obtener su valor en la shell?", "\$", "@", "#", "&", "El signo de dólar '\$' expande el valor de la variable en Bash."),
                            cmd("Muestra el directorio personal del usuario actual usando su variable:", listOf("echo \$HOME"), "echo \$HOME", "\$HOME contiene la ruta absoluta a tu carpeta personal."),
                            mc("¿Para qué sirve la variable PATH?", "Indica los directorios donde la shell busca comandos ejecutables", "Almacena tus contraseñas", "Guarda el historial de navegación", "Controla la fecha del sistema", "PATH es una lista de carpetas separadas por dos puntos ':' donde se buscan programas."),
                            cmd("Exporta una variable de entorno llamada APP con el valor 'production':", listOf("export APP=production", "export APP=\"production\""), "export APP=production", "export hace que la variable esté disponible para procesos hijos."),
                            predictOutput("¿Qué imprimirá este comando?", "echo \$SHELL", "/bin/bash", "bash", "shell", "Error", "\$SHELL indica la ruta al intérprete de comandos actual."),
                            matchCommand("Ver todas las variables de entorno activas", "env", "pwd", "ls", "ps", "env o printenv muestran la lista de variables exportadas."),
                            fillFlag("Define y exporta la variable MODE con valor test:", "export MODE=", listOf("test"), "test", "export MODE=test define la variable en el entorno."),
                            mc("¿En qué archivo de tu home se suelen configurar variables permanentes de Bash?", "~/.bashrc", "/etc/hosts", "/tmp/env", "/var/log", "~/.bashrc se ejecuta cada vez que abres una terminal interactiva.")
                        )
                    ),
                    Lesson(
                        id = "basic_terminal_1",
                        title = "pwd, ls y cd: Navegación Base",
                        description = "Aprende a ubicarte y moverte en el sistema de archivos",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Qué significa 'pwd'?", "Print Working Directory", "Program With Data", "Password Change", "Process With Details", "pwd imprime la ruta absoluta del directorio donde estás posicionado."),
                            cmd("Escribe el comando para mostrar tu directorio actual:", listOf("pwd"), "3 letras: pwd", "pwd te devuelve tu ubicación exacta."),
                            mc("¿Qué hace el comando 'ls'?", "Lista los archivos y carpetas del directorio", "Borra el directorio", "Cambia el directorio", "Copia archivos", "ls (list) muestra los elementos contenidos en el directorio actual o especificado."),
                            cmd("Cambia al directorio raíz del sistema:", listOf("cd /"), "cd /", "La barra '/' es la cúspide de todo el árbol de archivos en Linux."),
                            mc("¿Cómo retrocedes un nivel al directorio padre?", "cd ..", "cd -", "cd ~", "cd /", "Los dos puntos '..' representan siempre el directorio inmediatamente superior."),
                            cmd("Retrocede un nivel en la jerarquía de directorios:", listOf("cd .."), "cd .. con dos puntos", "cd .. sube al directorio padre."),
                            mc("¿Qué representa la tilde '~' en la terminal?", "El directorio personal (home) del usuario actual", "El directorio temporal", "La papelera", "El directorio raíz", "~ es un alias directo hacia /home/tu_usuario."),
                            cmd("Regresa a tu directorio personal usando la tilde:", listOf("cd ~"), "cd ~", "cd ~ o simplemente 'cd' te devuelve a tu home."),
                            mc("¿Qué hace el comando 'cd -'?", "Regresa al directorio donde estabas inmediatamente antes", "Va a la raíz", "Borra la carpeta", "Cierra la sesión", "cd - funciona como el botón 'Atrás' del navegador web."),
                            fillFlag("Regresa al directorio previo con el atajo de guión:", "cd ", listOf("-"), "un guión", "cd - te regresa al directorio anterior de trabajo.")
                        )
                    ),
                    Lesson(
                        id = "basic_filesystem_2",
                        title = "La Jerarquía FHS del Sistema",
                        description = "Entiende el propósito de /, /etc, /var, /usr, /tmp y /dev",
                        xpReward = 20,
                        questions = listOf(
                            mc("¿Qué significa FHS en Linux?", "Filesystem Hierarchy Standard", "Fast Hardware System", "File Hosting Service", "Free Home Software", "El FHS estandariza la ubicación de archivos y carpetas en todas las distros."),
                            mc("¿Qué directorio contiene los archivos de configuración global del sistema?", "/etc", "/home", "/var", "/tmp", "/etc contiene archivos de configuración como passwd, hosts, fstab y resoluciones de red."),
                            mc("¿Qué almacena el directorio /var?", "Datos variables que cambian continuamente como logs y bases de datos", "Archivos de arranque", "El kernel", "Las contraseñas de red", "/var contiene información dinámica como /var/log/syslog o /var/www/."),
                            mc("¿Qué contiene el directorio /tmp?", "Archivos temporales que suelen limpiarse automáticamente", "Los scripts permanentes", "El código fuente del kernel", "Tus fotos personales", "/tmp almacena datos temporales creados por aplicaciones."),
                            cmd("Lista los contenidos del directorio de logs del sistema:", listOf("ls /var/log"), "ls /var/log", "ls /var/log te permite inspeccionar los registros del sistema operativo."),
                            mc("¿Qué tipo de archivos residen en /dev?", "Nodos especiales que representan dispositivos de hardware (discos, puertos, terminales)", "Archivos de desarrollador", "Programas de usuario", "Variables", "En Linux 'todo es un archivo', incluidos los discos como /dev/sda."),
                            mc("¿Dónde se encuentran los programas ejecutables esenciales del sistema?", "/usr/bin y /bin", "/etc/bin", "/tmp/bin", "/home/bin", "/usr/bin aloja la inmensa mayoría de comandos que utilizas diariamente."),
                            matchCommand("Punto de montaje estándar para discos externos o memorias USB", "/media o /mnt", "/etc", "/var", "/dev", "/media y /mnt son las carpetas estándar para montar dispositivos de almacenamiento."),
                            fillFlag("Directorio virtual que contiene información del kernel y procesos en tiempo real:", "/", listOf("proc"), "proc de procesos", "/proc es un sistema de archivos virtual en memoria RAM."),
                            predictOutput("Si estás en /var/log y ejecutas 'cd ..', ¿dónde terminas?", "pwd", "/var", "/", "/home", "Error", "El directorio padre de /var/log es /var.")
                        )
                    )
                )
            ),
            // ==========================================
            // UNIDAD: NAVEGACIÓN Y RUTAS FHS (8 lecciones)
            // ==========================================
            CourseUnit(
                id = "basic_filesystem",
                title = "Navegación y Rutas FHS",
                emoji = "🧭",
                description = "Listados avanzados con ls, direccionamiento de rutas y búsquedas con find",
                lessons = listOf(
                    Lesson(
                        id = "basic_nav_1",
                        title = "ls: Listado y Archivos Ocultos (-a)",
                        description = "Revela dotfiles de configuración como .bashrc y el contenido oculto",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Cómo se identifica un archivo oculto (dotfile) en sistemas Linux?", "Su nombre comienza con un punto (ejemplo: .bashrc)", "Tiene extensión .hidden", "Aparece en color rojo", "Está guardado en /tmp", "Cualquier archivo o carpeta cuyo nombre empiece con un punto se considera oculto por la shell."),
                            cmd("Lista todos los archivos del directorio actual incluyendo los ocultos:", listOf("ls -a", "ls -A", "ls -la", "ls -al"), "Usa ls con la bandera -a", "ls -a (all) muestra absolutamente todos los archivos, incluidos '.' y '..'."),
                            mc("¿Cuál es la diferencia entre 'ls -a' y 'ls -A'?", "ls -A omite el directorio actual '.' y el padre '..', pero muestra los demás ocultos", "ls -A solo funciona en servidores", "ls -a borra los ocultos", "No hay diferencia", "La bandera -A (almost-all) es más limpia porque no te muestra '.' ni '..' repetidos."),
                            cmd("Lista los archivos ocultos omitiendo el '.' y '..' con la bandera casi-todos:", listOf("ls -A"), "ls con bandera -A mayúscula", "ls -A muestra todos los dotfiles omitiendo '.' y '..'."),
                            mc("¿Para qué sirven habitualmente los archivos ocultos en tu carpeta personal (~)?", "Almacenan configuraciones personalizadas de programas y de la shell (ej. .bashrc, .gitconfig)", "Son virus del sistema", "Son archivos dañados", "Son copias de seguridad de Windows", "La mayoría de herramientas guardan sus preferencias en dotfiles dentro de tu \$HOME."),
                            fillFlag("Bandera para ver archivos ocultos en ls:", "ls -", listOf("a"), "Bandera a de all", "ls -a es el comando universal para destapar dotfiles."),
                            predictOutput("Si creas un archivo llamado '.secreto.txt' y ejecutas solo 'ls', ¿qué ocurre?", "ls", "El archivo .secreto.txt no se muestra en la salida", "Aparece con una advertencia", "El archivo se borra", "Error de comando", "Al comenzar con un punto, 'ls' normal lo filtra automáticamente a menos que uses -a."),
                            matchCommand("Bandera de ls para mostrar todos los archivos incluyendo . y ..", "-a", "-l", "-h", "-t", "-a incluye todo."),
                            matchCommand("Bandera de ls para mostrar archivos ocultos excluyendo . y ..", "-A", "-a", "-r", "-S", "-A (almost-all) omite . y .."),
                            mc("¿Qué comando te permite crear rápidamente un archivo oculto llamado '.configuracion'?", "touch .configuracion", "hidden .configuracion", "ls .configuracion", "pwd .configuracion", "Cualquier comando que cree un archivo con un punto inicial generará un dotfile.")
                        )
                    ),
                    Lesson(
                        id = "basic_nav_2",
                        title = "ls -l y ls -lh: Formato Detallado y Tamaños Humanos",
                        description = "Inspecciona permisos, propietario, fechas y tamaños en KB/MB con -lh",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Qué formato muestra el comando 'ls -l'?", "Un listado detallado de 7 columnas con permisos, enlaces, dueño, grupo, tamaño, fecha y nombre", "Una lista de procesos", "Solo nombres en una columna", "Una gráfica de disco", "El formato largo (-l) expone toda la metadata POSIX de cada elemento."),
                            cmd("Lista los archivos en formato largo detallado:", listOf("ls -l"), "ls con bandera -l", "ls -l (long format) es una de las instrucciones más utilizadas en Linux."),
                            mc("¿Qué problema tiene la columna de tamaño en 'ls -l' estándar?", "Muestra el tamaño en bytes puros sin formatear, lo que dificulta leer archivos grandes", "Está en megabytes obligatorios", "No muestra el tamaño", "Siempre dice 0", "Un archivo de 5 GB se muestra como 5368709120 bytes, resultando ilegible a simple vista."),
                            cmd("Lista en formato largo mostrando los tamaños en unidades legibles (KB, MB, GB):", listOf("ls -lh", "ls -l -h"), "Combina banderas -l y -h", "La bandera -h (human-readable) convierte los bytes a K, M o G."),
                            mc("En la primera columna de 'ls -l' (ej. '-rw-r--r--'), ¿qué indica el primer carácter '-', 'd' o 'l'?", "El tipo de archivo: '-' archivo regular, 'd' directorio, 'l' enlace simbólico", "El usuario dueño", "La fecha", "El tamaño", "El primer carácter identifica la naturaleza del nodo en el sistema de archivos."),
                            fillFlag("Bandera de ls para formatear tamaños en K, M, G legibles por humanos:", "ls -l", listOf("h", "-h"), "Bandera h de human", "-h hace que tamaños como 1048576 se muestren como 1.0M."),
                            predictOutput("Si una línea de 'ls -l' comienza con la letra 'd', ¿qué tipo de elemento es?", "ls -l", "Un directorio (carpeta)", "Un archivo descargado", "Un disco duro", "Un archivo de texto", "La 'd' al inicio de los permisos significa directory."),
                            mc("¿Qué representan la tercera y cuarta columna en la salida de 'ls -l'?", "El usuario propietario y el grupo propietario del archivo", "El tamaño y la fecha", "La IP y el puerto", "El número de líneas y palabras", "Indican quién es el dueño (user) y a qué grupo pertenece."),
                            cmd("Combina banderas para ver archivos ocultos y formato detallado con tamaños legibles:", listOf("ls -lah", "ls -lha", "ls -alh", "ls -ahl", "ls -hal", "ls -hla", "ls -al -h", "ls -la -h"), "Combina l, a y h", "ls -lah es el comando maestro preferido por administradores."),
                            matchCommand("Bandera de ls para formato largo detallado", "-l", "-h", "-a", "-r", "-l activa el formato largo de 7 columnas.")
                        )
                    ),
                    Lesson(
                        id = "basic_nav_3",
                        title = "ls -lt y ls -lhS: Ordenamiento por Fecha y Tamaño",
                        description = "Ordena elementos por última modificación con -t o por peso en disco con -S",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Qué bandera de 'ls' ordena los archivos según su fecha de última modificación?", "-t (time)", "-d", "-f", "-m", "ls -t coloca en la parte superior los archivos modificados más recientemente."),
                            cmd("Lista los archivos en formato largo ordenados por fecha de modificación (los más recientes primero):", listOf("ls -lt", "ls -tl", "ls -l -t"), "Combina banderas -l y -t", "ls -lt te permite ver de inmediato qué archivo fue creado o modificado hace instantes."),
                            mc("¿Qué bandera permite INVERTIR el orden de cualquier listado de 'ls'?", "-r (reverse)", "-i", "-v", "-u", "-r invierte el criterio: si ordenas por tiempo, los más antiguos saldrán arriba o abajo según convenga."),
                            cmd("Lista por fecha de modificación en orden invertido (los más recientes AL FINAL de la terminal):", listOf("ls -ltr", "ls -lrt", "ls -rtl", "ls -trl"), "Combina l, t y r", "ls -ltr es comodísimo porque los archivos recién modificados quedan al final de tu pantalla, junto al prompt."),
                            mc("¿Qué bandera de 'ls' ordena los archivos de mayor a menor tamaño (peso en disco)?", "-S (S mayúscula de Size)", "-s", "-w", "-b", "-S mayúscula ordena la lista según el tamaño de los ficheros."),
                            cmd("Lista los archivos con formato largo y tamaños legibles ordenados de mayor a menor peso:", listOf("ls -lhS", "ls -lSh", "ls -hlS", "ls -Shl"), "Combina l, h y S", "ls -lhS te muestra arriba del todo los archivos más gigantescos del directorio."),
                            fillFlag("Bandera de ls para invertir el orden de la salida:", "ls -lt", listOf("r", "-r"), "Bandera r de reverse", "-r invierte el orden natural o temporal del listado."),
                            predictOutput("Si ejecutas 'ls -lhSr', ¿en qué parte de la terminal aparecerá el archivo más pesado?", "ls -lhSr", "Al final de la lista (abajo del todo)", "Al principio", "No aparece", "En el medio", "Al invertir (-r) el orden de tamaño (-S), el más grande queda al final de la pantalla."),
                            matchCommand("Ordenar archivos por fecha de modificación", "-t", "-S", "-a", "-h", "-t ordena por tiempo."),
                            matchCommand("Ordenar archivos por tamaño de mayor a menor", "-S", "-t", "-r", "-l", "-S mayúscula ordena por tamaño en bytes.")
                        )
                    ),
                    Lesson(
                        id = "basic_nav_4",
                        title = "Rutas Absolutas vs Relativas: Direccionamiento Preciso",
                        description = "Aprende a direccionar caminos desde la raíz / o desde tu posición actual",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Cuál es la regla de oro para identificar una ruta ABSOLUTA en Linux?", "Siempre comienza obligatoriamente con la barra raíz '/'", "Comienza con una letra de unidad como C:", "Tiene más de 10 caracteres", "Termina en .txt", "Una ruta absoluta parte de la raíz / y es inequívoca sin importar dónde estés parado."),
                            mc("¿Qué es una ruta RELATIVA?", "Una ruta que parte desde tu directorio de trabajo actual y no comienza con '/'", "Una ruta de internet", "Un enlace roto", "Una ruta temporal", "Las rutas relativas dependen de tu ubicación activa (ej. 'Documentos/notas.txt' o '../fotos')."),
                            cmd("Muévete al directorio de configuración '/etc/nginx' usando su ruta absoluta:", listOf("cd /etc/nginx"), "cd con la ruta que inicia en /", "cd /etc/nginx te traslada allí directamente sin importar en qué carpeta te encuentres."),
                            mc("Si estás en '/home/usuario' y quieres entrar a su subcarpeta 'Descargas', ¿cuál es la ruta relativa?", "cd Descargas (o cd ./Descargas)", "cd /Descargas", "cd ~Descargas", "cd //Descargas", "No necesitas escribir la ruta absoluta completa; basta con el nombre de la subcarpeta."),
                            cmd("Entra a la subcarpeta 'proyectos' ubicada dentro de tu directorio actual usando ruta relativa:", listOf("cd proyectos", "cd ./proyectos"), "cd proyectos", "Al no poner '/' al inicio, la shell busca 'proyectos' dentro de la carpeta actual."),
                            fillFlag("Carácter raíz que debe encabezar toda ruta absoluta en Linux:", "raíz: ", listOf("/"), "La barra inclinada /", "Toda ruta absoluta comienza invariablemente en la raíz /."),
                            predictOutput("Si estás en '/home/usuario' y ejecutas por error 'cd /Descargas' con barra al inicio, ¿qué ocurre?", "cd /Descargas", "Error: 'No such file or directory' porque busca Descargas en la raíz /", "Entra a tus descargas", "Crea la carpeta", "Se borra la carpeta", "La barra inicial busca '/Descargas' directamente en la cima del sistema, donde no existe."),
                            matchCommand("Ruta que funciona idénticamente desde cualquier punto del sistema", "Ruta absoluta", "Ruta relativa", "Ruta temporal", "Ruta virtual", "Las rutas absolutas no dependen de tu ubicación actual."),
                            matchCommand("Ruta más corta calculada con respecto a la carpeta donde estás", "Ruta relativa", "Ruta absoluta", "Ruta estática", "Ruta física", "Las rutas relativas ahorran escribir paths largos cuando estás cerca del destino."),
                            mc("¿Qué símbolo representa explícitamente el 'directorio actual' en una ruta relativa?", "Un solo punto '.'", "Dos puntos '..'", "El asterisco '*'", "La tilde '~'", "El punto solo './' hace referencia explícita al directorio activo.")
                        )
                    ),
                    Lesson(
                        id = "basic_nav_5",
                        title = "Atajos de Navegación: cd .., cd ~ y cd -",
                        description = "Domina el botón atrás con cd -, subir múltiples niveles y volver a tu home",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Qué representan los dos puntos consecutivos '..' en la navegación por terminal?", "El directorio padre inmediatamente superior", "El directorio raíz", "La carpeta oculta", "El disco duro externo", "Los dos puntos '..' permiten escalar un nivel hacia arriba en el árbol jerárquico."),
                            cmd("Sube un nivel hacia el directorio padre usando cd:", listOf("cd .."), "cd ..", "cd .. te sube a la carpeta contenedora."),
                            cmd("Sube DOS niveles jerárquicos de golpe en un solo comando:", listOf("cd ../.."), "cd ../..", "Puedes encadenar '../..' para subir tantos niveles como necesites sin ejecutar cd varias veces."),
                            mc("¿Qué hace el comando 'cd -' (cd con un guión)?", "Regresa al directorio de trabajo donde estabas inmediatamente antes (como el botón Atrás)", "Borra el directorio", "Apaga la terminal", "Va a la raíz", "cd - lee la variable \$OLDPWD e intercambia entre tus dos ubicaciones más recientes."),
                            cmd("Vuelve inmediatamente a la carpeta donde estabas trabajando hace un momento con el atajo de guión:", listOf("cd -"), "cd -", "cd - es comodísimo para alternar rápidamente entre dos carpetas lejanas."),
                            mc("¿Qué ocurre si ejecutas el comando 'cd' a secas sin ningún argumento ni ruta?", "Te lleva directamente a tu carpeta personal (\$HOME / ~)", "Da un error de sintaxis", "Borra la pantalla", "Muestra la ayuda", "'cd' sin argumentos equivale a escribir 'cd ~' o 'cd \$HOME'."),
                            fillFlag("Atajo de cd para alternar con el directorio previo:", "cd ", listOf("-"), "Un guión", "cd - te regresa al directorio anterior imprimiendo su ruta."),
                            predictOutput("Si estás en '/var/log/nginx' y ejecutas 'cd ../..', ¿en qué directorio terminas?", "cd ../..", "/var", "/", "/var/log", "/home", "Subes dos niveles: de nginx a log, y de log a /var."),
                            matchCommand("Comando para volver a tu carpeta personal desde cualquier lugar", "cd ~ (o cd a secas)", "cd ..", "cd -", "cd /", "cd ~ o cd solo te devuelven a tu home."),
                            matchCommand("Comando para ir directamente a la raíz de todo el sistema", "cd /", "cd ~", "cd ..", "cd -", "La barra / representa la raíz.")
                        )
                    ),
                    Lesson(
                        id = "basic_nav_6",
                        title = "which, whereis y type: Localización de Ejecutables",
                        description = "Descubre qué binario se ejecuta al escribir un comando y su ruta en el PATH",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Cuál es la función del comando 'which'?", "Indica la ruta exacta del archivo binario ejecutable que se invocará en el \$PATH", "Muestra quién está conectado", "Descarga programas", "Cambia el usuario", "which busca en las carpetas de tu \$PATH y te dice qué fichero exacto se ejecutará al tipear el comando."),
                            cmd("Averigua la ruta exacta donde reside el binario del comando 'python3':", listOf("which python3"), "which python3", "which python3 suele responder con '/usr/bin/python3'."),
                            mc("¿Qué diferencia hay entre 'which' y 'whereis'?", "whereis busca no solo el binario, sino también los archivos de manual (man) y código fuente", "which solo busca virus", "whereis solo funciona en servidores", "No tienen diferencia", "whereis ofrece una visión más amplia: binario, manuales en /usr/share/man y fuentes."),
                            cmd("Localiza los binarios y páginas de manual del comando 'grep' usando whereis:", listOf("whereis grep"), "whereis grep", "whereis grep te devuelve la ruta del ejecutable y la ruta de sus manuales."),
                            mc("¿Para qué sirve el comando interno de bash 'type'?", "Te dice si un comando es un binario externo, un alias, una función o un built-in de la shell", "Para medir tu velocidad al escribir", "Para cambiar fuentes", "Para borrar texto", "type comando revela si 'cd' es un comando interno de bash o un ejecutable en disco."),
                            cmd("Comprueba la naturaleza del comando 'cd' usando type:", listOf("type cd"), "type cd", "type cd te confirmará que 'cd is a shell builtin' (está integrado en la propia shell)."),
                            fillFlag("Comando estándar de 5 letras para saber la ruta del ejecutable en el PATH:", "", listOf("which"), "which", "which es fundamental para saber si estás ejecutando el binario del sistema o uno local."),
                            predictOutput("Si ejecutas 'which cd', ¿por qué en muchas distros no devuelve ninguna ruta en /bin?", "which cd", "Porque 'cd' es una orden interna de la shell (builtin) y no un archivo independiente en disco", "Porque cd no existe", "Porque está roto", "Porque no tienes permisos", "cd debe ejecutarse dentro de la propia shell del proceso actual; no puede ser un binario externo."),
                            matchCommand("Comando para encontrar la ruta del ejecutable que correrá la shell", "which", "whereis", "type", "find", "which rastrea las rutas del \$PATH."),
                            matchCommand("Comando para saber si una orden es un alias o un built-in", "type", "which", "ls", "pwd", "type clasifica el tipo de comando.")
                        )
                    ),
                    Lesson(
                        id = "basic_nav_7",
                        title = "find: Búsqueda de Archivos por Nombre (-name)",
                        description = "Rastrea archivos en todo el disco duro por nombre exacto o con comodines",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Cuál es la función del comando 'find' en Linux?", "Buscar archivos y directorios en tiempo real recorriendo recursivamente el árbol de disco", "Descargar cosas de internet", "Editar fotos", "Configurar la IP", "find es el motor de búsqueda más potente de UNIX, evaluando condiciones en tiempo real."),
                            cmd("Busca dentro del directorio actual todos los archivos llamados 'config.json':", listOf("find . -name config.json", "find -name config.json", "find . -name \"config.json\"", "find . -name 'config.json'"), "find . -name config.json", "find <ruta> -name <patrón> inicia el rastreo en esa carpeta y sus subcarpetas."),
                            mc("¿Cuál es la diferencia entre la bandera '-name' y '-iname' en find?", "-iname no distingue entre mayúsculas y minúsculas (case-insensitive)", "-iname busca solo imágenes", "-name es más lento", "No tienen diferencia", "-iname 'foto.jpg' encontrará Foto.JPG, FOTO.jpg y foto.jpg."),
                            cmd("Busca en el directorio actual cualquier archivo que termine en '.log' usando comodines:", listOf("find . -name \"*.log\"", "find . -name '*.log'", "find . -name *.log"), "Usa comillas para proteger el asterisco: find . -name \"*.log\"", "Entrecomillar \"*.log\" evita que la shell expanda el asterisco antes de que find lo reciba."),
                            mc("¿Por qué se recomienda entrecomillar patrones con comodines como \"*.txt\" en find?", "Para evitar que la shell expanda el asterisco localmente antes de pasárselo a find", "Para que se vea más bonito", "Porque si no da error de sintaxis", "Para buscar en internet", "Si tienes archivos .txt en la carpeta actual, bash los expandiría y find recibiría argumentos rotos."),
                            cmd("Busca archivos llamados 'index.html' ignorando mayúsculas y minúsculas en la carpeta actual:", listOf("find . -iname \"index.html\"", "find . -iname index.html", "find . -iname 'index.html'", "find -iname index.html"), "Usa la bandera -iname", "find . -iname index.html coincidirá con Index.html o INDEX.HTML."),
                            fillFlag("Bandera de find para buscar por nombre distinguiendo mayúsculas:", "find . -", listOf("name", "-name"), "name", "-name evalúa coincidencia exacta de nombre."),
                            predictOutput("Si ejecutas 'find / -name notas.txt' como usuario común, ¿por qué salen líneas 'Permission denied'?", "find / -name notas.txt", "Porque intenta leer carpetas del sistema como /root a las que tu usuario no tiene acceso", "Porque el disco está dañado", "Porque notas.txt es ilegal", "Error de red", "Al buscar desde la raíz /, find atraviesa directorios restringidos de root."),
                            matchCommand("Bandera de find para búsqueda insensible a mayúsculas", "-iname", "-name", "-type", "-size", "-iname ignora mayúsculas/minúsculas."),
                            cmd("Busca 'notas.txt' desde la raíz '/' silenciando los errores de 'Permission denied' hacia /dev/null:", listOf("find / -name notas.txt 2>/dev/null", "find / -name \"notas.txt\" 2>/dev/null", "find / -name 'notas.txt' 2>/dev/null", "find / -name notas.txt 2> /dev/null"), "Usa: find / -name notas.txt 2>/dev/null", "2>/dev/null redirige la salida de error estándar (stderr) al dispositivo nulo para ver solo resultados limpios.")
                        )
                    ),
                    Lesson(
                        id = "basic_nav_8",
                        title = "find Avanzado: Filtros por Tipo y Tamaño (-type, -size)",
                        description = "Filtra exclusivamente carpetas (-type d), archivos (-type f) o ficheros mayores a 100M",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Qué bandera de find permite filtrar exclusivamente por tipo de elemento?", "-type", "-kind", "-format", "-is", "La opción -type te permite filtrar solo archivos regulares, directorios o enlaces simbólicos."),
                            cmd("Busca únicamente DIRECTORIOS (-type d) cuyo nombre sea 'backup' en el directorio actual:", listOf("find . -type d -name \"backup\"", "find . -type d -name backup", "find . -type d -name 'backup'", "find . -name backup -type d", "find . -name \"backup\" -type d"), "Usa: find . -type d -name \"backup\"", "-type d restringe la búsqueda exclusivamente a carpetas (directorios)."),
                            mc("En 'find -type ...', ¿qué letras representan archivos regulares y enlaces simbólicos respectivamente?", "'f' para archivos regulares (file) y 'l' para enlaces simbólicos (link)", "'a' y 'e'", "'r' y 's'", "'d' y 'c'", "-type f encuentra archivos ordinarios; -type l encuentra symlinks."),
                            cmd("Busca únicamente ARCHIVOS regulares (-type f) que terminen en '.sh' en tu directorio actual:", listOf("find . -type f -name \"*.sh\"", "find . -type f -name '*.sh'", "find . -type f -name *.sh", "find . -name \"*.sh\" -type f"), "Combina -type f y -name \"*.sh\"", "Garantiza que no coincidan carpetas que por casualidad terminen con esa extensión."),
                            mc("¿Cómo se expresan archivos de más de 100 Megabytes en la bandera '-size' de find?", "+100M", ">100M", "100MB+", "max 100M", "El prefijo '+' significa 'mayor que' y 'M' representa Megabytes (+100M)."),
                            cmd("Encuentra en '/var/log' todos los archivos regulares (-type f) mayores a 50 Megabytes:", listOf("find /var/log -type f -size +50M", "find /var/log -size +50M -type f", "find /var/log -size +50M"), "find /var/log -type f -size +50M", "Es la técnica clásica para encontrar qué archivo de log está llenando tu disco."),
                            mc("¿Qué prefijo se usa en '-size' para buscar archivos MENORES a cierto tamaño?", "El signo menos '-' (ejemplo: -size -10k)", "El signo '<'", "min", "under", "El prefijo '-' busca ficheros con tamaño inferior al indicado."),
                            fillFlag("Letra de -type para buscar exclusivamente directorios (carpetas):", "find . -type ", listOf("d"), "Letra d de directory", "-type d solo evalúa carpetas."),
                            predictOutput("Si ejecutas 'find . -type f -size +1G', ¿qué resultados obtendrás?", "find . -type f -size +1G", "Todos los archivos que pesen más de 1 Gigabyte en esa ruta", "Archivos de exactamente 1 GB", "Carpetas vacías", "Error", "+1G filtra archivos mayores a 1 Gigabyte."),
                            matchCommand("Filtro de find para buscar archivos que pesen más de 100 Megabytes", "-size +100M", "-size -100M", "-type 100M", "-name +100M", "El prefijo '+' en -size indica 'mayor que' (ej. +100M para mayores a 100 MB).")
                        )
                    )
                )
            ),
            // ==========================================
            // UNIDAD: MANIPULACIÓN DE ARCHIVOS (7 lecciones)
            // ==========================================
            CourseUnit(
                id = "basic_file_ops",
                title = "Manipulación de Archivos",
                emoji = "📁",
                description = "Crear, copiar, mover, renombrar, borrar y crear enlaces",
                lessons = listOf(
                    Lesson(
                        id = "basic_file_ops_1",
                        title = "touch: Creación de Archivos y Marcas de Tiempo",
                        description = "Crea archivos vacíos y actualiza timestamps",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Qué hace 'touch archivo.txt' si el archivo NO existe previamente?", "Crea un archivo vacío de 0 bytes", "Da un error", "Abre un editor", "Borra el archivo", "touch crea un archivo vacío inmediatamente si no existía."),
                            mc("¿Qué hace 'touch archivo.txt' si el archivo YA existe?", "Actualiza su fecha y hora de modificación sin alterar el contenido", "Lo borra y recrea", "Da error", "Lo duplica", "touch actualiza el timestamp del archivo a la hora actual sin tocar sus datos."),
                            cmd("Crea un archivo vacío llamado 'servidor.conf':", listOf("touch servidor.conf"), "touch servidor.conf", "touch genera el archivo listo para configuración."),
                            cmd("Crea dos archivos a la vez llamados 'app.js' y 'styles.css':", listOf("touch app.js styles.css", "touch styles.css app.js"), "touch con dos nombres", "touch acepta múltiples nombres de archivo en un solo comando."),
                            matchCommand("Crear varios archivos vacíos simultáneamente", "touch a.txt b.txt c.txt", "mkdir a b c", "cp a b", "cat a b", "touch genera todos los archivos indicados en la misma orden."),
                            cmd("Actualiza la fecha de modificación del archivo 'readme.txt':", listOf("touch readme.txt"), "touch readme.txt", "touch actualiza la marca temporal del archivo existente."),
                            mc("¿Ocupa espacio de almacenamiento un archivo recién creado con touch?", "Ocupa 0 bytes de datos (solo la entrada de inodo en el directorio)", "Ocupa 4 Kilobytes siempre", "Ocupa 1 Megabyte", "Depende del disco", "Un archivo creado con touch tiene tamaño 0 hasta que se le escriba contenido."),
                            fillFlag("Comando para crear archivos vacíos de 0 bytes:", "", listOf("touch"), "palabra touch", "touch es el comando estándar para inicializar archivos."),
                            predictOutput("Si ejecutas 'touch nota.txt' y luego 'ls -l nota.txt', ¿qué tamaño en bytes muestra?", "touch nota.txt && ls -l nota.txt", "0", "1024", "4096", "Error", "El tamaño inicial de un archivo recién creado con touch es exactamente 0 bytes."),
                            mc("¿Por qué los sistemas de compilación como make usan touch?", "Para forzar la recompilación actualizando la marca de tiempo de un archivo", "Para borrar código viejo", "Para acelerar la CPU", "Para comprimir binarios", "touch actualiza las fechas para que las herramientas detecten cambios recientes.")
                        )
                    ),
                    Lesson(
                        id = "basic_file_ops_2",
                        title = "mkdir y mkdir -p: Creación de Directorios y Árboles",
                        description = "Crea carpetas y estructuras jerárquicas anidadas",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Qué significan las siglas del comando 'mkdir'?", "Make Directory (crear directorio)", "Move Kernel Directory", "Mount Disk Root", "Manage Kernel Item", "mkdir crea una o varias carpetas en el sistema."),
                            cmd("Crea un directorio llamado 'proyectos':", listOf("mkdir proyectos"), "mkdir proyectos", "mkdir crea la carpeta en el directorio de trabajo actual."),
                            mc("¿Qué ocurre si ejecutas 'mkdir carpeta' y la carpeta YA existe?", "La terminal responde con un error: File exists", "Se borra la anterior", "Se crea carpeta_2", "Se renombra", "mkdir falla intencionalmente para evitar sobreescrituras accidentales."),
                            mc("¿Qué bandera de mkdir permite crear rutas anidadas intermedias sin error?", "-p (parents)", "-r", "-f", "-a", "mkdir -p padre/hijo/nieto crea automáticamente toda la cadena de carpetas intermedias faltantes."),
                            cmd("Crea la estructura anidada 'app/backend/src' de una sola vez:", listOf("mkdir -p app/backend/src", "mkdir -p app/backend/src/"), "mkdir -p app/backend/src", "La bandera -p (parents) genera toda la jerarquía de carpetas."),
                            cmd("Crea dos carpetas llamadas 'imagenes' y 'videos' en un solo comando:", listOf("mkdir imagenes videos", "mkdir videos imagenes"), "mkdir con dos argumentos", "mkdir acepta múltiples nombres de carpeta separados por espacio."),
                            fillFlag("Bandera de mkdir para crear carpetas padre intermedias sin error:", "mkdir -", listOf("p", "-p"), "letra p de parents", "-p evita errores si las carpetas intermedias no existen."),
                            matchCommand("Crear una jerarquía completa de carpetas de una sola vez", "mkdir -p a/b/c", "mkdir a/b/c", "touch -p a/b/c", "cp -r a/b/c", "mkdir -p es la forma estándar de inicializar árboles de proyectos."),
                            predictOutput("Si ejecutas 'mkdir -p existente' sobre una carpeta que ya existe, ¿qué sucede?", "mkdir -p existente", "No hace nada y termina con éxito (sin error)", "Da error: File exists", "La borra", "Error de kernel", "-p silencia el error si el directorio ya existía previamente."),
                            cmd("Crea un directorio llamado 'backup' mostrando un mensaje de confirmación (-v) en pantalla:", listOf("mkdir -v backup", "mkdir --verbose backup"), "mkdir con bandera -v de verbose", "-v (verbose) imprime un mensaje por cada directorio creado.")
                        )
                    ),
                    Lesson(
                        id = "basic_file_ops_3",
                        title = "cp: Copiado de Archivos y Copia Recursiva (-r)",
                        description = "Duplica archivos y carpetas completas con seguridad",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Cuál es la sintaxis correcta del comando 'cp'?", "cp origen destino", "cp destino origen", "cp archivo", "cp -to origen destino", "cp toma la fuente u origen primero y el objetivo o destino después."),
                            cmd("Copia 'config.txt' como 'config.bak':", listOf("cp config.txt config.bak"), "cp config.txt config.bak", "Genera un duplicado exacto en config.bak."),
                            mc("¿Qué bandera es obligatoria para copiar un directorio y todo su contenido?", "-r o -R (recursiva)", "-f", "-v", "-p", "La opción -r (recursiva) es imprescindible para copiar carpetas completas."),
                            cmd("Copia la carpeta 'datos' a 'datos_backup' recursivamente:", listOf("cp -r datos datos_backup", "cp -r datos/ datos_backup/", "cp -r datos/ datos_backup", "cp -r datos datos_backup/", "cp -R datos datos_backup"), "cp -r datos datos_backup", "Duplica todo el árbol de archivos."),
                            mc("¿Qué bandera pide confirmación interactiva antes de sobreescribir un archivo existente?", "-i (interactive)", "-f", "-u", "-v", "-i (interactive) pregunta antes de sobreescribir para evitar pérdida de datos."),
                            mc("¿Qué bandera preserva los permisos originales, fechas y propietarios al copiar?", "-p (preserve)", "-f", "-x", "-m", "-p mantiene timestamps y modos de permisos idénticos al original."),
                            cmd("Copia 'app.py' dentro del directorio '/opt/':", listOf("cp app.py /opt/", "cp app.py /opt", "cp app.py /opt/app.py"), "cp app.py /opt/", "Copia el archivo manteniendo su nombre dentro de /opt/."),
                            matchCommand("Copiar preservando todos los atributos y enlaces (modo archivo)", "cp -a", "cp -f", "cp -s", "cp -u", "cp -a (archive) es el estándar para backups completos con permisos intactos."),
                            fillFlag("Bandera recursiva de cp para copiar carpetas:", "cp -", listOf("r", "R", "-r", "-R"), "letra r", "-r permite copiar carpetas completas."),
                            predictOutput("Si copias un archivo sobre otro existente sin la bandera -i, ¿qué ocurre?", "cp a.txt b.txt", "El destino se sobreescribe silenciosamente", "Pide confirmación siempre", "Da error", "Se cancela", "En shells estándar de Linux, cp sobreescribe sin preguntar a menos que se use -i.", simulationContext = "file:a.txt=nuevo;file:b.txt=viejo")
                        )
                    ),
                    Lesson(
                        id = "basic_file_ops_4",
                        title = "mv: Mover y Renombrar Archivos en un Paso",
                        description = "Traslada archivos entre carpetas o cambia sus nombres",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Cómo se renombra un archivo en la terminal de Linux?", "Con el comando mv", "Con el comando rename únicamente", "Con el comando rn", "Con cp", "En Linux, renombrar y mover son la misma operación a nivel de sistema de archivos."),
                            cmd("Renombra 'viejo.txt' a 'nuevo.txt':", listOf("mv viejo.txt nuevo.txt"), "mv viejo.txt nuevo.txt", "Cambia el nombre en el mismo directorio."),
                            cmd("Mueve 'informe.pdf' a la carpeta 'Documentos/':", listOf("mv informe.pdf Documentos/", "mv informe.pdf Documentos"), "mv informe.pdf Documentos/", "Traslada el archivo al interior del directorio."),
                            mc("¿Requiere 'mv' una bandera especial recursiva (-r) para mover carpetas enteras?", "No, mv mueve directorios enteros sin necesidad de -r", "Sí, siempre requiere -r", "Solo si están vacías", "Solo en root", "A diferencia de cp y rm, mv no necesita -r para mover carpetas completas."),
                            mc("¿Qué bandera de mv evita sobreescribir un archivo de destino si ya existe?", "-n (no-clobber)", "-f", "-i", "-b", "-n (no-clobber) impide sobreescribir archivos existentes de forma silenciosa."),
                            cmd("Mueve todos los archivos terminados en .log al directorio /tmp/:", listOf("mv *.log /tmp/", "mv *.log /tmp"), "mv *.log /tmp/", "El comodín * captura todos los archivos con extensión .log."),
                            matchCommand("Bandera interactiva de mv para pedir confirmación al sobreescribir", "-i", "-f", "-v", "-n", "-i pregunta antes de sobreescribir."),
                            fillFlag("Bandera para forzar el movimiento sobreescribiendo sin preguntar:", "mv -", listOf("f", "-f"), "letra f de force", "-f fuerza la operación ignorando avisos interactivos."),
                            predictOutput("Si haces 'mv nota.txt notas/resumen.txt', ¿qué ocurre?", "mv nota.txt notas/resumen.txt && ls notas", "Se mueve adentro de notas con el nuevo nombre resumen.txt", "Se queda en el mismo lugar", "Crea una copia y deja el original", "Da error de sintaxis", "mv puede mover de carpeta y cambiar el nombre simultáneamente.", simulationContext = "file:nota.txt=hola;dir:/home/usuario/notas"),
                            mc("¿Por qué mover un archivo dentro de la misma partición es casi instantáneo?", "Porque solo se actualiza la entrada del directorio sin copiar los datos físicos", "Porque se comprime", "Porque usa la memoria RAM", "Porque no se valida", "Mover en el mismo disco solo actualiza el puntero del inodo.")
                        )
                    ),
                    Lesson(
                        id = "basic_file_ops_5",
                        title = "rm: Eliminación Segura de Archivos y Confirmación (-i)",
                        description = "Elimina archivos sin papelera con total precaución",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿A dónde van los archivos borrados con el comando 'rm' en la terminal?", "Se eliminan definitivamente, no hay papelera de reciclaje", "A la papelera del escritorio", "A la carpeta /tmp", "A /var/trash", "rm desvincula los datos inmediatamente; no existe recuperación nativa por papelera."),
                            cmd("Elimina el archivo innecesario 'temporal.txt':", listOf("rm temporal.txt"), "rm temporal.txt", "Elimina el archivo del sistema."),
                            mc("¿Qué hace la bandera '-i' en rm?", "Pregunta confirmación antes de borrar cada archivo", "Borra ignorando errores", "Borra solo imágenes", "Borra archivos invisibles", "rm -i añade una capa de seguridad interactiva preguntando yes/no."),
                            cmd("Borra de forma interactiva el archivo crítico 'clave.pem':", listOf("rm -i clave.pem"), "rm -i clave.pem", "El sistema preguntará si deseas confirmar la eliminación antes de proceder."),
                            cmd("Elimina tres archivos a la vez llamados 'log1.txt', 'log2.txt' y 'log3.txt':", listOf("rm log1.txt log2.txt log3.txt"), "rm con los tres archivos", "rm acepta múltiples archivos separados por espacio."),
                            mc("¿Qué bandera de rm muestra en pantalla el nombre de cada archivo conforme es borrado?", "-v (verbose)", "-s", "-m", "-d", "-v detalla en la salida estándar cada elemento eliminado."),
                            cmd("Elimina todos los archivos temporales con extensión '.tmp' del directorio actual:", listOf("rm *.tmp", "rm ./*.tmp"), "rm *.tmp", "El comodín * selecciona todos los archivos que coincidan con la extensión."),
                            matchCommand("Bandera de confirmación interactiva para evitar borrados accidentales", "-i", "-f", "-r", "-v", "-i pregunta 'y/n' antes de borrar cada archivo."),
                            fillFlag("Bandera de rm para ver en pantalla cada archivo eliminado:", "rm -", listOf("v", "-v"), "letra v de verbose", "-v (verbose) detalla la eliminación."),
                            mc("¿Por qué muchos administradores configuran un alias 'alias rm=\"rm -i\"' en su .bashrc?", "Para obligar a la terminal a pedir confirmación y prevenir borrados fatales", "Porque acelera el disco", "Porque libera más espacio", "Para cifrar el borrado", "Un alias con -i previene errores tipográficos irreversibles.")
                        )
                    ),
                    Lesson(
                        id = "basic_file_ops_6",
                        title = "rmdir y rm -rf: Eliminación de Directorios y Precauciones",
                        description = "Borra carpetas vacías o árboles enteros con rm -rf",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Qué comando se diseñó exclusivamente para eliminar directorios VACÍOS?", "rmdir", "rm", "deldir", "cleardir", "rmdir falla intencionalmente si el directorio contiene archivos o subcarpetas."),
                            cmd("Elimina la carpeta vacía llamada 'descargas_viejas':", listOf("rmdir descargas_viejas"), "rmdir descargas_viejas", "rmdir remueve el directorio si no tiene contenido."),
                            mc("Si intentas ejecutar 'rmdir carpeta' y la carpeta tiene archivos dentro, ¿qué sucede?", "Falla con error: Directory not empty", "Borra todo sin avisar", "Mueve los archivos al home", "Se cuelga la terminal", "rmdir es una herramienta de seguridad que solo opera sobre carpetas vacías."),
                            mc("¿Qué combinación de banderas en rm borra una carpeta y todo su contenido forzosamente?", "rm -rf (recursive + force)", "rm -d", "rm -k", "rm -p", "rm -rf es destructivo e irreversible; elimina directorios enteros sin pedir confirmación."),
                            cmd("Elimina recursivamente la carpeta 'cache' y todo su contenido:", listOf("rm -rf cache", "rm -r cache", "rm -rf cache/", "rm -r cache/", "rm -fr cache"), "rm -rf cache", "Borra el directorio y todos sus elementos internos."),
                            mc("¿Qué peligro extremo tiene ejecutar 'rm -rf /' con permisos de superusuario root?", "Destruye todo el sistema operativo borrando todas las particiones montadas", "Limpia la memoria RAM", "Reinicia la computadora", "No hace nada", "Borra todos los archivos del sistema de forma catastrófica e irrecuperable."),
                            mc("¿Qué bandera de rm fuerza el borrado ignorando archivos inexistentes y sin preguntar nunca?", "-f (force)", "-i", "-r", "-v", "-f ignora avisos de archivos protegidos y no muestra error si el archivo no existía."),
                            matchCommand("Comando seguro que solo borra carpetas si están vacías", "rmdir", "rm -rf", "touch", "mkdir", "rmdir garantiza que no borrarás datos por error al remover carpetas."),
                            fillFlag("Combinación típica de banderas para borrar una carpeta y su contenido forzosamente:", "rm -", listOf("rf", "fr", "-rf", "-fr"), "letras rf", "rm -rf es la combinación más potente y peligrosa de borrado."),
                            predictOutput("¿Qué protección tienen las versiones modernas de rm contra 'rm -rf /'?", "rm -rf /", "Falla indicando que preservar la raíz (--preserve-root) está activo", "Borra todo sin avisar", "Pide contraseña de nuevo", "Solo borra archivos vacíos", "Las versiones modernas incluyen --preserve-root por defecto para evitar destruir el sistema por accidente.")
                        )
                    ),
                    Lesson(
                        id = "basic_file_ops_7",
                        title = "ln -s y ln: Enlaces Simbólicos y Enlaces Duros",
                        description = "Crea accesos directos (symlinks) y enlaces a inodos",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Qué es un enlace simbólico (symlink) en Linux?", "Un archivo especial que apunta a la ruta de otro archivo (como un acceso directo)", "Una copia idéntica independiente", "Un archivo comprimido", "Un archivo temporal", "Un symlink contiene únicamente la ruta hacia el archivo destino."),
                            mc("¿Qué comando y bandera se utilizan para crear un enlace simbólico?", "ln -s", "ln", "link", "symlink", "La bandera -s (symbolic) indica que el enlace debe ser simbólico."),
                            cmd("Crea un enlace simbólico llamado 'app' que apunte a '/opt/programa/bin':", listOf("ln -s /opt/programa/bin app"), "ln -s destino enlace", "ln -s destino nombre_enlace crea el acceso directo."),
                            mc("¿Qué ocurre si borras el archivo original al que apuntaba un enlace simbólico?", "El enlace queda roto (dangling symlink) y dará error al abrirlo", "El enlace se borra solo", "Se convierte en un archivo normal", "Se restaura el original", "El symlink sigue existiendo en el disco, pero apunta a una ruta inexistente."),
                            mc("¿Cómo identificas un enlace simbólico en la primera columna de 'ls -l'?", "Comienza con la letra 'l' y muestra una flecha '->' hacia el destino", "Comienza con 'd'", "Comienza con '-'", "Se muestra en color rojo", "La salida típica es: lrwxrwxrwx 1 user user 15 enlace -> destino."),
                            mc("¿Qué es un enlace duro (hard link)?", "Una entrada de directorio adicional que apunta exactamente al mismo inodo físico en disco", "Un archivo protegido contra escritura", "Un acceso directo", "Un script", "Los enlaces duros comparten el mismo contenido e inodo físico; si borras uno, el otro sigue vivo."),
                            cmd("Crea un enlace duro de 'archivo.txt' llamado 'archivo_link.txt':", listOf("ln archivo.txt archivo_link.txt"), "ln sin bandera -s", "ln sin banderas crea un hard link hacia el mismo inodo."),
                            mc("¿Pueden los enlaces duros apuntar a directorios o cruzar diferentes particiones de disco?", "No, los enlaces duros no cruzan particiones ni se permiten en directorios", "Sí, sin problema", "Solo si eres root", "Solo en memorias USB", "Los inodos son locales a cada partición, por lo que un hard link no puede cruzar discos."),
                            matchCommand("Comando para crear un acceso directo simbólico", "ln -s", "ln", "cp -s", "mv -s", "ln -s es el estándar universal en Linux para symlinks."),
                            fillFlag("Bandera para forzar el reemplazo de un enlace simbólico previo:", "ln -s", listOf("f", "-f"), "letra f de force", "-sf reemplaza un enlace previo si ya existía.")
                        )
                    )
                )
            ),
            // ==========================================
            // UNIDAD: LECTURA E INSPECCIÓN DE ARCHIVOS (6 lecciones)
            // ==========================================
            CourseUnit(
                id = "basic_file_view",
                title = "Lectura e Inspección de Archivos",
                emoji = "📄",
                description = "Visualizar, paginar, inspeccionar extremos y contar métricas de texto",
                lessons = listOf(
                    Lesson(
                        id = "basic_file_view_1",
                        title = "cat y tac: Visualización y Concatenación de Texto",
                        description = "Muestra contenido completo en orden normal e invertido",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Qué significan las siglas del comando 'cat'?", "Concatenate (concatenar y mostrar)", "Create Application Text", "Copy And Transfer", "Check All Tracks", "cat concatena archivos y muestra su contenido en la salida estándar."),
                            cmd("Muestra en pantalla el contenido del archivo 'saludo.txt':", listOf("cat saludo.txt"), "cat saludo.txt", "cat imprime el texto completo en tu terminal."),
                            mc("¿Qué bandera de cat numera todas las líneas de salida?", "-n", "-b", "-l", "-e", "cat -n añade números correlativos al inicio de cada línea."),
                            cmd("Muestra el contenido de 'script.sh' numerando cada una de sus líneas:", listOf("cat -n script.sh"), "cat -n script.sh", "cat -n facilita la lectura de código y scripts."),
                            mc("¿Cómo puedes concatenar 'parte1.txt' y 'parte2.txt' en un nuevo archivo 'completo.txt'?", "cat parte1.txt parte2.txt > completo.txt", "copy parte1 parte2", "cat -merge", "mv parte1 parte2", "cat une múltiples archivos secuencialmente y con '>' rediriges el flujo."),
                            cmd("Une 'cabecera.txt' y 'cuerpo.txt' en el archivo 'documento.txt':", listOf("cat cabecera.txt cuerpo.txt > documento.txt"), "cat cabecera.txt cuerpo.txt > documento.txt", "cat concatena ambos archivos en orden hacia el destino."),
                            mc("¿Qué hace el comando 'tac' (cat al revés)?", "Imprime el archivo de abajo hacia arriba (última línea primero)", "Borra el archivo", "Traduce el texto", "Busca virus", "tac invierte el orden vertical de las líneas del archivo."),
                            cmd("Muestra 'registro.txt' de forma invertida (última línea arriba de todo):", listOf("tac registro.txt"), "tac registro.txt", "tac imprime las líneas en orden cronológico inverso."),
                            matchCommand("Comando para mostrar archivos numerando líneas", "cat -n", "tac", "less", "head", "cat -n es muy usado para inspección rápida de código."),
                            fillFlag("Bandera de cat para numerar líneas en pantalla:", "cat -", listOf("n"), "letra n de number", "-n numera todas las líneas de salida.")
                        )
                    ),
                    Lesson(
                        id = "basic_file_view_2",
                        title = "less: Paginador Interactivo para Archivos Grandes",
                        description = "Navega archivos gigantescos sin saturar la terminal",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Por qué NO es recomendable usar 'cat' sobre un archivo de log de 2 Gigabytes?", "Porque intentará vaciar todo el archivo en pantalla saturando la memoria y la terminal", "Porque borra el archivo", "Porque reinicia la PC", "Porque requiere permisos de root", "cat no pagina; arroja millones de líneas que congelan la consola."),
                            cmd("Abre de forma paginada e interactiva el archivo '/var/log/syslog':", listOf("less /var/log/syslog"), "less /var/log/syslog", "less carga únicamente las líneas visibles en pantalla."),
                            mc("¿Qué tecla debes presionar para SALIR del paginador less y volver a la shell?", "La tecla 'q' (quit)", "Ctrl+Alt+Supr", "La barra espaciadora", "Enter", "Presionar 'q' cierra less inmediatamente sin alterar nada."),
                            mc("¿Cómo buscas una palabra hacia adelante dentro de un archivo abierto en less?", "Escribiendo '/palabra' y presionando Enter", "Con Ctrl+F", "Con Alt+S", "Con Shift+B", "La barra '/' inicia la búsqueda interactiva hacia adelante en less y vim."),
                            mc("Estando en less, tras buscar una palabra con '/', ¿cómo saltas a la SIGUIENTE coincidencia?", "Presionando la tecla 'n' (next)", "Presionando Tab", "Presionando espacio", "Presionando Escape", "'n' va a la siguiente ocurrencia; 'N' (mayúscula) va a la anterior."),
                            cmd("Abre el archivo '/etc/services' con el paginador less:", listOf("less /etc/services"), "less /etc/services", "less te permite explorar cómodamente la lista de puertos del sistema."),
                            mc("¿Consume mucha memoria RAM abrir un archivo inmenso con less?", "No, solo carga en RAM la porción de texto que cabe en tu ventana de terminal", "Sí, consume todo el disco", "Depende del formateo", "Solo si es root", "less es ultra eficiente porque lee el archivo bajo demanda."),
                            matchCommand("Tecla para salir inmediatamente de less", "q", "x", "c", "Esc", "Presionar 'q' (quit) regresa al prompt de la shell."),
                            fillFlag("Comando paginador interactivo estándar de Linux:", "", listOf("less"), "palabra less", "El dicho popular dice: 'less is more'."),
                            predictOutput("¿Qué comando histórico dio origen a 'less' pero tenía el defecto de no permitir retroceder?", "man", "more", "view", "nano", "Error", "'more' fue el primer paginador, pero no permitía subir con flechas; 'less' resolvió eso.")
                        )
                    ),
                    Lesson(
                        id = "basic_file_view_3",
                        title = "head: Inspección de Líneas Iniciales",
                        description = "Lee cabeceras y las primeras líneas de un archivo",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Cuántas líneas iniciales imprime el comando 'head' por defecto si no especificas banderas?", "10 líneas", "5 líneas", "20 líneas", "1 línea", "head imprime de forma predeterminada las primeras 10 líneas de un archivo."),
                            cmd("Muestra las primeras 10 líneas del archivo '/etc/passwd':", listOf("head /etc/passwd"), "head /etc/passwd", "head imprime la cabecera de cuentas de usuario."),
                            mc("¿Qué bandera permite cambiar el número de líneas mostradas en head?", "-n (number)", "-l", "-c", "-p", "head -n 5 muestra exactamente las primeras 5 líneas."),
                            cmd("Muestra únicamente las primeras 5 líneas del archivo 'datos.csv':", listOf("head -n 5 datos.csv", "head -5 datos.csv"), "head -n 5 datos.csv", "-n limita la salida a 5 filas."),
                            cmd("Inspecciona la primera línea (cabecera de columnas) de 'ventas.csv':", listOf("head -n 1 ventas.csv", "head -1 ventas.csv"), "head -n 1 ventas.csv", "Ideal para inspeccionar nombres de columnas en datasets."),
                            mc("¿Qué bandera permite leer una cantidad exacta de bytes en lugar de líneas con head?", "-c (bytes)", "-b", "-k", "-m", "head -c 100 muestra los primeros 100 bytes del archivo."),
                            matchCommand("Comando para inspeccionar la parte superior de un archivo", "head", "tail", "cat", "wc", "head inspecciona la cabeza o inicio del archivo."),
                            fillFlag("Bandera de head para especificar la cantidad de líneas:", "head -", listOf("n"), "letra n de number", "-n define el número de líneas."),
                            predictOutput("Si un archivo tiene solo 3 líneas y ejecutas 'head archivo.txt', ¿qué muestra?", "head archivo.txt", "Las 3 líneas completas sin error", "10 líneas con espacios vacíos", "Error: EOF", "Nada", "Si el archivo tiene menos de 10 líneas, head muestra todas las que existan."),
                            cmd("Muestra las primeras 20 líneas del archivo '/var/log/dpkg.log':", listOf("head -n 20 /var/log/dpkg.log"), "head -n 20 /var/log/dpkg.log", "Útil para revisar las primeras instalaciones registradas.")
                        )
                    ),
                    Lesson(
                        id = "basic_file_view_4",
                        title = "tail y tail -f: Monitoreo de Logs en Vivo",
                        description = "Inspecciona el final de archivos y sigue logs en tiempo real",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Cuántas líneas finales muestra el comando 'tail' por defecto?", "10 líneas", "5 líneas", "20 líneas", "1 línea", "Al igual que head, tail muestra por defecto las últimas 10 líneas."),
                            cmd("Muestra las últimas 10 líneas del archivo '/var/log/syslog':", listOf("tail /var/log/syslog"), "tail /var/log/syslog", "Muestra los eventos más recientes registrados en la bitácora."),
                            mc("¿Qué bandera legendaria permite seguir un archivo de log EN VIVO a medida que se escriben nuevas líneas?", "-f (follow)", "-l", "-w", "-r", "tail -f mantiene la terminal abierta mostrando eventos en tiempo real."),
                            cmd("Monitorea en tiempo real los registros de '/var/log/auth.log':", listOf("tail -f /var/log/auth.log"), "tail -f /var/log/auth.log", "tail -f es la herramienta reina de monitoreo de servidores."),
                            mc("¿Cómo detienes el monitoreo en vivo de 'tail -f' para volver al prompt?", "Presionando el atajo de teclado Ctrl+C", "Presionando 'q'", "Escribiendo exit", "Cerrando la ventana", "Ctrl+C envía la señal de interrupción SIGINT terminando tail de forma segura."),
                            cmd("Muestra las últimas 50 líneas de '/var/log/nginx/access.log':", listOf("tail -n 50 /var/log/nginx/access.log"), "tail -n 50 ruta", "-n 50 expande la ventana de inspección a las últimas 50 líneas."),
                            mc("¿Qué diferencia hay entre '-f' y '-F' en el comando tail?", "'-F' sigue el log incluso si el archivo rota o se renombra (logrotate)", "Son idénticas", "'-F' borra el log", "'-F' cifra el log", "-F (follow with retry) rastrea el nombre de archivo a través de rotaciones."),
                            matchCommand("Bandera para monitorear eventos en tiempo real a medida que ocurren", "-f", "-n", "-s", "-v", "tail -f es la orden para seguimiento en vivo."),
                            fillFlag("Bandera de tail para seguir un log en vivo:", "tail -", listOf("f"), "letra f de follow", "-f mantiene la escucha activa."),
                            cmd("Combina mostrar las últimas 25 líneas y seguir en vivo el archivo 'app.log':", listOf("tail -n 25 -f app.log", "tail -f -n 25 app.log", "tail -25f app.log"), "tail -n 25 -f app.log", "Muestra el contexto previo y se queda escuchando en vivo.")
                        )
                    ),
                    Lesson(
                        id = "basic_file_view_5",
                        title = "wc: Conteo de Líneas, Palabras y Bytes",
                        description = "Calcula métricas estadísticas de contenido de texto",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Qué significan las siglas del comando 'wc'?", "Word Count (contador de palabras)", "Web Client", "Write Command", "Window Control", "wc cuenta líneas, palabras y caracteres en archivos de texto."),
                            mc("Si ejecutas 'wc archivo.txt' sin banderas, ¿qué 3 valores imprime en ese orden?", "Líneas, palabras y bytes", "Bytes, palabras y líneas", "Letras, párrafos y páginas", "Tamaño, fecha y dueño", "wc imprime columnas: líneas (newlines), palabras y bytes totales."),
                            cmd("Cuenta únicamente la cantidad de LÍNEAS del archivo '/etc/passwd':", listOf("wc -l /etc/passwd"), "wc -l /etc/passwd", "-l cuenta los saltos de línea (ideal para contar usuarios o registros)."),
                            mc("¿Qué bandera de wc cuenta el número total de PALABRAS en un archivo?", "-w (words)", "-l", "-c", "-m", "wc -w calcula las palabras separadas por espacios en blanco."),
                            cmd("Cuenta la cantidad de palabras del archivo 'ensayo.txt':", listOf("wc -w ensayo.txt"), "wc -w ensayo.txt", "wc -w te indica el recuento de palabras."),
                            mc("¿Qué bandera de wc cuenta la cantidad de CARACTERES o BYTES?", "-c (bytes) o -m (characters)", "-b", "-w", "-k", "-c cuenta bytes; con texto UTF-8 multibyte, -m cuenta caracteres reales."),
                            cmd("Cuenta cuántos archivos hay en la carpeta actual combinando 'ls' con 'wc -l' mediante un pipe:", listOf("ls | wc -l"), "ls | wc -l", "El pipe '|' pasa la salida de ls a wc para contar líneas de archivos."),
                            matchCommand("Bandera de wc para contar únicamente líneas", "-l", "-w", "-c", "-m", "wc -l es uno de los filtros más utilizados en scripts."),
                            fillFlag("Bandera de wc para contar líneas:", "wc -", listOf("l"), "letra l de lines", "-l filtra solo el recuento de líneas."),
                            predictOutput("Si ejecutas 'echo \"hola mundo linux\" | wc -w', ¿qué imprime?", "wc -w", "3", "1", "16", "Error", "El texto contiene 3 palabras separadas por espacios.")
                        )
                    ),
                    Lesson(
                        id = "basic_file_view_6",
                        title = "file y stat: Tipo Real de Archivo e Inodos",
                        description = "Descubre el formato real por firma y consulta inodos",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Depende Linux de la extensión del archivo (.txt, .png, .exe) para saber cómo procesarlo?", "No, Linux analiza el contenido interno y cabeceras mágicas (magic numbers)", "Sí, igual que Windows", "Solo si eres root", "Solo en particiones NTFS", "Las extensiones en Linux son solo conveniencias para humanos; el SO lee la firma interna."),
                            cmd("Determina el formato real del archivo 'misterio' usando el comando 'file':", listOf("file misterio"), "file misterio", "file analiza las cabeceras mágicas y te revela el tipo exacto."),
                            mc("Si ejecutas 'file script.sh', ¿qué tipo de salida devuelve típicamente?", "POSIX shell script, ASCII text executable", "Virus", "Archivo zip", "Imagen PNG", "file identifica el intérprete de shell y la codificación de caracteres."),
                            cmd("Determina el tipo del binario ejecutable '/bin/ls':", listOf("file /bin/ls"), "file /bin/ls", "file te indicará que es un ejecutable ELF de 64 bits para arquitectura x86_64 o ARM."),
                            mc("¿Qué comando muestra la ficha técnica más profunda de un archivo incluyendo su número de inodo y bloques?", "stat", "ls", "file", "pwd", "stat proporciona la radiografía forense completa del archivo."),
                            cmd("Inspecciona todos los metadatos forenses del archivo 'servidor.conf' con stat:", listOf("stat servidor.conf"), "stat servidor.conf", "stat muestra tamaño, bloques, permisos octales, inodo y las 3 marcas de tiempo."),
                            mc("¿Cuáles son las 3 marcas de tiempo principales que reporta el comando stat?", "Access (acceso), Modify (modificación de datos) y Change (cambio de metadatos)", "Creación, borrado y guardado", "Lectura, escritura y red", "Hora local, UTC y GMT", "stat registra atime (lectura), mtime (contenido) y ctime (permisos/dueño)."),
                            matchCommand("Comando para identificar el formato real de un archivo sin importar su extensión", "file", "stat", "ls", "cat", "file detecta binarios ELF, texto UTF-8, scripts, imágenes, etc."),
                            fillFlag("Comando para consultar inodos y metadatos de bajo nivel:", "", listOf("stat"), "palabra stat", "stat (status) es fundamental para análisis forense."),
                            predictOutput("Si renombras un archivo PNG como 'foto.txt' y ejecutas 'file foto.txt', ¿qué dice?", "file foto.txt", "PNG image data", "ASCII text", "Error", "Corrupt file", "file detecta la firma PNG sin dejarse engañar por la extensión falsa.")
                        )
                    )
                )
            ),
            // ==========================================
            // UNIDAD: PERMISOS Y SEGURIDAD (5 lecciones)
            // ==========================================
            CourseUnit(
                id = "basic_permissions",
                title = "Permisos y Seguridad",
                emoji = "🔒",
                description = "El modelo rwx, notación octal, simbólica y gestión de dueños",
                lessons = listOf(
                    Lesson(
                        id = "basic_permissions_1",
                        title = "El Modelo de Permisos: Usuarios, Grupos y Notación rwx",
                        description = "Comprende la seguridad UNIX y la lectura de ls -l",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Cuáles son las 3 categorías de usuarios que define el modelo de seguridad en Linux?", "User (dueño), Group (grupo) y Others (otros/mundo)", "Admin, User e Invitado", "Root, Sistema y Aplicación", "Local, Remoto y Virtual", "Linux divide los permisos en 3 tríadas: usuario propietario (u), grupo (g) y otros (o)."),
                            mc("¿Qué significan las tres letras de permisos 'r', 'w' y 'x'?", "Read (lectura), Write (escritura) y Execute (ejecución)", "Run, Wait y Exit", "Root, Web y XML", "Read, Write y eXport", "r permite leer el contenido, w permite modificarlo/borrarlo, y x permite ejecutarlo como programa."),
                            predictOutput("En la salida '-rwxr-xr--', ¿qué permisos tiene el usuario propietario?", "ls -l", "Lectura, escritura y ejecución (rwx)", "Solo lectura", "Solo ejecución", "Error", "La primera tríada tras el guión es 'rwx', correspondiente al propietario."),
                            mc("En la notación de permisos (ej. drwxr-xr-x), ¿qué indica el primer carácter de la izquierda?", "El tipo de archivo: '-' para regular, 'd' para directorio y 'l' para symlink", "El tamaño", "El nivel de seguridad", "El disco", "El primer carácter siempre define la naturaleza del elemento en el sistema de archivos."),
                            mc("¿Qué significa el permiso de EJECUCIÓN ('x') cuando se aplica a un DIRECTORIO?", "Permite entrar a él con 'cd' y acceder a sus archivos", "Permite borrarlo", "Permite cambiarle el nombre", "Permite comprimirlo", "Sin el permiso 'x' en una carpeta, ningún usuario puede ingresar con 'cd' a ella."),
                            cmd("Inspecciona los permisos detallados de todos los archivos de la carpeta actual:", listOf("ls -l"), "ls -l", "ls -l expone la columna de 10 caracteres de permisos para cada archivo."),
                            mc("Si un archivo tiene permisos '-rw-r--r--', ¿puede un usuario del grupo MODIFICAR su contenido?", "No, el grupo solo tiene permiso 'r--' (lectura únicamente)", "Sí, todos pueden", "Solo si es root", "Solo con sudo", "La segunda tríada 'r--' indica que los miembros del grupo no tienen permiso 'w' de escritura."),
                            matchCommand("Categoría que representa a todos los demás usuarios del sistema", "Others (o)", "User (u)", "Group (g)", "Root", "Others (o) aplica a cualquier cuenta que no sea el dueño ni pertenezca al grupo."),
                            fillFlag("Letra que representa el permiso de lectura en la terminal:", "", listOf("r"), "letra r de read", "La letra 'r' habilita la lectura de datos."),
                            predictOutput("¿Qué permisos tiene 'otros' en un archivo con modo '-rw-rw----'?", "ls -l", "Ningún permiso (acceso totalmente bloqueado)", "Lectura", "Escritura", "Ejecución", "Los 3 últimos guiones '---' indican ausencia total de permisos para terceros.")
                        )
                    ),
                    Lesson(
                        id = "basic_permissions_2",
                        title = "chmod en Notación Octal (755, 644, 700, 600)",
                        description = "Asigna permisos absolutos con valores numéricos",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Cuáles son los valores numéricos correspondientes a 'r', 'w' y 'x' en la notación octal?", "r=4, w=2, x=1", "r=1, w=2, x=3", "r=3, w=2, x=1", "r=100, w=10, x=1", "Cada permiso tiene un peso binario: Read vale 4, Write vale 2, y Execute vale 1."),
                            mc("Si sumas lectura (4) + escritura (2), ¿qué valor numérico octal obtienes?", "6", "5", "7", "3", "4 + 2 = 6, que representa el modo 'rw-'."),
                            mc("Si sumas lectura (4) + escritura (2) + ejecución (1), ¿qué número octal representa el acceso total?", "7", "8", "10", "3", "7 representa el permiso completo 'rwx'."),
                            cmd("Asigna permisos 755 al script 'despliegue.sh' usando chmod:", listOf("chmod 755 despliegue.sh"), "chmod 755 despliegue.sh", "755 otorga rwx al dueño y r-x a grupo y otros (estándar para scripts ejecutables)."),
                            cmd("Asigna permisos estándar 644 al archivo 'index.html':", listOf("chmod 644 index.html"), "chmod 644 index.html", "644 permite lectura y escritura al dueño (rw-) y solo lectura a todos los demás (r--)."),
                            mc("¿Qué permisos octales son obligatorios por seguridad para una clave privada SSH (id_rsa)?", "600 (rw-------)", "777", "755", "644", "SSH rechaza claves privadas si otros usuarios pueden leerlas; 600 restringe todo acceso a terceros."),
                            cmd("Protege tu clave privada 'id_rsa' con permisos exclusivos 600:", listOf("chmod 600 id_rsa"), "chmod 600 id_rsa", "chmod 600 garantiza que solo tu usuario pueda leer la clave."),
                            mc("¿Por qué el modo octal '777' (rwxrwxrwx) se considera una pésima práctica de seguridad?", "Porque permite que cualquier usuario o proceso del sistema modifique o borre el archivo", "Porque ralentiza el disco", "Porque borra el archivo", "Porque no funciona en servidores", "777 abre las puertas a vulnerabilidades y modificaciones maliciosas sin control."),
                            cmd("Aplica permisos 755 de forma recursiva a todo el directorio 'scripts':", listOf("chmod -R 755 scripts", "chmod -R 755 scripts/"), "chmod -R 755 scripts", "La bandera -R propaga los permisos a todas las subcarpetas y archivos."),
                            matchCommand("Permiso estándar para páginas web y archivos de texto públicos", "644", "777", "600", "700", "644 permite que el servidor web lea el archivo sin que nadie ajeno lo modifique.")
                        )
                    ),
                    Lesson(
                        id = "basic_permissions_3",
                        title = "chmod en Notación Simbólica (u+x, g-w, a+r)",
                        description = "Agrega, quita o iguala permisos de forma quirúrgica",
                        xpReward = 15,
                        questions = listOf(
                            mc("En la notación simbólica de chmod, ¿qué operadores se usan para añadir, quitar o fijar permisos?", "+ (añadir), - (quitar) e = (fijar exactamente)", "* , / y %", "add, del y set", "> , < y ==", "+ añade permisos sin tocar los demás, - los retira, y = los establece exactamente."),
                            cmd("Otorga permiso de ejecución únicamente al usuario propietario sobre 'backup.sh':", listOf("chmod u+x backup.sh"), "chmod u+x backup.sh", "u+x añade ejecución al dueño manteniendo intactos los permisos de lectura y escritura."),
                            cmd("Otorga permiso de ejecución a TODOS los usuarios (user, group, others) sobre 'run.sh':", listOf("chmod a+x run.sh", "chmod +x run.sh"), "chmod a+x o chmod +x", "+x o a+x hace ejecutable el archivo para todo el mundo."),
                            mc("¿Qué hace el comando 'chmod g-w archivo.txt'?", "Quita el permiso de escritura a los miembros del grupo", "Borra el archivo", "Cambia el dueño", "Añade lectura", "g-w retira el permiso de modificación al grupo."),
                            cmd("Quita todos los permisos de escritura a grupo y otros sobre 'datos.txt':", listOf("chmod go-w datos.txt"), "chmod go-w datos.txt", "go-w retira simultáneamente la escritura a grupo (g) y otros (o)."),
                            mc("¿Qué significa la letra 'a' en la notación simbólica de chmod?", "All (todos: equivale a ugo simultáneamente)", "Admin", "Archive", "Append", "'a' aplica la regla de permisos a propietario, grupo y otros a la vez."),
                            cmd("Fija los permisos de 'script.py' para que solo el dueño tenga lectura y escritura exactamente:", listOf("chmod u=rw script.py"), "chmod u=rw script.py", "El operador '=' asigna exactamente los modos especificados."),
                            matchCommand("Comando más rápido para hacer un script ejecutable", "chmod +x script.sh", "chmod 000 script.sh", "chown script.sh", "touch script.sh", "chmod +x es el comando habitual para activar un script recién creado."),
                            fillFlag("Operador simbólico para quitar un permiso en chmod:", "chmod u", listOf("-"), "signo menos -", "El signo '-' remueve el permiso indicado."),
                            predictOutput("Si un archivo tenía '-rw-r--r--' y ejecutas 'chmod +x archivo', ¿cómo quedan sus permisos?", "ls -l", "-rwxr-xr-x", "-rwx------", "-rw-r--r--", "Error", "+x agrega la bandera de ejecución a todas las tríadas que tenían lectura.")
                        )
                    ),
                    Lesson(
                        id = "basic_permissions_4",
                        title = "chown y chgrp: Transferencia de Dueños y Grupos",
                        description = "Cambia el usuario y grupo propietario de un archivo",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Qué significan las siglas del comando 'chown'?", "Change Owner (cambiar propietario)", "Check Owner", "Create Home Owner", "Clear Owner", "chown transfiere la propiedad de archivos y directorios a otro usuario."),
                            cmd("Cambia el propietario del archivo 'app.py' para que pertenezca al usuario 'carlos':", listOf("chown carlos app.py"), "chown carlos app.py", "chown seguido del usuario transfiere la titularidad del archivo."),
                            mc("¿Quién es el único usuario con privilegios para transferir la propiedad de un archivo a otra persona?", "Únicamente el superusuario root", "Cualquier usuario normal", "El dueño actual siempre", "Nadie", "Por motivos de cuota de disco y seguridad, en Linux solo root puede regalar archivos a otros."),
                            cmd("Cambia simultáneamente el dueño a 'www-data' y el grupo a 'www-data' sobre 'index.html':", listOf("chown www-data:www-data index.html"), "chown usuario:grupo archivo", "La sintaxis usuario:grupo actualiza ambos titulares en una sola operación."),
                            mc("¿Qué comando se diseñó exclusivamente para cambiar únicamente el grupo de un archivo?", "chgrp", "chown", "groupadd", "usermod", "chgrp (Change Group) modifica el grupo propietario sin tocar el usuario."),
                            cmd("Cambia el grupo del archivo 'ventas.csv' al grupo 'contabilidad':", listOf("chgrp contabilidad ventas.csv", "chown :contabilidad ventas.csv"), "chgrp contabilidad ventas.csv", "chgrp asocia el archivo al nuevo grupo de trabajo."),
                            cmd("Cambia el dueño y grupo a 'www-data:www-data' de forma recursiva en toda la carpeta '/var/www/html':", listOf("chown -R www-data:www-data /var/www/html", "chown -R www-data:www-data /var/www/html/"), "chown -R www-data:www-data /var/www/html", "La opción -R propaga la titularidad a todas las carpetas y archivos internos."),
                            matchCommand("Sintaxis estándar de chown para cambiar dueño y grupo a la vez", "chown usuario:grupo archivo", "chown usuario-grupo", "chgrp usuario:grupo", "chmod usuario:grupo", "Los dos puntos ':' separan el usuario del grupo."),
                            fillFlag("Bandera recursiva de chown para directorios completos:", "chown -", listOf("R"), "letra R mayúscula", "-R aplica los cambios a todo el subárbol."),
                            predictOutput("Si un usuario normal sin privilegios de root intenta ejecutar 'chown ana archivo.txt', ¿qué ocurre?", "chown ana archivo.txt", "chown: changing ownership: Operation not permitted", "Se cambia con éxito", "Se borra el archivo", "Error", "Solo root tiene el derecho de transferir propietarios en Linux.")
                        )
                    ),
                    Lesson(
                        id = "basic_permissions_5",
                        title = "sudo y su: Elevación de Privilegios y Superusuario root",
                        description = "Ejecuta comandos administrativos con seguridad",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Quién es el superusuario 'root' en los sistemas Linux?", "La cuenta administrativa con UID 0 que tiene control absoluto sobre el sistema", "El creador de la computadora", "Un programa antivirus", "El primer usuario de internet", "root es la cuenta suprema: sus órdenes ignoran permisos y restricciones."),
                            mc("¿Qué significan las siglas del comando 'sudo'?", "SuperUser DO (hacer como superusuario)", "Safe User Download", "System Universal Directory Order", "Speed Up Disk Operation", "sudo permite a usuarios autorizados ejecutar órdenes con privilegios de root."),
                            cmd("Actualiza la lista de paquetes del sistema ejecutando apt update con privilegios de root:", listOf("sudo apt update"), "sudo apt update", "sudo antepuesto al comando eleva los privilegios para esa orden específica."),
                            mc("Al ejecutar 'sudo comando', ¿qué contraseña te solicita la terminal?", "La contraseña de tu propio usuario actual", "La contraseña secreta de root", "La contraseña del router", "Ninguna", "sudo valida tu propia identidad para comprobar si perteneces al grupo de administradores."),
                            mc("¿En qué archivo de configuración central se definen los permisos y reglas de sudo?", "/etc/sudoers", "/etc/passwd", "/etc/hosts", "/var/log/sudo", "/etc/sudoers define qué usuarios y grupos pueden usar sudo y con qué comandos."),
                            cmd("Edita el archivo /etc/sudoers de forma segura usando el editor verificado oficial:", listOf("sudo visudo"), "sudo visudo", "visudo valida la sintaxis antes de guardar para evitar bloquear a todos los administradores."),
                            mc("¿Qué diferencia existe entre 'sudo comando' y 'su -'?", "'sudo' ejecuta una orden específica; 'su -' abre una shell interactiva como root", "Son idénticos", "'su' no pide clave", "'sudo' solo funciona con internet", "su (switch user) cambia tu sesión completa a la cuenta del superusuario."),
                            matchCommand("Comando para cambiar interactivamente a la sesión completa del superusuario", "su -", "sudo", "whoami", "chmod", "su - inicializa el entorno de variables del superusuario root."),
                            fillFlag("Comando para ejecutar una orden con privilegios de superusuario:", "", listOf("sudo"), "palabra sudo", "sudo es el estándar moderno en Debian, Ubuntu y Red Hat."),
                            predictOutput("Si ejecutas 'whoami' tras haber ingresado a una sesión con 'sudo -i', ¿qué imprime?", "whoami", "root", "usuario", "admin", "Error", "El usuario efectivo de la sesión elevada es 'root'.")
                        )
                    )
                )
            ),
            // ==========================================
            // UNIDAD: REDES Y CONECTIVIDAD (9 lecciones)
            // ==========================================
            CourseUnit(
                id = "basic_network",
                title = "Redes y Conectividad",
                emoji = "🌐",
                description = "Interfaces, IPs, ping, curl, wget, puertos con ss, DNS y SSH",
                lessons = listOf(
                    Lesson(
                        id = "basic_network_1",
                        title = "ip a: Interfaces y Direcciones IP",
                        description = "Identifica interfaces eth0, wlan0, loopback y tu dirección IPv4 local",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Qué comando moderno del paquete iproute2 muestra todas las interfaces y sus IPs?", "ip a (o ip addr)", "ifconfig -all", "netstat -i", "ping -a", "ip a (abreviatura de ip address) es el estándar moderno en Linux."),
                            cmd("Muestra todas las interfaces de red y sus direcciones IP en la terminal:", listOf("ip a", "ip addr", "ip address"), "Usa el comando 'ip' con 'a'", "ip a muestra todas las interfaces físicas y virtuales junto con sus IPs asignadas."),
                            mc("¿Qué es la interfaz 'lo' (loopback) y qué dirección IPv4 tiene por defecto?", "Una interfaz virtual para comunicación interna con IP 127.0.0.1", "La tarjeta wifi principal", "El cable Ethernet del router", "El cortafuegos del kernel", "127.0.0.1 (localhost) es la interfaz interna de bucle local para comunicar servicios en la misma máquina."),
                            fillFlag("Escribe la bandera corta de una letra para 'ip addr':", "ip ", listOf("a"), "Solo la letra a", "'ip a' es la forma más rápida y común utilizada por los administradores."),
                            mc("¿Qué significa el sufijo '/24' en una dirección como 192.168.1.50/24?", "La máscara de subred (255.255.255.0, 24 bits de red)", "Que el puerto 24 está abierto", "Que es la versión 24 del protocolo IP", "Que hay 24 usuarios conectados", "En notación CIDR, /24 indica 24 bits para la red y 8 bits para hosts (hasta 254 máquinas)."),
                            cmd("Muestra únicamente la información de la interfaz de loopback 'lo':", listOf("ip a show lo", "ip addr show lo"), "ip a show lo", "Puedes filtrar una interfaz específica agregando 'show nombre_interfaz'."),
                            mc("¿Qué herramienta heredada (legacy) del paquete net-tools se usaba antes de 'ip a'?", "ifconfig", "ping", "traceroute", "route", "ifconfig está en desuso (deprecated) en la mayoría de distros modernas en favor de iproute2."),
                            predictOutput("Si tu interfaz 'eth0' muestra 'state UP' en la salida de 'ip a', ¿qué significa?", "ip a", "La interfaz de red está activa y lista para transmitir", "El cable está desconectado", "La interfaz está apagada", "Error de hardware", "state UP indica que el enlace físico y lógico está levantado y operativo."),
                            matchCommand("Dirección IP estándar de bucle local (localhost)", "127.0.0.1", "192.168.1.1", "8.8.8.8", "0.0.0.0", "127.0.0.1 siempre apunta a la propia máquina local."),
                            mc("¿Cuál de las siguientes es una dirección IP privada típica de una red local hogareña u oficina?", "192.168.1.15", "8.8.8.8", "1.1.1.1", "172.217.16.206", "Los rangos privados definidos por RFC 1918 son 10.0.0.0/8, 172.16.0.0/12 y 192.168.0.0/16.")
                        )
                    ),
                    Lesson(
                        id = "basic_network_2",
                        title = "ip route: Puerta de Enlace y Enrutamiento",
                        description = "Consulta el default gateway del router y la tabla de rutas de red",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Qué es la 'puerta de enlace predeterminada' (default gateway)?", "El router local que reenvía el tráfico hacia fuera de tu red local (Internet)", "El servidor DNS de Google", "El cable de fibra óptica", "La dirección MAC de tu tarjeta", "El default gateway es el router al que tu máquina envía todo paquete que no pertenezca a la subred local."),
                            cmd("Muestra la tabla de enrutamiento y la puerta de enlace en Linux:", listOf("ip route", "ip r", "ip route show"), "Comando 'ip' con 'route' o 'r'", "ip route (o 'ip r') lista las rutas activas y la ruta 'default via'."),
                            mc("En la salida 'default via 192.168.1.1 dev eth0', ¿qué es 192.168.1.1?", "La IP privada del router (puerta de enlace)", "Tu propia dirección IP", "El servidor de correo", "La IP pública de tu proveedor", "Indica que todo el tráfico a destinos desconocidos se envía a 192.168.1.1 por la tarjeta eth0."),
                            fillFlag("Abreviatura de una letra para 'ip route':", "ip ", listOf("r"), "Letra r", "'ip r' es la forma abreviada de 'ip route'."),
                            mc("¿Qué comando clásico del paquete net-tools mostraba la tabla de rutas numéricas?", "route -n", "netstat -r", "ip route", "traceroute", "route -n mostraba la tabla sin intentar resolver nombres de host."),
                            predictOutput("¿Qué salida indica la ruta por defecto al ejecutar 'ip r'?", "ip r", "default via 192.168.1.1 dev eth0", "all via 0.0.0.0", "gateway 127.0.0.1", "Error", "La palabra clave 'default via' define el gateway predeterminado."),
                            cmd("Consulta la ruta que tomaría el sistema para alcanzar la IP '8.8.8.8':", listOf("ip route get 8.8.8.8"), "ip route get con la IP", "ip route get 8.8.8.8 simula y muestra qué interfaz y gateway usará el kernel para llegar a ese destino."),
                            matchCommand("Destino al que se envía todo el tráfico sin ruta específica", "default gateway", "localhost", "loopback", "broadcast", "El gateway predeterminado maneja todo el tráfico externo hacia internet."),
                            mc("¿Qué ocurre si una máquina no tiene configurada ninguna ruta 'default'?", "Solo puede comunicarse con equipos dentro de su misma subred local", "Se apaga la tarjeta de red", "La máquina se bloquea", "No puede hacer ping a localhost", "Sin default gateway, el kernel no sabe a dónde enviar paquetes destinados fuera de la red local."),
                            mc("¿Qué comando añade temporalmente una ruta por defecto en Linux?", "sudo ip route add default via 192.168.1.1", "add route gateway 192.168.1.1", "netstat -add default", "ping -route default", "Se utiliza 'ip route add default via <IP>' con permisos de superusuario.")
                        )
                    ),
                    Lesson(
                        id = "basic_network_3",
                        title = "ping: Diagnóstico de Conectividad y Latencia ICMP",
                        description = "Mide tiempos de respuesta en milisegundos y pérdida de paquetes",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Qué protocolo de red utiliza el comando 'ping' para verificar si un host está vivo?", "ICMP (Internet Control Message Protocol)", "HTTP", "FTP", "SSH", "ping envía paquetes ICMP Echo Request y espera paquetes ICMP Echo Reply."),
                            cmd("Envía paquetes ping a la dirección IP pública '8.8.8.8':", listOf("ping 8.8.8.8"), "ping seguido de la IP", "ping 8.8.8.8 comprueba la conectividad hacia los servidores DNS de Google."),
                            mc("A diferencia de Windows que envía 4 paquetes por defecto, ¿cuántos envía 'ping' en Linux?", "Infinitos paquetes hasta que lo detengas con Ctrl+C", "Solo 1 paquete", "Exactamente 4 paquetes", "10 paquetes y se apaga", "En Linux, ping corre indefinidamente hasta que el usuario lo interrumpe con Ctrl+C."),
                            cmd("Haz ping a '1.1.1.1' limitándolo a exactamente 4 paquetes:", listOf("ping -c 4 1.1.1.1", "ping -c4 1.1.1.1"), "Usa la bandera -c (count)", "-c define el conteo de paquetes: ping -c 4 1.1.1.1."),
                            mc("¿Qué métrica clave representa la columna 'time=24.5 ms' en la salida de ping?", "La latencia (tiempo de ida y vuelta del paquete)", "La velocidad de descarga en MB/s", "La hora en que se creó el servidor", "El tiempo que dura la sesión", "Mide en milisegundos el tiempo que tardó el paquete en ir y volver (Round Trip Time)."),
                            fillFlag("Bandera de ping para definir el número de paquetes a enviar:", "ping -", listOf("c"), "Bandera c de count", "-c especifica el conteo de paquetes antes de terminar automáticamente."),
                            predictOutput("Si ping muestra '0% packet loss', ¿cuál es el estado de la conexión?", "ping -c 4 8.8.8.8", "La conexión es estable y no se perdieron paquetes", "Hay un error grave de red", "El servidor está apagado", "La red está caída", "0% packet loss significa que el 100% de los paquetes llegaron y volvieron con éxito."),
                            mc("¿Qué significa el mensaje de error 'Destination Host Unreachable' en ping?", "El router local no puede encontrar una ruta hacia la IP de destino", "El servidor tiene la clave SSH incorrecta", "Tu disco duro está lleno", "El cable HDMI está flojo", "Indica que ningún router intermedio o local sabe cómo alcanzar esa dirección física."),
                            matchCommand("Atajo de teclado para detener el comando ping", "Ctrl+C", "Ctrl+Z", "Ctrl+D", "Esc", "Ctrl+C envía la señal SIGINT para abortar la ejecución en primer plano."),
                            cmd("Verifica que el stack de red local responde haciendo ping a localhost con 1 paquete:", listOf("ping -c 1 127.0.0.1", "ping -c 1 localhost"), "ping -c 1 127.0.0.1", "Hacer ping a 127.0.0.1 comprueba que la pila TCP/IP interna del sistema operativo funciona correctamente.")
                        )
                    ),
                    Lesson(
                        id = "basic_network_4",
                        title = "traceroute: Rastreo de Saltos y Ruta de Red",
                        description = "Descubre cada router intermedio y detecta cuellos de botella",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Para qué sirve el comando 'traceroute' en Linux?", "Para rastrear y listar cada router intermedio (salto) hasta un destino", "Para descargar páginas web", "Para cambiar tu dirección MAC", "Para cifrar archivos", "traceroute mapea la trayectoria de los paquetes a través de los diferentes routers de internet."),
                            cmd("Rastrea la ruta de red hacia 'google.com' usando traceroute:", listOf("traceroute google.com"), "traceroute seguido del dominio", "traceroute google.com lista cada nodo por el que viaja el paquete hasta Google."),
                            mc("¿Qué representa cada número de línea (1, 2, 3...) en la salida de traceroute?", "Un 'salto' (hop) o router intermedio en el camino", "El número de virus detectados", "La cantidad de gigabytes transferidos", "El puerto del servidor", "Cada salto representa un router o gateway por el que pasaron tus paquetes."),
                            mc("En traceroute, ¿qué mecanismo de los paquetes IP se incrementa de 1 en 1 para descubrir cada router?", "El TTL (Time To Live / Tiempo de Vida)", "El tamaño del paquete", "El número de puerto", "La dirección MAC", "Al expirar el TTL en cada router (TTL=0), el router devuelve un mensaje ICMP Time Exceeded revelando su IP."),
                            predictOutput("¿Qué indican los asteriscos '* * *' en un salto de traceroute?", "traceroute example.com", "El router no respondió en el tiempo límite o bloquea paquetes ICMP", "El destino no existe", "Se rompió la conexión", "Error fatal de Linux", "Muchos routers empresariales descartan paquetes ICMP por políticas de seguridad o están saturados."),
                            cmd("Usa la herramienta moderna incluida por defecto 'tracepath' hacia '1.1.1.1':", listOf("tracepath 1.1.1.1"), "tracepath 1.1.1.1", "tracepath funciona sin privilegios de root y descubre la MTU del camino."),
                            matchCommand("Mecanismo IP que evita bucles infinitos en routers", "TTL (Time To Live)", "DNS", "DHCP", "MAC", "El TTL decrementa en 1 en cada salto; al llegar a cero, el paquete se descarta."),
                            fillFlag("Bandera de traceroute para evitar resolver nombres DNS y mostrar solo IPs numéricas:", "traceroute -", listOf("n"), "Bandera n de numeric", "-n acelera traceroute mostrando directamente direcciones IP sin esperar a los servidores DNS."),
                            mc("¿Cuál es el límite máximo de saltos (hops) que traceroute prueba por defecto?", "30 saltos", "5 saltos", "1000 saltos", "Infinitos saltos", "Por defecto traceroute se detiene tras 30 saltos si no alcanza el destino."),
                            mc("Si el salto 1 de traceroute falla (* * *), ¿dónde está el problema más probable?", "En tu router local o conexión Wi-Fi/cable inmediata", "En los servidores de Google", "En el cable submarino transatlántico", "En el navegador", "El primer salto siempre es tu router de casa u oficina.")
                        )
                    ),
                    Lesson(
                        id = "basic_network_5",
                        title = "curl: Peticiones Web y Consulta de APIs",
                        description = "Realiza peticiones HTTP, inspecciona headers y consume endpoints",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Qué es 'curl' en Linux?", "Una herramienta de línea de comandos para transferir datos con URLs y protocolos como HTTP/HTTPS", "Un editor de texto", "Un compilador de C", "Un emulador de terminal", "curl (Client URL) permite realizar peticiones web de todo tipo desde la terminal o scripts."),
                            cmd("Realiza una petición HTTP simple a 'https://api.github.com' con curl:", listOf("curl https://api.github.com"), "curl seguido de la URL", "curl descarga e imprime la respuesta de la API directamente en la terminal."),
                            mc("¿Qué bandera de curl permite inspeccionar ÚNICAMENTE las cabeceras HTTP (Headers) sin el cuerpo?", "-I (o --head)", "-H", "-v", "-s", "curl -I envía una petición HEAD para consultar el código de respuesta (200, 301, 404) y cabeceras."),
                            cmd("Obtén únicamente las cabeceras HTTP de 'https://google.com':", listOf("curl -I https://google.com", "curl --head https://google.com"), "Usa la bandera -I", "curl -I https://google.com muestra el código de estado, servidor, cookies y headers."),
                            mc("¿Qué bandera le indica a curl que siga redirecciones HTTP (301 o 302)?", "-L (o --location)", "-R", "-f", "-F", "Por defecto curl no sigue redirecciones a menos que agregues -L."),
                            cmd("Guarda la salida de 'https://ejemplo.com/datos.json' en un archivo local llamado 'datos.json':", listOf("curl -o datos.json https://ejemplo.com/datos.json"), "Usa la bandera -o nombre_archivo", "curl -o archivo URL guarda la respuesta directamente en disco con el nombre especificado."),
                            fillFlag("Bandera de curl para silenciar la barra de progreso y errores:", "curl -", listOf("s"), "Bandera s de silent", "curl -s silencia la salida visual, ideal para pipes y scripts de Bash."),
                            predictOutput("Si haces 'curl -I http://example.com' y recibes 'HTTP/1.1 200 OK', ¿qué significa?", "curl -I http://example.com", "La petición fue exitosa y el servidor respondió correctamente", "La página no existe", "Acceso denegado", "El servidor se cayó", "El código HTTP 200 OK confirma una respuesta satisfactoria."),
                            mc("¿Qué bandera de curl se utiliza para cambiar el método HTTP a POST?", "-X POST", "-M POST", "-P POST", "-m POST", "-X especifica el verbo HTTP (GET, POST, PUT, DELETE)."),
                            matchCommand("Bandera de curl para enviar un cuerpo de datos (payload) en un POST", "-d", "-u", "-k", "-b", "-d (data) envía el cuerpo de la petición (JSON, parámetros de formulario).")
                        )
                    ),
                    Lesson(
                        id = "basic_network_6",
                        title = "wget: Descargas en Terminal y Reanudación",
                        description = "Descarga archivos pesados por HTTP/FTP y reanuda descargas pausadas",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Cuál es la función principal del comando 'wget'?", "Descargar archivos de la web de forma no interactiva y directa a disco", "Enviar correos electrónicos", "Configurar direcciones IP", "Modificar el kernel", "wget (Web Get) está especializado en descargar ficheros desde servidores HTTP, HTTPS y FTP."),
                            cmd("Descarga el archivo desde 'https://ejemplo.com/ubuntu.iso' con wget:", listOf("wget https://ejemplo.com/ubuntu.iso"), "wget seguido de la URL", "wget descarga el fichero y lo guarda automáticamente en el directorio actual con su nombre original."),
                            mc("¿Qué bandera de wget permite REANUDAR una descarga que se cortó a la mitad?", "-c (o --continue)", "-r", "-resume", "-cont", "wget -c continúa la descarga desde el último byte guardado, sin tener que empezar de cero."),
                            cmd("Reanuda una descarga pausada del archivo 'https://ejemplo.com/ubuntu.iso':", listOf("wget -c https://ejemplo.com/ubuntu.iso"), "Usa la bandera -c", "wget -c comprueba el tamaño del archivo local parcial y descarga solo lo restante."),
                            mc("¿Qué bandera permite guardar el archivo descargado con un nombre diferente al original?", "-O nombre_archivo", "-n", "-s", "-w", "-O (O mayúscula) redirige la descarga a un nombre de archivo específico."),
                            fillFlag("Bandera de wget para enviar la descarga a segundo plano (background):", "wget -", listOf("b"), "Bandera b de background", "wget -b envía la descarga al fondo y escribe el progreso en un archivo 'wget-log'."),
                            mc("¿Cuál es la diferencia de comportamiento por defecto entre curl y wget?", "curl imprime en la salida estándar (pantalla); wget guarda el archivo en el disco", "wget solo funciona en Windows", "curl no soporta HTTPS", "No tienen ninguna diferencia", "curl está pensado para interactuar con datos y APIs; wget está optimizado para transferencias directas de archivos a disco."),
                            predictOutput("Si descargas con wget un archivo que ya existe sin la bandera -c o -O, ¿qué nombre le da?", "wget https://ejemplo.com/foto.png", "foto.png.1", "Reemplaza el archivo anterior borrándolo", "Da error y se detiene", "foto.png.bak", "wget protege tus datos añadiendo un sufijo numérico (.1, .2) para no sobreescribir el original."),
                            matchCommand("Descargar un sitio web o carpeta entera recursivamente con wget", "-r", "-q", "-v", "-p", "La bandera -r (recursive) sigue enlaces para descargar árboles completos de directorios."),
                            cmd("Descarga 'https://ejemplo.com/archivo.zip' de forma completamente silenciosa (sin mostrar progreso) usando -q:", listOf("wget -q https://ejemplo.com/archivo.zip"), "wget -q https://ejemplo.com/archivo.zip", "wget -q (quiet) oculta toda la salida en pantalla, ideal para automatizaciones.")
                        )
                    ),
                    Lesson(
                        id = "basic_network_7",
                        title = "ss: Puertos a la Escucha y Conexiones Activas",
                        description = "Supervisa sockets abiertos y detecta qué servicio escucha en cada puerto",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Qué es un 'puerto' de red en un sistema operativo?", "Un punto final lógico (número del 1 al 65535) que identifica a un servicio específico", "El conector físico de cable Ethernet", "La contraseña del router", "La velocidad de la conexión", "Los puertos permiten que múltiples aplicaciones (web, SSH, base de datos) compartan la misma IP sin mezclarse."),
                            mc("¿Qué comando moderno reemplaza al antiguo 'netstat' para inspeccionar sockets y puertos?", "ss (Socket Statistics)", "ping", "traceroute", "route", "ss obtiene la información directamente de la infraestructura de netlink del kernel, siendo mucho más rápido y preciso que netstat."),
                            cmd("Lista todos los puertos TCP que están escuchando conexiones con números de puerto:", listOf("ss -tln", "ss -tuln"), "Usa ss con banderas -tln", "ss -tln muestra sockets TCP (-t) en modo escucha (-l) en formato numérico (-n)."),
                            mc("¿Qué significan las banderas en la combinación clásica 'ss -tuln'?", "TCP (-t), UDP (-u), Listening (-l), Numeric (-n)", "Terminal, User, Linux, Network", "Total, Upload, Limit, New", "Tiempo, Ubicación, Límite, Nodo", "Es el cuarteto estándar para auditar puertos abiertos tanto en TCP como en UDP."),
                            mc("¿Qué números de puerto estándar corresponden a SSH, HTTP y HTTPS respectivamente?", "22, 80 y 443", "21, 25 y 110", "3000, 8080 y 9000", "53, 67 y 68", "SSH opera en 22, HTTP en 80 y HTTPS con cifrado TLS en 443."),
                            fillFlag("Bandera de ss para ver qué proceso y PID es dueño de cada puerto (requiere sudo):", "sudo ss -tuln", listOf("p", "-p"), "Bandera p de processes", "La combinación -tulnp con sudo muestra la columna Process con el PID y nombre del programa."),
                            predictOutput("Si 'ss -tuln' muestra '0.0.0.0:80' en estado LISTEN, ¿qué significa?", "ss -tuln", "El servidor web escucha en el puerto 80 en todas las interfaces de red", "El puerto 80 está cerrado", "Solo la IP 0.0.0.0 tiene acceso", "Hay un ataque en el puerto 80", "0.0.0.0 significa que el servicio acepta peticiones dirigidas a cualquiera de las IPs de la máquina."),
                            matchCommand("Puerto estándar del servicio DNS", "53", "22", "80", "443", "El servicio DNS opera en el puerto 53 (habitualmente sobre UDP)."),
                            matchCommand("Puerto estándar de bases de datos MySQL / MariaDB", "3306", "5432", "6379", "27017", "MySQL y MariaDB escuchan por defecto en el puerto TCP 3306."),
                            cmd("Inspecciona los puertos abiertos mostrando también el nombre y PID del proceso con sudo:", listOf("sudo ss -tulnp", "sudo ss -tlnp"), "sudo ss con -tulnp", "sudo ss -tulnp añade la columna de procesos revelando qué binario abrió el socket.")
                        )
                    ),
                    Lesson(
                        id = "basic_network_8",
                        title = "DNS: Resolución de Nombres y /etc/hosts",
                        description = "Configura dominios locales y consulta servidores con dig y nslookup",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Cuál es la función del sistema de resolución de nombres DNS?", "Traducir nombres de dominio legibles (google.com) en direcciones IP numéricas (142.250.x.x)", "Asignar contraseñas a los usuarios", "Aumentar la velocidad del procesador", "Comprimir archivos de texto", "El DNS funciona como la libreta de contactos de internet traduciendo nombres a IPs."),
                            mc("¿Qué archivo local de Linux se consulta ANTES que los servidores DNS para resolver nombres?", "/etc/hosts", "/etc/resolv.conf", "/etc/fstab", "/etc/passwd", "/etc/hosts tiene prioridad local, permitiendo asociar IPs y nombres manualmente."),
                            cmd("Consulta la dirección IP de 'wikipedia.org' usando el comando nslookup:", listOf("nslookup wikipedia.org"), "nslookup seguido del dominio", "nslookup pregunta al DNS configurado qué IP corresponde a ese dominio."),
                            mc("¿En qué archivo de configuración del sistema se especifican las IPs de los servidores DNS (nameserver)?", "/etc/resolv.conf", "/etc/network/interfaces", "/etc/hostname", "/etc/environment", "/etc/resolv.conf contiene directivas 'nameserver' con las IPs de los servidores DNS a consultar."),
                            fillFlag("Directiva que precede a la IP del servidor DNS dentro de /etc/resolv.conf:", "", listOf("nameserver"), "nameserver", "La línea 'nameserver 8.8.8.8' indica al resolver del sistema qué servidor consultar."),
                            cmd("Obtén únicamente la dirección IP de 'google.com' de forma concisa usando dig:", listOf("dig +short google.com", "dig google.com +short"), "Usa dig con la bandera +short", "dig +short devuelve directamente la IP limpia sin cabeceras ni comentarios adicionales."),
                            matchCommand("Registro DNS que vincula un dominio a una dirección IPv4", "Registro A", "Registro CNAME", "Registro MX", "Registro TXT", "El registro A (Address) asocia un nombre de host con una IPv4 de 32 bits."),
                            matchCommand("Registro DNS que define los servidores de correo de un dominio", "Registro MX", "Registro A", "Registro PTR", "Registro NS", "Los registros MX (Mail Exchange) indican a qué servidores debe entregarse el correo."),
                            predictOutput("Si añades '127.0.0.1 miweb.local' a /etc/hosts y haces 'ping miweb.local', ¿a dónde apunta?", "ping miweb.local", "A tu propia máquina local (127.0.0.1)", "A un servidor en internet", "Da error de dominio inexistente", "A la puerta de enlace", "Al estar en /etc/hosts, el sistema resuelve 'miweb.local' a 127.0.0.1 sin consultar a internet."),
                            mc("¿Qué herramienta profesional del paquete bind9-utils es la favorita de los sysadmins para diagnosticar DNS?", "dig", "traceroute", "curl", "ss", "dig (Domain Information Groper) es la herramienta más potente y detallada para consultas DNS.")
                        )
                    ),
                    Lesson(
                        id = "basic_network_9",
                        title = "SSH y scp: Conexiones Remotas y Copia Segura",
                        description = "Accede a servidores remotos por puerto 22 y transfiere archivos cifrados",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Qué significa SSH y cuál es su principal ventaja?", "Secure Shell: proporciona una sesión de terminal cifrada de extremo a extremo", "Simple Shell: terminal sin contraseña", "System Share: compartir carpetas", "Super Host: servidor de base de datos", "SSH reemplazó a protocolos inseguros como Telnet cifrando todo el tráfico y contraseñas."),
                            cmd("Conéctate por SSH al servidor '192.168.1.50' con el usuario 'admin':", listOf("ssh admin@192.168.1.50"), "ssh usuario@host", "ssh usuario@servidor inicia una sesión de terminal remota cifrada."),
                            mc("¿En qué puerto TCP escucha por defecto el servidor SSH (sshd)?", "22", "80", "443", "21", "El puerto estándar de SSH es el 22."),
                            cmd("Conéctate por SSH a 'servidor.com' como 'admin' especificando el puerto no estándar 2222:", listOf("ssh -p 2222 admin@servidor.com", "ssh -p 2222 usuario@servidor.com", "ssh -p2222 admin@servidor.com", "ssh -p2222 usuario@servidor.com"), "Usa la bandera -p: ssh -p 2222 admin@servidor.com", "La bandera -p define el puerto de destino en el cliente SSH."),
                            mc("¿Dónde se guardan las claves públicas autorizadas para entrar a una cuenta sin contraseña?", "~/.ssh/authorized_keys", "/etc/ssh/ssh_config", "/var/log/auth.log", "/tmp/keys", "El archivo ~/.ssh/authorized_keys almacena las llaves públicas de clientes autorizados a ingresar."),
                            cmd("Copia 'reporte.pdf' al directorio '/tmp' de 'servidor.com' con el usuario 'usuario' usando scp:", listOf("scp reporte.pdf usuario@servidor.com:/tmp", "scp reporte.pdf usuario@servidor.com:/tmp/"), "scp reporte.pdf usuario@servidor.com:/tmp", "scp copia archivos de forma segura a través del túnel cifrado de SSH."),
                            mc("¿Qué bandera de 'scp' debes utilizar para copiar una CARPETA completa de forma recursiva?", "-r", "-f", "-c", "-a", "Al igual que con cp, en scp se requiere la bandera -r para copiar directorios enteros."),
                            fillFlag("Comando estándar para generar un nuevo par de llaves criptográficas SSH:", "ssh-", listOf("keygen"), "keygen", "ssh-keygen genera el par de llaves pública (~/.ssh/id_ed25519.pub) y privada (~/.ssh/id_ed25519)."),
                            predictOutput("¿Qué comando te saca de una sesión SSH remota y te regresa a tu terminal local?", "exit", "Cierra la sesión remota y vuelve a tu shell local", "Apaga el servidor remoto", "Reinicia la máquina", "Borra el historial de comandos", "Tanto 'exit' como 'logout' o Ctrl+D cierran limpiamente la sesión SSH."),
                            matchCommand("Herramienta para copiar tu llave pública SSH a un servidor remoto automáticamente", "ssh-copy-id", "scp-key", "ssh-send", "puttygen", "ssh-copy-id instala tu clave pública en el authorized_keys del servidor remoto en un solo paso.")
                        )
                    )
                )
            ),
            // ==========================================
            // UNIDAD: PROCESOS Y RECURSOS (8 lecciones)
            // ==========================================
            CourseUnit(
                id = "basic_processes",
                title = "Procesos y Recursos",
                emoji = "⚙️",
                description = "Monitoreo con ps, top/htop, señales kill, background y RAM con free",
                lessons = listOf(
                    Lesson(
                        id = "basic_processes_1",
                        title = "ps aux: Anatomía de Procesos y PID",
                        description = "Identifica el Process ID, proceso padre y estados de ejecución",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Qué es un PID en Linux?", "Process ID: un identificador numérico único que el kernel asigna a cada proceso", "La contraseña del superusuario", "La velocidad en MHz del núcleo", "El puerto de conexión", "Cada proceso en ejecución tiene un PID numérico exclusivo que lo identifica en la tabla del kernel."),
                            mc("¿Cuál es el proceso padre supremo (PID 1) de todos los procesos en un sistema moderno?", "systemd (o init en sistemas clásicos)", "bash", "kernel", "cron", "PID 1 es el primer proceso arrancado en el espacio de usuario y es el ancestro de todo proceso en el sistema."),
                            cmd("Lista todos los procesos en ejecución con formato completo y detallado para todos los usuarios:", listOf("ps aux", "ps -ef"), "ps aux", "ps aux lista procesos de todos los usuarios (a), con formato orientado a usuario (u) y sin terminal tty (x)."),
                            mc("¿Qué indica el estado 'STAT' de un proceso en 'ps' cuando muestra la letra 'R'?", "Running / Runnable (en ejecución o listo para ejecutarse en CPU)", "Resting (durmiendo)", "Restarting (reiniciando)", "Removed (eliminado)", "La letra R indica que el proceso está consumiendo ciclos de CPU o esperando en la cola de ejecución."),
                            mc("¿Qué representa un proceso en estado 'Z' (Zombie o Defunct)?", "Un proceso terminado cuyo proceso padre aún no ha leído su código de salida", "Un virus informático", "Un proceso en pausa con Ctrl+Z", "Un proceso de red", "Un zombie ya liberó su memoria, pero mantiene su entrada en la tabla de procesos esperando que el padre haga wait()."),
                            cmd("Filtra de la lista completa de procesos solo las líneas que mencionan 'nginx':", listOf("ps aux | grep nginx"), "ps aux con pipe a grep nginx", "Combinar ps aux con grep es la técnica clásica para localizar el PID de un demonio específico."),
                            fillFlag("Bandera de ps para incluir procesos de otros usuarios junto con los tuyos:", "ps ", listOf("a"), "Bandera a", "En la sintaxis BSD de ps, la letra 'a' muestra procesos de todos los usuarios."),
                            predictOutput("Si ejecutas 'ps aux | grep bash' y ves varias líneas, ¿cuál de ellas es tu propia búsqueda?", "ps aux | grep bash", "La línea que contiene el comando 'grep --color=auto bash'", "La que tiene PID 1", "Ninguna", "La primera línea", "El propio comando grep se ejecuta como proceso y aparece listado en su propia búsqueda a menos que se filtre."),
                            matchCommand("Identificador numérico único de un proceso en el sistema operativo", "PID", "PPID", "UID", "GID", "PID significa Process Identifier."),
                            matchCommand("Identificador del proceso padre que creó a un proceso hijo", "PPID", "PID", "TTY", "STAT", "PPID (Parent Process ID) indica quién engendró al proceso.")
                        )
                    ),
                    Lesson(
                        id = "basic_processes_2",
                        title = "top: Monitoreo de CPU y Memoria en Vivo",
                        description = "Supervisa en tiempo real el consumo de recursos y el Load Average",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Cuál es el propósito del comando 'top' en Linux?", "Monitorear en tiempo real los procesos activos y el consumo global de CPU y memoria", "Ver las últimas líneas de un archivo", "Medir la velocidad de red", "Apagar la máquina", "top actualiza dinámicamente cada pocos segundos una tabla con los procesos que más recursos consumen."),
                            cmd("Inicia el monitor clásico de procesos en tiempo real:", listOf("top"), "top", "top es la herramienta de cabecera preinstalada en prácticamente cualquier servidor UNIX/Linux."),
                            mc("¿Qué tecla debes presionar dentro de 'top' para salir y regresar a la terminal?", "q (quit)", "Esc", "Ctrl+C", "x", "Presionar la letra 'q' dentro de top cierra la aplicación instantáneamente."),
                            mc("¿Qué representan los 3 números de la métrica 'load average' en top?", "La carga promedio del sistema en los últimos 1, 5 y 15 minutos", "La cantidad de discos duros", "El uso de red en subida y bajada", "El número de usuarios conectados hoy", "Indica la media de procesos que están ejecutándose o esperando turno de CPU o disco en 1, 5 y 15 minutos."),
                            cmd("Dentro de top, ¿qué atajo de teclado ordena la lista de procesos por consumo de MEMORIA?", listOf("M", "Shift+M"), "Letra M mayúscula (Shift+M)", "Pulsar 'M' mayúscula reordena la tabla colocando arriba los procesos que más RAM consumen."),
                            cmd("Dentro de top, ¿qué atajo de teclado ordena la lista de procesos por consumo de CPU?", listOf("P", "Shift+P"), "Letra P mayúscula (Shift+P)", "Pulsar 'P' mayúscula ordena de mayor a menor según el porcentaje de CPU utilizado."),
                            fillFlag("Tecla para matar un proceso directamente desde la interfaz de top:", "", listOf("k"), "Tecla k de kill", "Al pulsar 'k' dentro de top, te solicita el PID y la señal para terminar el proceso sin salir."),
                            mc("En la cabecera de CPU de top, ¿qué significa el porcentaje '%id'?", "Idle: porcentaje de tiempo que la CPU estuvo ociosa (sin trabajar)", "Identity", "Identifier", "Interrupted", "%id (idle) indica cuánta capacidad de CPU libre tiene el sistema."),
                            mc("En la cabecera de CPU de top, ¿qué indica un valor alto en '%wa' (I/O wait)?", "La CPU está esperando operaciones lentas de lectura o escritura en el disco duro", "La red está saturada", "Hay demasiados usuarios", "La memoria RAM está fría", "wa (iowait) alto es el síntoma clásico de cuello de botella en discos lentos o saturados."),
                            predictOutput("Si en un servidor de 4 núcleos el Load Average a 1 minuto es 1.5, ¿cómo está la carga?", "top", "Carga óptima (los núcleos tienen capacidad de sobra)", "El servidor está colapsado al 400%", "El servidor se va a apagar", "Error crítico", "En 4 núcleos, una carga de 1.5 significa que solo se está aprovechando aproximadamente el 37% de la capacidad total.")
                        )
                    ),
                    Lesson(
                        id = "basic_processes_3",
                        title = "htop: Interfaz Gráfica y Árbol de Procesos",
                        description = "Monitorea núcleos de CPU, filtra con teclado y mata procesos visualmente",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Cuál es la principal ventaja de 'htop' frente al comando tradicional 'top'?", "Interfaz a color con barras por cada núcleo de CPU, soporte para mouse y navegación intuitiva", "Consume menos memoria", "Viene instalado en Windows 95", "No usa la terminal", "htop ofrece barras visuales por núcleo, desplazamiento vertical/horizontal y botones de función (F1-F10)."),
                            cmd("Inicia el monitor visual e interactivo de procesos:", listOf("htop"), "htop", "htop es una de las herramientas más queridas por administradores y desarrolladores."),
                            mc("¿Qué tecla de función en htop permite filtrar procesos escribiendo un término interactivo?", "F4 (Filter)", "F1", "F10", "F12", "F4 activa una barra de filtro en tiempo real mostrando únicamente los procesos que coincidan."),
                            mc("¿Qué tecla de función activa la vista en ÁRBOL (Tree View) para ver relaciones padre-hijo?", "F5 (Tree)", "F2", "F7", "F8", "F5 dibuja un árbol jerárquico que permite ver qué proceso engendró a qué subproceso."),
                            cmd("¿Qué tecla de función en htop abre el menú para enviar señales y matar el proceso seleccionado?", listOf("F9"), "F9", "F9 despliega la lista completa de señales (SIGTERM, SIGKILL, etc.) para aplicarla al proceso marcado."),
                            fillFlag("Tecla de función para salir limpiamente de htop:", "F", listOf("10"), "F10", "F10 (o la tecla 'q') cierra htop y te devuelve a la terminal."),
                            mc("En la parte superior de htop, ¿qué representan las barras numeradas (1, 2, 3, 4...)?", "Cada uno de los núcleos o hilos lógicos de tu procesador (CPU cores)", "Los discos duros conectados", "Las interfaces de red", "Los usuarios registrados", "Cada barra muestra el uso individual de ese núcleo en porcentaje y colores según el tipo de tarea."),
                            matchCommand("Tecla en htop para buscar un proceso por nombre", "F3", "F1", "F7", "F10", "F3 (Search) busca coincidencias y resalta el siguiente proceso encontrado."),
                            mc("¿Permite htop subir o bajar la prioridad (nice / renice) de un proceso con teclas dedicadas?", "Sí, con F7 (aumentar prioridad) y F8 (reducir prioridad)", "No, htop solo permite ver", "Solo si reinicias la máquina", "Solo los domingos", "F7 y F8 permiten modificar el valor de 'nice' directamente sobre el proceso seleccionado."),
                            predictOutput("Si seleccionas un proceso rebelde en htop, pulsas F9 y eliges '9 SIGKILL', ¿qué sucede?", "htop", "El proceso es terminado inmediatamente de forma forzosa", "El proceso se reinicia amablemente", "Pide confirmación por correo", "Se guarda en disco", "SIGKILL (señal 9) ordena al kernel matar el proceso de forma fulminante.")
                        )
                    ),
                    Lesson(
                        id = "basic_processes_4",
                        title = "kill y Señales: SIGTERM (15) vs SIGKILL (9)",
                        description = "Envía señales a procesos para cerrarlos de forma segura o forzada",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Qué hace en realidad el comando 'kill' en Linux?", "Envía señales de comunicación a los procesos (no únicamente matar)", "Borra el archivo binario del disco", "Apaga la memoria RAM", "Cierra la sesión de todos los usuarios", "El comando kill es el despachador de señales POSIX; puede pedir terminar, pausar o recargar."),
                            mc("¿Cuál es la señal por defecto que envía 'kill PID' cuando no se especifica ninguna bandera?", "SIGTERM (señal 15)", "SIGKILL (señal 9)", "SIGINT (señal 2)", "SIGHUP (señal 1)", "SIGTERM (15) es la terminación educada: le pide al proceso guardar datos, cerrar sockets y salir limpiamente."),
                            cmd("Envía la señal de terminación amable por defecto al proceso con PID 1234:", listOf("kill 1234", "kill -15 1234"), "kill seguido del PID", "kill 1234 envía SIGTERM (15), dando oportunidad al proceso de finalizar ordenadamente."),
                            mc("¿Qué característica única y peligrosa tiene la señal 'SIGKILL' (señal 9)?", "No puede ser interceptada ni ignorada por el proceso; el kernel lo destruye al instante", "Pide confirmación interactiva", "Guarda un backup en la nube", "Reinicia la terminal", "El proceso nunca llega a recibir SIGKILL; el kernel retira sus recursos inmediatamente de la tabla."),
                            cmd("Mata forzosamente y de inmediato el proceso colgado con PID 4321 usando la señal 9:", listOf("kill -9 4321", "kill -KILL 4321"), "Usa kill con -9", "kill -9 4321 destruye el proceso sin permitirle limpiar ni bloquearse."),
                            mc("¿Para qué se utiliza la señal 'SIGHUP' (señal 1) en servidores y demonios como Nginx o Apache?", "Para recargar archivos de configuración sin necesidad de detener el servicio", "Para borrar la base de datos", "Para cambiar la contraseña de root", "Para medir la temperatura", "SIGHUP indica a muchos servicios que vuelvan a leer sus archivos de configuración sobre la marcha."),
                            fillFlag("Número de señal de SIGKILL:", "kill -", listOf("9"), "El número 9", "kill -9 es el comando de último recurso cuando un proceso deja de responder a SIGTERM."),
                            cmd("Muestra la lista completa de todas las señales soportadas por el sistema:", listOf("kill -l"), "kill con la bandera -l", "kill -l imprime los nombres y números de todas las señales (SIGHUP, SIGINT, SIGKILL, etc.)."),
                            matchCommand("Señal educada para terminar un proceso limpiamente", "SIGTERM (15)", "SIGKILL (9)", "SIGSTOP (19)", "SIGCONT (18)", "SIGTERM permite al software cerrar conexiones de red y vaciar buffers a disco."),
                            matchCommand("Señal implacable que el kernel ejecuta sin que el proceso pueda evitarlo", "SIGKILL (9)", "SIGTERM (15)", "SIGHUP (1)", "SIGUSR1 (10)", "SIGKILL no puede ser capturada ni bloqueada por ningún programa.")
                        )
                    ),
                    Lesson(
                        id = "basic_processes_5",
                        title = "pkill y killall: Matar Procesos por su Nombre",
                        description = "Detén procesos por su ejecutable o usuario sin buscar su PID manualmente",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Cuál es la ventaja de 'killall' o 'pkill' frente al comando tradicional 'kill'?", "Permiten terminar procesos indicando su nombre en lugar de averiguar primero el PID con ps", "Son más rápidos que la luz", "No necesitan privilegios", "Funcionan en routers viejos", "Evitan tener que buscar el PID manualmente con 'ps aux | grep'."),
                            cmd("Mata todas las instancias del navegador 'firefox' usando killall:", listOf("killall firefox"), "killall seguido del nombre", "killall firefox busca todos los procesos que se llamen exactamente 'firefox' y les envía SIGTERM."),
                            mc("¿Cuál es la diferencia fundamental entre 'killall' y 'pkill'?", "killall busca nombres exactos; pkill busca por patrones o expresiones regulares", "killall solo mata 1 proceso; pkill mata 100", "pkill solo funciona en Windows", "No hay diferencia", "pkill utiliza coincidencia parcial de patrones; 'pkill fire' coincidirá con 'firefox'."),
                            cmd("Envía una señal forzada SIGKILL (-9) a todas las instancias de 'chrome' usando killall:", listOf("killall -9 chrome", "killall -KILL chrome"), "killall con -9", "killall -9 chrome destruye todas las pestañas y procesos asociados a chrome."),
                            mc("¿Qué bandera de 'pkill' permite matar únicamente los procesos de un usuario específico?", "-u usuario", "-p usuario", "-k usuario", "-m usuario", "pkill -u www-data termina todos los procesos que pertenezcan a ese usuario."),
                            cmd("Termina todos los procesos pertenecientes al usuario 'invitado' usando pkill:", listOf("pkill -u invitado"), "pkill con bandera -u", "pkill -u invitado cierra todas las tareas de la cuenta 'invitado'."),
                            fillFlag("Comando hermano de pkill que solo BUSCA e imprime los PIDs de los procesos coincidentes:", "p", listOf("grep"), "grep", "pgrep busca procesos y devuelve solo sus PIDs numéricos, ideal para scripts."),
                            predictOutput("Si ejecutas 'pgrep nginx' y devuelve '1050\n1051\n1052', ¿qué significa?", "pgrep nginx", "Hay 3 procesos de Nginx corriendo con esos PIDs", "Nginx está caído", "Hay 3 errores de sintaxis", "Esos son los puertos de Nginx", "pgrep lista los PIDs de cada proceso que coincide con el patrón especificado."),
                            matchCommand("Comando para terminar procesos por nombre exacto", "killall", "kill", "ps", "top", "killall requiere el nombre exacto del ejecutable."),
                            matchCommand("Comando para terminar procesos por coincidencia parcial de patrón o usuario", "pkill", "killall", "nice", "jobs", "pkill busca coincidencias flexibles en la tabla de procesos.")
                        )
                    ),
                    Lesson(
                        id = "basic_processes_6",
                        title = "&, jobs, fg y bg: Control en Segundo Plano",
                        description = "Ejecuta tareas en background y gestiona múltiples procesos en una shell",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Qué símbolo se añade al final de un comando para iniciarlo en segundo plano (background)?", "El símbolo ampersand (&)", "El asterisco (*)", "El signo de dólar (\$)", "El punto y coma (;)", "Añadir '&' al final libera inmediatamente el prompt de la terminal mientras el comando sigue ejecutándose."),
                            cmd("Ejecuta el script 'servidor.py' en segundo plano para no bloquear tu terminal:", listOf("python3 servidor.py &", "./servidor.py &", "python servidor.py &"), "Añade & al final", "python3 servidor.py & arranca el proceso en background y muestra el número de trabajo [1] y su PID."),
                            mc("¿Qué atajo de teclado suspende (pausa temporalmente) un comando que corre en primer plano?", "Ctrl+Z (envía SIGTSTP)", "Ctrl+C", "Ctrl+D", "Ctrl+L", "Ctrl+Z no mata el proceso; lo congela en memoria y te devuelve el control de la shell."),
                            cmd("Lista todos los trabajos (jobs) activos o suspendidos en la sesión actual de la shell:", listOf("jobs"), "jobs", "El comando 'jobs' lista los trabajos de la sesión actual indicando su estado y número [1], [2]."),
                            mc("¿Qué comando reanuda un trabajo pausado y lo trae de vuelta al primer plano (foreground)?", "fg", "bg", "start", "resume", "fg (foreground) trae el trabajo al frente para que interactúes con él con el teclado."),
                            cmd("Trae de vuelta al primer plano el trabajo número 1 de la lista de jobs:", listOf("fg %1", "fg 1"), "fg %1", "fg %1 recupera el trabajo [1] asignándole la entrada estándar de la terminal."),
                            mc("¿Qué comando hace que un proceso suspendido continúe ejecutándose pero en SEGUNDO PLANO?", "bg", "fg", "run", "cont", "bg (background) envía la señal SIGCONT manteniendo el proceso corriendo en el fondo."),
                            fillFlag("Comando para enviar a segundo plano el trabajo pausado más reciente:", "", listOf("bg"), "bg", "Escribir 'bg' reanuda el último trabajo suspendido sin bloquear tu pantalla."),
                            predictOutput("Si ejecutas un comando pesado y cierras la ventana de la terminal, ¿qué le ocurre por defecto?", "python script.py &", "Recibe la señal SIGHUP y el kernel lo termina", "Sigue corriendo para siempre", "Se guarda en un pendrive", "Se reinicia el PC", "Al cerrar la terminal, todos los procesos hijos reciben SIGHUP a menos que uses 'nohup' o 'disown'."),
                            matchCommand("Utilidad para ejecutar comandos que sigan vivos incluso si cierras la terminal", "nohup", "jobs", "fg", "bg", "nohup (no hang up) ignora la señal SIGHUP redirigiendo la salida a 'nohup.out'.")
                        )
                    ),
                    Lesson(
                        id = "basic_processes_7",
                        title = "free -h: Diagnóstico de Memoria RAM y Swap",
                        description = "Interpreta memoria libre, en caché y disponible para nuevas aplicaciones",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Qué comando en Linux muestra el estado global de la memoria RAM física y memoria Swap?", "free", "mem", "ram", "top -ram", "free lee directamente las estadísticas de memoria desde el archivo virtual /proc/meminfo."),
                            cmd("Muestra el uso de memoria RAM en formato legible para humanos (MB, GB):", listOf("free -h", "free -m"), "free con bandera -h", "free -h muestra las cantidades en Gigabytes (G) y Megabytes (M) en lugar de bloques de bytes."),
                            mc("En la salida de 'free -h', ¿cuál es la columna más importante para saber cuánta RAM real tienes para apps?", "available (disponible)", "free (libre)", "total", "buff/cache", "La columna 'available' estima cuánta memoria puede entregarse a nuevas aplicaciones sin swap, recuperando caché."),
                            mc("¿Por qué en Linux la columna 'free' suele verse muy baja aunque el sistema vaya rápido?", "Porque Linux utiliza la RAM ociosa como caché de disco (buff/cache) para acelerar lecturas", "Porque hay un virus", "Porque la memoria está rota", "Porque el sistema se va a colapsar", "RAM no utilizada es RAM desperdiciada; el kernel la aprovecha como caché y la libera al instante si una app la necesita."),
                            mc("¿Qué es la memoria 'Swap' (área de intercambio)?", "Espacio en el disco duro o SSD que el kernel utiliza cuando la memoria RAM física se satura", "Un tipo de RAM ultra rápida", "La memoria de la tarjeta de video", "El buffer de la red", "La memoria Swap actúa como salvavidas en disco para evitar que el sistema colapse por falta de RAM física."),
                            fillFlag("Bandera de free para mostrar los valores en formato 'human-readable':", "free -", listOf("h"), "Bandera h de human", "-h añade unidades legibles (Gi, Mi, Ki) a las cifras."),
                            cmd("Muestra la memoria RAM expresada exactamente en Megabytes:", listOf("free -m"), "free con bandera -m", "free -m expresa todas las métricas en Megabytes enteros."),
                            predictOutput("Si en 'free -h' la columna 'Swap: used' está cerca del 100%, ¿qué indica?", "free -h", "Falta crítica de memoria RAM física; el sistema experimentará lentitud extrema (trillado)", "El sistema está funcionando al máximo de rendimiento", "La conexión Wi-Fi es rápida", "No hay ningún problema", "Cuando Swap se llena, el kernel entra en 'thrashing' leyendo/escribiendo constantemente en disco."),
                            matchCommand("Mecanismo del kernel que mata procesos pesados cuando se agota toda la RAM y Swap", "OOM Killer (Out Of Memory)", "init", "systemd", "cron", "El OOM Killer interviene cuando no queda un solo byte de memoria, matando procesos para salvar el sistema."),
                            mc("¿De qué archivo del sistema virtual '/proc' obtiene el comando 'free' sus datos?", "/proc/meminfo", "/proc/cpuinfo", "/proc/version", "/proc/mounts", "/proc/meminfo expone en tiempo real todos los contadores de gestión de memoria del kernel.")
                        )
                    ),
                    Lesson(
                        id = "basic_processes_8",
                        title = "df y du: Espacio en Disco y Tamaño de Carpetas",
                        description = "Supervisa particiones montadas con df y localiza archivos gigantes con du",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Cuál es la diferencia fundamental entre el comando 'df' y el comando 'du'?", "df mide el espacio en PARTICIONES montadas; du mide el espacio ocupado por ARCHIVOS o CARPETAS", "df es para RAM; du es para CPU", "df solo funciona en red", "No hay ninguna diferencia", "df = Disk Free (particiones completas); du = Disk Usage (archivos y directorios específicos)."),
                            cmd("Muestra el espacio libre y ocupado en todas las particiones del sistema en formato legible (-h):", listOf("df -h"), "df con bandera -h", "df -h muestra el tamaño, espacio usado, disponible y porcentaje de uso de cada sistema de archivos montado."),
                            mc("En la salida de 'df -h', ¿a qué partición corresponde la línea con punto de montaje '/'?", "A la partición raíz donde reside todo el sistema operativo", "Al disco USB externo", "A la memoria RAM", "A la carpeta temporal", "La barra '/' es el sistema de archivos raíz; si llega al 100%, el sistema no podrá escribir logs ni arrancar."),
                            cmd("Calcula el tamaño total ocupado por el directorio actual de forma resumida y legible:", listOf("du -sh .", "du -sh"), "du con banderas -sh", "du -sh (summary, human-readable) calcula el peso total de la carpeta sin listar archivo por archivo."),
                            mc("¿Qué significan las banderas en la combinación clásica 'du -sh'?", "s = summary (resumen total), h = human-readable (KB, MB, GB)", "s = slow, h = hard", "s = system, h = home", "s = safe, h = host", "-s evita listar cada subdirectorio y -h formatea el tamaño en megas o gigas legibles."),
                            cmd("Muestra los archivos y carpetas más pesados en '/var' limitando la profundidad a 1 nivel:", listOf("du -h --max-depth=1 /var", "du -ah --max-depth=1 /var"), "Usa du con --max-depth=1", "--max-depth=1 evita que du explore subniveles infinitos, mostrando exactamente qué carpeta de /var pesa más."),
                            fillFlag("Bandera de 'df' para ver también el número de 'inodos' libres en lugar de bytes:", "df -", listOf("i"), "Bandera i de inodos", "Si un disco tiene espacio en bytes pero se agotan los inodos (-i), no se podrán crear más archivos."),
                            predictOutput("Si 'df -h' muestra 'Use% 100%' en la partición montada en '/', ¿qué ocurrirá?", "df -h", "Muchos servicios fallarán al no poder crear archivos temporales o escribir logs", "La máquina funcionará más rápido", "Se borrarán los usuarios", "La pantalla cambiará de color", "Un disco raíz al 100% provoca bloqueos en bases de datos, fallos en sesiones y problemas al reiniciar."),
                            matchCommand("Comando para comprobar el espacio disponible en las particiones de disco", "df", "du", "free", "ps", "df (Disk Free) examina las particiones montadas."),
                            matchCommand("Comando para auditar el tamaño de un archivo o carpeta en particular", "du", "df", "ls", "pwd", "du (Disk Usage) suma el tamaño de los bloques consumidos por esa carpeta.")
                        )
                    )
                )
            ),
            // ==========================================
            // UNIDAD: GESTIÓN DE PAQUETES (6 lecciones)
            // ==========================================
            CourseUnit(
                id = "basic_packages",
                title = "Gestión de Paquetes",
                emoji = "📦",
                description = "Repositorios, instalación, actualización y remoción con APT",
                lessons = listOf(
                    Lesson(
                        id = "basic_packages_1",
                        title = "Repositorios y Fuentes: /etc/apt/sources.list",
                        description = "Comprende el ecosistema de repositorios oficiales y llaves criptográficas GPG",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Cómo se distribuye e instala el software seguro en Linux?", "A través de repositorios oficiales centralizados y firmados criptográficamente", "Descargando instaladores .exe de cualquier página web", "Copiando archivos en un pendrive", "Comprando licencias en DVD", "Los repositorios garantizan software validado, libre de malware y con dependencias comprobadas."),
                            mc("¿En qué archivo principal se configuran las URLs de los repositorios en Debian y Ubuntu?", "/etc/apt/sources.list", "/etc/resolv.conf", "/etc/fstab", "/etc/network/interfaces", "/etc/apt/sources.list contiene las direcciones de los servidores de software oficiales de la distro."),
                            cmd("Inspecciona el contenido del archivo principal de repositorios de APT:", listOf("cat /etc/apt/sources.list", "less /etc/apt/sources.list"), "cat /etc/apt/sources.list", "El archivo sources.list contiene líneas con la estructura 'deb URL distro componentes'."),
                            mc("¿Qué directorio moderno se utiliza para añadir repositorios de software de terceros de forma modular?", "/etc/apt/sources.list.d/", "/etc/software.d/", "/usr/local/apt/", "/var/lib/apt/", "/etc/apt/sources.list.d/ permite guardar archivos '.list' o '.sources' independientes para cada programa."),
                            mc("¿Qué mecanismo garantiza que un paquete descargado de un repositorio no fue alterado por un atacante?", "Firmas digitales con claves criptográficas GPG", "La contraseña del usuario", "El nombre del archivo", "El color del icono", "Las firmas GPG verifican la integridad bit a bit y la autenticidad del empaquetador oficial."),
                            fillFlag("Directorio base de toda la configuración del gestor APT:", "/etc/", listOf("apt"), "apt", "El directorio /etc/apt contiene toda la configuración, llaves de confianza y listas de repositorios."),
                            mc("¿Qué formato binario de paquetes utilizan las distribuciones de la familia Debian y Ubuntu?", "Paquetes .deb", "Paquetes .rpm", "Paquetes .exe", "Archivos .dmg", "Debian y Ubuntu utilizan el formato de empaquetado .deb gestionado por dpkg y APT."),
                            matchCommand("Formato de paquetes de las familias Red Hat, Fedora y CentOS", ".rpm", ".deb", ".apk", ".pkg", "Red Hat y derivadas utilizan el formato RPM (RPM Package Manager)."),
                            predictOutput("Si un repositorio no tiene su clave GPG de firma válida al ejecutar 'apt update', ¿qué ocurre?", "sudo apt update", "APT rechaza el repositorio por motivos de seguridad y no permite instalar sus paquetes", "La máquina se formatea", "Instala el paquete de todas formas", "El sistema se apaga", "APT bloquea repositorios no firmados para evitar ataques de intermediario (Man-in-the-Middle)."),
                            mc("¿Por qué es obligatorio anteponer 'sudo' al instalar o actualizar software en el sistema?", "Porque modificar el software altera directorios del sistema (/usr/bin, /lib) protegidos por root", "Para aumentar el ancho de banda de internet", "Porque APT no funciona los lunes", "Para ahorrar espacio", "Solo el superusuario tiene privilegios para instalar binarios y librerías compartidas a nivel de sistema.")
                        )
                    ),
                    Lesson(
                        id = "basic_packages_2",
                        title = "apt update vs upgrade: Actualización del Sistema",
                        description = "Diferencia actualizar las listas del catálogo frente a instalar nuevas versiones",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Qué hace exactamente el comando 'sudo apt update'?", "Descarga y actualiza las listas con las últimas versiones disponibles de los repositorios (NO instala nada)", "Instala todos los programas nuevos", "Borra el disco duro", "Reinicia la máquina", "apt update solo sincroniza los catálogos locales con los servidores remotos para saber qué hay de nuevo."),
                            cmd("Actualiza los índices locales de paquetes desde los repositorios:", listOf("sudo apt update", "apt update"), "sudo apt update", "sudo apt update debe ejecutarse siempre antes de instalar o actualizar software."),
                            mc("¿Qué comando descarga e instala efectivamente las actualizaciones de los paquetes instalados?", "sudo apt upgrade", "sudo apt update", "sudo apt clean", "sudo apt list", "apt upgrade compara las versiones instaladas con las listas actualizadas y descarga los nuevos parches."),
                            cmd("Actualiza todos los paquetes instalados en el sistema aceptando automáticamente con -y:", listOf("sudo apt upgrade -y", "apt upgrade -y"), "sudo apt upgrade con la bandera -y", "La bandera -y responde afirmativamente de forma automática a la confirmación de descarga e instalación."),
                            mc("¿Qué ocurre si ejecutas 'sudo apt upgrade' SIN haber ejecutado antes 'sudo apt update'?", "El sistema no sabrá si existen nuevas versiones y creerá que todo está al día", "Se rompen los paquetes", "Se pierde internet", "El sistema da error fatal", "Si las listas locales son viejas, APT no se entera de los nuevos parches de seguridad publicados."),
                            fillFlag("Bandera de APT para evitar la confirmación interactiva '¿Desea continuar? [S/n]':", "sudo apt upgrade -", listOf("y"), "Bandera y de yes", "-y asume 'yes' a todas las preguntas, indispensable para scripts desatendidos."),
                            mc("¿Cuál es la diferencia entre 'apt upgrade' y 'apt full-upgrade' (o dist-upgrade)?", "full-upgrade puede desinstalar paquetes obsoletos o instalar nuevas dependencias si es necesario", "upgrade borra el disco", "full-upgrade es solo para servidores", "No tienen ninguna diferencia", "full-upgrade tiene mayor inteligencia para resolver cambios drásticos de dependencias entre versiones."),
                            cmd("Comprueba qué paquetes tienen actualizaciones pendientes disponibles sin instalarlos:", listOf("apt list --upgradable"), "apt list --upgradable", "apt list --upgradable lista los programas que tienen parches listos tras ejecutar apt update."),
                            matchCommand("Comando para actualizar el catálogo de software disponible", "apt update", "apt upgrade", "apt autoremove", "apt purge", "apt update renueva los metadatos locales."),
                            matchCommand("Comando para descargar e instalar los parches del catálogo actualizado", "apt upgrade", "apt update", "apt clean", "dpkg -i", "apt upgrade aplica las actualizaciones a los binarios del disco.")
                        )
                    ),
                    Lesson(
                        id = "basic_packages_3",
                        title = "apt install: Instalación y Dependencias de Software",
                        description = "Instala aplicaciones resolviendo automáticamente librerías y paquetes requeridos",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Qué comando instala un nuevo programa en distribuciones Debian y Ubuntu?", "sudo apt install paquete", "sudo apt get paquete", "sudo install app", "download paquete", "'apt install' es la instrucción estándar para instalar cualquier software desde los repositorios."),
                            cmd("Instala el monitor de procesos 'htop' en tu sistema:", listOf("sudo apt install htop", "apt install htop", "sudo apt install -y htop"), "sudo apt install htop", "APT descarga htop, resuelve sus dependencias y lo deja listo para ejecutarse."),
                            mc("¿Qué es una 'dependencia' en el empaquetado de software en Linux?", "Una librería o paquete adicional que un programa necesita obligatoriamente para funcionar", "La contraseña de red", "La velocidad de la CPU", "Un archivo temporal", "Si un programa necesita libssl o python, APT las detecta y las instala automáticamente a la vez."),
                            cmd("Instala dos herramientas esenciales ('git' y 'curl') en un solo comando:", listOf("sudo apt install git curl", "sudo apt install -y git curl", "apt install git curl"), "sudo apt install git curl", "Puedes listar tantos paquetes como desees separados por espacios para instalarlos en lote."),
                            mc("¿Qué bandera permite SIMULAR la instalación de un paquete sin modificar realmente nada en el disco?", "--dry-run (o -s)", "--test", "--fake", "--try", "'apt install --dry-run paquete' simula todo el proceso mostrando dependencias y espacio sin alterar el sistema."),
                            cmd("Reinstala un paquete corrupto o con archivos dañados usando la opción adecuada:", listOf("sudo apt install --reinstall htop", "apt install --reinstall htop"), "sudo apt install --reinstall paquete", "La bandera --reinstall descarga nuevamente el paquete y sobreescribe sus archivos binarios originales."),
                            fillFlag("Opción para simular una instalación de APT sin aplicar cambios:", "sudo apt install --", listOf("dry-run"), "dry-run", "--dry-run permite inspeccionar qué paquetes se instalarían o desinstalarían antes de comprometer el sistema."),
                            predictOutput("Si instalas una aplicación que requiere 3 librerías no presentes en el sistema, ¿qué hace APT?", "sudo apt install app", "Descarga e instala la aplicación y las 3 librerías de forma totalmente automática", "Da error y se niega a instalar", "Te pide compilar el kernel", "Se borra la aplicación", "La mayor ventaja de APT sobre herramientas de bajo nivel es la resolución automática de dependencias."),
                            matchCommand("Instalar un paquete con APT", "sudo apt install", "sudo apt remove", "sudo apt purge", "sudo apt update", "sudo apt install coloca el nuevo programa en el sistema."),
                            mc("¿Dónde se instalan normalmente los ejecutables principales de programas instalados con APT?", "En directorios del sistema como /usr/bin o /bin", "En /home/usuario/Descargas", "En /tmp", "En el kernel", "Los ejecutables estándar se colocan en /usr/bin para estar disponibles en el \$PATH de todos los usuarios.")
                        )
                    ),
                    Lesson(
                        id = "basic_packages_4",
                        title = "apt remove vs purge: Desinstalación y Limpieza",
                        description = "Elimina programas conservando configuraciones o borrándolas al 100% con purge",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Qué diferencia fundamental existe entre 'apt remove' y 'apt purge'?", "remove desinstala el programa pero CONSERVA sus archivos de configuración; purge borra TODO", "remove apaga el PC; purge borra el usuario", "purge es solo para juegos", "Son idénticos", "Si quieres reinstalar en el futuro conservando tu configuración usa remove; si quieres borrar todo rastro usa purge."),
                            cmd("Desinstala el servidor web 'apache2' manteniendo sus archivos de configuración en /etc:", listOf("sudo apt remove apache2", "apt remove apache2"), "sudo apt remove apache2", "apt remove elimina los ejecutables pero deja tus configuraciones intactas."),
                            cmd("Desinstala y purga completamente el paquete 'apache2' borrando también sus archivos de configuración:", listOf("sudo apt purge apache2", "apt purge apache2"), "sudo apt purge apache2", "apt purge elimina los binarios y elimina las carpetas de configuración en /etc/apache2."),
                            mc("¿Cuál es la función del comando 'sudo apt autoremove'?", "Eliminar librerías y dependencias huérfanas que ya ningún programa instalado necesita", "Actualizar el sistema", "Reiniciar los servicios", "Borrar logs viejos", "Cuando desinstalas un programa, sus librerías asociadas quedan huérfanas; autoremove limpia esa basura."),
                            cmd("Limpia las dependencias huérfanas que ya no son requeridas por ningún software:", listOf("sudo apt autoremove", "sudo apt autoremove -y", "apt autoremove"), "sudo apt autoremove", "sudo apt autoremove mantiene el sistema limpio y recupera espacio valioso en disco."),
                            mc("¿Qué hace el comando 'sudo apt clean'?", "Vacía la caché local de archivos instaladores '.deb' descargados en /var/cache/apt/archives/", "Desinstala todos los programas", "Formatea el disco", "Limpia la memoria RAM", "apt clean libera gigabytes de espacio borrando los instaladores .deb que ya fueron instalados con éxito."),
                            fillFlag("Comando de APT para eliminar un programa y todas sus configuraciones:", "sudo apt ", listOf("purge"), "purge", "purge es la opción recomendada cuando una configuración está rota y deseas empezar desde cero."),
                            predictOutput("Si desinstalas un programa con 'apt remove' y luego lo vuelves a instalar, ¿qué ocurre con sus ajustes?", "sudo apt install app", "Tus configuraciones previas siguen existiendo y el programa arranca con tus ajustes anteriores", "Se borran para siempre", "El programa no arranca", "Da error de configuración duplicada", "Al usar remove, los archivos en /etc/ se preservan esperando una posible reinstalación."),
                            matchCommand("Desinstalar software conservando archivos de configuración", "apt remove", "apt purge", "apt autoremove", "apt clean", "remove conserva los archivos de configuración."),
                            matchCommand("Desinstalar software eliminando completamente todo archivo de configuración", "apt purge", "apt remove", "apt update", "apt upgrade", "purge no deja ningún rastro de configuración en el sistema.")
                        )
                    ),
                    Lesson(
                        id = "basic_packages_5",
                        title = "apt search y show: Búsqueda y Ficha Técnica",
                        description = "Encuentra software en los repositorios y consulta versión, tamaño y dependencias",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Qué comando permite buscar paquetes en los repositorios por palabra clave o descripción?", "apt search palabra", "apt find palabra", "apt look palabra", "apt query palabra", "'apt search' examina los nombres y descripciones de todos los paquetes indexados."),
                            cmd("Busca en los repositorios paquetes relacionados con el servidor web 'nginx':", listOf("apt search nginx"), "apt search seguido del término", "apt search nginx devuelve una lista con todos los paquetes disponibles y un breve resumen."),
                            mc("¿Qué comando muestra la ficha técnica completa, tamaño, dependencias y versión de un paquete?", "apt show paquete", "apt info paquete", "apt details paquete", "apt desc paquete", "'apt show' imprime los metadatos completos del paquete antes de que decidas instalarlo."),
                            cmd("Muestra la información y ficha técnica detallada del paquete 'curl':", listOf("apt show curl"), "apt show curl", "apt show curl muestra versión, dependencias, mantenedor, tamaño de descarga y descripción extensa."),
                            mc("En la salida de 'apt show', ¿qué campo indica los paquetes que deben instalarse previamente?", "Depends:", "Version:", "Maintainer:", "Section:", "El campo 'Depends' lista las librerías exactas que el paquete requiere para poder operar."),
                            cmd("Lista todos los paquetes que se encuentran actualmente instalados en el sistema con APT:", listOf("apt list --installed"), "apt list con la bandera --installed", "apt list --installed genera el inventario de software instalado a través de los repositorios."),
                            fillFlag("Bandera de 'apt list' para filtrar únicamente el software instalado:", "apt list --", listOf("installed"), "installed", "La opción --installed omite los millones de paquetes disponibles que no tienes en tu máquina."),
                            predictOutput("Si buscas un programa con 'apt search' y ves '[installed]' al lado del nombre, ¿qué significa?", "apt search python3", "El paquete ya se encuentra instalado en tu máquina", "El paquete es de pago", "El paquete está roto", "El paquete no existe", "La etiqueta '[installed]' confirma que ese paquete ya forma parte de tu sistema."),
                            matchCommand("Comando para buscar paquetes en los repositorios", "apt search", "apt show", "apt install", "dpkg -l", "apt search explora la base de datos de repositorios."),
                            matchCommand("Comando para consultar la ficha técnica y dependencias de un paquete", "apt show", "apt search", "apt upgrade", "apt update", "apt show muestra los detalles y descripción oficial.")
                        )
                    ),
                    Lesson(
                        id = "basic_packages_6",
                        title = "dpkg: Instalación Directa de Paquetes .deb",
                        description = "Instala paquetes locales descargados y repara dependencias rotas con apt install -f",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Qué es 'dpkg' en Debian y Ubuntu?", "El gestor de paquetes de bajo nivel que manipula directamente archivos .deb individuales", "Un navegador web", "El gestor de arranque", "El cortafuegos", "dpkg es el motor subyacente que instala y desempaca los archivos .deb; APT es la interfaz de alto nivel que gestiona repositorios y dependencias."),
                            mc("¿Cuál es la bandera de dpkg para INSTALAR un archivo '.deb' descargado manualmente?", "-i (o --install)", "-a", "-r", "-d", "'dpkg -i archivo.deb' desempaqueta e instala el software directamente en el sistema."),
                            cmd("Instala el archivo de paquete local 'discord.deb' usando dpkg con privilegios de superusuario:", listOf("sudo dpkg -i discord.deb", "dpkg -i discord.deb"), "sudo dpkg -i discord.deb", "dpkg -i requiere privilegios de root para escribir en los directorios del sistema."),
                            mc("¿Por qué falla 'dpkg -i' si el paquete requiere librerías que no están instaladas?", "Porque dpkg no tiene conexión a internet ni resuelve dependencias de repositorios", "Porque el archivo tiene virus", "Porque la máquina se reinicia", "Porque dpkg solo funciona en modo texto", "dpkg solo manipula el archivo local que le pasas; si faltan dependencias, se detiene y avisa del error."),
                            cmd("Repara y descarga automáticamente las dependencias faltantes tras un fallo de dpkg:", listOf("sudo apt install -f", "sudo apt --fix-broken install", "apt install -f"), "sudo apt install con la bandera -f (fix-broken)", "'sudo apt install -f' (o --fix-broken) examina los paquetes a medio instalar y descarga sus dependencias de internet."),
                            cmd("Lista todos los paquetes instalados en el sistema usando dpkg con paginador o filtro:", listOf("dpkg -l", "dpkg --list"), "dpkg -l", "dpkg -l muestra el estado de instalación de cada paquete del sistema."),
                            mc("En la salida de 'dpkg -l', ¿qué indican las dos primeras letras 'ii' al inicio de cada línea?", "Estado deseado 'install' y estado actual 'installed' (paquete instalado y configurado correctamente)", "Error grave", "Paquete infectado", "Paquete desinstalado", "La primera 'i' indica que debe estar instalado; la segunda 'i' confirma que está instalado con éxito."),
                            fillFlag("Bandera de dpkg para consultar a qué paquete instalado pertenece un archivo específico (ej. /bin/ls):", "dpkg -", listOf("S"), "Bandera S mayúscula de Search", "dpkg -S /bin/ls te revela qué paquete del sistema instaló ese binario."),
                            predictOutput("Si ejecutas 'dpkg -L curl', ¿qué tipo de información obtienes?", "dpkg -L curl", "La lista completa de todos los archivos y rutas donde se instaló curl", "La versión de curl", "La contraseña de curl", "El tamaño de la red", "La bandera -L lista todos los ficheros que ese paquete colocó en el disco duro."),
                            matchCommand("Comando de bajo nivel para instalar un paquete .deb local", "dpkg -i", "apt search", "apt show", "tar -xvf", "dpkg -i instala archivos .deb locales.")
                        )
                    )
                )
            ),
            // ==========================================
            // UNIDAD: EVALUACIÓN DE MAESTRÍA BÁSICA (1 lecciones)
            // ==========================================
            CourseUnit(
                id = "basic_checkpoint",
                title = "Evaluación de Maestría Básica",
                emoji = "🏆",
                description = "Demuestra tu dominio absoluto de los fundamentos de Linux",
                lessons = listOf(
                    Lesson(
                        id = "checkpoint_basic",
                        title = "Checkpoint Básico",
                        description = "Demuestra lo aprendido en el nivel básico",
                        type = LessonType.CHECKPOINT,
                        xpReward = 50,
                        questions = listOf(
                            mc("¿Cuál es la diferencia entre el kernel y una distribución?", "El kernel es el núcleo; la distro añade software y herramientas", "Son lo mismo", "La distro es el kernel", "El kernel solo existe en servidores", "El kernel gestiona hardware; la distro empaqueta kernel + herramientas + escritorio."),
                            cmd("Lista archivos ocultos con detalles en el directorio actual:", listOf("ls -la", "ls -al"), "ls con opciones -l y -a", "ls -la muestra permisos, dueño, tamaño y archivos ocultos."),
                            mc("¿Qué permisos da chmod 600 a un archivo?", "rw------- (solo el dueño lee y escribe)", "rwxrwxrwx", "rwxr-xr-x", "rw-r--r--", "600 = dueño rw-, grupo sin permisos, otros sin permisos."),
                            cmd("Crea un directorio 'proyecto' y dentro un archivo 'readme.txt':", listOf("mkdir -p proyecto && touch proyecto/readme.txt", "mkdir proyecto; touch proyecto/readme.txt"), "mkdir -p y touch en secuencia", "mkdir -p crea la carpeta; touch crea el archivo dentro."),
                            mc("¿Qué señal envía kill -9?", "SIGKILL (terminación forzada)", "SIGTERM (terminación amable)", "SIGHUP (recargar configuración)", "SIGSTOP (pausar)", "kill -9 (SIGKILL) termina el proceso sin posibilidad de limpieza."),
                            cmd("Muestra todos los procesos y filtra los que contienen 'ssh':", listOf("ps aux | grep ssh", "ps -ef | grep ssh"), "ps combinado con pipe y grep", "ps aux lista procesos; grep ssh filtra líneas que contienen ssh."),
                            mc("¿Qué directorio del FHS contiene configuraciones del sistema?", "/etc", "/home", "/tmp", "/usr", "/etc almacena archivos de configuración como passwd, hosts y fstab."),
                            cmd("Copia 'config.conf' de forma segura a admin@servidor:/etc/:", listOf("scp config.conf admin@servidor:/etc/", "scp config.conf admin@servidor.com:/etc/"), "scp con usuario@host:ruta", "scp usa SSH para transferir archivos de forma cifrada."),
                            mc("¿Qué comando te indica en qué directorio te encuentras actualmente?", "pwd", "cd", "ls", "find", "pwd imprime el directorio de trabajo (Print Working Directory)."),
                            predictOutput("¿Qué imprime whoami si iniciaste sesión como 'root'?", "whoami", "root", "admin", "usuario", "Error", "Muestra tu nombre de usuario actual."),
                            matchCommand("Cambiar permisos de ejecución", "chmod +x", "chown", "chgrp", "cd", "+x otorga permiso de ejecución."),
                            fillFlag("Envía el proceso actual al fondo usando el teclado:", "Ctrl+", listOf("Z", "z"), "la última letra del abecedario", "Ctrl+Z suspende y libera la terminal."),
                            cmd("Instala 'curl' en una distro basada en Debian/Ubuntu:", listOf("sudo apt install curl", "apt install curl"), "usa apt install", "Sudo apt install te permite instalar paquetes de los repositorios."),
                            mc("¿Para qué sirve la barra ( | ) también llamada 'pipe'?", "Pasa la salida de un comando como entrada del siguiente", "Separa rutas de archivos", "Borra el archivo", "Es un adorno", "Ejemplo: cat archivo.txt | grep 'palabra'"),
                            fillFlag("Regresa al directorio home desde cualquier lugar:", "\$ ", listOf("cd", "cd ~"), "cd sin nada más", "Simplemente 'cd' o 'cd ~' te llevan a casa.")
                        )
                    )
                )
            )
    )

    val level: CourseLevel = CourseLevel(
        id = "level_basic",
        title = "Básico",
        subtitle = "Fundamentos y Habilidades Esenciales de Linux (100 Lecciones)",
        emoji = "🐧",
        units = coreUnits + CourseLevelBasicExtended.units
    )
}
