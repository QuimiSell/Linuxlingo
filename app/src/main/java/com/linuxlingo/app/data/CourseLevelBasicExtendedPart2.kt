package com.linuxlingo.app.data

import com.linuxlingo.app.data.QuestionBuilders.cmd
import com.linuxlingo.app.data.QuestionBuilders.fillFlag
import com.linuxlingo.app.data.QuestionBuilders.matchCommand
import com.linuxlingo.app.data.QuestionBuilders.mc
import com.linuxlingo.app.data.QuestionBuilders.predictOutput

object CourseLevelBasicExtendedPart2 {

    val units: List<CourseUnit> = listOf(
        // ==========================================
        // UNIDAD 13: REDIRECCIONES Y FLUJOS I/O
        // ==========================================
        CourseUnit(
            id = "basic_io",
            title = "Redirecciones y Flujos I/O",
            emoji = "🔀",
            description = "stdin, stdout, stderr, >, >>, <, 2>, /dev/null y el pipe |",
            lessons = listOf(
                Lesson(
                    id = "basic_io_1",
                    title = "Los 3 Descriptores Estándar",
                    description = "Anatomía de stdin (0), stdout (1) y stderr (2)",
                    xpReward = 15,
                    questions = listOf(
                        mc("¿Cuántos canales o flujos estándar de comunicación abre todo proceso en Linux por defecto?", "Tres (stdin, stdout y stderr)", "Uno", "Dos", "Diez", "Todo proceso arranca con tres canales de comunicación asignados por el kernel."),
                        mc("¿Qué número de descriptor de archivo corresponde a la entrada estándar (stdin)?", "0", "1", "2", "3", "El descriptor 0 alimenta datos al programa desde el teclado o una tubería."),
                        mc("¿Qué número de descriptor de archivo corresponde a la salida estándar de datos (stdout)?", "1", "0", "2", "4", "El descriptor 1 emite la salida regular del programa hacia la terminal o archivo."),
                        mc("¿Qué número de descriptor de archivo corresponde a la salida estándar de errores (stderr)?", "2", "1", "0", "-1", "El descriptor 2 canaliza exclusivamente los mensajes de error y diagnóstico."),
                        cmd("Imprime el texto \"Hola Mundo\" directamente a la salida estándar (stdout):", listOf("echo \"Hola Mundo\"", "echo Hola Mundo", "echo 'Hola Mundo'"), "echo \"Hola Mundo\"", "echo escribe por omisión en el descriptor 1 (stdout)."),
                        mc("¿Qué número de descriptor de archivo (FD) identifica a los errores del sistema (stderr)?", "2", "1", "0", "3", "El número 2 permite aislar errores con '2> errores.log'."),
                        predictOutput("¿Por qué Linux separa stdout (1) de stderr (2)?", "Para permitir guardar los resultados limpios en un archivo sin mezclar mensajes de error", "Para confundir a los usuarios", "Por limitaciones de hardware", "Porque C no admite un solo flujo", "Separar datos de errores es la piedra angular del diseño modular en UNIX."),
                        matchCommand("Descriptor de archivo de la entrada estándar (stdin)", "0", "1", "2", "3", "0 es el canal de recepción de datos de entrada."),
                        cmd("Verifica a qué apuntan los descriptores de tu terminal mirando /dev/fd:", listOf("ls -l /dev/fd"), "ls -l /dev/fd", "/dev/fd muestra los enlaces simbólicos a 0, 1 y 2 apuntando a tu pts actual."),
                        mc("¿Hacia dónde apuntan por defecto los descriptores 1 y 2 cuando estás en una terminal interactiva?", "A la pantalla de la terminal (tty/pts)", "Al disco duro", "A la impresora", "A la memoria swap", "Ambos flujos se dibujan en la ventana de tu consola simultáneamente a menos que los redirijas.")
                    )
                ),
                Lesson(
                    id = "basic_io_2",
                    title = "Redirección con >: Sobrescritura",
                    description = "Envío de la salida estándar a un archivo de destino",
                    xpReward = 15,
                    questions = listOf(
                        mc("¿Qué operador redirige la salida estándar de un comando hacia un archivo sobrescribiéndolo?", "> (mayor que simple)", ">>", "<", "|", "El operador '>' vacía el archivo de destino si ya existía y escribe la nueva salida."),
                        cmd("Guarda la lista de archivos de la carpeta actual en 'inventario.txt':", listOf("ls > inventario.txt"), "ls > inventario.txt", "El resultado de ls no se muestra en pantalla; se escribe en inventario.txt."),
                        mc("¿Qué ocurre con el contenido anterior de un archivo si ejecutas un comando con '>' hacia él?", "Se borra por completo y es reemplazado por la nueva salida", "Se añade al final", "Da error de archivo existente", "Se duplica", "El operador simple '>' trunca el archivo a 0 bytes antes de escribir."),
                        cmd("Crea un archivo llamado 'sistema.txt' con el nombre del kernel usando uname:", listOf("uname -r > sistema.txt"), "uname -r > sistema.txt", "sistema.txt almacenará la versión del kernel instalada."),
                        fillFlag("Operador para redirigir la salida truncando el archivo de destino:", "echo \"inicio\" ", listOf(">"), "símbolo >", "> es el operador clásico de redirección destructiva hacia archivos."),
                        predictOutput("Si 'datos.txt' contenía 100 líneas y ejecutas 'echo \"hola\" > datos.txt', ¿cuántas líneas tendrá?", "1 sola línea con 'hola'", "101 líneas", "100 líneas", "0 líneas", "El operador '>' sobrescribe implacablemente cualquier contenido anterior."),
                        mc("¿Cómo puedes vaciar un archivo existente a 0 bytes al instante sin usar rm?", "> archivo.txt", "cat archivo.txt", "touch archivo.txt", "empty archivo.txt", "Ejecutar '> archivo' sin comando inicial trunca el documento de inmediato."),
                        matchCommand("Redirige la salida estándar sobrescribiendo el archivo destino", ">", ">>", "<", "2>", "> es la redirección de flujo a archivo por excelencia."),
                        cmd("Escribe el texto 'Configuración OK' en el archivo 'estado.log':", listOf("echo \"Configuración OK\" > estado.log", "echo Configuración OK > estado.log", "echo 'Configuración OK' > estado.log"), "echo \"Configuración OK\" > estado.log", "Creación rápida de logs con texto simple."),
                        mc("¿Qué opción de Bash previene que el operador '>' sobrescriba accidentalmente archivos existentes?", "set -o noclobber", "set -o safe", "no-overwrite", "protect >", "Con noclobber activado, Bash emite un error si intentas redirigir con '>' sobre un archivo existente.")
                    )
                ),
                Lesson(
                    id = "basic_io_3",
                    title = "Redirección con >>: Modo Append",
                    description = "Añadir registros al final sin borrar el contenido previo",
                    xpReward = 15,
                    questions = listOf(
                        mc("¿Qué operador redirige la salida estándar hacia un archivo en modo append (añadir al final sin borrar)?", ">> (doble mayor que)", ">", "<<", "|", "El operador '>>' respeta todo el contenido previo y escribe al final del documento."),
                        cmd("Añade la fecha actual al final del archivo 'auditoria.log':", listOf("date >> auditoria.log"), "date >> auditoria.log", "date >> añade la marca de tiempo sin alterar los registros anteriores."),
                        mc("Si el archivo de destino no existe previamente, ¿qué hace el operador '>>'?", "Crea el archivo automáticamente y escribe en él", "Arroja un error de archivo inexistente", "Se cancela", "Pide confirmación", "Al igual que '>', si el archivo no existe, lo crea al instante."),
                        cmd("Añade el mensaje 'Backup finalizado' al final de 'proceso.log':", listOf("echo \"Backup finalizado\" >> proceso.log", "echo Backup finalizado >> proceso.log", "echo 'Backup finalizado' >> proceso.log"), "echo \"Backup finalizado\" >> proceso.log", "Técnica estándar para escribir bitácoras y registros de tareas cron."),
                        fillFlag("Operador de redirección para agregar datos al final de un log:", "echo \"evento\" ", listOf(">>"), "símbolo >>", ">> preserva el histórico de información acumulada."),
                        predictOutput("Si un log tiene 5 entradas y ejecutas 3 veces 'echo \"linea\" >> log', ¿cuántas tendrá?", "8 entradas", "3 entradas", "1 entrada", "5 entradas", "Cada ejecución de '>>' agrega una nueva línea al pie del archivo."),
                        mc("¿Por qué es preferible usar '>>' en lugar de '>' en scripts de auditoría y servidores?", "Porque evita borrar accidentalmente semanas o meses de eventos de registro", "Porque es más rápido en disco SSD", "Porque encripta el archivo", "Porque consume menos memoria", "Sobrescribir un log de producción con '>' destruiría evidencias críticas."),
                        matchCommand("Añade la salida al final del archivo preservando su contenido", ">>", ">", "<", "2>", ">> es el operador de anexión continua."),
                        cmd("Registra el tiempo de actividad del servidor al final de 'uptime.history':", listOf("uptime >> uptime.history"), "uptime >> uptime.history", "Monitoreo histórico de estabilidad."),
                        mc("¿Se puede usar '2>>' para añadir únicamente mensajes de error al final de un archivo de fallos?", "Sí, '2>>' acumula los errores en modo append", "No, los errores no soportan >>", "Solo con sudo", "Solo en Bash v5", "'2>>' permite llevar un archivo permanente dedicado a incidencias.")
                    )
                ),
                Lesson(
                    id = "basic_io_4",
                    title = "Redirección con <: Entrada Estándar",
                    description = "Alimentación de datos desde archivos hacia stdin",
                    xpReward = 15,
                    questions = listOf(
                        mc("¿Qué operador redirige el contenido de un archivo hacia la entrada estándar (stdin) de un comando?", "< (menor que)", ">", ">>", "|", "El operador '<' lee el archivo y se lo pasa al comando como si lo hubieras tecleado."),
                        cmd("Cuenta el número de líneas de 'lista.txt' alimentándolo por stdin con el operador <:", listOf("wc -l < lista.txt"), "wc -l < lista.txt", "Al usar '<', wc imprime solo el número de líneas sin el nombre del archivo al lado."),
                        mc("¿Cuál es la diferencia visual entre 'wc -l lista.txt' y 'wc -l < lista.txt'?", "El primero muestra el nombre del archivo junto al número; el segundo solo imprime el número puro", "No hay diferencia", "El segundo da error", "El primero es más lento", "Al leer por stdin, el comando desconoce el nombre original del archivo y devuelve solo la métrica."),
                        cmd("Ordena alfabéticamente las líneas del archivo 'nombres.txt' usando el operador <:", listOf("sort < nombres.txt"), "sort < nombres.txt", "sort procesa los datos alimentados desde la entrada estándar."),
                        fillFlag("Operador para enviar el contenido de un archivo como entrada estándar a un comando:", "mail -s \"Alerta\" admin@empresa.com ", listOf("<"), "símbolo <", "< canaliza el contenido del archivo hacia el comando receptor."),
                        predictOutput("¿Qué hace 'cat < archivo.txt'?", "Muestra el contenido de archivo.txt en la terminal leyéndolo por stdin", "Borra el archivo", "Lo renombra", "Crea una copia", "cat lee del descriptor 0 (alimentado por el archivo) y lo envía a stdout."),
                        mc("¿Cómo se llama la variante '<<' que permite escribir bloques de texto multilinea hasta una palabra clave en scripts?", "Here-Document (Heredoc)", "Pipe inverso", "Append inverso", "Subshell", "Heredoc (<<EOF) permite incrustar texto extenso directamente dentro de scripts de Bash."),
                        matchCommand("Alimenta un archivo hacia la entrada estándar (stdin)", "<", ">", ">>", "|", "< conecta un archivo fuente al descriptor 0."),
                        cmd("Alimenta el archivo 'script.sql' al cliente 'mysql -u root' usando el operador <:", listOf("mysql -u root < script.sql", "sqlite3 base.db < script.sql"), "mysql -u root < script.sql", "Ejecución automatizada de scripts mediante redirección de entrada."),
                        mc("¿Qué operador '<<<' permite pasar una cadena de texto directa como stdin en Bash (Here-String)?", "<<< (tres menores que)", "<<", "<-", "<=", "Here-string ('bc <<< 5+5') pasa un string directo sin necesidad de invocar echo con pipe.")
                    )
                ),
                Lesson(
                    id = "basic_io_5",
                    title = "2> y /dev/null: Aislamiento de Errores",
                    description = "Separación de fallos y el sumidero negro del sistema",
                    xpReward = 15,
                    questions = listOf(
                        mc("¿Cómo se redirige exclusivamente la salida de errores (stderr, canal 2) hacia un archivo?", "2> errores.log", "> errores.log", "err> archivo", "e> log", "Anteponer el número de descriptor '2' antes de '>' canaliza solo los errores."),
                        cmd("Busca archivos \"*.conf\" desde la raíz '/' enviando los errores de permisos a 'errores.log':", listOf("find / -name \"*.conf\" 2> errores.log", "find / -name '*.conf' 2> errores.log", "find / -name *.conf 2> errores.log", "find / -name \"*.conf\" 2>errores.log"), "find / -name \"*.conf\" 2> errores.log", "Los archivos encontrados salen limpios por pantalla; los accesos denegados van al archivo."),
                        mc("¿Qué es /dev/null en Linux?", "Un dispositivo especial que descarta inmediatamente cualquier dato que se le envíe (el 'agujero negro')", "Un disco cifrado", "Una carpeta temporal que se borra al mes", "Un virus del sistema", "Todo lo que escribas en /dev/null se pierde para siempre con coste cero de CPU y disco."),
                        cmd("Busca \"prueba\" desde la raíz '/' descartando todos los mensajes de error hacia /dev/null:", listOf("find / -name \"prueba\" 2> /dev/null", "find / -name prueba 2> /dev/null", "find / -name \"prueba\" 2>/dev/null", "find / -name prueba 2>/dev/null"), "find / -name \"prueba\" 2> /dev/null", "Técnica estándar para silenciar advertencias de 'Permission denied' al escanear discos."),
                        fillFlag("Destino estándar para silenciar y descartar datos para siempre:", "2> /dev/", listOf("null"), "null", "/dev/null actúa como un sumidero infinito."),
                        predictOutput("¿Qué se verá en pantalla al ejecutar 'ls archivo_inexistente 2> /dev/null'?", "Absolutamente nada (silencio total)", "Error: No such file or directory", "0", "Aviso del kernel", "Al enviar el descriptor 2 al vacío, el mensaje de error es completamente suprimido."),
                        mc("¿Cómo puedes redirigir TANTO los datos estándar (1) como los errores (2) hacia /dev/null?", "&> /dev/null (o > /dev/null 2>&1)", "1+2> null", "all> null", "*> null", "&> es la sintaxis abreviada de Bash para redirigir ambos canales a la vez."),
                        matchCommand("Dispositivo especial que destruye cualquier flujo enviado a él", "/dev/null", "/dev/zero", "/dev/random", "/dev/stdout", "/dev/null descarta datos sin ocupar espacio."),
                        cmd("Ejecuta './script.sh' silenciando toda su salida (datos y errores) hacia /dev/null:", listOf("./script.sh &> /dev/null", "./script.sh &>/dev/null", "./script.sh > /dev/null 2>&1"), "./script.sh &> /dev/null", "Ideal para scripts automatizados o cron jobs que solo deben registrar fallos críticos."),
                        mc("¿Qué diferencia hay entre /dev/null y /dev/zero?", "/dev/null descarta lo que recibe; /dev/zero provee un flujo infinito de ceros (bytes nulos) al leerse", "Son idénticos", "Zero borra el disco", "Null tiene contraseña", "/dev/zero se utiliza comúnmente con dd para crear archivos de tamaño fijo o formatear particiones.")
                    )
                ),
                Lesson(
                    id = "basic_io_6",
                    title = "Redirección Combinada y el Pipe |",
                    description = "Fusión de flujos con &> y encadenamiento con tuberías",
                    xpReward = 15,
                    questions = listOf(
                        mc("¿Qué operador de Bash redirige TANTO stdout como stderr al mismo archivo de destino?", "&> (o > archivo 2>&1)", "|>", "2&1>", "++>", "&> combina ambos canales en un único flujo de escritura."),
                        cmd("Guarda la salida completa (datos y posibles errores) de 'make' en 'compilacion.log':", listOf("make &> compilacion.log", "make > compilacion.log 2>&1"), "make &> compilacion.log", "Permite auditar el proceso de construcción de software en un solo documento."),
                        mc("¿Qué hace el operador pipe '|' (barra vertical) en Linux?", "Conecta la salida estándar (stdout) del primer comando directamente a la entrada estándar (stdin) del segundo", "Copia archivos", "Borra variables", "Detiene el sistema", "El pipe es el fundamento del lema UNIX: herramientas simples trabajando en equipo."),
                        cmd("Cuenta cuántos archivos hay en el directorio actual conectando 'ls' con 'wc -l' mediante un pipe:", listOf("ls | wc -l"), "ls | wc -l", "ls emite la lista y wc -l cuenta las líneas generadas sin pasar por el disco."),
                        fillFlag("Operador de tubería para encadenar comandos:", "cat /etc/passwd ", listOf("|"), "símbolo |", "| pasa la salida de cat como entrada al siguiente programa."),
                        predictOutput("¿Se crean archivos temporales en el disco duro al usar el operador pipe '|'?", "No, la transferencia ocurre en memoria RAM mediante un búfer del kernel", "Sí, se crea /tmp/pipe", "Sí, en swap", "Depende del tamaño del disco", "Los pipes anónimos de UNIX son extraordinariamente veloces gracias a su gestión en memoria."),
                        mc("¿Qué significa la construcción tradicional POSIX '> salida.log 2>&1'?", "Redirige stdout a salida.log y luego hace que stderr (2) apunte al mismo destino que stdout (1)", "Duplica el archivo", "Divide la velocidad", "Es un error de sintaxis", "Es la fórmula compatible con todas las shells para combinar canales."),
                        matchCommand("Conecta la salida de un programa con la entrada del siguiente", "|", ">", "<", "&", "El pipe '|' encadena utilidades en tiempo real."),
                        cmd("Lista todos los procesos y pagina el resultado con less usando un pipe:", listOf("ps aux | less"), "ps aux | less", "Permite inspeccionar cientos de procesos cómodamente pantalla por pantalla."),
                        mc("¿Qué comando colocado al final de una tubería permite visualizar la salida y guardarla en archivo a la vez?", "tee", "pipe", "save", "echo", "tee bifurca el flujo exactamente como una 'T' de tubería de fontanería.")
                    )
                )
            )
        ),

        // ==========================================
        // UNIDAD 14: FILTROS Y BÚSQUEDA DE TEXTO
        // ==========================================
        CourseUnit(
            id = "basic_filters",
            title = "Filtros y Búsqueda de Texto",
            emoji = "🔍",
            description = "grep (-i, -v, -n, -r), sort, uniq (-c) y la herramienta tee",
            lessons = listOf(
                Lesson(
                    id = "basic_filters_1",
                    title = "grep: Búsqueda de Patrones",
                    description = "Filtrado exacto de cadenas de texto en archivos",
                    xpReward = 15,
                    questions = listOf(
                        mc("¿Qué utilidad es el estándar absoluto en Linux para buscar líneas que coincidan con un patrón o texto?", "grep", "find", "search", "locate", "grep (Global Regular Expression Print) busca cadenas dentro de archivos o flujos de texto."),
                        cmd("Busca la palabra 'root' dentro del archivo /etc/passwd con grep:", listOf("grep \"root\" /etc/passwd", "grep root /etc/passwd", "grep 'root' /etc/passwd"), "grep root /etc/passwd", "grep imprime en pantalla únicamente las líneas que contienen la palabra exacta 'root'."),
                        mc("¿Qué muestra grep si ninguna línea del archivo coincide con el patrón buscado?", "No muestra nada y finaliza con código de salida 1", "Muestra un error rojo", "Borra el archivo", "Imprime NULL", "El silencio en grep significa que no hubo coincidencias; su código de retorno indica el hallazgo."),
                        cmd("Filtra de 'ps aux' todos los procesos que pertenezcan a 'nginx' usando un pipe:", listOf("ps aux | grep nginx"), "ps aux | grep nginx", "Una de las combinaciones más frecuentes en administración de servidores web."),
                        cmd("Escribe el comando fundamental para buscar texto en Linux:", listOf("grep"), "grep", "grep es indispensable en la caja de herramientas de cualquier sysadmin."),
                        predictOutput("¿Qué imprime 'grep \"tux\" archivo.txt' si la palabra solo aparece como 'Tux' con mayúscula?", "No imprime nada, porque por defecto grep distingue estrictamente mayúsculas y minúsculas", "Imprime Tux", "Imprime error", "Pregunta al usuario", "grep es sensible a mayúsculas y minúsculas (case-sensitive) de forma predeterminada."),
                        mc("¿Por qué es una buena práctica encerrar el término de búsqueda entre comillas: grep \"palabra clave\"?", "Para evitar que la shell interprete espacios o caracteres especiales como asteriscos", "Para que corra más rápido", "Para que funcione el color", "Es obligatorio siempre", "Las comillas protegen espacios y metacaracteres de la expansión prematura de la shell."),
                        matchCommand("Filtra y muestra líneas que coinciden con un texto o patrón", "grep", "cat", "find", "wc", "grep busca dentro del contenido de los archivos."),
                        cmd("Busca la palabra 'error' dentro del archivo de bitácora /var/log/syslog:", listOf("grep \"error\" /var/log/syslog", "grep error /var/log/syslog"), "grep error /var/log/syslog", "Localización de incidencias en registros del sistema."),
                        mc("¿Qué bandera de grep añade colores a las palabras coincidentes para visualizarlas al instante?", "--color=auto", "-c", "--bright", "-highlight", "--color=auto resalta el texto coincidente facilitando la lectura humana.")
                    )
                ),
                Lesson(
                    id = "basic_filters_2",
                    title = "grep -i y grep -v: Insensible e Inverso",
                    description = "Ignorar mayúsculas y descartar líneas no deseadas",
                    xpReward = 15,
                    questions = listOf(
                        mc("¿Qué bandera de grep ignora las diferencias entre mayúsculas y minúsculas (Case Insensitive)?", "-i", "-s", "-c", "-f", "La bandera -i hace coincidir 'Error', 'ERROR', 'error' o 'ErRoR' indistintamente."),
                        cmd("Busca la palabra 'warning' ignorando mayúsculas y minúsculas en 'app.log':", listOf("grep -i \"warning\" app.log", "grep -i warning app.log"), "grep -i \"warning\" app.log", "La opción -i asegura que ninguna alerta escape por diferencia de mayúsculas."),
                        mc("¿Qué bandera de grep invierte la búsqueda mostrando todas las líneas que NO contienen el patrón?", "-v", "-n", "-r", "-x", "La bandera -v (invert match) descarta las coincidencias y devuelve el resto de líneas."),
                        cmd("Muestra todas las líneas de /etc/passwd que NO contengan la palabra 'nologin':", listOf("grep -v \"nologin\" /etc/passwd", "grep -v nologin /etc/passwd"), "grep -v nologin /etc/passwd", "Permite identificar rápidamente qué usuarios sí tienen una shell interactiva asignada."),
                        fillFlag("Bandera de grep para ignorar mayúsculas y minúsculas:", "grep -", listOf("i"), "bandera i de insensitive", "-i garantiza coincidencias globales sin importar la capitalización."),
                        predictOutput("¿Qué resultado arroja 'grep -v \"^#\" config.conf'?", "Muestra el archivo ocultando todas las líneas de comentarios que inician con '#'", "Borra los comentarios del disco", "Muestra solo los comentarios", "Error de sintaxis", "Combinación dorada para leer archivos de configuración limpios sin comentarios."),
                        mc("¿Se pueden combinar banderas en grep como 'grep -iv \"debug\" log.txt'?", "Sí, descarta cualquier línea que contenga 'debug' sin importar mayúsculas o minúsculas", "No, solo se admite una bandera", "Requiere usar dos comandos grep", "Dará error", "En Linux las opciones de un solo carácter pueden combinarse libremente (-i y -v como -iv)."),
                        matchCommand("Invierte la coincidencia en grep mostrando lo que NO coincide", "-v", "-i", "-n", "-r", "-v excluye elementos del resultado."),
                        cmd("Filtra el archivo 'servidores.txt' ignorando mayúsculas y excluyendo las líneas con 'offline':", listOf("grep -i -v \"offline\" servidores.txt", "grep -iv \"offline\" servidores.txt", "grep -vi \"offline\" servidores.txt"), "grep -iv \"offline\" servidores.txt", "Filtrado combinado de alta precisión."),
                        mc("¿Qué bandera de grep busca la palabra completa exacta evitando coincidencias parciales (ej. busca 'red' pero no 'alrededor')?", "-w", "-p", "-e", "-f", "La bandera -w (word) asegura que coincida como palabra delimitada completa.")
                    )
                ),
                Lesson(
                    id = "basic_filters_3",
                    title = "grep -n y grep -r: Números y Recursión",
                    description = "Localización por número de línea y rastreo en árboles de carpetas",
                    xpReward = 15,
                    questions = listOf(
                        mc("¿Qué bandera de grep añade el número de línea exacto de cada coincidencia encontrada?", "-n", "-l", "-c", "-o", "La bandera -n (line number) antepone el número de línea, vital para depurar código y configs."),
                        cmd("Busca la palabra 'PORT' en 'server.js' mostrando el número de línea con grep:", listOf("grep -n \"PORT\" server.js", "grep -n PORT server.js"), "grep -n \"PORT\" server.js", "grep -n imprime por ejemplo '42:const PORT = 3000;' facilitando su edición con nano."),
                        mc("¿Qué bandera de grep busca un patrón recursivamente en todos los archivos de un directorio y sus subcarpetas?", "-r (o -R)", "-a", "-s", "-f", "La bandera -r (recursive) inspecciona todos los documentos del árbol de directorios."),
                        cmd("Busca recursivamente la cadena 'DATABASE_URL' dentro de la carpeta /etc:", listOf("grep -r \"DATABASE_URL\" /etc", "sudo grep -r \"DATABASE_URL\" /etc"), "grep -r \"DATABASE_URL\" /etc", "Localiza configuraciones en cualquier subdirectorio del sistema."),
                        fillFlag("Bandera de grep que cuenta cuántas líneas coinciden en lugar de imprimir su texto:", "grep -", listOf("c"), "bandera c de count", "grep -c devuelve un número entero con el total de ocurrencias."),
                        predictOutput("¿Qué muestra 'grep -l \"password\" *.php'?", "Solo los nombres de los archivos que contienen la palabra, sin imprimir las líneas de código", "La contraseña en texto plano", "El número de líneas", "Un aviso de seguridad", "La bandera -l (files with matches) es ideal para obtener listas de archivos afectados."),
                        cmd("Cuenta cuántas veces aparece 'HTTP/1.1 200' dentro del archivo 'access.log':", listOf("grep -c \"HTTP/1.1 200\" access.log", "grep -c 'HTTP/1.1 200' access.log"), "grep -c \"HTTP/1.1 200\" access.log", "Conteo rápido de peticiones exitosas sin saturar la consola."),
                        matchCommand("Busca recursivamente dentro de todos los archivos y subcarpetas", "-r", "-n", "-c", "-l", "-r explora en profundidad todo el directorio."),
                        cmd("Busca \"error\" en '/var/log' de forma recursiva, ignorando mayúsculas y mostrando números de línea (-rin):", listOf("grep -rin \"error\" /var/log", "grep -rin error /var/log", "grep -r -i -n \"error\" /var/log", "grep -r -i -n error /var/log"), "grep -rin \"error\" /var/log", "La combinación clásica -rin es el estándar de oro en diagnósticos forenses."),
                        mc("¿Qué diferencia hay entre grep -r y grep -R?", "-R sigue enlaces simbólicos a directorios, mientras que -r los ignora por seguridad", "Son idénticos", "-R es solo para root", "-r es más rápido", "-R resuelve symlinks que apunten a otras carpetas fuera del árbol actual.")
                    )
                ),
                Lesson(
                    id = "basic_filters_4",
                    title = "sort: Ordenamiento de Líneas",
                    description = "Orden alfabético, numérico (-n) e inverso (-r)",
                    xpReward = 15,
                    questions = listOf(
                        mc("¿Qué comando ordena alfabéticamente las líneas de un archivo o entrada estándar?", "sort", "order", "arrange", "index", "sort ordena texto según el orden lexicográfico o numérico especificado."),
                        cmd("Ordena alfabéticamente las líneas del archivo 'clientes.txt':", listOf("sort clientes.txt"), "sort clientes.txt", "sort emite en pantalla el contenido ordenado de la A a la Z."),
                        mc("¿Por qué 'sort' tradicional ordena el número 10 antes que el 2 si no se usan banderas?", "Porque ordena alfabéticamente carácter por carácter (el carácter '1' va antes del '2')", "Porque es un bug", "Porque Linux no sabe matemáticas", "Por el teclado en español", "Por omisión sort trata a los números como cadenas de texto simples."),
                        cmd("Ordena los valores de 'datos.txt' según su valor numérico real con sort:", listOf("sort -n datos.txt", "sort -n"), "sort -n datos.txt", "La bandera -n (numeric sort) interpreta los números por su magnitud real (2 antes de 10)."),
                        fillFlag("Bandera de sort para invertir el orden (de Z a A o de mayor a menor):", "sort -", listOf("r"), "bandera r de reverse", "sort -r invierte la salida generada."),
                        predictOutput("¿Qué resultado arroja 'sort -nr puntajes.txt'?", "Ordena los puntajes de mayor a menor número", "Ordena de menor a mayor", "Ordena alfabéticamente", "Borra duplicados", "-n trata valores como números y -r los sitúa en orden descendente."),
                        mc("¿Modifica 'sort archivo.txt' el archivo original en el disco duro?", "No, sort solo imprime el resultado ordenado en stdout sin tocar el archivo original", "Sí, lo guarda automáticamente", "Lo renombra", "Crea una copia", "Para guardarlo ordenado en disco debes redirigirlo con '>' hacia un nuevo archivo."),
                        matchCommand("Ordena líneas según su valor numérico real", "sort -n", "sort -r", "sort -u", "sort -k", "sort -n compara magnitudes numéricas."),
                        cmd("Ordena los usuarios conectados al sistema de forma única y alfabética:", listOf("who | sort", "users | sort"), "who | sort", "Encadenamiento con tubería para ordenar listados dinámicos."),
                        mc("¿Qué bandera de sort permite ordenar por una columna o campo específico (ej. la columna 3)?", "sort -k 3", "sort -c 3", "sort -col 3", "sort -f 3", "La bandera -k (key) selecciona el campo por el cual ordenar.")
                    )
                ),
                Lesson(
                    id = "basic_filters_5",
                    title = "uniq: Duplicados y Frecuencias",
                    description = "Eliminación de líneas consecutivas repetidas y conteo con -c",
                    xpReward = 15,
                    questions = listOf(
                        mc("¿Qué comando elimina las líneas consecutivas duplicadas de un flujo o archivo de texto?", "uniq", "dedup", "distinct", "clean", "uniq (unique) omite líneas adyacentes repetidas emitiendo solo una copia."),
                        cmd("Filtra las líneas duplicadas del archivo ya ordenado 'ips.txt' con uniq:", listOf("uniq ips.txt"), "uniq ips.txt", "uniq emite la lista limpia de elementos únicos."),
                        mc("¿Cuál es el requisito indispensable para que 'uniq' detecte y elimine duplicados correctamente?", "Las líneas duplicadas deben ser consecutivas (adyacentes), por lo que suele precederse de 'sort'", "El archivo debe ser de root", "Debe tener menos de 10 líneas", "Debe estar en formato UTF-16", "Si dos líneas iguales están separadas por otra distinta, uniq no las considerará duplicadas."),
                        cmd("Encadena sort y uniq sobre 'visitantes.txt' para obtener la lista sin duplicados:", listOf("sort visitantes.txt | uniq"), "sort visitantes.txt | uniq", "El clásico 'sort | uniq' es el patrón universal para deduplicar datos en Linux."),
                        fillFlag("Bandera de uniq para anteponer a cada línea el número de veces que se repite:", "uniq -", listOf("c"), "bandera c de count", "uniq -c calcula la frecuencia de repetición de cada registro."),
                        predictOutput("¿Qué muestra la combinación 'sort accesos.log | uniq -c | sort -nr'?", "El ranking de las líneas más repetidas ordenadas de mayor a menor frecuencia", "Un error", "Solo líneas que se repiten una vez", "El log original", "El patrón sagrado para analistas de sistemas: top de IPs atacantes, URLs o errores."),
                        mc("¿Qué bandera de uniq muestra EXCLUSIVAMENTE las líneas que estaban duplicadas en el archivo?", "uniq -d", "uniq -u", "uniq -r", "uniq -dup", "La opción -d (repeated) revela registros que aparecen más de una vez."),
                        matchCommand("Calcula la frecuencia de repetición de cada línea consecutiva", "uniq -c", "uniq -d", "uniq -u", "uniq -i", "uniq -c contabiliza ocurrencias idénticas."),
                        cmd("Muestra únicamente las líneas de 'datos.txt' que son estrictamente únicas (nunca se repitieron):", listOf("uniq -u datos.txt", "uniq -u"), "uniq -u datos.txt", "La opción -u (unique) descarta cualquier línea que haya tenido gemelos."),
                        mc("¿Qué bandera de uniq permite ignorar mayúsculas y minúsculas al comparar líneas?", "uniq -i", "uniq -s", "uniq -c", "uniq -w", "uniq -i compara cadenas sin distinción de mayúsculas.")
                    )
                ),
                Lesson(
                    id = "basic_filters_6",
                    title = "tee: Bifurcación de Flujo",
                    description = "Ver en pantalla y guardar en archivo simultáneamente",
                    xpReward = 15,
                    questions = listOf(
                        mc("¿Qué comando recibe datos por stdin y los envía simultáneamente a stdout (pantalla) y a uno o varios archivos?", "tee", "split", "fork", "mirror", "tee se llama así por la pieza de fontanería en forma de 'T' que bifurca una tubería en dos caminos."),
                        cmd("Lista archivos y guarda la lista en 'salida.txt' mostrándola a la vez en pantalla con tee:", listOf("ls | tee salida.txt"), "ls | tee salida.txt", "Ves el resultado en tu terminal en tiempo real y a la vez queda respaldado en el archivo."),
                        mc("¿Qué bandera de 'tee' permite añadir datos al final del archivo en modo append sin borrar lo anterior?", "-a (o --append)", "-p", "-f", "-w", "tee -a añade datos al archivo en lugar de sobrescribirlo."),
                        cmd("Añade la fecha al archivo 'historial.log' viéndola a la vez en la consola:", listOf("date | tee -a historial.log"), "date | tee -a historial.log", "El modo append con tee -a es esencial para auditoría en vivo."),
                        fillFlag("Bandera de tee para modo append:", "tee -", listOf("a"), "bandera a de append", "tee -a preserva el contenido anterior del documento."),
                        predictOutput("¿Por qué es muy común el uso de 'echo \"texto\" | sudo tee /archivo_protegido'?", "Porque la redirección simple '>' con sudo falla si la shell que corre no es root", "Porque tee es más rápido", "Porque encripta", "Porque solo funciona con tee", "En 'sudo echo > archivo', la redirección '>' la ejecuta tu shell no privilegiada; con 'sudo tee', tee sí corre como root."),
                        mc("¿Cómo puedes escribir en dos archivos diferentes a la vez usando tee?", "echo \"dato\" | tee archivo1.txt archivo2.txt", "tee solo acepta un archivo", "tee -double", "tee archivo1 + archivo2", "tee puede recibir múltiples rutas como argumentos y duplicar el flujo en todas ellas."),
                        matchCommand("Bifurca la salida hacia la terminal y hacia un archivo a la vez", "tee", "cat", "echo", "split", "tee es el divisor de flujos por excelencia."),
                        cmd("Guarda la salida de 'uname -a' en 'kernel_info.txt' mostrándola a la vez en consola con tee:", listOf("uname -a | tee kernel_info.txt"), "uname -a | tee kernel_info.txt", "Captura limpia con visualización inmediata."),
                        mc("¿Qué bandera de tee hace que ignore interrupciones como Ctrl+C para completar la escritura?", "tee -i", "tee -s", "tee -q", "tee -safe", "tee -i (ignore-interrupts) previene escrituras truncadas por cortes accidentales.")
                    )
                )
            )
        ),

        // ==========================================
        // UNIDAD 15: COMPRESIÓN Y EMPAQUETADO
        // ==========================================
        CourseUnit(
            id = "basic_archive",
            title = "Compresión y Empaquetado",
            emoji = "📦",
            description = "tar (-cvf, -tvf, -xvf, -czvf), gzip, gunzip, zip y unzip",
            lessons = listOf(
                Lesson(
                    id = "basic_archive_1",
                    title = "Empaquetar vs Comprimir",
                    description = "Diferencia técnica entre contenedores tar y compresión gzip",
                    xpReward = 15,
                    questions = listOf(
                        mc("¿Cuál es la diferencia conceptual fundamental entre empaquetar y comprimir en Linux?", "Empaquetar junta muchos archivos en uno solo sin reducir tamaño; comprimir reduce el tamaño en bytes", "Son exactamente lo mismo", "Empaquetar es solo para root", "Comprimir solo funciona en Windows", "En UNIX las tareas se separan: tar empaqueta el árbol de directorios y gzip reduce su peso."),
                        mc("¿Qué herramienta clásica de UNIX se encarga de crear un archivo contenedor que agrupa múltiples carpetas y permisos?", "tar", "gzip", "bzip2", "zip", "tar (Tape Archive) preserva nombres, dueños, permisos y marcas de tiempo de los archivos."),
                        mc("¿Reduce 'tar' por sí solo el tamaño total de los archivos al crear un .tar sin compresión?", "No, el archivo .tar resultante suele pesar casi lo mismo o un poco más por los metadatos", "Sí, reduce 90%", "Sí, a la mitad", "Solo si son imágenes", "tar únicamente une archivos uno tras otro; se requiere un compresor para reducir su tamaño."),
                        cmd("Verifica qué tipo de archivo es 'archivo.tar' usando el comando file:", listOf("file archivo.tar", "file archivo.tar.gz"), "file archivo.tar", "file identifica si es un archivo tar puro o si está comprimido con gzip."),
                        fillFlag("Extensión clásica de un archivo empaquetado pero sin comprimir:", "respaldo.", listOf("tar"), "tar", ".tar es el contenedor estándar sin reducción de tamaño."),
                        predictOutput("¿Qué compresión utiliza la extensión compuesta '.tar.gz' o '.tgz'?", "Empaquetado con tar y comprimido con el algoritmo gzip", "Compresión ZIP", "Compresión RAR", "Sin compresión", "Representa la unión de ambas herramientas en un solo archivo conocido como 'tarball'."),
                        mc("¿Por qué compresores como gzip o bzip2 no empaquetan múltiples carpetas por sí solos?", "Porque fueron diseñados para comprimir un único archivo o flujo a la vez según la filosofía modular UNIX", "Porque tienen un bug", "Porque son antiguos", "Por derechos de autor", "gzip comprime un archivo individual; por eso se usa tar primero para agrupar las carpetas."),
                        matchCommand("Agrupa múltiples archivos preservando permisos en un solo archivo", "tar", "gzip", "xz", "bzip2", "tar es el empaquetador universal."),
                        cmd("Inspecciona el tamaño legible de 'archivo.tar' usando ls -lh:", listOf("ls -lh archivo.tar"), "ls -lh archivo.tar", "Comprueba el peso del empaquetado antes de comprimir."),
                        mc("¿Qué otros algoritmos modernos de compresión suelen combinarse con tar además de gzip?", "bzip2 (.tar.bz2) y xz (.tar.xz)", "Solo RAR", "Solo 7z", "MP3 y AVI", "xz ofrece las mayores tasas de compresión del mundo del software libre.")
                    )
                ),
                Lesson(
                    id = "basic_archive_2",
                    title = "tar -cvf: Creación de Contenedores",
                    description = "Agrupación de carpetas y archivos en un archivo .tar",
                    xpReward = 15,
                    questions = listOf(
                        mc("¿Qué significan las banderas 'c', 'v' y 'f' al ejecutar 'tar -cvf'?", "c: crear (create), v: verbose (detallar archivos), f: archivo destino (file)", "copiar, verificar, finalizar", "comprimir, validar, forzar", "cortar, ver, filtrar", "-c indica creación; -v imprime los archivos a medida que los procesa; -f especifica el nombre del archivo."),
                        cmd("Empaqueta la carpeta 'fotos' en un archivo llamado 'backup.tar' usando tar -cvf:", listOf("tar -cvf backup.tar fotos", "tar cvf backup.tar fotos"), "tar -cvf backup.tar fotos", "El orden es: primero las opciones, luego el nombre del .tar que se creará y al final la carpeta origen."),
                        mc("¿Qué ocurre si omites la bandera 'f' al ejecutar el comando tar en sistemas antiguos?", "Intenta escribir en la unidad de cinta magnética por defecto (/dev/rmt0)", "Da formato al disco", "Borra los archivos", "Cierra la terminal", "tar nació para cintas de copia de seguridad (tape archive); 'f' le indica escribir en un archivo del disco."),
                        cmd("Empaqueta múltiples archivos 'doc1.txt' y 'doc2.txt' en 'docs.tar':", listOf("tar -cvf docs.tar doc1.txt doc2.txt", "tar cvf docs.tar doc1.txt doc2.txt"), "tar -cvf docs.tar doc1.txt doc2.txt", "tar acepta una lista indefinida de archivos y carpetas a incluir."),
                        fillFlag("Bandera de tar para indicar que se creará un archivo nuevo:", "tar -", listOf("c", "cvf", "cf"), "bandera c de create", "La letra 'c' le ordena a tar construir un archivo contenedor nuevo."),
                        predictOutput("¿Elimina 'tar -cvf archivo.tar carpeta' la carpeta original tras empaquetarla?", "No, los archivos originales permanecen intactos en su ubicación", "Sí, los borra", "Los mueve a la papelera", "Los renombra", "tar crea una copia empaquetada sin tocar los ficheros originales."),
                        mc("¿Es obligatorio escribir el guión '-' en los comandos de tar (ej. 'tar cvf' vs 'tar -cvf')?", "No, tar admite estilo tradicional sin guión por compatibilidad histórica", "Sí, es obligatorio siempre", "Solo en root", "Solo en Debian", "tar acepta tanto la sintaxis clásica de UNIX (tar cvf) como la sintaxis POSIX moderna (tar -cvf)."),
                        matchCommand("Opción de tar para crear un nuevo archivo empaquetado", "-c", "-x", "-t", "-u", "-c inicia el proceso de empaquetado."),
                        cmd("Empaqueta la carpeta 'datos' en 'backup.tar' en modo silencioso (omitiendo la v):", listOf("tar -cf backup.tar datos", "tar cf backup.tar datos"), "tar -cf backup.tar datos", "Omitir la 'v' acelera el proceso en scripts automatizados sin saturar la terminal."),
                        mc("¿Preserva tar los enlaces simbólicos y permisos rwx originales al empaquetar?", "Sí, tar conserva con precisión todos los metadatos de permisos y enlaces de UNIX", "No, los resetea", "Solo si es root", "Solo en ext4", "Es la principal razón por la que se utiliza tar en despliegues y copias de seguridad.")
                    )
                ),
                Lesson(
                    id = "basic_archive_3",
                    title = "tar -tvf: Inspeccionar sin Extraer",
                    description = "Listado del contenido interno de un tar antes de abrirlo",
                    xpReward = 15,
                    questions = listOf(
                        mc("¿Qué bandera de tar permite listar e inspeccionar el contenido de un .tar sin extraer ningún archivo al disco?", "-t (o --list)", "-x", "-c", "-u", "La bandera -t (table of contents / list) muestra la lista de archivos empaquetados."),
                        cmd("Inspecciona el contenido del archivo 'backup.tar' con tar -tvf:", listOf("tar -tvf backup.tar", "tar tvf backup.tar"), "tar -tvf backup.tar", "Imprime permisos, usuario, grupo, tamaño, fecha y nombre de cada archivo interno."),
                        mc("¿Por qué es una regla de seguridad fundamental inspeccionar un .tar con -tvf antes de extraerlo?", "Para verificar si contiene rutas absolutas peligrosas o si extraerá miles de archivos sueltos desordenando tu carpeta", "Para ver si tiene contraseña", "Para ver si es de Windows", "Para actualizarlo", "Previene el infame problema de la 'bomba tar' (tarbomb) que contamina tu directorio de trabajo."),
                        cmd("Lista rápidamente los archivos de 'proyecto.tar' sin detalles de permisos (modo simple con -tf):", listOf("tar -tf proyecto.tar", "tar tf proyecto.tar"), "tar -tf proyecto.tar", "Imprime únicamente la lista limpia de rutas de los archivos."),
                        fillFlag("Bandera de tar para consultar la tabla de contenidos (listar):", "tar -", listOf("t", "tvf", "tf"), "bandera t de table", "-t lee la cabecera sin escribir en el sistema de archivos."),
                        predictOutput("¿Ocupa espacio en disco o modifica algo en tu sistema ejecutar 'tar -tvf archivo.tar'?", "No, es una operación de solo lectura completamente segura", "Sí, extrae a /tmp", "Borra el archivo", "Requiere formatear", "Inspeccionar con -t es 100% inocuo."),
                        mc("¿Se puede buscar un archivo específico dentro de un .tar filtrando la salida de tar -tf?", "Sí, encadenando un pipe con grep: tar -tf backup.tar | grep \"archivo.txt\"", "No, tar bloquea los pipes", "Solo con sudo", "Solo si está descomprimido", "La combinación tar con grep permite verificar si un archivo específico está dentro del respaldo."),
                        matchCommand("Lista el contenido de un archivo tar sin extraerlo", "-t", "-c", "-x", "-r", "-t muestra la tabla de contenidos."),
                        cmd("Verifica si existe el archivo 'config.json' dentro de 'app.tar' usando pipe y grep:", listOf("tar -tf app.tar | grep config.json", "tar -tf app.tar | grep \"config.json\""), "tar -tf app.tar | grep config.json", "Localización instantánea de archivos empaquetados."),
                        mc("¿Funciona también 'tar -tvf' sobre archivos comprimidos .tar.gz en versiones modernas de tar?", "Sí, tar detecta automáticamente la compresión gzip y lista el contenido sin problemas", "No, da error de formato", "Solo en CentOS", "Requiere gunzip previo", "GNU tar detecta la compresión de forma inteligente al usar -t.")
                    )
                ),
                Lesson(
                    id = "basic_archive_4",
                    title = "tar -xvf: Desempaquetar y Extraer",
                    description = "Extracción en el directorio actual y en destino con -C",
                    xpReward = 15,
                    questions = listOf(
                        mc("¿Qué bandera de tar indica que se deben extraer (desempaquetar) los archivos del contenedor?", "-x (o --extract)", "-c", "-t", "-u", "La bandera -x (extract) reconstituye los archivos y carpetas en el disco."),
                        cmd("Extrae el contenido de 'backup.tar' en el directorio actual con tar -xvf:", listOf("tar -xvf backup.tar", "tar xvf backup.tar"), "tar -xvf backup.tar", "tar restaura todos los archivos respetando su jerarquía original."),
                        mc("¿Qué bandera de tar permite especificar una carpeta de destino diferente para la extracción?", "-C (C mayúscula)", "-d", "-o", "-dest", "La bandera -C cambia al directorio indicado antes de iniciar la extracción de archivos."),
                        cmd("Extrae los archivos de 'sitio.tar' directamente dentro de la carpeta '/var/www/html':", listOf("tar -xvf sitio.tar -C /var/www/html", "sudo tar -xvf sitio.tar -C /var/www/html"), "tar -xvf sitio.tar -C /var/www/html", "La opción -C evita tener que mover los archivos manualmente después."),
                        fillFlag("Bandera de tar para ordenar la extracción de archivos:", "tar -", listOf("x", "xvf", "xf"), "bandera x de extract", "-x reconstruye los datos en el disco físico."),
                        predictOutput("Si extraes un archivo sin la opción -C, ¿dónde se colocarán los archivos?", "En el directorio actual de trabajo donde estás situado en la terminal", "En /tmp", "En la papelera", "En /root", "La extracción ocurre de forma relativa al \$PWD actual."),
                        mc("¿Cómo extraes un único archivo específico (ej. 'notas.txt') de dentro de un contenedor .tar?", "tar -xvf backup.tar notas.txt", "tar solo extrae todo junto", "extract notas.txt", "tar -x notas.txt", "Añadir el nombre exacto del archivo al final del comando extrae únicamente ese elemento."),
                        matchCommand("Opción de tar para extraer el contenido en el disco", "-x", "-c", "-t", "-f", "-x extrae los archivos empaquetados."),
                        cmd("Extrae 'backup.tar' de forma silenciosa sin imprimir cada línea extraída (omitiendo la v):", listOf("tar -xf backup.tar", "tar xf backup.tar"), "tar -xf backup.tar", "Omitir la 'v' agiliza la descompresión en servidores remotos."),
                        mc("¿Qué ocurre si ya existe un archivo con el mismo nombre en la carpeta donde extraes con tar?", "tar lo sobrescribirá silenciosamente con la versión del paquete", "Pedirá confirmación siempre", "Dará error de permiso", "Se cancela", "Por defecto tar sobrescribe; para proteger archivos locales se usa '--keep-old-files'.")
                    )
                ),
                Lesson(
                    id = "basic_archive_5",
                    title = "tar -czvf y tar -xzvf: Archivos .tar.gz",
                    description = "Creación y descompresión de tarballs con compresión gzip en un paso",
                    xpReward = 15,
                    questions = listOf(
                        mc("¿Qué bandera se agrega a tar para filtrar el archivo a través del algoritmo de compresión gzip en una sola orden?", "-z (o --gzip)", "-g", "-zip", "-c", "La bandera -z comprime con gzip al crear (-czvf) o descomprime al extraer (-xzvf)."),
                        cmd("Empaqueta y comprime con gzip la carpeta 'proyecto' en 'proyecto.tar.gz':", listOf("tar -czvf proyecto.tar.gz proyecto", "tar czvf proyecto.tar.gz proyecto"), "tar -czvf proyecto.tar.gz proyecto", "El famoso 'tar -czvf' crea el paquete comprimido en un solo comando rápido."),
                        mc("¿Qué comando desempaqueta y descomprime simultáneamente un archivo '.tar.gz'?", "tar -xzvf archivo.tar.gz", "tar -czvf archivo.tar.gz", "gunzip tar archivo", "tar -zip archivo", "-x (extraer) con -z (gzip) reconstituye el contenido comprimido de inmediato."),
                        cmd("Descomprime el archivo 'paquete.tar.gz' en la carpeta actual usando tar -xzvf:", listOf("tar -xzvf paquete.tar.gz", "tar xzvf paquete.tar.gz"), "tar -xzvf paquete.tar.gz", "Extracción universal de tarballs en cualquier distribución Linux."),
                        fillFlag("Bandera de compresión gzip en tar:", "tar -c", listOf("z", "zvf"), "bandera z de gzip", "-z activa el filtro gzip."),
                        predictOutput("¿Qué extensión alternativa de 4 letras se utiliza con frecuencia como sinónimo de '.tar.gz'?", ".tgz", ".tarz", ".gzp", ".tzip", ".tgz es la abreviatura estándar de .tar.gz."),
                        mc("¿Qué bandera de tar se utiliza si el archivo fue comprimido con bzip2 (.tar.bz2)?", "-j (o --bzip2)", "-z", "-b", "-J", "La bandera -j invoca bzip2; -J (mayúscula) invoca el potente compresor xz (.tar.xz)."),
                        matchCommand("Crea un tarball empaquetado y comprimido con gzip en un solo paso", "tar -czvf", "tar -xzvf", "tar -cvf", "gzip", "tar -czvf es el estándar de distribución de código fuente."),
                        cmd("Extrae 'archivo.tar.gz' en la carpeta '/opt' en un solo comando:", listOf("tar -xzvf archivo.tar.gz -C /opt", "sudo tar -xzvf archivo.tar.gz -C /opt"), "tar -xzvf archivo.tar.gz -C /opt", "Descompresión y ubicación directa con -C."),
                        mc("¿Por qué GNU tar moderno no requiere obligatoriamente indicar '-z' al extraer con 'tar -xvf archivo.tar.gz'?", "Porque detecta automáticamente los bytes mágicos del encabezado de compresión", "Porque gzip ya no se usa", "Por un alias de Bash", "Porque Windows lo ayuda", "GNU tar inspecciona la cabecera del archivo y aplica gzip, bzip2 o xz automáticamente al extraer.")
                    )
                ),
                Lesson(
                    id = "basic_archive_6",
                    title = "zip y unzip: Compatibilidad Universal",
                    description = "Gestión de archivos zip multiplataforma compatibles con Windows y macOS",
                    xpReward = 15,
                    questions = listOf(
                        mc("¿Qué herramientas estándar se utilizan en Linux para comprimir y descomprimir el formato universal .zip?", "zip y unzip", "tar y gzip", "compress y expand", "winzip", "zip y unzip proporcionan compatibilidad nativa con sistemas Windows y macOS."),
                        cmd("Descomprime el archivo 'documentos.zip' en el directorio actual con unzip:", listOf("unzip documentos.zip"), "unzip documentos.zip", "unzip extrae todos los archivos contenidos informando el progreso."),
                        mc("¿Qué bandera es obligatoria en el comando 'zip' para comprimir una carpeta completa de forma recursiva?", "-r (recursivo)", "-a", "-f", "-c", "A diferencia de tar, zip requiere explícitamente '-r' para incluir las subcarpetas."),
                        cmd("Comprime la carpeta 'reportes' en un archivo llamado 'reportes.zip' de forma recursiva:", listOf("zip -r reportes.zip reportes"), "zip -r reportes.zip reportes", "zip -r comprime el directorio raíz y todos sus archivos descendientes."),
                        fillFlag("Bandera de zip para incluir subdirectorios de forma recursiva:", "zip -", listOf("r"), "bandera r de recursive", "Sin -r, zip solo agregaría la carpeta vacía sin su contenido interno."),
                        predictOutput("¿Qué bandera de unzip permite listar el contenido de un zip sin extraer nada?", "unzip -l", "unzip -t", "unzip -v", "unzip -show", "unzip -l (list) muestra la tabla de archivos y tamaños contenidos."),
                        mc("¿Qué bandera de unzip permite extraer los archivos en una carpeta de destino específica?", "-d /ruta/destino", "-C", "-o", "-p", "La opción -d (directory) dirige la extracción hacia la carpeta indicada."),
                        matchCommand("Descomprime archivos en formato estándar .zip", "unzip", "gunzip", "tar", "unrar", "unzip abre archivos de formato universal."),
                        cmd("Lista el contenido de 'archivos.zip' sin extraer usando unzip -l:", listOf("unzip -l archivos.zip"), "unzip -l archivos.zip", "Inspección rápida previa a la descompresión."),
                        mc("¿Cómo se instalan zip y unzip si no vienen por defecto en un servidor Debian/Ubuntu mínimo?", "sudo apt install zip unzip", "zip install", "get zip", "apt download zip", "Disponibles directamente en los repositorios oficiales de todas las distribuciones.")
                    )
                )
            )
        )
    )
}
