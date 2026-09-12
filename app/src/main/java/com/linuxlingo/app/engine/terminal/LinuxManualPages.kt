package com.linuxlingo.app.engine.terminal

object LinuxManualPages {

    private val manuals = mapOf(
        "ls" to """LS(1)                          User Commands                         LS(1)

NOMBRE
       ls - lista el contenido de directorios

SINOPSIS
       ls [OPCIÓN]... [ARCHIVO]...

DESCRIPCIÓN
       Lista información sobre los ARCHIVOS (por defecto el directorio actual).
       Ordena las entradas alfabéticamente si no se especifica otra opción.

OPCIONES PRINCIPALES
       -a, --all
              no ignora las entradas que empiezan por . (archivos ocultos)

       -l     usa el formato de listado largo (permisos, dueño, tamaño, fecha)

       -h, --human-readable
              con -l, muestra tamaños en formato legible (e.g., 1K, 234M, 2G)

EJEMPLOS
       ls -la            # Lista detallada incluyendo archivos ocultos
       ls -lh /var/log   # Lista detallada con tamaños legibles
""",

        "cd" to """CD(1)                          POSIX Programmer's Manual                         CD(1)

NOMBRE
       cd - cambia el directorio de trabajo actual

SINOPSIS
       cd [DIRECTORIO]

DESCRIPCIÓN
       Cambia el directorio actual del shell a DIRECTORIO.
       Si se omite el argumento, navega al directorio HOME (~).

EJEMPLOS
       cd /var/log       # Cambia a ruta absoluta /var/log
       cd ..             # Sube al directorio padre
       cd ~              # Va al home del usuario (/home/usuario)
       cd -              # Regresa al directorio anterior
""",

        "cat" to """CAT(1)                         User Commands                         CAT(1)

NOMBRE
       cat - concatena archivos e imprime en la salida estándar

SINOPSIS
       cat [OPCIÓN]... [ARCHIVO]...

OPCIONES
       -n, --number
              numera todas las líneas de salida

EJEMPLOS
       cat /etc/hostname        # Muestra el nombre del equipo
       cat -n archivo.txt       # Muestra el archivo con números de línea
       cat f1 f2 > unificado    # Concatena f1 y f2 en un nuevo archivo
""",

        "grep" to """GREP(1)                        User Commands                        GREP(1)

NOMBRE
       grep - busca patrones en archivos o flujos de texto

SINOPSIS
       grep [OPCIONES] PATRÓN [ARCHIVO...]

OPCIONES
       -i, --ignore-case
              ignora mayúsculas y minúsculas

       -v, --invert-match
              invierte el sentido de búsqueda: muestra líneas que NO coinciden

       -n, --line-number
              muestra el número de línea de cada coincidencia

       -r, --recursive
              busca recursivamente en subdirectorios

EJEMPLOS
       grep -i "error" /var/log/nginx/error.log
       ps aux | grep nginx
       grep -v "root" /etc/passwd
""",

        "chmod" to """CHMOD(1)                       User Commands                       CHMOD(1)

NOMBRE
       chmod - cambia los permisos de acceso a archivos y directorios

SINOPSIS
       chmod [OPCIONES] MODO[,MODO]... ARCHIVO...

MODO OCTAL
       4 = Lectura (r)
       2 = Escritura (w)
       1 = Ejecución (x)

       755 -> rwxr-xr-x (dueño todo, grupo y otros leen y ejecutan)
       644 -> rw-r--r-- (dueño lee y escribe, otros solo leen)
       600 -> rw------- (solo dueño lee y escribe - ideal para claves SSH)
       700 -> rwx------ (privado del dueño)

EJEMPLOS
       chmod +x script.sh       # Otorga permisos de ejecución
       chmod 755 app.py         # Permisos estándar de ejecución
       chmod 600 ~/.ssh/id_rsa  # Protege la clave privada SSH
""",

        "ps" to """PS(1)                          User Commands                          PS(1)

NOMBRE
       ps - reporta una instantánea de los procesos actuales

SINOPSIS
       ps [OPCIONES]

OPCIONES ESTÁNDAR
       aux    muestra procesos de todos los usuarios con información detallada
       -ef    sintaxis estándar POSIX para listar todos los procesos

EJEMPLOS
       ps               # Procesos de la sesión actual
       ps aux           # Todos los procesos del sistema
       ps aux | grep python
""",

        "kill" to """KILL(1)                        User Commands                        KILL(1)

NOMBRE
       kill - envía una señal a un proceso (usualmente para terminarlo)

SINOPSIS
       kill [-SEÑAL | -s SEÑAL] PID...

SEÑALES COMUNES
       -15 (SIGTERM)   terminación limpia y educada (por defecto)
       -9  (SIGKILL)   terminación forzosa inmediata (no se puede ignorar)
       -1  (SIGHUP)    recarga de configuración de demonios

EJEMPLOS
       kill 1234        # Envía SIGTERM al proceso 1234
       kill -9 1234     # Fuerza el cierre inmediato del proceso
""",

        "tail" to """TAIL(1)                        User Commands                        TAIL(1)

NOMBRE
       tail - muestra la última parte de los archivos

SINOPSIS
       tail [OPCIÓN]... [ARCHIVO]...

OPCIONES
       -n NUM           muestra las últimas NUM líneas (por defecto 10)
       -f               sigue el archivo en tiempo real conforme crece

EJEMPLOS
       tail -n 20 /var/log/syslog
""",

        "head" to """HEAD(1)                        User Commands                        HEAD(1)

NOMBRE
       head - muestra la primera parte de los archivos

SINOPSIS
       head [OPCIÓN]... [ARCHIVO]...

OPCIONES
       -n NUM           muestra las primeras NUM líneas (por defecto 10)

EJEMPLOS
       head -n 5 /etc/passwd
""",

        "wc" to """WC(1)                          User Commands                          WC(1)

NOMBRE
       wc - cuenta líneas, palabras y bytes de archivos o entrada estándar

SINOPSIS
       wc [OPCIONES] [ARCHIVO]...

OPCIONES
       -l               cuenta únicamente líneas
       -w               cuenta palabras
       -c               cuenta bytes

EJEMPLOS
       wc -l /etc/passwd       # Cuenta usuarios del sistema
       ls | wc -l              # Cuenta archivos en el directorio
""",

        "df" to """DF(1)                          User Commands                          DF(1)

NOMBRE
       df - reporta el uso de espacio en disco del sistema de archivos

OPCIONES
       -h, --human-readable    muestra tamaños en formato legible (GB, MB)
""",

        "free" to """FREE(1)                        User Commands                        FREE(1)

NOMBRE
       free - muestra la cantidad de memoria física y swap libre y utilizada

OPCIONES
       -m               muestra en megabytes
       -h               formato humano legible
"""
    )

    fun getManual(cmd: String): String? = manuals[cmd.lowercase()]

    fun getTldr(cmd: String): String? {
        val man = getManual(cmd) ?: return null
        // Extract summary and examples
        return "⚡ TLDR: $cmd\n" + man.lines().filter { it.contains("#") || it.startsWith("       -") }.take(8).joinToString("\n")
    }

    fun getAllCommandNames(): List<String> = manuals.keys.sorted()
}
