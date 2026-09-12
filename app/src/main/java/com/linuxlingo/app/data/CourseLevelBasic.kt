package com.linuxlingo.app.data

import com.linuxlingo.app.data.QuestionBuilders.cmd
import com.linuxlingo.app.data.QuestionBuilders.fillFlag
import com.linuxlingo.app.data.QuestionBuilders.matchCommand
import com.linuxlingo.app.data.QuestionBuilders.mc
import com.linuxlingo.app.data.QuestionBuilders.predictOutput

object CourseLevelBasic {
    val level = CourseLevel(
        id = "level_basic",
        title = "Básico",
        subtitle = "Fundamentos de Linux",
        emoji = "🐧",
        units = listOf(
            CourseUnit(
                id = "basic_intro",
                title = "Introducción",
                emoji = "🐧",
                description = "Conceptos fundamentales de Linux",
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
                            fillFlag("Actualiza el sistema en Ubuntu asumiendo 'sí' a todo:", "sudo apt upgrade -", listOf("y", "yes"), "la 'y' de yes", "-y acepta todas las confirmaciones."),
                            cmd("Instala un paquete en Ubuntu (ej. htop):", listOf("sudo apt install htop"), "usa install y el nombre", "apt install instala nuevos paquetes."),
                            mc("¿Qué significa 'Rolling Release'?", "Actualizaciones continuas sin versiones mayores", "Versiones fijas cada 6 meses", "Que es lento", "Que usa mucha RAM", "Arch Linux es Rolling Release, siempre tienes lo último."),
                            mc("¿Ubuntu está basado en qué otra distro?", "Debian", "Arch", "Fedora", "Red Hat", "Ubuntu toma paquetes inestables de Debian y los estabiliza."),
                            mc("¿Qué entorno de escritorio usa Ubuntu por defecto hoy en día?", "GNOME", "KDE", "XFCE", "Cinnamon", "GNOME es el escritorio estándar de Ubuntu.")
                        )
                    ),
                    Lesson(
                        id = "basic_intro_3",
                        title = "Terminal básica",
                        description = "Abre y usa la terminal por primera vez",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Qué es una terminal en Linux?", "Una interfaz de línea de comandos para interactuar con el sistema", "Un monitor físico", "Un tipo de archivo", "Un servicio de red", "La terminal permite ejecutar comandos escribiendo texto en lugar de usar el ratón."),
                            mc("¿Qué tecla combina con C para cancelar un comando en ejecución?", "Ctrl", "Alt", "Shift", "Tab", "Ctrl+C envía SIGINT y cancela el proceso en primer plano."),
                            mc("¿Qué hace el historial de comandos?", "Guarda comandos anteriores para reutilizarlos", "Borra la terminal", "Muestra el manual", "Cambia permisos", "Puedes navegar el historial con las flechas ↑ y ↓ o con el comando history."),
                            cmd("Escribe el comando para ver tu historial de comandos:", listOf("history"), "Muestra comandos ejecutados anteriormente", "history lista los comandos recientes de la sesión actual."),
                            cmd("Escribe el comando para mostrar tu nombre de usuario:", listOf("whoami"), "Who am I — 6 letras", "whoami imprime el usuario con el que iniciaste sesión."),
                            predictOutput("¿Qué imprime este comando?", "echo Hola", "Hola", "echo Hola", "bash: echo: command not found", "Error de sintaxis", "echo imprime el texto que le pases como argumento."),
                            matchCommand("¿Qué comando lista archivos en un directorio?", "ls", "cd", "pwd", "cat", "ls (list) muestra el contenido de directorios."),
                            fillFlag("Completa la bandera para listar todos los archivos incluyendo ocultos:", "ls -", listOf("la", "al", "a"), "Combina -l (detallado) y -a (ocultos)", "ls -la o ls -al listan archivos ocultos con detalle."),
                            mc("¿Cómo autocompletas un comando o nombre de archivo?", "Usando la tecla Tab", "Usando Ctrl", "Usando Shift", "Usando Alt", "Tab es el mejor amigo en la terminal, te ahorra escribir."),
                            mc("¿Qué hace el comando 'clear'?", "Limpia la pantalla de la terminal", "Borra archivos", "Cierra la sesión", "Apaga el PC", "Puedes usar 'clear' o presionar Ctrl+L."),
                            cmd("Limpia la terminal:", listOf("clear"), "borra el texto visible", "clear deja la terminal limpia."),
                            predictOutput("¿Qué imprime pwd si estás en tu home (usuario 'juan')?", "pwd", "/home/juan", "/juan", "/root", "home", "pwd muestra la ruta absoluta del directorio."),
                            mc("¿Qué es el 'prompt'?", "El texto que indica que la terminal está lista para recibir comandos", "Un error", "Un comando", "Un archivo oculto", "Suele terminar en $ o #."),
                            matchCommand("¿Para qué sirve cd?", "Cambiar de directorio", "Listar archivos", "Crear directorios", "Borrar", "cd = change directory."),
                            fillFlag("Usa el atajo para ir al directorio anterior (como el botón Atrás):", "cd ", listOf("-"), "un guión", "cd - te regresa al directorio donde estabas antes.")
                        )
                    )
                )
            ),
            CourseUnit(
                id = "basic_terminal",
                title = "Terminal",
                emoji = "💻",
                description = "Navega y trabaja en la terminal",
                lessons = listOf(
                    Lesson(
                        id = "basic_terminal_1",
                        title = "pwd, ls y cd",
                        description = "Navega por el sistema de archivos",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Qué comando muestra el directorio actual?", "pwd", "ls", "cd", "whoami", "pwd (print working directory) muestra la ruta completa del directorio actual."),
                            mc("¿Qué hace el comando 'ls'?", "Lista archivos y carpetas", "Elimina archivos", "Copia archivos", "Cambia de directorio", "ls lista el contenido del directorio. Usa 'ls -la' para ver ocultos y detalles."),
                            mc("¿Cómo subes un nivel en el árbol de directorios?", "cd ..", "cd /", "cd ~", "cd -", "cd .. sube al directorio padre. cd - vuelve al directorio anterior."),
                            cmd("Escribe el comando para mostrar el directorio actual:", listOf("pwd"), "Print Working Directory — 3 letras", "pwd imprime la ruta completa del directorio en el que estás."),
                            cmd("Escribe el comando para cambiar al directorio /home:", listOf("cd /home"), "change directory + ruta absoluta", "cd cambia el directorio de trabajo. Usa rutas absolutas (/) o relativas.", "dir:/home"),
                            mc("¿Qué significa 'cd ~'?", "Ir a tu directorio personal (home)", "Ir a la raíz", "Subir un nivel", "Ir a /etc", "El símbolo ~ representa el directorio home del usuario."),
                            mc("¿Cómo listas los archivos ordenados por fecha (más nuevos primero)?", "ls -lt", "ls -lS", "ls -la", "ls -a", "La bandera -t ordena por tiempo (fecha de modificación)."),
                            predictOutput("Si estás en /home/user y haces 'cd ..', ¿dónde quedas?", "pwd", "/home", "/", "/home/user", "/root", "Subiste un nivel desde /home/user a /home."),
                            matchCommand("Muestra en qué carpeta estoy", "pwd", "cd", "ls", "tree", "pwd te ubica en el sistema."),
                            fillFlag("Lista archivos mostrando sus tamaños en un formato legible (ej. KB, MB):", "ls -l", listOf("h"), "h de human-readable", "-lh muestra tamaños legibles."),
                            mc("¿Qué hace 'cd /'?", "Te lleva al directorio raíz del sistema", "Da un error", "Te lleva al home", "Sube un nivel", "La barra diagonal '/' es la raíz de todo el sistema de archivos."),
                            cmd("Ve al directorio raíz:", listOf("cd /"), "cd a la diagonal", "El directorio / contiene todo lo demás en Linux."),
                            mc("¿Qué hace 'ls -R'?", "Lista de forma recursiva (directorios y subdirectorios)", "Fuerza la lista", "Borra todo", "Nada", "Muestra el árbol completo del directorio."),
                            cmd("Lista el contenido de /var sin cambiar de directorio:", listOf("ls /var"), "pásale el argumento /var a ls", "ls acepta rutas como argumentos."),
                            fillFlag("Ve al directorio home de tu usuario con un solo símbolo:", "cd ", listOf("~"), "la tilde de la eñe", "~ es equivalente a /home/tu_usuario.")
                        )
                    ),
                    Lesson(
                        id = "basic_terminal_2",
                        title = "Archivos: cat y touch",
                        description = "Lee y crea archivos de texto",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Qué hace el comando 'cat'?", "Muestra el contenido de un archivo en la terminal", "Crea un directorio", "Copia archivos", "Cambia permisos", "cat concatena y muestra archivos. También puede unir varios: cat a.txt b.txt."),
                            mc("¿Qué hace 'touch archivo.txt'?", "Crea un archivo vacío o actualiza su fecha de modificación", "Elimina el archivo", "Mueve el archivo", "Comprime el archivo", "touch crea archivos vacíos si no existen, o actualiza su timestamp."),
                            mc("¿Cómo listas archivos ocultos (que empiezan con punto)?", "ls -a", "ls -h", "ls -r", "ls -t", "ls -a muestra todos los archivos, incluidos los ocultos como .bashrc."),
                            cmd("Escribe el comando para ver el contenido de 'notas.txt':", listOf("cat notas.txt"), "concatenate + nombre del archivo", "cat imprime el contenido del archivo en la salida estándar."),
                            cmd("Escribe el comando para crear un archivo vacío llamado 'nuevo.txt':", listOf("touch nuevo.txt"), "touch + nombre del archivo", "touch crea el archivo si no existe."),
                            mc("¿Para qué sirve el comando 'less'?", "Ver el contenido de un archivo largo, página a página", "Borrar un archivo", "Comprimir un archivo", "Contar las líneas", "less es un paginador que permite subir y bajar por el texto."),
                            mc("¿Cómo puedes ver las primeras 10 líneas de un archivo?", "head archivo.txt", "tail archivo.txt", "cat archivo.txt", "top archivo.txt", "head muestra el inicio del archivo."),
                            predictOutput("¿Qué imprime 'cat archivo.txt' si el archivo tiene 'Hola' adentro?", "cat archivo.txt", "Hola", "archivo.txt", "Nada", "Error", "Muestra exactamente el contenido del archivo."),
                            matchCommand("¿Qué comando muestra el FINAL de un archivo?", "tail", "head", "cat", "less", "tail muestra por defecto las últimas 10 líneas."),
                            fillFlag("Sigue los cambios de un archivo en tiempo real (ej. logs):", "tail -", listOf("f"), "f de follow", "-f mantiene el archivo abierto para leer nuevos cambios."),
                            cmd("Crea dos archivos a la vez: a.txt y b.txt", listOf("touch a.txt b.txt"), "touch acepta varios argumentos", "Puedes pasar múltiples archivos a touch o a cat."),
                            mc("¿Qué pasa si haces 'touch' sobre un archivo que ya existe?", "Se actualiza su fecha de última modificación", "Se borra el contenido", "Da error", "Crea un duplicado", "Solo cambia los timestamps sin alterar el contenido."),
                            cmd("Muestra las últimas 10 líneas de system.log:", listOf("tail system.log"), "usa tail con el nombre", "tail es excelente para revisar logs."),
                            mc("¿Cómo verías el número de líneas, palabras y bytes de un archivo?", "wc archivo.txt", "count archivo.txt", "length archivo.txt", "size archivo.txt", "wc significa word count."),
                            fillFlag("Muestra solo el número de líneas con wc:", "wc -", listOf("l"), "l de lines", "wc -l te da el total de líneas del archivo.")
                        )
                    ),
                    Lesson(
                        id = "basic_terminal_3",
                        title = "Comandos útiles",
                        description = "Herramientas esenciales de la terminal",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Qué comando muestra el manual de un comando?", "man", "help", "info", "doc", "man muestra la página del manual. Ejemplo: 'man ls'."),
                            mc("¿Qué hace 'clear'?", "Limpia la pantalla de la terminal", "Borra archivos", "Cierra la sesión", "Reinicia el sistema", "clear limpia la pantalla. También puedes usar Ctrl+L."),
                            mc("¿Qué muestra el comando 'date'?", "La fecha y hora actuales del sistema", "El historial de comandos", "Los procesos activos", "Las interfaces de red", "date muestra la fecha y hora. date -u muestra en UTC."),
                            cmd("Escribe el comando para limpiar la pantalla de la terminal:", listOf("clear"), "Borra el contenido visible de la terminal", "clear limpia la pantalla para una vista más ordenada."),
                            cmd("Escribe el comando para ver el manual de 'ls':", listOf("man ls"), "manual + nombre del comando", "man ls abre la documentación completa del comando ls."),
                            mc("¿Cómo sales de una página del manual (man)?", "Presionando la tecla 'q'", "Ctrl+C", "Esc", "Escribiendo exit", "Las páginas del manual se abren con un paginador (usualmente less), de donde se sale con 'q'."),
                            mc("¿Qué hace el comando 'echo'?", "Imprime en la pantalla el texto que le pases", "Hace un sonido", "Borra una línea", "Busca archivos", "Es útil para imprimir variables o escribir texto en archivos."),
                            predictOutput("¿Qué imprime 'echo \$USER'?", "echo \$USER", "Tu nombre de usuario actual", "USER", "\$USER", "Nada", "Imprime el valor de la variable de entorno USER."),
                            matchCommand("¿Qué comando muestra un calendario en la terminal?", "cal", "date", "time", "clock", "cal imprime un pequeño calendario del mes actual."),
                            fillFlag("Busca texto dentro de man (barra invertida):", "", listOf("/"), "es la barra inclinada hacia la derecha", "Al presionar '/' dentro de man, puedes escribir un término para buscar."),
                            cmd("Muestra la fecha y hora actuales:", listOf("date"), "date command", "date te da la fecha de tu zona horaria local."),
                            mc("¿Qué atajo de teclado equivale a escribir 'clear'?", "Ctrl+L", "Ctrl+C", "Ctrl+D", "Ctrl+Z", "Ctrl+L es muy rápido para limpiar la pantalla."),
                            mc("¿Para qué sirve el comando 'alias'?", "Para crear atajos para comandos más largos", "Para cambiar de usuario", "Para borrar archivos", "Para listar redes", "Ejemplo: alias ll='ls -la'"),
                            cmd("Crea un atajo temporal: haz que 'c' sea igual a 'clear'", listOf("alias c='clear'", "alias c=clear"), "usa alias nombre='valor'", "Ahora si escribes 'c', la pantalla se limpiará."),
                            fillFlag("¿Qué comando te dice cuánto tiempo lleva encendido el sistema?", "", listOf("uptime"), "up time (tiempo arriba)", "uptime te dice desde hace cuánto no apagas la máquina.")
                        )
                    )
                )
            ),
            CourseUnit(
                id = "basic_files",
                title = "Archivos",
                emoji = "📁",
                description = "Gestiona archivos y permisos",
                lessons = listOf(
                    Lesson(
                        id = "basic_files_1",
                        title = "mkdir, cp, mv y rm",
                        description = "Crea, copia, mueve y elimina",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Qué comando crea un directorio llamado 'proyecto'?", "mkdir proyecto", "touch proyecto", "new proyecto", "create proyecto", "mkdir crea directorios. Usa 'mkdir -p ruta/anidada' para carpetas intermedias."),
                            mc("¿Cómo copias 'archivo.txt' a 'copia.txt'?", "cp archivo.txt copia.txt", "mv archivo.txt copia.txt", "copy archivo.txt copia.txt", "ln archivo.txt copia.txt", "cp copia archivos. mv mueve o renombra. cp -r copia directorios."),
                            mc("¿Qué hace 'rm -rf carpeta/'?", "Elimina la carpeta y su contenido sin confirmación", "Renombra la carpeta", "Comprime la carpeta", "Lista el contenido", "rm -rf elimina recursivamente. ¡Ten cuidado! Es irreversible."),
                            cmd("Escribe el comando para crear una carpeta llamada 'proyecto':", listOf("mkdir proyecto"), "make directory + nombre", "mkdir crea directorios. mkdir -p crea rutas anidadas."),
                            cmd("Escribe el comando para mover 'datos.txt' a la carpeta 'backup/':", listOf("mv datos.txt backup/", "mv datos.txt backup"), "move: origen y destino", "mv mueve o renombra archivos y directorios."),
                            mc("¿Qué comando se usa para renombrar un archivo en Linux?", "mv", "rn", "rename", "cp", "Se usa 'mv viejo.txt nuevo.txt'. En Linux mover y renombrar es lo mismo."),
                            mc("¿Qué significa la bandera '-r' o '-R' en comandos como cp o rm?", "Recursivo (actúa sobre el directorio y todo su contenido interno)", "Rápido", "Remoto", "Real", "Recursivo permite operar sobre carpetas y todos sus archivos."),
                            predictOutput("Si tienes a.txt y haces 'cp a.txt b.txt', ¿qué ocurre?", "ls", "Habrá a.txt y b.txt (idénticos)", "Solo b.txt", "Se borra a.txt", "Da error", "cp crea un duplicado exacto, dejando el original intacto."),
                            matchCommand("¿Qué comando borra archivos?", "rm", "del", "remove", "erase", "rm significa remove."),
                            fillFlag("Elimina un directorio vacío (sin usar rm):", "", listOf("rmdir"), "remove directory", "rmdir solo funciona si el directorio está completamente vacío."),
                            cmd("Borra el archivo basura.txt:", listOf("rm basura.txt"), "usa rm", "Elimina el archivo."),
                            mc("¿Qué bandera de 'rm' te pide confirmación antes de cada borrado?", "-i", "-f", "-r", "-v", "La bandera -i significa interactivo, te preguntará y/n."),
                            cmd("Copia la carpeta 'docs' y todo su contenido a 'backup_docs':", listOf("cp -r docs backup_docs", "cp -R docs backup_docs"), "usa copy con la opción recursiva", "Si copias carpetas con contenido, siempre necesitas -r."),
                            mc("¿Qué pasa si haces 'rm *'?", "Borra todos los archivos (no ocultos) del directorio actual", "Borra el directorio raíz", "No hace nada", "Cierra la sesión", "El asterisco * es un comodín que incluye a todos los archivos."),
                            fillFlag("Fuerza el borrado sin que te pregunte nada usando rm:", "rm -", listOf("f"), "f de force", "Cuidado, -f no pregunta.")
                        )
                    ),
                    Lesson(
                        id = "basic_files_2",
                        title = "Permisos con chmod",
                        description = "Controla quién puede leer, escribir y ejecutar",
                        xpReward = 20,
                        questions = listOf(
                            mc("¿Qué comando cambia permisos de un archivo?", "chmod", "chown", "chgrp", "umask", "chmod cambia permisos (r, w, x). Ejemplo: chmod 755 script.sh"),
                            mc("¿Qué significa 'rwx' para el propietario?", "Lectura, escritura y ejecución", "Solo lectura", "Solo ejecución", "Sin permisos", "r=lectura (4), w=escritura (2), x=ejecución (1). rwx = 7 en octal."),
                            mc("¿Qué permisos representa el número 644?", "rw-r--r--", "rwxrwxrwx", "rwxr-xr-x", "rw-------", "644 = dueño rw-, grupo r--, otros r--. Común para archivos de texto."),
                            cmd("Escribe el comando para dar permisos 755 a 'script.sh':", listOf("chmod 755 script.sh"), "change mode + permisos octales + archivo", "chmod 755 da rwx al dueño y r-x al grupo y otros."),
                            cmd("Escribe el comando para dar permiso de ejecución al dueño con notación simbólica:", listOf("chmod u+x script.sh", "chmod +x script.sh"), "u+x añade ejecución al usuario (dueño)", "chmod u+x añade ejecución solo al propietario. +x lo añade a todos."),
                            mc("¿Qué comando cambia el dueño de un archivo?", "chown", "chmod", "chgrp", "owner", "chown (change owner) permite cambiar el usuario o grupo de un archivo."),
                            mc("¿Qué valor numérico tiene el permiso de Lectura (read)?", "4", "2", "1", "7", "Lectura es 4, escritura es 2, ejecución es 1."),
                            predictOutput("Si un script tiene permisos 777, ¿quién puede ejecutarlo?", "ls -l", "Cualquier usuario", "Solo el dueño", "Solo root", "Nadie", "777 es rwxrwxrwx, permisos completos para todos."),
                            matchCommand("Cambiar el grupo dueño de un archivo", "chgrp", "chmod", "chown", "group", "chgrp cambia específicamente el grupo."),
                            fillFlag("Quita el permiso de escritura a 'otros' (others) en modo simbólico:", "chmod o", listOf("-w"), "menos y w", "o-w remueve la escritura para los otros usuarios."),
                            cmd("Cambia el dueño de 'archivo.txt' al usuario 'juan':", listOf("chown juan archivo.txt", "sudo chown juan archivo.txt"), "chown usuario archivo", "Normalmente requieres sudo para cambiar el dueño a otra persona."),
                            mc("¿Cuáles son los tres bloques de permisos de un archivo?", "Dueño (user), Grupo (group), Otros (others)", "Root, Admin, Invitado", "Lectura, Escritura, Edición", "Sistema, Red, Local", "Los permisos siempre se dividen en u, g y o."),
                            mc("¿Qué permiso necesitas para poder hacer 'cd' hacia un directorio?", "Ejecución (x)", "Lectura (r)", "Escritura (w)", "Ninguno", "Para entrar a una carpeta, necesitas el permiso de ejecución (x) de dicha carpeta."),
                            cmd("Añade permiso de ejecución para todos usando +x:", listOf("chmod +x script.sh"), "usa +x", "+x añade rwx a user, group y others según la umask, usualmente la x a todos."),
                            fillFlag("Permisos donde solo el dueño lee y escribe (común en llaves ssh, 600):", "chmod ", listOf("600"), "seis cero cero", "600 es rw-------, máximo nivel de privacidad.")
                        )
                    ),
                    Lesson(
                        id = "basic_files_3",
                        title = "Rutas y FHS",
                        description = "Entiende la jerarquía del sistema de archivos",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Qué directorio contiene los programas y comandos del sistema?", "/usr/bin", "/home", "/tmp", "/var", "/usr/bin almacena la mayoría de binarios de usuario. /bin tiene esenciales del sistema."),
                            mc("¿Para qué sirve el directorio /home?", "Directorios personales de los usuarios", "Archivos de configuración del kernel", "Logs del sistema", "Dispositivos de hardware", "/home contiene las carpetas personales de cada usuario, como /home/juan."),
                            mc("¿Qué diferencia hay entre ruta absoluta y relativa?", "La absoluta empieza desde /, la relativa desde el directorio actual", "La relativa siempre es más corta", "La absoluta solo funciona en root", "No hay diferencia", "Rutas absolutas: /etc/passwd. Relativas: ../config desde el directorio actual."),
                            mc("¿Qué directorio almacena archivos de configuración del sistema?", "/etc", "/opt", "/mnt", "/proc", "/etc contiene configuraciones del sistema como passwd, hosts y fstab."),
                            cmd("Escribe el comando para ir a tu directorio personal (home):", listOf("cd ~", "cd", "cd \$HOME"), "cd con tilde o sin argumentos", "cd ~ o simplemente cd te lleva a tu directorio home."),
                            mc("¿Qué contiene el directorio /tmp?", "Archivos temporales que se borran al reiniciar", "Tus descargas", "Programas esenciales", "El kernel de Linux", "El sistema limpia /tmp periódicamente o en cada reinicio."),
                            mc("¿Qué encontrarás en el directorio /var?", "Datos variables como logs (/var/log) y bases de datos", "Variables de entorno", "Dispositivos", "Archivos de arranque", "Archivos que crecen o cambian constantemente."),
                            predictOutput("Si estás en /var/log y escribes 'cd ..', ¿a dónde vas?", "pwd", "/var", "/", "/var/log", "Da error", "El directorio padre de /var/log es /var."),
                            matchCommand("¿Qué directorio se usa para montar unidades externas USB/CDROM?", "/mnt o /media", "/home", "/dev", "/boot", "Estos directorios son los puntos de montaje estándar."),
                            fillFlag("¿En qué directorio se representan los dispositivos de hardware como archivos?", "/", listOf("dev"), "devices", "En Linux, 'todo es un archivo', incluyendo hardware en /dev (como /dev/sda)."),
                            cmd("Ve directamente al directorio de logs del sistema:", listOf("cd /var/log"), "Usa la ruta absoluta a /var/log", "Allí encontrarás auth.log, syslog, etc."),
                            mc("¿Qué contiene el directorio /boot?", "El kernel y archivos necesarios para el arranque (GRUB)", "Los zapatos", "Los programas de usuario", "Las configuraciones de red", "Contiene lo necesario para que el sistema inicie."),
                            mc("¿Qué significa 'FHS'?", "Filesystem Hierarchy Standard", "Free Hardware System", "File Handling System", "Fast Hash Security", "Es el estándar que define qué va en cada directorio en Linux."),
                            cmd("Imprime tu variable de entorno HOME:", listOf("echo \$HOME"), "Usa echo con \$HOME", "Debe imprimir la ruta a tu carpeta de usuario."),
                            fillFlag("Directorio usado para instalar software opcional de terceros:", "/", listOf("opt"), "opcional", "/opt suele usarse para apps propietarias o pre-compiladas.")
                        )
                    )
                )
            ),
            CourseUnit(
                id = "basic_processes",
                title = "Procesos",
                emoji = "⚙️",
                description = "Monitorea y controla procesos",
                lessons = listOf(
                    Lesson(
                        id = "basic_process_1",
                        title = "ps y top",
                        description = "Visualiza procesos en ejecución",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Qué comando lista los procesos en ejecución?", "ps", "ls", "kill", "df", "ps lista procesos. 'ps aux' muestra todos con detalle."),
                            mc("¿Qué hace el comando 'top'?", "Muestra procesos en tiempo real con uso de CPU y memoria", "Termina un proceso", "Inicia un servicio", "Lista archivos", "top actualiza la lista en vivo. htop es una alternativa más visual."),
                            mc("¿Qué es un PID?", "Identificador único del proceso", "Nombre del proceso", "Prioridad del proceso", "Permiso del proceso", "PID (Process ID) es un número único asignado a cada proceso."),
                            cmd("Escribe el comando para listar todos los procesos con detalle:", listOf("ps aux", "ps -aux"), "ps con opciones para ver todos los procesos", "ps aux muestra usuario, PID, CPU, memoria y comando."),
                            cmd("Escribe el comando para monitorear procesos en tiempo real:", listOf("top", "htop"), "Monitor interactivo de procesos", "top muestra procesos actualizándose. Pulsa q para salir."),
                            mc("¿Qué es un 'demonio' (daemon) en Linux?", "Un proceso que corre en segundo plano gestionando servicios", "Un virus", "Un error del kernel", "El usuario root", "Suelen terminar en 'd', como 'sshd' o 'systemd'."),
                            mc("¿Cuál es el proceso padre de todos los procesos en un Linux moderno?", "systemd o init (PID 1)", "bash", "root", "kernel", "El PID 1 es el primer proceso que arranca en el espacio de usuario."),
                            predictOutput("¿Qué PID tiene el proceso 'init' o 'systemd'?", "PID", "1", "0", "100", "9999", "Siempre es el primer proceso creado por el kernel, por lo que tiene el PID 1."),
                            matchCommand("Mejor versión, colorida e interactiva de 'top'", "htop", "bottom", "ps", "pstree", "htop es más moderno y fácil de leer."),
                            fillFlag("Comando para buscar un proceso por su nombre y obtener su PID (ej. buscar bash):", "", listOf("pgrep", "pidof"), "process grep", "pgrep bash te devolverá los PIDs de bash."),
                            cmd("Visualiza procesos en forma de árbol:", listOf("pstree"), "process tree", "Muestra claramente la relación padre-hijo entre procesos."),
                            mc("¿Qué estado (STAT) en 'ps' indica que un proceso está en ejecución?", "R (Running)", "S (Sleeping)", "Z (Zombie)", "T (Stopped)", "R significa que está corriendo o listo en la CPU."),
                            mc("¿Qué es un proceso 'Zombie' (Z)?", "Un proceso muerto que sigue en la tabla de procesos", "Un proceso peligroso", "Un proceso de alta CPU", "Un proceso de fondo", "No consume recursos (salvo una entrada en la tabla), pero es molesto."),
                            cmd("Inicia htop (asume que está instalado):", listOf("htop"), "igual que top pero con h", "Usa htop para ver las gráficas de colores."),
                            fillFlag("En 'ps aux', ¿qué letra se usa para ver todos los procesos de todos los usuarios?", "ps au", listOf("x"), "la x final", "'x' muestra procesos sin terminal controladora.")
                        )
                    ),
                    Lesson(
                        id = "basic_process_2",
                        title = "kill y jobs",
                        description = "Controla procesos en primer y segundo plano",
                        xpReward = 20,
                        questions = listOf(
                            mc("¿Cómo terminas el proceso con PID 1234?", "kill 1234", "stop 1234", "end 1234", "rm 1234", "kill envía una señal. kill -9 1234 fuerza la terminación."),
                            mc("¿Qué hace Ctrl+Z en la terminal?", "Suspende el proceso en primer plano", "Cierra la terminal", "Copia texto", "Deshace el último comando", "Ctrl+Z suspende el proceso. Usa fg para reanudar o bg para segundo plano."),
                            mc("¿Cómo ejecutas un comando en segundo plano?", "Añadiendo & al final del comando", "Usando bg antes del comando", "Usando nohup solamente", "Usando daemon", "Ejemplo: 'sleep 60 &' permite seguir usando la terminal."),
                            cmd("Escribe el comando para terminar el proceso con PID 1234:", listOf("kill 1234", "kill -9 1234"), "kill + número de proceso", "kill envía SIGTERM. kill -9 envía SIGKILL (forzado)."),
                            cmd("Escribe el comando para listar trabajos en segundo plano:", listOf("jobs"), "Muestra trabajos de la shell actual", "jobs lista procesos suspendidos o en background de la sesión actual."),
                            mc("¿Qué señal envía 'kill -9'?", "SIGKILL", "SIGTERM", "SIGSTOP", "SIGHUP", "SIGKILL mata el proceso forzosamente sin dejarle limpiar recursos."),
                            mc("¿Cómo reanudas un proceso suspendido (Ctrl+Z) y lo traes al primer plano?", "fg", "bg", "resume", "up", "fg (foreground) trae el trabajo actual de nuevo al frente."),
                            predictOutput("Si un comando está en 'jobs' como [1]+, ¿qué hace 'fg 1'?", "fg 1", "Trae el trabajo 1 al primer plano", "Lo borra", "Lo suspende", "Cierra la terminal", "Retoma el control de ese proceso en tu terminal actual."),
                            matchCommand("Comando para matar un proceso por su nombre en vez de PID:", "killall o pkill", "kill", "xkill", "destroy", "killall firefox cerrará todas las instancias de firefox."),
                            fillFlag("Envía el proceso suspendido actual al segundo plano (background):", "", listOf("bg"), "back ground", "bg permite que un proceso pausado siga corriendo en segundo plano."),
                            cmd("Cierra forzosamente el proceso 5678 usando -9:", listOf("kill -9 5678"), "usa la bandera -9", "Úsalo solo si el proceso no responde a un kill normal."),
                            mc("¿Qué herramienta te permite mantener procesos corriendo incluso si cierras la conexión SSH?", "tmux o screen", "jobs", "bg", "kill", "tmux o screen crean sesiones persistentes en la terminal."),
                            mc("¿Qué es SIGHUP?", "Una señal para indicar que la terminal se desconectó", "Un error", "Un virus", "La señal 9", "A menudo los procesos usan SIGHUP (señal 1) para recargar su configuración."),
                            cmd("Mata todos los procesos llamados 'chrome':", listOf("killall chrome", "pkill chrome"), "kill all", "killall es útil para no tener que buscar PIDs."),
                            fillFlag("Ejecuta 'sleep 10' directamente en segundo plano:", "sleep 10 ", listOf("&"), "símbolo ampersand", "Añadir & envía el comando al background desde el inicio.")
                        )
                    )
                )
            ),
            CourseUnit(
                id = "basic_network",
                title = "Red básica",
                emoji = "🌐",
                description = "Comandos de red esenciales",
                lessons = listOf(
                    Lesson(
                        id = "basic_network_1",
                        title = "ping, ip y curl",
                        description = "Diagnostica conectividad de red",
                        xpReward = 15,
                        questions = listOf(
                            mc("¿Qué comando prueba la conectividad a un host?", "ping", "curl", "wget", "ssh", "ping envía paquetes ICMP. Ejemplo: ping google.com"),
                            mc("¿Qué muestra el comando 'ip addr'?", "Direcciones IP de las interfaces de red", "Rutas de red", "Puertos abiertos", "DNS configurado", "ip addr (o ip a) muestra interfaces y direcciones IP."),
                            mc("¿Qué hace 'curl https://ejemplo.com'?", "Transfiere datos desde/hacia un servidor web", "Descarga un archivo por FTP", "Configura el firewall", "Abre un puerto", "curl transfiere datos con URLs. Muy usado para APIs y pruebas HTTP."),
                            cmd("Escribe el comando para hacer ping a google.com:", listOf("ping google.com"), "ping + dominio", "ping mide latencia y verifica conectividad con el host."),
                            cmd("Escribe el comando para ver las direcciones IP de las interfaces:", listOf("ip addr", "ip a", "ip addr show"), "ip + subcomando de direcciones", "ip addr muestra todas las interfaces de red y sus IPs."),
                            mc("¿En Linux el comando 'ping' se detiene solo por defecto?", "No, sigue corriendo hasta presionar Ctrl+C", "Sí, envía 4 paquetes y para", "Sí, envía 10 paquetes y para", "No, nunca se puede detener", "En Windows se detiene en 4, en Linux continúa infinitamente por defecto."),
                            mc("¿Qué herramienta se usa comúnmente para descargar archivos desde la terminal?", "wget", "get", "download", "fetch", "wget url_del_archivo descargará el archivo al directorio actual."),
                            predictOutput("Si haces 'ping localhost', ¿a qué IP apunta?", "IP", "127.0.0.1", "192.168.1.1", "0.0.0.0", "8.8.8.8", "localhost siempre resuelve a la dirección de loopback local."),
                            matchCommand("Muestra puertos abiertos y conexiones activas", "ss o netstat", "ip", "ping", "curl", "ss es el reemplazo moderno de netstat."),
                            fillFlag("Haz ping a 1.1.1.1 limitando a solo 4 paquetes usando la bandera -c (count):", "ping -", listOf("c 4", "c4"), "count 4", "ping -c 4 1.1.1.1 enviará exactamente 4 paquetes y terminará."),
                            cmd("Descarga un archivo usando wget (ej: wget http://archivo.zip):", listOf("wget http://archivo.zip"), "usa wget y la URL", "wget es muy útil para descargar scripts o programas."),
                            mc("¿Qué significa la interfaz 'lo' que ves al hacer ip a?", "Loopback (interfaz de red virtual local)", "Local Option", "Low Output", "Log Only", "Se usa para comunicación interna del propio sistema operativo."),
                            mc("¿Qué hace el comando 'traceroute' o 'tracepath'?", "Muestra el camino de routers que siguen los paquetes hasta el destino", "Mide la velocidad de internet", "Muestra tu IP pública", "Bloquea un puerto", "Te permite ver dónde se pierden los paquetes en la red."),
                            cmd("Obtén el contenido de http://localhost usando curl:", listOf("curl http://localhost", "curl localhost"), "curl y la dirección", "Imprimirá el HTML si hay un servidor web corriendo."),
                            fillFlag("Comando antiguo que hacía lo mismo que 'ip a' y todavía se ve mucho:", "", listOf("ifconfig"), "if config", "ifconfig está obsoleto pero se sigue usando mucho.")
                        )
                    ),
                    Lesson(
                        id = "basic_network_2",
                        title = "SSH y scp",
                        description = "Conéctate y transfiere archivos de forma segura",
                        xpReward = 20,
                        questions = listOf(
                            mc("¿Qué es SSH?", "Acceso remoto seguro a otra máquina", "Un protocolo de transferencia de archivos sin cifrar", "Un gestor de paquetes", "Un editor de texto", "SSH (Secure Shell) permite conexiones remotas cifradas."),
                            mc("¿Qué puerto usa SSH por defecto?", "22", "80", "443", "21", "SSH usa el puerto 22. HTTP usa 80 y HTTPS usa 443."),
                            mc("¿Qué comando copia archivos de forma segura entre hosts?", "scp", "ftp", "telnet", "nc", "scp (secure copy) usa SSH para transferir archivos entre máquinas."),
                            cmd("Escribe el comando para conectarte por SSH a usuario@servidor.com:", listOf("ssh usuario@servidor.com"), "ssh + usuario@host", "ssh inicia una sesión remota cifrada en el puerto 22."),
                            cmd("Escribe el comando para copiar 'local.txt' a usuario@servidor:/home/:", listOf("scp local.txt usuario@servidor:/home/", "scp local.txt usuario@servidor.com:/home/"), "secure copy: archivo origen destino remoto", "scp transfiere archivos de forma segura usando SSH."),
                            mc("¿Qué se usa comúnmente en SSH para no tener que escribir la contraseña cada vez?", "Llaves públicas y privadas (SSH keys)", "Un archivo de texto plano", "Un certificado SSL", "El comando sudo", "Generas un par de llaves (ssh-keygen) y copias la pública al servidor."),
                            mc("¿Dónde se guardan habitualmente las llaves SSH de un usuario?", "En la carpeta ~/.ssh/", "En /etc/ssh/", "En /var/keys/", "En el escritorio", "El directorio oculto .ssh guarda tus llaves (id_rsa, id_ed25519) y config."),
                            predictOutput("Si el servidor rechaza tu llave pública, ¿qué te pedirá SSH?", "Respuesta", "La contraseña del usuario", "Un captcha", "Reiniciar el PC", "Tu correo", "Si la autenticación por llave falla, hace 'fallback' a pedir contraseña."),
                            matchCommand("Genera un par de llaves SSH nuevas", "ssh-keygen", "ssh-copy", "ssh-add", "ssh-make", "ssh-keygen crea tu llave pública y privada."),
                            fillFlag("Copia tu llave pública a un servidor fácilmente:", "", listOf("ssh-copy-id"), "ssh copy id", "ssh-copy-id usuario@host automatiza la copia de la llave pública."),
                            cmd("Conéctate por SSH a 'admin@10.0.0.5':", listOf("ssh admin@10.0.0.5"), "ssh usuario@ip", "Puedes usar IPs o nombres de dominio."),
                            mc("¿Por qué ya no se usa Telnet y se prefiere SSH?", "Porque Telnet transmite todo en texto plano", "Porque Telnet es más lento", "Porque Telnet cuesta dinero", "Telnet sigue siendo el estándar", "Cualquiera que intercepte la red con Telnet puede leer tus contraseñas."),
                            mc("¿Qué pasa si cambias el puerto de SSH del 22 al 2222 por seguridad?", "Deberás usar ssh -p 2222 usuario@host", "No pasa nada", "Dejará de funcionar para siempre", "Solo root podrá entrar", "La bandera -p especifica el puerto para el cliente ssh."),
                            cmd("Copia el archivo 'foto.png' DESDE el servidor hacia tu directorio actual (.):", listOf("scp usuario@host:foto.png ."), "scp origen destino", "scp permite traer archivos desde el servidor a tu máquina."),
                            fillFlag("Indica el puerto 2222 al conectarte por SSH:", "ssh -", listOf("p 2222", "p2222"), "p minúscula de port", "-p permite especificar un puerto no estándar.")
                        )
                    )
                )
            ),
            CourseUnit(
                id = "basic_checkpoint",
                title = "Checkpoint",
                emoji = "🏆",
                description = "Repaso de todo el nivel básico",
                lessons = listOf(
                    Lesson(
                        id = "checkpoint_basic",
                        title = "Checkpoint Básico",
                        description = "Demuestra lo aprendido en el nivel básico",
                        xpReward = 50,
                        type = LessonType.CHECKPOINT,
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
                            fillFlag("Regresa al directorio home desde cualquier lugar:", "", listOf("cd", "cd ~"), "cd sin nada más", "Simplemente 'cd' o 'cd ~' te llevan a casa.")
                        )
                    )
                )
            )
        )
    )
}