package com.linuxlingo.app.data

import com.linuxlingo.app.data.QuestionBuilders.cmd
import com.linuxlingo.app.data.QuestionBuilders.mc
import com.linuxlingo.app.data.QuestionBuilders.predictOutput
import com.linuxlingo.app.data.QuestionBuilders.matchCommand
import com.linuxlingo.app.data.QuestionBuilders.fillFlag

object CourseLevelIntermediate {
    val level = CourseLevel(
        id = "level_intermediate",
        title = "Intermedio",
        subtitle = "Domina la línea de comandos",
        emoji = "💻",
        units = listOf(
            CourseUnit(
                id = "inter_pipes",
                title = "Pipes y redirección",
                emoji = "🔗",
                description = "Combina comandos y redirige entrada/salida",
                lessons = listOf(
                    Lesson(
                        id = "inter_pipes_1",
                        title = "El operador pipe (|)",
                        description = "Encadena la salida de un comando como entrada de otro",
                        xpReward = 15,
                        questions = listOf(
                            mc(
                                "¿Qué hace el operador | (pipe)?",
                                "Envía la salida de un comando como entrada de otro",
                                "Redirige la salida a un archivo",
                                "Ejecuta comandos en paralelo",
                                "Compara dos comandos",
                                "El pipe conecta stdout de un comando con stdin del siguiente."
                            ),
                            mc(
                                "¿Cuál es un uso típico de pipe con grep?",
                                "Filtrar la salida de otro comando",
                                "Comprimir archivos",
                                "Cambiar permisos",
                                "Montar discos",
                                "Ejemplo: ls -la | grep .txt filtra solo archivos .txt."
                            ),
                            mc(
                                "¿Qué comando cuenta líneas en la salida de otro comando?",
                                "wc -l",
                                "sort",
                                "uniq",
                                "head",
                                "wc -l cuenta líneas. Ejemplo: cat archivo | wc -l."
                            ),
                            cmd(
                                "Escribe el comando para listar procesos y filtrar los que contienen 'python':",
                                listOf("ps aux | grep python", "ps -ef | grep python"),
                                "ps + pipe + grep",
                                "ps aux lista procesos; grep python filtra las líneas relevantes."
                            ),
                            cmd(
                                "Escribe el comando para ver los 10 archivos más grandes en el directorio actual:",
                                listOf("du -ah . | sort -rh | head -10", "ls -lS | head -10"),
                                "du o ls combinado con sort y head",
                                "du muestra tamaños; sort -rh ordena descendente; head toma los primeros 10."
                            ),
                            mc("¿Qué comando permite procesar argumentos a partir de la salida de un pipe?", "xargs", "args", "tee", "exec", "xargs convierte la entrada estándar en argumentos de línea de comandos."),
                            mc("¿Se pueden encadenar múltiples pipes en una misma línea?", "Sí, sin límite estricto", "No, solo dos", "Solo como root", "Depende del sistema de archivos", "Puedes encadenar múltiples pipes (ej. cmd1 | cmd2 | cmd3)."),
                            mc("¿Qué comando de paginación es útil al final de un pipeline muy largo?", "less", "moreless", "page", "scroll", "less permite navegar la salida larga de un comando hacia arriba y hacia abajo."),
                            predictOutput("echo 'a b c' | wc -w", "3", "1", "a", "c", "wc -w cuenta palabras, 'a b c' son 3 palabras."),
                            predictOutput("echo -e 'x\\ny' | grep y", "y", "x", "2", "xy", "grep filtra la línea que contiene 'y'."),
                            matchCommand("Pipes comunes", mapOf("ls | grep .sh" to "Filtrar por nombre", "cat arch | sort" to "Ordenar", "ps | wc -l" to "Contar", "history | tail" to "Últimos comandos"), "Asocia cada pipeline con su uso.", "El pipe transforma la salida de varias formas útiles."),
                            fillFlag("Filtra y muestra la salida paginada", "ls -la | ", listOf("less", "more"), "Paginador", "less permite leer la salida extensa."),
                            cmd("Cuenta el número de archivos en el directorio actual", listOf("ls -1 | wc -l", "ls | wc -l"), "ls + wc", "ls lista archivos y wc -l cuenta las líneas."),
                            cmd("Muestra las primeras 3 líneas del archivo 'datos' y ordénalas", listOf("head -3 datos | sort", "head -n 3 datos | sort"), "head + sort", "head extrae líneas, sort las ordena."),
                            cmd("Filtra 'error' del log y luego cuenta sus apariciones", listOf("grep error app.log | wc -l"), "grep + wc", "grep extrae las líneas, wc -l las cuenta.")
                        )
                    ),
                    Lesson(
                        id = "inter_pipes_2",
                        title = "Redirección > y >>",
                        description = "Guarda la salida en archivos",
                        xpReward = 15,
                        questions = listOf(
                            mc(
                                "¿Qué hace el operador >?",
                                "Redirige la salida a un archivo (sobrescribe)",
                                "Añade al final del archivo",
                                "Lee desde un archivo",
                                "Muestra errores en pantalla",
                                "> sobrescribe el archivo. >> añade al final sin borrar."
                            ),
                            mc(
                                "¿Cuál es la diferencia entre > y >>?",
                                "> sobrescribe; >> añade al final del archivo",
                                "No hay diferencia",
                                ">> sobrescribe; > añade",
                                "> solo funciona con root",
                                ">> es append (añadir). > crea o reemplaza el contenido."
                            ),
                            mc(
                                "¿Cómo rediriges errores (stderr) a un archivo?",
                                "2>",
                                "1>",
                                "3>",
                                "0>",
                                "2> redirige stderr. 1> redirige stdout. 2>&1 combina ambos."
                            ),
                            cmd(
                                "Escribe el comando para guardar la lista de archivos en 'lista.txt':",
                                listOf("ls > lista.txt", "ls -la > lista.txt"),
                                "ls + redirección a archivo",
                                "> guarda la salida de ls en el archivo en lugar de mostrarla en pantalla."
                            ),
                            cmd(
                                "Escribe el comando para añadir la fecha al final de 'log.txt':",
                                listOf("date >> log.txt"),
                                "date + append (>>)",
                                ">> añade la salida al final del archivo sin borrar contenido previo."
                            ),
                            mc("¿Qué hace 2> /dev/null?", "Descarta los mensajes de error", "Guarda errores en un archivo null", "Descarta la salida estándar", "Crea un archivo llamado null", "/dev/null es un agujero negro; enviar datos ahí los descarta."),
                            mc("¿Qué operador redirige la salida estándar a un archivo sin borrarlo?", ">>", ">", "<", "2>", ">> añade al final (append)."),
                            mc("Si un archivo no existe, ¿qué hace > archivo.txt?", "Lo crea y escribe la salida", "Da error", "Pregunta si lo quieres crear", "No hace nada", "El operador > crea el archivo si no existe, o lo sobrescribe si existe."),
                            predictOutput("echo 'A' > f.txt; echo 'B' > f.txt; cat f.txt", "B", "A\\nB", "A", "AB", "> sobrescribe el archivo en la segunda llamada."),
                            predictOutput("echo 'A' > f.txt; echo 'B' >> f.txt; cat f.txt", "A\\nB", "B", "AB", "A", ">> añade al final de f.txt sin borrar 'A'."),
                            matchCommand("Redirecciones", mapOf(">" to "Sobrescribir", ">>" to "Añadir", "2>" to "Errores", "2>&1" to "Todo a stdout"), "Asocia el operador.", "Cada operador maneja descriptores de archivo distintos."),
                            fillFlag("Guarda errores de find", "find / -name '*.txt' 2> ", listOf("/dev/null"), "Agujero negro", "Descartar los errores de permiso usando /dev/null."),
                            cmd("Añade 'FIN' al archivo 'notas.txt'", listOf("echo 'FIN' >> notas.txt"), "echo + >>", "echo imprime y >> añade el texto al final del archivo."),
                            cmd("Redirige stdout de 'ls' a 'salida.txt' y errores a 'errores.txt'", listOf("ls > salida.txt 2> errores.txt"), "Diferenciar 1> y 2>", "Puedes separar stdout y stderr en distintos archivos."),
                            cmd("Vacía un archivo llamado 'log.txt' usando redirección", listOf("> log.txt"), "> archivo", "Usar > sin comando antes vacía o crea el archivo.")
                        )
                    ),
                    Lesson(
                        id = "inter_pipes_3",
                        title = "Entrada < y tee",
                        description = "Redirige entrada y duplica salida",
                        xpReward = 20,
                        questions = listOf(
                            mc(
                                "¿Qué hace el operador <?",
                                "Usa un archivo como entrada estándar del comando",
                                "Crea un archivo vacío",
                                "Elimina un archivo",
                                "Comprime un archivo",
                                "Ejemplo: sort < datos.txt ordena el contenido del archivo."
                            ),
                            mc(
                                "¿Qué hace el comando tee?",
                                "Muestra la salida en pantalla y la guarda en un archivo",
                                "Solo guarda en archivo",
                                "Solo muestra en pantalla",
                                "Comprime la salida",
                                "tee duplica la salida: la ves y queda en un archivo simultáneamente."
                            ),
                            mc(
                                "¿Cómo rediriges stdout y stderr al mismo archivo?",
                                "comando > archivo 2>&1",
                                "comando 2> archivo",
                                "comando | archivo",
                                "comando < archivo",
                                "2>&1 redirige stderr (2) hacia donde apunta stdout (1)."
                            ),
                            cmd(
                                "Escribe el comando para ordenar 'datos.txt' usando redirección de entrada:",
                                listOf("sort < datos.txt"),
                                "sort + < + archivo",
                                "sort lee desde el archivo en lugar de stdin del teclado."
                            ),
                            cmd(
                                "Escribe el comando para listar archivos y guardar el resultado en 'salida.txt' viéndolo también:",
                                listOf("ls | tee salida.txt", "ls -la | tee salida.txt"),
                                "ls + pipe + tee",
                                "tee muestra la salida en pantalla y la escribe en el archivo."
                            ),
                            mc("¿Qué utilidad tiene tee en un pipeline largo?", "Permite guardar resultados intermedios y continuar el pipeline", "Cierra el pipeline", "Invierte el orden", "Nada en especial", "tee copia stdin a stdout y a los archivos especificados, permitiendo continuar."),
                            mc("¿Cómo usar un Here Document (<<) para pasar múltiples líneas a un comando?", "cat << EOF", "cat < EOF", "cat <<", "cat <<<", "El Here Doc usa << delimitador para enviar texto multilínea."),
                            mc("¿Qué hace tee -a?", "Añade al final del archivo en lugar de sobrescribir", "Agrega colores", "Archiva el resultado", "Anula la salida estándar", "La opción -a (append) en tee actúa como >>."),
                            predictOutput("echo 'hola' | tee f.txt | tr a-z A-Z", "HOLA", "hola", "f.txt", "Error", "tee guarda 'hola' en f.txt y lo pasa a tr que lo convierte a mayúsculas."),
                            predictOutput("cat f.txt | wc -l < f.txt", "Da error o cuenta f.txt", "wc -l f.txt", "Nada", "Cero", "wc recibe input de f.txt por la redirección <, la salida del pipe se ignora normalmente, pero el comando es extraño."),
                            matchCommand("tee y entradas", mapOf("tee arch" to "Sobrescribe y muestra", "tee -a arch" to "Añade y muestra", "< arch" to "Entrada desde arch", "<< EOF" to "Here Doc"), "Identifica la redirección.", "tee y redirecciones de entrada son fundamentales en Bash."),
                            fillFlag("Pasa la cadena 'hola' a rev usando Here String", "rev ", listOf("<<< 'hola'", "<<< \"hola\""), "Tres signos de menor", "<<< se usa para Here Strings."),
                            cmd("Cuenta las palabras de 'texto.txt' usando redirección de entrada", listOf("wc -w < texto.txt"), "wc + <", "La redirección de entrada pasa el contenido al comando."),
                            cmd("Muestra 'ok', añádelo a 'estado.txt' sin sobrescribir", listOf("echo 'ok' | tee -a estado.txt"), "tee -a", "tee -a muestra en pantalla y hace append al archivo."),
                            cmd("Ordena 'lista.txt' y guarda la salida en 'lista_ordenada.txt' usando redirección", listOf("sort < lista.txt > lista_ordenada.txt"), "< y >", "Usa < para leer y > para escribir en el mismo comando.")
                        )
                    )
                )
            ),
            CourseUnit(
                id = "inter_search",
                title = "Búsqueda de texto",
                emoji = "🔍",
                description = "Encuentra archivos y texto",
                lessons = listOf(
                    Lesson(
                        id = "inter_search_1",
                        title = "grep",
                        description = "Busca patrones en archivos y salidas",
                        xpReward = 15,
                        questions = listOf(
                            mc(
                                "¿Qué hace grep?",
                                "Busca patrones de texto en archivos o entrada",
                                "Lista directorios",
                                "Comprime archivos",
                                "Cambia permisos",
                                "grep busca líneas que coincidan con un patrón. Ejemplo: grep error log.txt."
                            ),
                            mc(
                                "¿Qué hace grep -r?",
                                "Busca recursivamente en directorios",
                                "Muestra solo nombres de archivo",
                                "Ignora mayúsculas",
                                "Cuenta coincidencias",
                                "grep -r busca en todos los archivos dentro de un directorio y subdirectorios."
                            ),
                            mc(
                                "¿Qué hace grep -i?",
                                "Ignora mayúsculas y minúsculas",
                                "Muestra números de línea",
                                "Invierte la búsqueda",
                                "Busca solo al inicio",
                                "grep -i hace búsqueda case-insensitive."
                            ),
                            cmd(
                                "Escribe el comando para buscar 'error' en 'app.log':",
                                listOf("grep error app.log", "grep 'error' app.log"),
                                "grep + patrón + archivo",
                                "grep imprime las líneas que contienen el patrón."
                            ),
                            cmd(
                                "Escribe el comando para buscar 'TODO' recursivamente en el directorio actual:",
                                listOf("grep -r TODO .", "grep -r 'TODO' ."),
                                "grep -r + patrón + directorio",
                                "grep -r busca en todos los archivos del directorio y subdirectorios."
                            ),
mc(
                                "¿Qué opción de grep cuenta las coincidencias en lugar de mostrarlas?",
                                "-c",
                                "-n",
                                "-l",
                                "-v",
                                "grep -c cuenta el número de líneas que coinciden con el patrón."
                            ),
                            mc(
                                "¿Qué opción de grep muestra los nombres de los archivos con coincidencias?",
                                "-l",
                                "-c",
                                "-n",
                                "-o",
                                "grep -l muestra solo los nombres de los archivos que contienen el patrón."
                            ),
                            mc(
                                "¿Qué hace la opción -o en grep?",
                                "Muestra únicamente la parte de la línea que coincide con el patrón",
                                "Busca solo en archivos ocultos",
                                "Ordena las líneas de salida",
                                "Omite errores de lectura",
                                "grep -o (only-matching) imprime exclusivamente el texto coincidente."
                            ),
                            mc(
                                "¿Qué hace el comando zgrep?",
                                "Permite buscar con grep dentro de archivos comprimidos (.gz)",
                                "Busca archivos zip en el sistema",
                                "Muestra el estado de la memoria swap",
                                "Detiene procesos zombi",
                                "zgrep busca texto directamente en archivos comprimidos sin tener que descomprimirlos primero."
                            ),
                            mc(
                                "¿Qué opción de grep busca coincidencias de palabras completas?",
                                "-w",
                                "-x",
                                "-e",
                                "-f",
                                "grep -w busca la palabra exacta, evitando coincidencias parciales."
                            ),
                            cmd(
                                "Escribe el comando para buscar recursivamente la palabra 'fatal' en /var/log:",
                                listOf("grep -r 'fatal' /var/log", "sudo grep -r 'fatal' /var/log"),
                                "grep -r + palabra + directorio",
                                "grep -r realiza una búsqueda recursiva en todos los subdirectorios."
                            ),
                            cmd(
                                "Escribe el comando grep para buscar 'root' en /etc/passwd mostrando números de línea:",
                                listOf("grep -n 'root' /etc/passwd"),
                                "grep -n + palabra + archivo",
                                "grep -n antepone el número de línea a cada coincidencia."
                            ),
                            fillFlag(
                                "Completa la opción para realizar una búsqueda insensible a mayúsculas/minúsculas:",
                                "grep -",
                                listOf("i"),
                                "i de case-insensitive",
                                "grep -i ignora la diferencia entre mayúsculas y minúsculas."
                            ),
                            predictOutput(
                                "¿Qué imprime este comando?",
                                "echo 'test' | grep -v 'test'",
                                "",
                                "test",
                                "grep: error",
                                "Salida vacía",
                                "grep -v invierte la coincidencia, por lo que no muestra nada en este caso."
                            ),
                            matchCommand(
                                "¿Qué comando filtra texto con expresiones regulares?",
                                "grep",
                                "sed",
                                "awk",
                                "find",
                                "grep es la herramienta principal para buscar líneas que coincidan con un patrón de texto."
                            )
                        )
                    ),
                    Lesson(
                        id = "inter_search_2",
                        title = "find",
                        description = "Localiza archivos por nombre, tipo y fecha",
                        xpReward = 15,
                        questions = listOf(
                            mc(
                                "¿Qué hace el comando find?",
                                "Busca archivos y directorios según criterios",
                                "Busca texto dentro de archivos",
                                "Ordena archivos",
                                "Comprime archivos",
                                "find recorre el árbol de directorios aplicando filtros."
                            ),
                            mc(
                                "¿Cómo buscas archivos .conf en /etc?",
                                "find /etc -name '*.conf'",
                                "grep /etc *.conf",
                                "ls /etc/*.conf",
                                "locate /etc conf",
                                "find /etc -name '*.conf' busca por nombre con comodines."
                            ),
                            mc(
                                "¿Qué hace find -type f?",
                                "Busca solo archivos (no directorios)",
                                "Busca solo directorios",
                                "Busca enlaces simbólicos únicamente",
                                "Formatea la salida",
                                "-type f filtra archivos regulares. -type d filtra directorios."
                            ),
                            cmd(
                                "Escribe el comando para encontrar archivos .log en el directorio actual:",
                                listOf("find . -name '*.log'", "find . -name \"*.log\""),
                                "find + ruta + -name + patrón",
                                "find . -name '*.log' busca archivos .log desde el directorio actual."
                            ),
                            cmd(
                                "Escribe el comando para encontrar directorios llamados 'backup':",
                                listOf("find . -type d -name backup", "find / -type d -name backup 2>/dev/null"),
                                "find + -type d + -name",
                                "find con -type d filtra solo directorios con ese nombre."
                            ),
mc(
                                "¿Qué hace el comando 'find /etc -type d'?",
                                "Busca todos los directorios dentro de /etc",
                                "Busca todos los archivos regulares en /etc",
                                "Elimina el directorio /etc",
                                "Muestra el espacio en disco de /etc",
                                "-type d filtra la búsqueda para mostrar únicamente directorios."
                            ),
                            mc(
                                "¿Qué opción de find busca archivos por tamaño?",
                                "-size",
                                "-len",
                                "-s",
                                "-weight",
                                "-size busca archivos de cierto tamaño (ej. -size +10M)."
                            ),
                            mc(
                                "¿Qué opción de find busca archivos modificados en los últimos 7 días?",
                                "-mtime -7",
                                "-mtime +7",
                                "-ctime -7",
                                "-atime +7",
                                "-mtime -7 filtra archivos cuya fecha de modificación es menor a 7 días."
                            ),
                            mc(
                                "¿Qué hace la opción -delete en el comando find?",
                                "Elimina directamente los archivos encontrados",
                                "Pregunta antes de eliminar cada archivo",
                                "Mueve los archivos a la papelera",
                                "Limpia la caché del comando find",
                                "-delete elimina los archivos que coinciden con los criterios de búsqueda sin pedir confirmación."
                            ),
                            mc(
                                "¿Qué hace la opción -exec en find?",
                                "Ejecuta un comando sobre cada archivo encontrado",
                                "Inicia la ejecución en segundo plano",
                                "Muestra el proceso de búsqueda detallado",
                                "Establece permisos de ejecución",
                                "-exec permite procesar los archivos encontrados usando otros comandos como chmod, rm, etc."
                            ),
                            cmd(
                                "Escribe el comando para buscar archivos vacíos en el directorio actual:",
                                listOf("find . -empty", "find . -type f -empty"),
                                "find . + -empty",
                                "find . -empty localiza archivos o directorios vacíos en la ruta actual."
                            ),
                            cmd(
                                "Escribe el comando find para buscar directorios llamados 'config' en /etc:",
                                listOf("find /etc -type d -name config", "find /etc -name config -type d"),
                                "find /etc -type d -name config",
                                "Busca directorios (-type d) con el nombre exacto (-name config)."
                            ),
                            fillFlag(
                                "Completa la bandera para buscar archivos que pertenecen al usuario 'deploy': find . -",
                                "user deploy",
                                listOf("user"),
                                "user",
                                "La opción -user filtra los archivos según el propietario."
                            ),
                            predictOutput(
                                "¿Qué hace este comando?",
                                "find /var/log -name '*.log' | wc -l",
                                "Cuenta la cantidad de archivos .log en /var/log",
                                "Muestra las líneas de todos los archivos .log",
                                "Busca la palabra '*.log' en /var/log",
                                "Elimina los archivos .log",
                                "find lista los archivos .log; wc -l cuenta las líneas (en este caso, la cantidad de archivos)."
                            ),
                            matchCommand(
                                "¿Qué herramienta busca archivos en tiempo real recorriendo el disco?",
                                "find",
                                "locate",
                                "which",
                                "whereis",
                                "find recorre el sistema de archivos en tiempo real, mientras que locate usa una base de datos indexada."
                            )
                        )
                    ),
                    Lesson(
                        id = "inter_search_3",
                        title = "wc, sort y uniq",
                        description = "Cuenta, ordena y elimina duplicados",
                        xpReward = 20,
                        questions = listOf(
                            mc(
                                "¿Qué muestra wc -l archivo.txt?",
                                "El número de líneas del archivo",
                                "El número de palabras",
                                "El tamaño en bytes",
                                "Los permisos",
                                "wc -l cuenta líneas. wc -w cuenta palabras. wc -c cuenta bytes."
                            ),
                            mc(
                                "¿Qué hace sort?",
                                "Ordena líneas de texto",
                                "Elimina duplicados",
                                "Busca patrones",
                                "Cuenta caracteres",
                                "sort ordena alfabéticamente. sort -n ordena numéricamente."
                            ),
                            mc(
                                "¿Qué hace uniq?",
                                "Elimina líneas duplicadas consecutivas",
                                "Encuentra archivos únicos",
                                "Cuenta usuarios",
                                "Comprime archivos",
                                "uniq solo elimina duplicados adyacentes. Ordena primero con sort."
                            ),
                            cmd(
                                "Escribe el comando para contar líneas de 'datos.csv':",
                                listOf("wc -l datos.csv", "cat datos.csv | wc -l"),
                                "wc -l + archivo",
                                "wc -l imprime el número de líneas del archivo."
                            ),
                            cmd(
                                "Escribe el comando para contar líneas únicas en 'accesos.log' (ordenar y quitar duplicados):",
                                listOf("sort accesos.log | uniq | wc -l", "sort accesos.log | uniq -c"),
                                "sort + uniq + wc en pipeline",
                                "sort agrupa duplicados; uniq los elimina; wc -l cuenta el resultado."
                            ),
mc(
                                "¿Qué opción de wc cuenta la cantidad de caracteres de un archivo?",
                                "-m",
                                "-l",
                                "-w",
                                "-c",
                                "wc -m cuenta caracteres. wc -c cuenta bytes. wc -w cuenta palabras."
                            ),
                            mc(
                                "¿Qué hace el comando 'sort -r'?",
                                "Ordena las líneas en orden inverso (descendente)",
                                "Ordena de forma recursiva",
                                "Ordena ignorando mayúsculas",
                                "Ordena de forma aleatoria",
                                "-r invierte el orden del ordenamiento por defecto."
                            ),
                            mc(
                                "¿Qué hace el comando 'sort -n'?",
                                "Ordena numéricamente en lugar de alfabéticamente",
                                "Agrega números de línea a la salida",
                                "Muestra solo las primeras N líneas",
                                "Elimina líneas vacías",
                                "-n (numeric-sort) trata los caracteres como valores numéricos."
                            ),
                            mc(
                                "¿Qué hace el comando 'uniq -d'?",
                                "Muestra únicamente las líneas duplicadas",
                                "Elimina todas las líneas duplicadas",
                                "Cuenta los duplicados",
                                "Muestra las líneas no duplicadas",
                                "-d (repeated) imprime solo las líneas que aparecen más de una vez consecutiva."
                            ),
                            mc(
                                "¿Qué requisito tiene el comando 'uniq' para funcionar correctamente?",
                                "La entrada debe estar previamente ordenada",
                                "El archivo debe ser de solo lectura",
                                "Debe ejecutarse como superusuario",
                                "Solo funciona con archivos CSV",
                                "uniq solo compara líneas adyacentes, por lo que sort es indispensable antes de usarlo."
                            ),
                            cmd(
                                "Escribe el comando para contar las palabras del archivo 'notas.txt':",
                                listOf("wc -w notas.txt"),
                                "wc -w + archivo",
                                "wc -w cuenta el número de palabras en el archivo."
                            ),
                            cmd(
                                "Escribe el comando para ordenar numéricamente y de forma inversa el archivo 'valores.txt':",
                                listOf("sort -rn valores.txt", "sort -r -n valores.txt"),
                                "sort -rn o sort -r -n",
                                "Combina -r (reversa) y -n (numérico)."
                            ),
                            fillFlag(
                                "Completa la bandera para mostrar la cantidad de apariciones de cada línea con uniq: uniq -",
                                "c",
                                listOf("c"),
                                "c de count",
                                "uniq -c antepone el número de ocurrencias a cada línea."
                            ),
                            predictOutput(
                                "¿Qué imprime este comando?",
                                "echo -e 'a\na\nb' | uniq",
                                "a\nb",
                                "a\na\nb",
                                "a\nb\nb",
                                "a",
                                "uniq elimina las líneas duplicadas consecutivas, por lo que el primer 'a' duplicado se elimina."
                            ),
                            matchCommand(
                                "¿Qué comando cuenta líneas de texto?",
                                "wc -l",
                                "sort -n",
                                "uniq -c",
                                "grep -v",
                                "wc -l cuenta la cantidad de líneas de la entrada."
                            )
                        )
                    )
                )
            ),
            CourseUnit(
                id = "inter_editors",
                title = "Editores",
                emoji = "✏️",
                description = "Edita archivos desde la terminal",
                lessons = listOf(
                    Lesson(
                        id = "inter_editors_1",
                        title = "nano",
                        description = "Editor de texto sencillo para principiantes",
                        xpReward = 15,
                        questions = listOf(
                            mc(
                                "¿Cómo guardas un archivo en nano?",
                                "Ctrl+O",
                                "Ctrl+S",
                                "Ctrl+G",
                                "Ctrl+X",
                                "Ctrl+O (Write Out) guarda. Ctrl+X sale (pregunta si guardar)."
                            ),
                            mc(
                                "¿Cómo sales de nano?",
                                "Ctrl+X",
                                "Ctrl+Q",
                                "Esc",
                                ":q",
                                "Ctrl+X cierra nano. Si hay cambios, pregunta si deseas guardar."
                            ),
                            mc(
                                "¿Dónde se muestran los atajos de nano?",
                                "En la parte inferior de la pantalla",
                                "Solo en el manual",
                                "En un menú lateral",
                                "No tiene atajos visibles",
                                "Nano muestra atajos con ^ (Ctrl) en la barra inferior."
                            ),
                            cmd(
                                "Escribe el comando para abrir 'notas.txt' con nano:",
                                listOf("nano notas.txt"),
                                "nano + nombre del archivo",
                                "nano abre el editor en la terminal para editar el archivo."
                            ),
                            cmd(
                                "Escribe el comando para crear y editar un archivo nuevo 'config.conf':",
                                listOf("nano config.conf"),
                                "nano + archivo nuevo",
                                "Si el archivo no existe, nano lo crea al guardar."
                            ),
mc(
                                "¿Cómo se guarda un archivo en nano?",
                                "Ctrl+O",
                                "Ctrl+X",
                                "Ctrl+S",
                                "Ctrl+W",
                                "Ctrl+O (WriteOut) guarda los cambios en el archivo."
                            ),
                            mc(
                                "¿Cómo se sale del editor nano?",
                                "Ctrl+X",
                                "Ctrl+O",
                                "Ctrl+Q",
                                "Esc + :q",
                                "Ctrl+X (Exit) cierra el editor nano."
                            ),
                            mc(
                                "¿Cómo se busca texto dentro de nano?",
                                "Ctrl+W",
                                "Ctrl+F",
                                "Ctrl+S",
                                "Ctrl+G",
                                "Ctrl+W (Where Is) abre el buscador de texto en nano."
                            ),
                            mc(
                                "¿Cómo se corta la línea actual en nano?",
                                "Ctrl+K",
                                "Ctrl+C",
                                "Ctrl+X",
                                "Ctrl+U",
                                "Ctrl+K (Cut/Kill text) corta la línea completa donde está el cursor."
                            ),
                            mc(
                                "¿Cómo se pega el texto cortado en nano?",
                                "Ctrl+U",
                                "Ctrl+V",
                                "Ctrl+P",
                                "Ctrl+K",
                                "Ctrl+U (Uncut text) pega el último texto que fue cortado con Ctrl+K."
                            ),
                            cmd(
                                "Escribe el comando para abrir 'script.sh' en la terminal con nano:",
                                listOf("nano script.sh"),
                                "nano + archivo",
                                "nano abre el archivo indicado para su edición."
                            ),
                            cmd(
                                "Escribe la combinación de teclas en nano para ver la ayuda general:",
                                listOf("Ctrl+G"),
                                "Ctrl+G",
                                "Ctrl+G abre la documentación de ayuda integrada de nano."
                            ),
                            fillFlag(
                                "Completa el comando para abrir nano sin habilitar el ajuste de líneas largas (wrap): nano -",
                                "w",
                                listOf("w"),
                                "w de wrap (sin wrap)",
                                "nano -w (no-wrap) evita que las líneas largas se dividan visualmente."
                            ),
                            predictOutput(
                                "¿Qué hace Ctrl+K seguido de Ctrl+U en nano?",
                                "Copia la línea actual (la corta y la vuelve a pegar en el mismo lugar)",
                                "Elimina el archivo por completo",
                                "Guarda el archivo y sale",
                                "Busca y reemplaza una palabra",
                                "Cortar (Ctrl+K) y luego Pegar (Ctrl+U) en el mismo lugar funciona como copiar la línea."
                            ),
                            matchCommand(
                                "¿Qué combinación busca texto en nano?",
                                "Ctrl+W",
                                "Ctrl+O",
                                "Ctrl+K",
                                "Ctrl+X",
                                "Ctrl+W abre la barra de búsqueda 'Where Is' de nano."
                            )
                        )
                    ),
                    Lesson(
                        id = "inter_editors_2",
                        title = "vim básico",
                        description = "Modos y comandos esenciales de vim",
                        xpReward = 20,
                        questions = listOf(
                            mc(
                                "¿Cuáles son los dos modos principales de vim al editar?",
                                "Normal (comando) y Insertar",
                                "Gráfico y texto",
                                "Lectura y escritura solamente",
                                "Root y usuario",
                                "En modo Normal navegas y ejecutas comandos. En Insertar escribes texto."
                            ),
                            mc(
                                "¿Cómo entras al modo insertar en vim?",
                                "Pulsando i",
                                "Pulsando q",
                                "Pulsando Esc",
                                "Pulsando :",
                                "i inserta antes del cursor. a inserta después. Esc vuelve a modo Normal."
                            ),
                            mc(
                                "¿Cómo guardas y sales de vim?",
                                ":wq o :x",
                                ":q sin más",
                                "Ctrl+S",
                                "ZZ solamente sin guardar",
                                ":wq guarda y sale. :q! sale sin guardar. ZZ guarda y sale en modo Normal."
                            ),
                            cmd(
                                "Escribe el comando para abrir 'script.sh' con vim:",
                                listOf("vim script.sh", "vi script.sh"),
                                "vim + nombre del archivo",
                                "vim abre el editor modal en la terminal."
                            ),
                            cmd(
                                "En vim (modo Normal), ¿qué secuencia guarda y sale? Escribe el comando ex:",
                                listOf(":wq", ":x"),
                                "comando ex con dos puntos",
                                ":wq escribe (guarda) y sale. Debes estar en modo Normal (Esc)."
                            ),
mc(
                                "¿Cómo cambias del modo Comando al modo Inserción en vim?",
                                "Presionando la tecla i",
                                "Presionando Esc",
                                "Escribiendo :i",
                                "Presionando Ctrl+I",
                                "La tecla 'i' activa el modo de inserción en la posición actual del cursor."
                            ),
                            mc(
                                "¿Cómo vuelves al modo Comando desde el modo Inserción en vim?",
                                "Presionando la tecla Esc",
                                "Presionando Ctrl+C",
                                "Escribiendo :cmd",
                                "Presionando Enter",
                                "La tecla Esc cancela el modo actual y regresa al modo comando principal."
                            ),
                            mc(
                                "¿Cómo se guardan los cambios en vim?",
                                "Escribiendo :w en modo Comando",
                                "Presionando Ctrl+S",
                                "Presionando Ctrl+O",
                                "Escribiendo :q en modo Comando",
                                "El comando :w (write) guarda los cambios en el archivo abierto."
                            ),
                            mc(
                                "¿Cómo sales de vim sin guardar los cambios?",
                                "Escribiendo :q! en modo Comando",
                                "Presionando Ctrl+X",
                                "Escribiendo :q en modo Comando",
                                "Escribiendo :x! en modo Comando",
                                ":q! fuerza la salida del editor descartando cualquier modificación."
                            ),
                            mc(
                                "¿Qué hace el comando :wq en vim?",
                                "Guarda los cambios y sale del editor",
                                "Cierra el editor sin guardar",
                                "Busca palabras duplicadas",
                                "Divide la pantalla en dos ventanas",
                                ":wq (write and quit) guarda y sale. También se puede usar el atajo :x."
                            ),
                            cmd(
                                "Escribe el comando para guardar y salir de vim usando la forma más corta (2 caracteres tras el dos puntos):",
                                listOf(":x"),
                                ":x",
                                ":x guarda el archivo si tiene cambios y cierra vim."
                            ),
                            cmd(
                                "Escribe el comando para abrir 'config.txt' en modo de solo lectura con vim (usando view):",
                                listOf("view config.txt"),
                                "view + archivo",
                                "El comando view abre vim en modo de lectura segura."
                            ),
                            fillFlag(
                                "Completa el comando de vim para activar la numeración de líneas: :set ",
                                "number",
                                listOf("number", "nu"),
                                "number o nu",
                                ":set number o :set nu activa la visualización de números de línea."
                            ),
                            predictOutput(
                                "¿Qué hace la tecla 'dd' en el modo comando de vim?",
                                "Elimina la línea actual",
                                "Duplica la línea actual",
                                "Guarda el documento",
                                "Inserta texto al final de la línea",
                                "dd corta/borra la línea donde se encuentra posicionado el cursor."
                            ),
                            matchCommand(
                                "¿Qué comando de vim busca texto hacia adelante?",
                                "/texto",
                                "?texto",
                                ":s/texto",
                                "f texto",
                                "La barra inclinada (/) inicia una búsqueda hacia adelante en vim."
                            )
                        )
                    )
                )
            ),
            CourseUnit(
                id = "inter_users",
                title = "Usuarios y sudo",
                emoji = "👤",
                description = "Gestiona usuarios y privilegios",
                lessons = listOf(
                    Lesson(
                        id = "inter_users_1",
                        title = "useradd y groups",
                        description = "Crea usuarios y administra grupos",
                        xpReward = 15,
                        questions = listOf(
                            mc(
                                "¿Qué comando crea un nuevo usuario en la mayoría de distros?",
                                "useradd o adduser",
                                "newuser",
                                "mkuser",
                                "createuser",
                                "useradd crea usuarios (Debian/RHEL). adduser es un wrapper interactivo en Ubuntu."
                            ),
                            mc(
                                "¿Qué muestra el comando 'groups'?",
                                "Los grupos a los que pertenece el usuario actual",
                                "Todos los usuarios del sistema",
                                "Los permisos de un archivo",
                                "Las interfaces de red",
                                "groups lista los grupos del usuario. id muestra UID, GID y grupos."
                            ),
                            mc(
                                "¿Qué archivo contiene la lista de usuarios del sistema?",
                                "/etc/passwd",
                                "/etc/shadow",
                                "/etc/group",
                                "/etc/hosts",
                                "/etc/passwd lista usuarios. /etc/shadow almacena hashes de contraseñas."
                            ),
                            cmd(
                                "Escribe el comando para ver los grupos del usuario actual:",
                                listOf("groups", "id"),
                                "groups o id",
                                "groups muestra los grupos. id añade UID y GID."
                            ),
                            cmd(
                                "Escribe el comando para ver información detallada del usuario actual (UID, GID, grupos):",
                                listOf("id"),
                                "id — identidad del usuario",
                                "id muestra UID, GID primario y lista de grupos."
                            ),
mc(
                                "¿Qué comando se usa para crear un nuevo grupo en Linux?",
                                "groupadd",
                                "addgroup",
                                "newgroup",
                                "groupcreate",
                                "groupadd es la herramienta estándar para añadir nuevos grupos al sistema."
                            ),
                            mc(
                                "¿Qué comando muestra a qué grupos pertenece el usuario actual?",
                                "groups",
                                "whoami",
                                "id -g",
                                "userinfo",
                                "groups lista los nombres de los grupos del usuario actual."
                            ),
                            mc(
                                "¿Qué hace la opción -m en el comando useradd?",
                                "Crea el directorio home del usuario si no existe",
                                "Crea un usuario de sistema sin home",
                                "Fuerza el cambio de contraseña al primer inicio",
                                "Asigna un shell predeterminado",
                                "useradd -m asegura que el usuario tenga su directorio personal (/home/usuario)."
                            ),
                            mc(
                                "¿Qué comando modifica los grupos o propiedades de un usuario existente?",
                                "usermod",
                                "useradd",
                                "useredit",
                                "chuser",
                                "usermod permite modificar propiedades, grupos y configuraciones de cuentas existentes."
                            ),
                            mc(
                                "¿Qué comando elimina una cuenta de usuario?",
                                "userdel",
                                "rmuser",
                                "deluser",
                                "userremove",
                                "userdel elimina el registro del usuario del archivo /etc/passwd."
                            ),
                            cmd(
                                "Escribe el comando para crear el grupo 'admin':",
                                listOf("sudo groupadd admin", "groupadd admin"),
                                "groupadd + grupo",
                                "groupadd registra un nuevo grupo en /etc/group."
                            ),
                            cmd(
                                "Escribe el comando para añadir al usuario 'juan' al grupo secundario 'developers' sin borrar sus otros grupos:",
                                listOf("sudo usermod -aG developers juan", "usermod -aG developers juan"),
                                "usermod -aG + grupo + usuario",
                                "-aG (append Group) añade el grupo manteniendo los actuales."
                            ),
                            fillFlag(
                                "Completa el comando para eliminar un usuario y también borrar su directorio home: userdel -",
                                "r juan",
                                listOf("r"),
                                "r de recursive/remove home",
                                "userdel -r elimina el usuario junto con su directorio personal y buzón de correo."
                            ),
                            predictOutput(
                                "¿Qué almacena el archivo /etc/passwd?",
                                "La información de las cuentas de usuario (nombre, ID, home, shell)",
                                "Las contraseñas cifradas del sistema",
                                "Los grupos del sistema y sus miembros",
                                "Las configuraciones de red por defecto",
                                "/etc/passwd contiene la configuración básica de los usuarios. Las contraseñas van en /etc/shadow."
                            ),
                            matchCommand(
                                "¿Qué comando muestra IDs de usuario, grupo principal y secundarios?",
                                "id",
                                "whoami",
                                "groups",
                                "last",
                                "El comando id muestra información detallada de UID y GIDs del usuario."
                            )
                        )
                    ),
                    Lesson(
                        id = "inter_users_2",
                        title = "sudo",
                        description = "Ejecuta comandos con privilegios elevados",
                        xpReward = 20,
                        questions = listOf(
                            mc(
                                "¿Qué hace sudo?",
                                "Ejecuta un comando como otro usuario (típicamente root)",
                                "Cambia la contraseña",
                                "Crea un nuevo usuario",
                                "Reinicia el sistema",
                                "sudo (superuser do) permite ejecutar comandos con privilegios elevados."
                            ),
                            mc(
                                "¿Qué archivo configura quién puede usar sudo?",
                                "/etc/sudoers",
                                "/etc/passwd",
                                "/etc/hosts",
                                "/etc/fstab",
                                "/etc/sudoers define permisos sudo. Edítalo con visudo, nunca directamente."
                            ),
                            mc(
                                "¿Por qué se usa visudo en lugar de editar /etc/sudoers directamente?",
                                "Valida la sintaxis antes de guardar",
                                "Es más rápido",
                                "Cifra el archivo",
                                "No hay diferencia",
                                "visudo verifica errores de sintaxis para evitar bloquear sudo."
                            ),
                            cmd(
                                "Escribe el comando para actualizar paquetes como administrador en Debian/Ubuntu:",
                                listOf("sudo apt update"),
                                "sudo + apt update",
                                "sudo ejecuta apt update con privilegios de root."
                            ),
                            cmd(
                                "Escribe el comando para editar la configuración de sudo de forma segura:",
                                listOf("sudo visudo"),
                                "visudo con sudo",
                                "visudo abre /etc/sudoers con validación de sintaxis."
                            ),
mc(
                                "¿Qué hace el comando 'su - juan'?",
                                "Cambia al usuario juan cargando su entorno de variables completo",
                                "Cambia al usuario juan temporalmente sin cambiar de directorio ni entorno",
                                "Crea el usuario juan en el sistema",
                                "Elimina la sesión del usuario juan",
                                "El guion (-) emula un inicio de sesión completo (login shell) para el nuevo usuario."
                            ),
                            mc(
                                "¿Dónde se definen los privilegios de sudo en el sistema?",
                                "/etc/sudoers",
                                "/etc/passwd",
                                "/etc/shadow",
                                "/etc/group",
                                "/etc/sudoers contiene la lista de usuarios y grupos autorizados a usar sudo."
                            ),
                            mc(
                                "¿Qué hace 'sudo -i'?",
                                "Abre una shell interactiva como root con su entorno de variables",
                                "Ejecuta un único comando con información detallada",
                                "Instala paquetes del sistema",
                                "Invalida la contraseña de sudo actual",
                                "sudo -i simula un inicio de sesión interactivo para el usuario root."
                            ),
                            mc(
                                "¿Qué comando se debe usar siempre para editar el archivo /etc/sudoers?",
                                "visudo",
                                "nano",
                                "vim",
                                "sudoedit",
                                "visudo edita /etc/sudoers bloqueando el archivo y comprobando la sintaxis antes de guardar."
                            ),
                            mc(
                                "¿Qué significa la directiva ALL=(ALL:ALL) ALL en sudoers?",
                                "El usuario puede ejecutar cualquier comando en cualquier host como cualquier usuario/grupo",
                                "El usuario tiene acceso solo en modo lectura",
                                "El acceso está restringido a la red local",
                                "Se requiere contraseña para cualquier comando",
                                "Es la regla que otorga privilegios administrativos ilimitados en el sistema."
                            ),
                            cmd(
                                "Escribe el comando para ejecutar 'apt update' con privilegios de root:",
                                listOf("sudo apt update"),
                                "sudo + comando",
                                "sudo ejecuta el comando que le sigue con privilegios de superusuario."
                            ),
                            cmd(
                                "Escribe el comando para cambiar temporalmente a la sesión del usuario 'root' (login completo):",
                                listOf("su -", "su - root"),
                                "su - o su - root",
                                "su (switch user) con guion cambia al entorno del superusuario root."
                            ),
                            fillFlag(
                                "Completa el comando para ver tus propios privilegios de sudo asignados: sudo -",
                                "l",
                                listOf("l"),
                                "l de list",
                                "sudo -l lista los privilegios permitidos y prohibidos para el usuario actual."
                            ),
                            predictOutput(
                                "¿Qué sucede si introduces una sintaxis incorrecta al editar con visudo?",
                                "visudo detecta el error y te impide guardar hasta que lo corrijas",
                                "El sistema se bloquea inmediatamente",
                                "Se borran todos los usuarios administradores",
                                "Se guarda de todas formas con errores",
                                "visudo valida el archivo y advierte sobre errores de sintaxis para evitar que te quedes sin sudo."
                            ),
                            matchCommand(
                                "¿Qué comando edita de forma segura el archivo de configuración de sudo?",
                                "visudo",
                                "vipw",
                                "vigr",
                                "sudoedit",
                                "visudo es la herramienta oficial diseñada exclusivamente para editar /etc/sudoers."
                            )
                        )
                    )
                )
            ),
            CourseUnit(
                id = "inter_compress",
                title = "Compresión y enlaces",
                emoji = "📦",
                description = "Comprime archivos y crea enlaces",
                lessons = listOf(
                    Lesson(
                        id = "inter_compress_1",
                        title = "tar y gzip",
                        description = "Empaqueta y comprime archivos",
                        xpReward = 15,
                        questions = listOf(
                            mc(
                                "¿Qué hace tar -cvf archivo.tar carpeta/?",
                                "Crea un archivo tar con el contenido de carpeta/",
                                "Extrae un archivo tar",
                                "Comprime con gzip",
                                "Lista procesos",
                                "tar -c crea, -v verbose, -f especifica el archivo. tar no comprime por sí solo."
                            ),
                            mc(
                                "¿Qué extensión indica compresión gzip?",
                                ".gz",
                                ".zip",
                                ".rar",
                                ".7z",
                                "gzip comprime archivos individuales. tar.gz combina empaquetado y compresión."
                            ),
                            mc(
                                "¿Cómo extraes un archivo .tar.gz?",
                                "tar -xzf archivo.tar.gz",
                                "tar -cvf archivo.tar.gz",
                                "gzip -d archivo.tar.gz",
                                "unzip archivo.tar.gz",
                                "tar -x extrae, -z descomprime gzip, -f especifica archivo."
                            ),
                            cmd(
                                "Escribe el comando para crear backup.tar.gz de la carpeta 'datos/':",
                                listOf("tar -czf backup.tar.gz datos/", "tar -czf backup.tar.gz datos"),
                                "tar -czf + nombre + carpeta",
                                "tar -c crea, -z comprime con gzip, -f define el nombre del archivo."
                            ),
                            cmd(
                                "Escribe el comando para extraer 'backup.tar.gz':",
                                listOf("tar -xzf backup.tar.gz"),
                                "tar -xzf + archivo",
                                "tar -x extrae, -z descomprime gzip automáticamente."
                            ),
mc(
                                "¿Qué hace el comando 'gzip archivo.txt'?",
                                "Comprime el archivo reemplazándolo por 'archivo.txt.gz'",
                                "Comprime el archivo y mantiene el original intacto",
                                "Crea un archivo tar.gz",
                                "Descomprime un archivo .gz",
                                "gzip comprime el archivo directamente y le añade la extensión .gz, eliminando el original."
                            ),
                            mc(
                                "¿Qué opción de tar se usa para extraer archivos de un archivo tar?",
                                "-x",
                                "-c",
                                "-v",
                                "-f",
                                "-x (extract) extrae el contenido de un archivo empaquetado."
                            ),
                            mc(
                                "¿Qué opción de tar se usa para crear un nuevo archivo empaquetado?",
                                "-c",
                                "-x",
                                "-t",
                                "-z",
                                "-c (create) indica a tar que cree un nuevo archivo empaquetado."
                            ),
                            mc(
                                "¿Qué combinación de opciones de tar empaqueta y comprime con gzip al mismo tiempo?",
                                "-czf",
                                "-xzf",
                                "-cvf",
                                "-xjf",
                                "c (create), z (gzip), f (file) crea un archivo .tar.gz o .tgz."
                            ),
                            mc(
                                "¿Cómo se descomprime un archivo .zip en la terminal?",
                                "unzip archivo.zip",
                                "gunzip archivo.zip",
                                "tar -xzf archivo.zip",
                                "uncompress archivo.zip",
                                "unzip es la herramienta estándar en Linux para descomprimir archivos con extensión .zip."
                            ),
                            cmd(
                                "Escribe el comando para comprimir 'documento.pdf' usando gzip:",
                                listOf("gzip documento.pdf"),
                                "gzip + archivo",
                                "gzip reemplazará el archivo por documento.pdf.gz."
                            ),
                            cmd(
                                "Escribe el comando tar para extraer el archivo 'backup.tar.gz' (comprimido con gzip):",
                                listOf("tar -xzvf backup.tar.gz", "tar -xzf backup.tar.gz"),
                                "tar -xzf + archivo",
                                "Combina x (extraer), z (gzip) y f (archivo)."
                            ),
                            fillFlag(
                                "Completa el comando para descomprimir un archivo .gz manteniendo el original con gzip: gzip -",
                                "d -k archivo.gz",
                                listOf("k"),
                                "k de keep",
                                "gzip -k (keep) evita que el archivo original sea eliminado durante la compresión/descompresión."
                            ),
                            predictOutput(
                                "¿Cuál es la diferencia principal entre tar y gzip?",
                                "tar agrupa archivos en uno solo sin comprimir; gzip comprime archivos individuales",
                                "tar comprime; gzip solo agrupa",
                                "tar solo funciona con directorios; gzip solo con archivos",
                                "No hay diferencia, hacen lo mismo",
                                "tar (tape archiver) empaqueta una estructura de directorios en un archivo; gzip reduce el tamaño."
                            ),
                            matchCommand(
                                "¿Qué opción de tar visualiza el contenido del paquete sin extraerlo?",
                                "-tf",
                                "-cf",
                                "-xf",
                                "-zf",
                                "La opción -t (list) lista los archivos dentro del paquete tar."
                            )
                        )
                    ),
                    Lesson(
                        id = "inter_compress_2",
                        title = "Enlaces soft y hard",
                        description = "Crea enlaces simbólicos y duros",
                        xpReward = 20,
                        questions = listOf(
                            mc(
                                "¿Qué es un enlace simbólico (soft link)?",
                                "Un puntero a otro archivo o ruta",
                                "Una copia del archivo",
                                "Un archivo comprimido",
                                "Un permiso especial",
                                "Los enlaces simbólicos son como accesos directos. Se crean con ln -s."
                            ),
                            mc(
                                "¿Qué diferencia hay entre enlace simbólico y duro?",
                                "El simbólico apunta a una ruta; el duro comparte el mismo inode",
                                "No hay diferencia",
                                "El duro solo funciona en /tmp",
                                "El simbólico no puede cruzar particiones",
                                "Enlaces duros comparten datos (mismo inode). Simbólicos apuntan a una ruta."
                            ),
                            mc(
                                "¿Qué pasa si borras el archivo original de un enlace simbólico?",
                                "El enlace queda roto (apunta a nada)",
                                "El enlace sigue funcionando",
                                "Se borra automáticamente",
                                "Se convierte en enlace duro",
                                "Sin el archivo destino, el symlink queda roto y muestra error al acceder."
                            ),
                            cmd(
                                "Escribe el comando para crear un enlace simbólico 'link.txt' a 'original.txt':",
                                listOf("ln -s original.txt link.txt"),
                                "ln -s + destino + nombre del enlace",
                                "ln -s crea un enlace simbólico al archivo destino."
                            ),
                            cmd(
                                "Escribe el comando para crear un enlace duro 'copia.txt' de 'archivo.txt':",
                                listOf("ln archivo.txt copia.txt"),
                                "ln sin -s + origen + nombre",
                                "ln sin -s crea un enlace duro que comparte el mismo inode."
                            ),
mc(
                                "¿Cuál es la diferencia principal entre un enlace simbólico (soft) y uno duro (hard)?",
                                "El enlace blando apunta al nombre del archivo; el duro apunta al número de inode del archivo",
                                "El enlace duro solo funciona para directorios",
                                "El enlace blando no se puede eliminar",
                                "El enlace duro requiere privilegios de root para crearse",
                                "Un soft link es como un acceso directo; un hard link apunta directamente a los mismos datos en disco."
                            ),
                            mc(
                                "¿Qué sucede con un enlace simbólico si se elimina el archivo original?",
                                "El enlace simbólico se rompe (apunta a un destino inexistente)",
                                "El enlace simbólico toma el lugar del archivo original",
                                "El enlace simbólico se elimina automáticamente",
                                "El archivo original se restaura automáticamente",
                                "Al borrarse el origen, el soft link queda huérfano y apuntando al vacío."
                            ),
                            mc(
                                "¿Qué sucede con un enlace duro si se elimina el archivo original?",
                                "Los datos siguen accesibles a través del enlace duro",
                                "El enlace duro se rompe y queda inaccesible",
                                "El enlace duro se borra automáticamente",
                                "El disco libera el espacio de forma inmediata",
                                "Los datos se borran solo cuando el contador de enlaces que apuntan al inode llega a cero."
                            ),
                            mc(
                                "¿Cuál es una limitación importante de los enlaces duros?",
                                "No pueden cruzar sistemas de archivos ni enlazarse a directorios",
                                "Tienen un tamaño límite de 1MB",
                                "Se rompen al reiniciar el sistema",
                                "Solo se pueden crear 5 enlaces duros por archivo",
                                "Los hard links deben residir en la misma partición física y no se permiten en directorios por seguridad."
                            ),
                            mc(
                                "¿Qué comando muestra el número de inode de los archivos?",
                                "ls -i",
                                "ls -l",
                                "stat -f",
                                "df -i",
                                "La opción -i (inode) de ls imprime el número identificador del inode antes del nombre del archivo."
                            ),
                            cmd(
                                "Escribe el comando para crear un enlace simbólico 'enlace.txt' que apunte a 'origen.txt':",
                                listOf("ln -s origen.txt enlace.txt"),
                                "ln -s + origen + destino",
                                "ln -s (symbolic) crea el enlace blando."
                            ),
                            cmd(
                                "Escribe el comando para ver el número de inode del archivo 'datos.csv':",
                                listOf("ls -i datos.csv", "stat datos.csv"),
                                "ls -i + archivo",
                                "ls -i o stat muestran el número de inode del archivo."
                            ),
                            fillFlag(
                                "Completa la opción del comando ln para crear un enlace simbólico: ln -",
                                "s",
                                listOf("s"),
                                "s de symbolic",
                                "La opción -s es obligatoria para crear soft links."
                            ),
                            predictOutput(
                                "¿Qué imprime este comando si 'link.txt' es un enlace simbólico a 'real.txt'?",
                                "cat link.txt",
                                "El contenido de real.txt",
                                "La ruta 'real.txt'",
                                "bash: link.txt: is a symbolic link",
                                "Error: permission denied",
                                "cat sigue los enlaces simbólicos de manera transparente y lee el archivo de destino."
                            ),
                            matchCommand(
                                "¿Qué comando crea enlaces en Linux?",
                                "ln",
                                "link",
                                "mklink",
                                "symlink",
                                "ln (link) es el comando estándar para crear enlaces físicos y simbólicos."
                            )
                        )
                    )
                )
            ),
            CourseUnit(
                id = "inter_checkpoint",
                title = "Checkpoint",
                emoji = "🏆",
                description = "Repaso del nivel intermedio",
                lessons = listOf(
                    Lesson(
                        id = "checkpoint_intermediate",
                        title = "Checkpoint Intermedio",
                        description = "Demuestra lo aprendido en el nivel intermedio",
                        xpReward = 50,
                        type = LessonType.CHECKPOINT,
                        questions = listOf(
                            cmd(
                                "Busca recursivamente la palabra 'password' en /etc (solo root puede leer algunos archivos):",
                                listOf("sudo grep -r password /etc", "grep -r password /etc 2>/dev/null"),
                                "grep -r con sudo si es necesario",
                                "grep -r busca en todos los archivos bajo /etc."
                            ),
                            mc(
                                "¿Qué combinación ordena numéricamente y muestra los 5 valores más altos?",
                                "sort -n | tail -5",
                                "sort | head -5",
                                "uniq -n | head -5",
                                "wc -n | tail -5",
                                "sort -n ordena numéricamente; tail -5 toma los últimos 5 (los mayores si están al final)."
                            ),
                            cmd(
                                "Guarda la salida de 'df -h' en 'disco.txt' y muéstrala en pantalla:",
                                listOf("df -h | tee disco.txt"),
                                "df -h + tee",
                                "tee duplica la salida: pantalla y archivo simultáneamente."
                            ),
                            mc(
                                "¿Qué modo de vim usas para escribir texto?",
                                "Modo Insertar (i)",
                                "Modo Normal",
                                "Modo Visual",
                                "Modo Comando exclusivamente",
                                "Pulsa i para insertar. Esc vuelve a modo Normal."
                            ),
                            cmd(
                                "Encuentra archivos modificados en las últimas 24 horas en el directorio actual:",
                                listOf("find . -mtime -1", "find . -mtime 0"),
                                "find + -mtime",
                                "find -mtime -1 encuentra archivos modificados hace menos de 1 día."
                            ),
                            mc(
                                "¿Qué hace tar -tzf archivo.tar.gz?",
                                "Lista el contenido sin extraer",
                                "Extrae el archivo",
                                "Comprime el archivo",
                                "Elimina el archivo",
                                "tar -t lista contenido. -z indica compresión gzip."
                            ),
                            cmd(
                                "Cuenta cuántas líneas únicas hay en 'accesos.log':",
                                listOf("sort accesos.log | uniq | wc -l"),
                                "sort + uniq + wc -l",
                                "Ordena, elimina duplicados consecutivos y cuenta líneas."
                            ),
                            mc(
                                "¿Por qué se usa sudo visudo en lugar de nano /etc/sudoers?",
                                "visudo valida la sintaxis y evita romper sudo",
                                "nano no puede editar ese archivo",
                                "visudo es más rápido",
                                "sudoers solo se edita con vim",
                                "Un error en sudoers puede bloquear privilegios de administración."
                            ),
mc(
                                "¿Qué comando usarías para ver quién está logueado en el sistema actualmente?",
                                "who",
                                "whoami",
                                "id",
                                "users",
                                "who muestra información sobre las terminales y usuarios activos."
                            ),
                            mc(
                                "¿Qué opción de grep busca de forma recursiva?",
                                "-r",
                                "-R",
                                "-d",
                                "-i",
                                "-r (recursive) busca el patrón en el directorio indicado y todos sus subdirectorios."
                            ),
                            mc(
                                "¿Cuál es el comando correcto para buscar en tiempo real archivos que pesen más de 100MB?",
                                "find / -type f -size +100M",
                                "find / -size 100M",
                                "locate -size +100M",
                                "grep -s +100M /",
                                "find con -size +100M busca archivos mayores a 100 megabytes."
                            ),
                            cmd(
                                "Escribe el comando para verificar el estado de la sintaxis de /etc/sudoers de forma segura:",
                                listOf("sudo visudo -c", "visudo -c"),
                                "visudo -c",
                                "-c valida la configuración de sudoers sin abrir el editor."
                            ),
                            cmd(
                                "Escribe el comando para listar solo las líneas únicas de un archivo ordenado 'nombres.txt':",
                                listOf("uniq nombres.txt"),
                                "uniq + archivo",
                                "uniq filtra las líneas duplicadas consecutivas."
                            ),
                            fillFlag(
                                "Completa el comando para crear una bola de alquitrán (tar) comprimida con gzip: tar -",
                                "czf backup.tar.gz direct",
                                listOf("czf", "czvf"),
                                "czf o czvf",
                                "c (crear), z (gzip), f (archivo) son las opciones típicas para crear paquetes .tar.gz."
                            ),
                            predictOutput(
                                "¿Qué hace el comando 'usermod -aG sudo juan'?",
                                "Añade al usuario juan al grupo sudo manteniendo sus grupos actuales",
                                "Reemplaza todos los grupos de juan por el grupo sudo",
                                "Elimina al usuario juan del grupo sudo",
                                "Otorga permisos de administrador a toda la red",
                                "-aG añade un grupo de forma secundaria sin alterar la pertenencia previa del usuario."
                            )
                        )
                    )
                )
            )
        )
    )
}
