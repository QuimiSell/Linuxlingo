package com.linuxlingo.app.data

import com.linuxlingo.app.data.QuestionBuilders.cmd
import com.linuxlingo.app.data.QuestionBuilders.mc
import com.linuxlingo.app.data.QuestionBuilders.predictOutput
import com.linuxlingo.app.data.QuestionBuilders.matchCommand
import com.linuxlingo.app.data.QuestionBuilders.fillFlag

object CourseLevelAdvanced {
    val level = CourseLevel(
        id = "level_advanced",
        title = "Avanzado",
        subtitle = "Administración y automatización",
        emoji = "🚀",
        units = listOf(
            CourseUnit(
                id = "adv_bash",
                title = "Scripts Bash",
                emoji = "📜",
                description = "Automatiza tareas con scripts",
                lessons = listOf(
                    Lesson(
                        id = "adv_bash_1",
                        title = "Variables",
                        description = "Define y usa variables en Bash",
                        xpReward = 15,
                        questions = listOf(
                            mc(
                                "¿Cómo defines una variable en Bash?",
                                "NOMBRE=valor (sin espacios alrededor del =)",
                                "var NOMBRE = valor",
                                "set NOMBRE = valor",
                                "let NOMBRE = valor",
                                "En Bash: NOMBRE=valor. Para usarla: echo \$NOMBRE o echo \${NOMBRE}."
                            ),
                            mc(
                                "¿Qué hace echo \$HOME?",
                                "Muestra el directorio home del usuario",
                                "Crea el directorio home",
                                "Elimina el directorio home",
                                "Cambia al directorio home",
                                "\$HOME es una variable de entorno con la ruta del directorio personal."
                            ),
                            mc(
                                "¿Qué línea debe ir al inicio de un script Bash ejecutable?",
                                "#!/bin/bash",
                                "#!/bin/sh solamente siempre",
                                "//bin/bash",
                                "import bash",
                                "El shebang #!/bin/bash indica qué intérprete usar al ejecutar el script."
                            ),
                            cmd(
                                "Escribe el comando para asignar 'Linux' a la variable DISTRO y mostrarla:",
                                listOf("DISTRO=Linux; echo \$DISTRO", "DISTRO=Linux && echo \$DISTRO"),
                                "asignación + echo con \$",
                                "DISTRO=Linux asigna; echo \$DISTRO imprime el valor."
                            ),
                            cmd(
                                "Escribe el comando para mostrar todas las variables de entorno:",
                                listOf("env", "printenv"),
                                "env o printenv",
                                "env y printenv listan las variables de entorno del sistema."
                            ),
                            mc(
                                "¿Cómo evitas que el valor de una variable se evalúe dentro de una cadena?",
                                "Usando comillas simples (' ')",
                                "Usando comillas dobles (\" \")",
                                "Usando backticks (` `)",
                                "No es posible evitar la evaluación",
                                "Las comillas simples tratan cada carácter de forma literal. Las dobles evalúan variables."
                            ),
                            mc(
                                "¿Qué variable especial contiene el número de argumentos pasados a un script?",
                                "\$#",
                                "\$@",
                                "\$*",
                                "\$?",
                                "\$# contiene el número total de parámetros posicionales."
                            ),
                            cmd(
                                "Escribe el comando para hacer de un script llamado 'script.sh' un archivo ejecutable:",
                                listOf("chmod +x script.sh"),
                                "Usa chmod",
                                "El permiso de ejecución (+x) es necesario para correr el script directamente."
                            ),
                            mc(
                                "¿Qué comando se usa para leer la entrada del usuario en una variable?",
                                "read",
                                "input",
                                "get",
                                "fetch",
                                "El comando 'read' lee una línea de la entrada estándar y la asigna a una variable."
                            ),
                            cmd(
                                "Declara una variable inmutable (readonly) llamada 'CONST' con el valor '10':",
                                listOf("readonly CONST=10", "declare -r CONST=10"),
                                "Usa readonly",
                                "readonly hace que el valor de la variable no pueda cambiar posteriormente."
                            ),
                            mc(
                                "¿Qué diferencia hay entre \$* y \$@?",
                                "\$@ trata los parámetros como palabras separadas, \$* como una sola palabra",
                                "No hay diferencia",
                                "\$* es un array, \$@ es una cadena",
                                "\$* incluye el nombre del script, \$@ no",
                                "\$@ mantiene las separaciones entre parámetros intactas, útil en bucles."
                            ),
                            mc(
                                "¿Cómo evalúas una expresión aritmética en Bash?",
                                "\$(( expresión ))",
                                "\$( expresión )",
                                "\${ expresión }",
                                "\$[ expresión ]",
                                "La sintaxis \$(( )) se usa para operaciones matemáticas en Bash."
                            ),
                            cmd(
                                "Escribe el comando para eliminar una variable llamada 'TEMP':",
                                listOf("unset TEMP"),
                                "Usa unset",
                                "unset remueve la variable de la memoria."
                            ),
                            mc(
                                "¿Qué hace el comando 'export' en Bash?",
                                "Hace que una variable esté disponible para los procesos hijos",
                                "Guarda la variable en un archivo",
                                "Importa variables desde un archivo",
                                "Cambia el valor de la variable permanentemente",
                                "export permite que los scripts o comandos ejecutados hereden la variable."
                            ),
                            cmd(
                                "Ejecuta un script ubicado en el directorio actual llamado 'deploy.sh':",
                                listOf("./deploy.sh", "bash deploy.sh"),
                                "Usa la ruta relativa ./",
                                "Debes especificar la ruta ./ para ejecutar scripts locales por seguridad."
                            )
                        )
                    ),
                    Lesson(
                        id = "adv_bash_2",
                        title = "if y for",
                        description = "Control de flujo en scripts",
                        xpReward = 20,
                        questions = listOf(
                            mc(
                                "¿Cuál es la sintaxis correcta de if en Bash?",
                                "if [ condición ]; then ... fi",
                                "if (condición) { }",
                                "if condición then end",
                                "if: condición: fi",
                                "Bash usa corchetes [ ] para pruebas y requiere then y fi."
                            ),
                            mc(
                                "¿Qué hace un bucle for en Bash?",
                                "Itera sobre una lista de valores",
                                "Solo cuenta del 1 al 10",
                                "Ejecuta un comando una vez",
                                "Crea variables automáticamente",
                                "Ejemplo: for i in 1 2 3; do echo \$i; done"
                            ),
                            mc(
                                "¿Qué operador prueba si un archivo existe en Bash?",
                                "-f",
                                "-e solamente para directorios",
                                "-x para existencia",
                                "-r para directorios",
                                "-f prueba archivo regular. -d directorio. -e existe cualquier tipo."
                            ),
                            cmd(
                                "Escribe un one-liner que imprime 'existe' si el archivo 'config.conf' existe:",
                                listOf(
                                    "[ -f config.conf ] && echo existe",
                                    "test -f config.conf && echo existe"
                                ),
                                "test -f o [ -f ] + && echo",
                                "[ -f archivo ] devuelve verdadero si el archivo existe."
                            ),
                            cmd(
                                "Escribe un bucle for que imprime los números 1, 2 y 3:",
                                listOf(
                                    "for i in 1 2 3; do echo \$i; done",
                                    "for i in {1..3}; do echo \$i; done"
                                ),
                                "for ... in ... do ... done",
                                "for itera sobre la lista; do ejecuta; done cierra el bucle."
                            ),
                            mc(
                                "¿Qué estructura se usa para pruebas múltiples en un 'if'?",
                                "elif",
                                "else if",
                                "elseif",
                                "elsif",
                                "En Bash se usa 'elif' para evaluar múltiples condiciones secuencialmente."
                            ),
                            mc(
                                "¿Qué operador lógico significa 'AND' dentro de [ ] en Bash?",
                                "-a",
                                "&&",
                                "AND",
                                "&",
                                "Dentro de corchetes simples [ ] se usa -a, o se puede usar && con corchetes dobles [[ ]]."
                            ),
                            cmd(
                                "Escribe el comando para comprobar si el directorio 'backup' existe y, si no, crearlo:",
                                listOf("[ ! -d backup ] && mkdir backup", "if [ ! -d backup ]; then mkdir backup; fi"),
                                "Usa ! -d y &&",
                                "El operador ! niega la condición."
                            ),
                            mc(
                                "¿Cómo se compara si dos cadenas son iguales en Bash?",
                                "[ \"\$A\" = \"\$B\" ]",
                                "[ \"\$A\" == \"\$B\" ]",
                                "[ \"\$A\" -eq \"\$B\" ]",
                                "Ambas a y b son correctas",
                                "Tanto = como == son válidos para comparar strings en Bash."
                            ),
                            mc(
                                "¿Qué hace el bucle 'while'?",
                                "Se ejecuta mientras la condición sea verdadera",
                                "Itera un número fijo de veces",
                                "Se ejecuta hasta que la condición sea verdadera",
                                "Evalúa variables de entorno",
                                "El 'while' corre comandos siempre que el test inicial retorne éxito."
                            ),
                            cmd(
                                "Escribe un bucle while infinito básico (que solo imprima 1 continuamente):",
                                listOf("while true; do echo 1; done", "while :; do echo 1; done"),
                                "while true",
                                "'true' siempre devuelve 0, creando un bucle infinito."
                            ),
                            mc(
                                "¿Qué operador compara numéricamente si A es mayor que B en Bash?",
                                "-gt",
                                ">",
                                "-ge",
                                ">>",
                                "-gt (greater than) compara enteros. '>' se usa para strings."
                            ),
                            cmd(
                                "Usa un condicional para verificar si la variable NUM es igual a 5 usando test numérico:",
                                listOf("[ \"\$NUM\" -eq 5 ]", "test \"\$NUM\" -eq 5"),
                                "Usa -eq",
                                "Para números, se usa -eq (equal)."
                            ),
                            mc(
                                "¿Qué hace el comando 'break' en un bucle?",
                                "Sale del bucle por completo",
                                "Salta a la siguiente iteración",
                                "Pausa el script",
                                "Sale del script",
                                "'break' interrumpe la ejecución de un for, while o until."
                            ),
                            cmd(
                                "Itera sobre todos los archivos .txt en el directorio actual con un for y muéstralos:",
                                listOf("for f in *.txt; do echo \"\$f\"; done"),
                                "for f in *.txt",
                                "La expansión glob *.txt crea la lista de archivos para el bucle."
                            )
                        )
                    ),
                    Lesson(
                        id = "adv_bash_3",
                        title = "Funciones",
                        description = "Organiza scripts con funciones reutilizables",
                        xpReward = 20,
                        questions = listOf(
                            mc(
                                "¿Cómo defines una función en Bash?",
                                "nombre() { comandos; }",
                                "function = nombre()",
                                "def nombre():",
                                "fn nombre {}",
                                "Sintaxis: saludar() { echo Hola; }"
                            ),
                            mc(
                                "¿Cómo pasas argumentos a una función Bash?",
                                "Con \$1, \$2, etc. dentro de la función",
                                "Con paréntesis al llamarla",
                                "Con la palabra args",
                                "No se pueden pasar argumentos",
                                "Dentro de la función, \$1 es el primer argumento, \$2 el segundo, etc."
                            ),
                            mc(
                                "¿Qué hace return en una función Bash?",
                                "Devuelve un código de salida (0-255)",
                                "Devuelve una cadena de texto",
                                "Termina el script completo siempre",
                                "Imprime un valor",
                                "return establece el exit code. Para devolver texto, usa echo."
                            ),
                            cmd(
                                "Escribe una función 'saludar' que hace echo 'Hola' y llámala:",
                                listOf(
                                    "saludar() { echo Hola; }; saludar",
                                    "function saludar { echo Hola; }; saludar"
                                ),
                                "definición + llamada en la misma línea",
                                "Define la función y ejecútala con su nombre."
                            ),
                            cmd(
                                "Escribe el comando para ver el código de salida del último comando:",
                                listOf("echo \$?"),
                                "echo + \$?",
                                "\$? contiene el exit code del último comando (0 = éxito)."
                            ),
                            mc(
                                "¿Cómo evitas que una variable dentro de una función sobrescriba una global?",
                                "Usando la palabra clave 'local'",
                                "Usando 'private'",
                                "Definiéndola con mayúsculas",
                                "Usando 'var'",
                                "'local VAR=valor' limita el alcance de la variable a la función."
                            ),
                            cmd(
                                "Define una variable local 'x' con valor 10 dentro de una función:",
                                listOf("local x=10"),
                                "Usa local",
                                "La palabra clave local se usa para aislar variables."
                            ),
                            mc(
                                "¿Qué devuelve por defecto una función si no se usa 'return'?",
                                "El estado de salida del último comando ejecutado dentro",
                                "0 siempre",
                                "1 siempre",
                                "Ningún valor",
                                "Si no hay return explícito, el exit code es del último comando."
                            ),
                            mc(
                                "¿Cómo puedes capturar el texto que imprime una función?",
                                "RESULTADO=\$(nombre_funcion)",
                                "RESULTADO=nombre_funcion()",
                                "RESULTADO=\$nombre_funcion",
                                "RESULTADO={nombre_funcion}",
                                "Se usa sustitución de comandos para capturar el stdout de una función."
                            ),
                            cmd(
                                "Llama a la función 'procesar' pasando 'archivo.txt' como argumento:",
                                listOf("procesar archivo.txt"),
                                "Solo escribe el nombre y los argumentos",
                                "Los parámetros posicionales se pasan con espacios."
                            ),
                            mc(
                                "¿Se pueden exportar funciones para que estén disponibles en subshells?",
                                "Sí, usando 'export -f nombre_funcion'",
                                "No, solo las variables",
                                "Sí, usando 'export nombre_funcion'",
                                "Sí, pero se debe usar un archivo externo",
                                "'export -f' exporta funciones a scripts hijos."
                            ),
                            cmd(
                                "Exporta la función 'saludar' para procesos hijos:",
                                listOf("export -f saludar"),
                                "export -f",
                                "El flag -f es necesario porque se trata de una función."
                            ),
                            mc(
                                "¿Qué significa la variable especial \$0 en el contexto de una función?",
                                "El nombre del script en ejecución",
                                "El nombre de la función",
                                "El primer argumento",
                                "El estado de salida",
                                "Curiosamente, \$0 siempre representa el nombre del script, incluso dentro de una función (a menos que se cambie)."
                            ),
                            mc(
                                "¿Cuál es el valor máximo que puede devolver 'return' en Bash?",
                                "255",
                                "100",
                                "65535",
                                "Sin límite",
                                "El estado de salida está limitado a un rango de 0 a 255."
                            ),
                            cmd(
                                "Haz que la función actual finalice con estado de error (código 1):",
                                listOf("return 1"),
                                "Usa return",
                                "El código 1 generalmente indica un error genérico."
                            )
                        )
                    )
                )
            ),
            CourseUnit(
                id = "adv_systemd",
                title = "systemd",
                emoji = "⚡",
                description = "Gestiona servicios del sistema",
                lessons = listOf(
                    Lesson(
                        id = "adv_systemd_1",
                        title = "systemctl",
                        description = "Inicia, detiene y habilita servicios",
                        xpReward = 15,
                        questions = listOf(
                            mc(
                                "¿Qué hace systemctl?",
                                "Controla servicios y unidades de systemd",
                                "Edita archivos de configuración",
                                "Gestiona usuarios",
                                "Comprime logs",
                                "systemctl es la herramienta principal para administrar servicios en systemd."
                            ),
                            mc(
                                "¿Cómo inicias el servicio nginx?",
                                "sudo systemctl start nginx",
                                "sudo service start nginx",
                                "nginx --start",
                                "systemctl run nginx",
                                "systemctl start inicia el servicio. stop lo detiene. restart reinicia."
                            ),
                            mc(
                                "¿Qué hace systemctl enable?",
                                "Configura el servicio para iniciar al arrancar",
                                "Inicia el servicio ahora",
                                "Muestra el estado del servicio",
                                "Elimina el servicio",
                                "enable crea enlaces para arranque automático. disable lo quita."
                            ),
                            cmd(
                                "Escribe el comando para ver el estado del servicio ssh:",
                                listOf("systemctl status ssh", "systemctl status sshd", "sudo systemctl status ssh"),
                                "systemctl status + nombre del servicio",
                                "systemctl status muestra si está activo, logs recientes y PID."
                            ),
                            cmd(
                                "Escribe el comando para reiniciar el servicio nginx:",
                                listOf("sudo systemctl restart nginx", "systemctl restart nginx"),
                                "systemctl restart + servicio",
                                "restart detiene y vuelve a iniciar el servicio."
                            ),
mc(
                                "¿Qué hace el comando 'systemctl is-active nginx'?",
                                "Comprueba si el servicio nginx se está ejecutando actualmente",
                                "Comprueba si el servicio está configurado para iniciar al boot",
                                "Inicia el servicio nginx",
                                "Reinicia el demonio systemd",
                                "is-active devuelve 'active' si el proceso está corriendo, o 'inactive' en caso contrario."
                            ),
                            mc(
                                "¿Qué hace el comando 'systemctl disable nginx'?",
                                "Evita que nginx se inicie automáticamente al arrancar el sistema",
                                "Detiene el servicio nginx de inmediato sin cambiar el arranque",
                                "Desinstala el paquete de nginx",
                                "Bloquea los archivos de configuración de nginx",
                                "disable elimina los enlaces simbólicos en /etc/systemd/system/ para evitar el autoarranque."
                            ),
                            mc(
                                "¿Cómo se recarga la configuración de un servicio sin detenerlo (si lo soporta)?",
                                "systemctl reload",
                                "systemctl restart",
                                "systemctl refresh",
                                "systemctl force-reload",
                                "reload envía una señal al proceso para releer su configuración manteniendo la ejecución."
                            ),
                            mc(
                                "¿Qué comando indica a systemd que busque nuevos archivos .service o cambios en ellos?",
                                "systemctl daemon-reload",
                                "systemctl reload-all",
                                "systemctl update",
                                "systemctl restart systemd",
                                "daemon-reload reconstruye el árbol de dependencias y relee todas las unidades de systemd."
                            ),
                            mc(
                                "¿Qué comando muestra todas las unidades de servicios activas en el sistema?",
                                "systemctl list-units --type=service",
                                "systemctl list-services",
                                "systemctl show-all",
                                "service --status-all",
                                "list-units filtra las unidades cargadas y activas. Especificar --type=service limita a servicios."
                            ),
                            cmd(
                                "Escribe el comando para detener el servicio apache2 usando systemctl:",
                                listOf("sudo systemctl stop apache2", "systemctl stop apache2"),
                                "systemctl stop + servicio",
                                "stop detiene de inmediato el proceso del servicio."
                            ),
                            cmd(
                                "Escribe el comando para comprobar si el servicio 'docker' está configurado para iniciar al boot:",
                                listOf("systemctl is-enabled docker"),
                                "systemctl is-enabled + servicio",
                                "is-enabled devuelve 'enabled' o 'disabled'."
                            ),
                            fillFlag(
                                "Completa el comando para forzar la recarga de los demonios de systemd: systemctl ",
                                "daemon-reload",
                                listOf("daemon-reload"),
                                "daemon-reload",
                                "daemon-reload es indispensable si creas o editas archivos .service."
                            ),
                            predictOutput(
                                "¿Qué imprime este comando si nginx está apagado y deshabilitado?",
                                "systemctl is-active nginx",
                                "inactive",
                                "active",
                                "disabled",
                                "unknown",
                                "is-active responde estrictamente sobre el estado de ejecución, devolviendo inactive."
                            ),
                            matchCommand(
                                "¿Qué comando inicia un servicio en systemd?",
                                "systemctl start",
                                "systemctl enable",
                                "systemctl status",
                                "systemctl load",
                                "start inicia de inmediato un servicio que no está corriendo."
                            )
                        )
                    ),
                    Lesson(
                        id = "adv_systemd_2",
                        title = "journalctl",
                        description = "Consulta logs del sistema con journald",
                        xpReward = 15,
                        questions = listOf(
                            mc(
                                "¿Qué hace journalctl?",
                                "Muestra logs del sistema gestionados por systemd-journald",
                                "Edita archivos de configuración",
                                "Lista procesos activos",
                                "Configura el firewall",
                                "journalctl es el visor de logs centralizado de systemd."
                            ),
                            mc(
                                "¿Cómo ves logs de un servicio específico con journalctl?",
                                "journalctl -u nombre-servicio",
                                "journalctl -s nombre-servicio",
                                "journalctl --service nombre",
                                "journalctl -f nombre",
                                "journalctl -u nginx muestra logs del servicio nginx."
                            ),
                            mc(
                                "¿Qué hace journalctl -f?",
                                "Sigue los logs en tiempo real (como tail -f)",
                                "Filtra por fecha",
                                "Borra logs antiguos",
                                "Exporta logs a archivo",
                                "journalctl -f muestra nuevas entradas conforme se generan."
                            ),
                            cmd(
                                "Escribe el comando para ver los últimos logs del servicio nginx:",
                                listOf("journalctl -u nginx", "sudo journalctl -u nginx"),
                                "journalctl -u + servicio",
                                "journalctl -u filtra logs por unidad de systemd."
                            ),
                            cmd(
                                "Escribe el comando para seguir los logs del sistema en tiempo real:",
                                listOf("journalctl -f", "sudo journalctl -f"),
                                "journalctl -f",
                                "journalctl -f sigue mostrando nuevas entradas de log."
                            ),
mc(
                                "¿Qué opción de journalctl muestra solo los logs generados desde el último arranque?",
                                "-b",
                                "-f",
                                "-u",
                                "-r",
                                "-b (boot) limita la visualización de logs a la sesión actual desde el encendido."
                            ),
                            mc(
                                "¿Cómo filtras los logs en journalctl para ver solo los de un servicio específico?",
                                "journalctl -u servicio.service",
                                "journalctl -s servicio.service",
                                "journalctl --service=servicio",
                                "journalctl -l servicio",
                                "-u (unit) filtra las entradas generadas por una unidad específica de systemd."
                            ),
                            mc(
                                "¿Qué hace la opción -p err en journalctl?",
                                "Filtra logs mostrando solo errores y niveles más graves (críticos, alertas)",
                                "Muestra logs de procesos con PID err",
                                "Genera un log de prueba",
                                "Borra el historial de logs del sistema",
                                "-p (priority) filtra logs por su nivel de severidad (de 0 a 7, err es nivel 3)."
                            ),
                            mc(
                                "¿Qué hace journalctl -xe?",
                                "Muestra las últimas páginas de logs e incluye explicaciones del catálogo de errores",
                                "Exporta los logs a un archivo cifrado",
                                "Elimina los logs más antiguos",
                                "Muestra logs en formato XML",
                                "-x añade información explicativa detallada y -e salta directo al final del log."
                            ),
                            mc(
                                "¿Dónde almacena journalctl sus logs si la configuración es persistente?",
                                "/var/log/journal",
                                "/run/log/journal",
                                "/etc/systemd/journal",
                                "/var/log/syslog",
                                "Si es persistente se guarda en /var/log/journal. Si es volátil, va a /run/log/journal."
                            ),
                            cmd(
                                "Escribe el comando para ver los logs del servicio sshd de hoy:",
                                listOf("journalctl -u sshd --since today", "sudo journalctl -u sshd --since today"),
                                "journalctl -u sshd --since today",
                                "--since permite acotar fechas, incluyendo términos como 'today' o 'yesterday'."
                            ),
                            cmd(
                                "Escribe el comando journalctl para mostrar solo los últimos 50 registros de log:",
                                listOf("journalctl -n 50", "sudo journalctl -n 50"),
                                "journalctl -n + número",
                                "-n (lines) limita las líneas mostradas de la misma forma que tail -n."
                            ),
                            fillFlag(
                                "Completa el comando para ver logs de prioridad crítica (crit): journalctl -p ",
                                "crit",
                                listOf("crit", "2"),
                                "crit o 2",
                                "-p crit o -p 2 filtra logs de nivel crítico (Critical)."
                            ),
                            predictOutput(
                                "¿Qué hace la opción -f en journalctl?",
                                "Sigue los logs mostrando nuevas líneas en tiempo real",
                                "Fuerza la eliminación de logs",
                                "Filtra logs de red",
                                "Formatea la salida en JSON",
                                "-f (follow) funciona de forma idéntica a tail -f para monitorear en vivo."
                            ),
                            matchCommand(
                                "¿Qué comando gestiona los logs centralizados de systemd?",
                                "journalctl",
                                "dmesg",
                                "syslog",
                                "logrotate",
                                "journalctl consulta el registro de logs binarios gestionado por systemd-journald."
                            )
                        )
                    ),
                    Lesson(
                        id = "adv_systemd_3",
                        title = "Servicios personalizados",
                        description = "Crea y administra unidades systemd",
                        xpReward = 20,
                        questions = listOf(
                            mc(
                                "¿Dónde se colocan unidades de servicio personalizadas del sistema?",
                                "/etc/systemd/system/",
                                "/usr/bin/",
                                "/home/",
                                "/var/log/",
                                "/etc/systemd/system/ es para unidades locales del administrador."
                            ),
                            mc(
                                "¿Qué comando recarga la configuración de systemd tras crear un servicio?",
                                "sudo systemctl daemon-reload",
                                "sudo systemctl reload",
                                "sudo systemctl refresh",
                                "sudo systemctl update",
                                "daemon-reload recarga unidades sin reiniciar servicios activos."
                            ),
                            mc(
                                "¿Qué sección de un archivo .service define el comando a ejecutar?",
                                "[Service]",
                                "[Unit]",
                                "[Install]",
                                "[Exec]",
                                "[Service] contiene ExecStart, ExecStop y otras directivas de ejecución."
                            ),
                            cmd(
                                "Escribe el comando para recargar la configuración de systemd:",
                                listOf("sudo systemctl daemon-reload", "systemctl daemon-reload"),
                                "systemctl daemon-reload",
                                "Necesario después de crear o modificar archivos .service."
                            ),
                            cmd(
                                "Escribe el comando para habilitar un servicio 'miapp' al arranque:",
                                listOf("sudo systemctl enable miapp", "systemctl enable miapp"),
                                "systemctl enable + servicio",
                                "enable configura el servicio para iniciarse automáticamente al boot."
                            ),
mc(
                                "¿En qué directorio se colocan los archivos .service creados por el administrador?",
                                "/etc/systemd/system/",
                                "/lib/systemd/system/",
                                "/usr/lib/systemd/system/",
                                "/var/systemd/system/",
                                "Los archivos de servicios personalizados van en /etc, mientras que los de paquetes van en /lib o /usr/lib."
                            ),
                            mc(
                                "¿Qué sección de un archivo .service define dependencias de arranque como After=network.target?",
                                "[Unit]",
                                "[Service]",
                                "[Install]",
                                "[Dependency]",
                                "La sección [Unit] contiene metadatos y define el orden de arranque y dependencias del servicio."
                            ),
                            mc(
                                "¿Qué directiva en [Install] indica bajo qué target se debe habilitar el servicio (ej. multi-user.target)?",
                                "WantedBy",
                                "RequiredBy",
                                "Alias",
                                "After",
                                "WantedBy define a qué target se enlaza el servicio al habilitarlo (usualmente multi-user.target)."
                            ),
                            mc(
                                "¿Qué directiva en la sección [Service] define el comando que inicia la aplicación principal?",
                                "ExecStart",
                                "ExecStartPre",
                                "ExecStop",
                                "Restart",
                                "ExecStart es la directiva fundamental que indica la ruta absoluta del ejecutable y sus argumentos."
                            ),
                            mc(
                                "¿Qué valor de 'Restart' en [Service] hace que systemd reinicie el servicio solo si este falla (código de salida no cero o señal)?",
                                "on-failure",
                                "always",
                                "on-abnormal",
                                "no",
                                "on-failure asegura la resiliencia del servicio ante fallos inesperados sin reiniciarlo si se detiene limpiamente."
                            ),
                            cmd(
                                "Escribe la directiva que define el usuario bajo el cual se ejecuta el servicio (sección [Service]):",
                                listOf("User"),
                                "User",
                                "User=nombre_usuario define los privilegios del proceso del servicio."
                            ),
                            cmd(
                                "Escribe el comando completo para recargar systemd y aplicar un nuevo archivo de servicio personalizado:",
                                listOf("sudo systemctl daemon-reload", "systemctl daemon-reload"),
                                "systemctl daemon-reload",
                                "daemon-reload fuerza a systemd a escanear de nuevo los directorios de configuración."
                            ),
                            fillFlag(
                                "Completa el nombre de la sección donde se configura el tipo de servicio (Type=simple): [",
                                "Service]",
                                listOf("Service"),
                                "Service",
                                "La sección [Service] contiene la configuración de ejecución del proceso."
                            ),
                            predictOutput(
                                "¿Qué sucede si no usas rutas absolutas en ExecStart dentro de un servicio?",
                                "Systemd fallará al cargar el servicio indicando que la ruta no es absoluta",
                                "Systemd buscará el comando en el PATH del usuario actual",
                                "El servicio se ejecuta en segundo plano silenciosamente",
                                "Se ejecuta bajo la carpeta /tmp",
                                "Systemd requiere estrictamente rutas absolutas para todos los ejecutables en sus directivas."
                            ),
                            matchCommand(
                                "¿Qué sección contiene metadatos y descripciones de la unidad?",
                                "[Unit]",
                                "[Service]",
                                "[Install]",
                                "[Config]",
                                "La sección [Unit] describe la unidad y establece su ordenamiento."
                            )
                        )
                    )
                )
            ),
            CourseUnit(
                id = "adv_security",
                title = "Seguridad",
                emoji = "🔒",
                description = "Protege tu sistema Linux",
                lessons = listOf(
                    Lesson(
                        id = "adv_security_1",
                        title = "ufw e iptables",
                        description = "Configura el firewall",
                        xpReward = 15,
                        questions = listOf(
                            mc(
                                "¿Qué es ufw?",
                                "Un frontend sencillo para gestionar iptables",
                                "Un antivirus",
                                "Un editor de texto",
                                "Un gestor de usuarios",
                                "ufw (Uncomplicated Firewall) simplifica la configuración del firewall."
                            ),
                            mc(
                                "¿Cómo permites el puerto 80 con ufw?",
                                "sudo ufw allow 80",
                                "sudo ufw open 80",
                                "sudo ufw port 80",
                                "sudo ufw enable 80",
                                "ufw allow 80/tcp permite tráfico HTTP entrante."
                            ),
                            mc(
                                "¿Qué hace iptables?",
                                "Filtra y modifica paquetes de red (firewall a bajo nivel)",
                                "Gestiona usuarios",
                                "Comprime archivos",
                                "Edita logs",
                                "iptables es el framework de firewall del kernel Linux."
                            ),
                            cmd(
                                "Escribe el comando para activar ufw:",
                                listOf("sudo ufw enable"),
                                "ufw enable con sudo",
                                "ufw enable activa el firewall. Verifica reglas con ufw status."
                            ),
                            cmd(
                                "Escribe el comando para ver el estado y reglas de ufw:",
                                listOf("sudo ufw status", "ufw status verbose", "sudo ufw status verbose"),
                                "ufw status",
                                "ufw status muestra si está activo y las reglas configuradas."
                            ),
mc(
                                "¿Qué hace el comando 'ufw default deny incoming'?",
                                "Bloquea todas las conexiones entrantes por defecto",
                                "Permite todas las conexiones entrantes",
                                "Apaga el firewall ufw",
                                "Cierra las conexiones salientes",
                                "Establece la política por defecto de rechazar cualquier intento de conexión entrante no autorizada."
                            ),
                            mc(
                                "¿Cómo habilitas el firewall ufw para que empiece a filtrar tráfico?",
                                "sudo ufw enable",
                                "sudo ufw start",
                                "sudo ufw default allow",
                                "sudo systemctl start iptables",
                                "ufw enable activa el firewall y lo configura para iniciar en cada arranque del sistema."
                            ),
                            mc(
                                "¿Qué comando permite tráfico en el puerto 22 (SSH) a través de ufw?",
                                "sudo ufw allow 22/tcp",
                                "sudo ufw open 22",
                                "sudo ufw port 22 TCP",
                                "sudo ufw allow SSH",
                                "allow 22/tcp abre explícitamente el puerto 22 para el protocolo TCP."
                            ),
                            mc(
                                "¿Qué tabla de iptables se usa por defecto para filtrar paquetes?",
                                "filter",
                                "nat",
                                "mangle",
                                "raw",
                                "La tabla 'filter' es la tabla predeterminada y contiene las cadenas INPUT, FORWARD y OUTPUT."
                            ),
                            mc(
                                "¿Qué comando lista las reglas de iptables con números de línea?",
                                "sudo iptables -L --line-numbers",
                                "sudo iptables -S",
                                "sudo iptables -list rules",
                                "sudo iptables -show",
                                "--line-numbers añade índices a las reglas, facilitando eliminarlas por número."
                            ),
                            cmd(
                                "Escribe el comando de ufw para denegar tráfico entrante al puerto 80:",
                                listOf("sudo ufw deny 80", "ufw deny 80"),
                                "ufw deny 80",
                                "deny bloquea el tráfico hacia el puerto especificado."
                            ),
                            cmd(
                                "Escribe el comando iptables para listar todas las reglas activas en formato de comandos (opción -S):",
                                listOf("sudo iptables -S", "iptables -S"),
                                "iptables -S",
                                "La opción -S lista las reglas de forma que pueden copiarse y pegarse como comandos."
                            ),
                            fillFlag(
                                "Completa el comando de ufw para eliminar la regla que permitía el puerto 80: ufw ",
                                "delete allow 80",
                                listOf("delete allow 80"),
                                "delete allow 80",
                                "Se antepone 'delete' a la regla exacta que se desea eliminar."
                            ),
                            predictOutput(
                                "¿Qué hace 'sudo ufw status' si ufw no ha sido activado?",
                                "Status: inactive",
                                "Status: active",
                                "ufw: command not found",
                                "Muestra las reglas bloqueadas",
                                "Si el firewall está desactivado, el comando reportará estrictamente que está inactivo."
                            ),
                            matchCommand(
                                "¿Qué herramienta de alto nivel simplifica el uso de iptables?",
                                "ufw",
                                "nftables",
                                "fail2ban",
                                "firewalld",
                                "ufw (Uncomplicated Firewall) es la interfaz amigable para gestionar iptables en Ubuntu/Debian."
                            )
                        )
                    ),
                    Lesson(
                        id = "adv_security_2",
                        title = "fail2ban",
                        description = "Protege contra ataques de fuerza bruta",
                        xpReward = 15,
                        questions = listOf(
                            mc(
                                "¿Qué hace fail2ban?",
                                "Banea IPs tras intentos fallidos repetidos de login",
                                "Comprime logs antiguos",
                                "Gestiona certificados SSL",
                                "Actualiza paquetes automáticamente",
                                "fail2ban analiza logs y bloquea IPs sospechosas con iptables."
                            ),
                            mc(
                                "¿Qué servicio protege fail2ban comúnmente por defecto?",
                                "SSH",
                                "HTTP solamente",
                                "FTP únicamente",
                                "DNS",
                                "fail2ban suele proteger sshd contra ataques de fuerza bruta."
                            ),
                            mc(
                                "¿Dónde se configuran las reglas de fail2ban?",
                                "/etc/fail2ban/",
                                "/etc/ssh/",
                                "/var/www/",
                                "/usr/bin/",
                                "La configuración está en /etc/fail2ban/jail.conf y jail.local."
                            ),
                            cmd(
                                "Escribe el comando para ver el estado de fail2ban:",
                                listOf("sudo fail2ban-client status", "fail2ban-client status"),
                                "fail2ban-client status",
                                "Muestra jails activos y estadísticas de baneos."
                            ),
                            cmd(
                                "Escribe el comando para ver IPs baneadas en la jail sshd:",
                                listOf(
                                    "sudo fail2ban-client status sshd",
                                    "fail2ban-client status sshd"
                                ),
                                "fail2ban-client status + nombre de jail",
                                "status sshd muestra IPs actualmente baneadas por esa jail."
                            ),
mc(
                                "¿Qué archivo se debe crear para configurar las cárceles (jails) personalizadas de fail2ban?",
                                "/etc/fail2ban/jail.local",
                                "/etc/fail2ban/jail.conf",
                                "/etc/fail2ban/fail2ban.conf",
                                "/var/lib/fail2ban/config",
                                "Se debe usar jail.local para sobrescribir los valores de jail.conf y evitar que se pierdan en actualizaciones."
                            ),
                            mc(
                                "¿Qué parámetro define cuántos intentos fallidos se permiten antes de banear una IP en fail2ban?",
                                "maxretry",
                                "bantime",
                                "findtime",
                                "attempts",
                                "maxretry especifica el número máximo de fallos permitidos dentro del tiempo de monitoreo."
                            ),
                            mc(
                                "¿Qué parámetro define la duración del bloqueo de una IP en fail2ban?",
                                "bantime",
                                "findtime",
                                "maxretry",
                                "duration",
                                "bantime especifica el tiempo en segundos (o formato de tiempo ej. 1d) que dura el baneo."
                            ),
                            mc(
                                "¿Qué parámetro define la ventana de tiempo en la cual se cuentan los intentos fallidos?",
                                "findtime",
                                "maxretry",
                                "bantime",
                                "window",
                                "findtime establece el periodo en el que si se alcanza maxretry intentos, la IP es baneada."
                            ),
                            mc(
                                "¿Qué comando desbanea una IP específica en la cárcel sshd?",
                                "sudo fail2ban-client set sshd unbanip IP_ADDRESS",
                                "sudo fail2ban-client remove sshd IP_ADDRESS",
                                "sudo fail2ban unban IP_ADDRESS",
                                "sudo iptables -D fail2ban-sshd IP_ADDRESS",
                                "El cliente fail2ban-client permite gestionar baneos de forma segura y directa."
                            ),
                            cmd(
                                "Escribe el comando para comprobar el estado general del servidor fail2ban:",
                                listOf("sudo fail2ban-client status", "fail2ban-client status"),
                                "fail2ban-client status",
                                "Muestra las cárceles activas actualmente."
                            ),
                            cmd(
                                "Escribe el comando para desbanear la IP '192.168.1.100' de la cárcel 'sshd':",
                                listOf(
                                    "sudo fail2ban-client set sshd unbanip 192.168.1.100",
                                    "fail2ban-client set sshd unbanip 192.168.1.100"
                                ),
                                "fail2ban-client set sshd unbanip 192.168.1.100",
                                "Utiliza unbanip indicando la cárcel y la dirección IP."
                            ),
                            fillFlag(
                                "Completa la directiva en jail.local para activar una cárcel específica: enabled = ",
                                "true",
                                listOf("true"),
                                "true",
                                "enabled = true activa la cárcel para que monitoree los logs correspondientes."
                            ),
                            predictOutput(
                                "¿Qué hace fail2ban por debajo cuando banea una IP?",
                                "Añade dinámicamente reglas al firewall (iptables/ufw) para bloquear el tráfico de esa IP",
                                "Apaga la interfaz de red del servidor",
                                "Modifica el archivo /etc/hosts.deny",
                                "Cierra las sesiones SSH activas del administrador",
                                "fail2ban automatiza la inserción de reglas de bloqueo en el firewall del sistema."
                            ),
                            matchCommand(
                                "¿Qué cliente interactúa con el demonio fail2ban?",
                                "fail2ban-client",
                                "fail2ban-ctl",
                                "fail2ban-service",
                                "fail2ban-admin",
                                "fail2ban-client es la utilidad de línea de comandos para administrar el servicio."
                            )
                        )
                    ),
                    Lesson(
                        id = "adv_security_3",
                        title = "Permisos especiales",
                        description = "SUID, SGID y sticky bit",
                        xpReward = 20,
                        questions = listOf(
                            mc(
                                "¿Qué hace el bit SUID en un archivo ejecutable?",
                                "Ejecuta el programa con permisos del propietario del archivo",
                                "Impide su ejecución",
                                "Lo comprime",
                                "Lo oculta",
                                "SUID (chmod u+s) hace que el programa corra como su dueño (ej: passwd)."
                            ),
                            mc(
                                "¿Para qué sirve el sticky bit en /tmp?",
                                "Solo el dueño puede borrar sus propios archivos en el directorio",
                                "Permite ejecución a todos",
                                "Comprime archivos automáticamente",
                                "Oculta el directorio",
                                "El sticky bit (chmod +t) protege archivos en directorios compartidos."
                            ),
                            mc(
                                "¿Qué representa una 's' en lugar de 'x' en ls -l?",
                                "SUID o SGID activo en el archivo",
                                "El archivo está corrupto",
                                "El archivo es un enlace simbólico",
                                "El archivo está comprimido",
                                "s en la posición de ejecución indica SUID (usuario) o SGID (grupo)."
                            ),
                            cmd(
                                "Escribe el comando para ver permisos detallados incluyendo bits especiales:",
                                listOf("ls -l", "ls -la"),
                                "ls -l muestra permisos",
                                "ls -l muestra rwx, dueño, grupo y bits especiales (s, t)."
                            ),
                            cmd(
                                "Escribe el comando para activar el sticky bit en /tmp (ya suele estar activo):",
                                listOf("sudo chmod +t /tmp", "chmod 1777 /tmp"),
                                "chmod +t o modo 1777",
                                "chmod +t activa sticky bit. 1777 = rwxrwxrwt."
                            ),
mc(
                                "¿Qué permiso especial hace que un archivo ejecutable corra con los privilegios del dueño del archivo?",
                                "SUID (Set Owner User ID)",
                                "SGID (Set Group ID)",
                                "Sticky Bit",
                                "ACLs",
                                "SUID (representado con 's' en los permisos del dueño) ejecuta el programa con el UID del propietario."
                            ),
                            mc(
                                "¿Qué permiso especial aplicado a un directorio asegura que los nuevos archivos hereden el grupo del directorio padre?",
                                "SGID",
                                "SUID",
                                "Sticky Bit",
                                "Herencia directa",
                                "SGID en directorios fuerza a que cualquier archivo nuevo tome el GID del directorio, no del creador."
                            ),
                            mc(
                                "¿Qué permiso especial impide que los usuarios eliminen o renombren archivos de otros usuarios en un directorio compartido?",
                                "Sticky Bit",
                                "SUID",
                                "SGID",
                                "Write Restriction",
                                "El Sticky Bit (representado con 't') restringe la eliminación de archivos al dueño del archivo o del directorio."
                            ),
                            mc(
                                "¿Cómo se representa el Sticky Bit en formato numérico (octal)?",
                                "1 (ej. 1777)",
                                "4 (ej. 4755)",
                                "2 (ej. 2755)",
                                "0 (ej. 0755)",
                                "El Sticky Bit añade 1000 al modo octal. SUID añade 4000; SGID añade 2000."
                            ),
                            mc(
                                "¿Cómo identificas visualmente que un archivo tiene SUID activo al usar 'ls -l'?",
                                "Aparece una 's' o 'S' en el bloque de ejecución del usuario (ej. -rwsr-xr-x)",
                                "Aparece una 't' en el bloque de ejecución del grupo",
                                "El nombre del archivo se resalta en rojo parpadeante",
                                "Tiene un asterisco al final del nombre",
                                "Una 's' minúscula indica que SUID y el permiso de ejecución están activos. 'S' indica SUID sin permiso de ejecución."
                            ),
                            cmd(
                                "Escribe el comando para asignar permisos 755 con SUID activo al archivo 'programa':",
                                listOf("chmod 4755 programa", "sudo chmod 4755 programa"),
                                "chmod 4755 + archivo",
                                "El 4 al principio activa el SUID. 4755 = rwsr-xr-x."
                            ),
                            cmd(
                                "Escribe el comando para remover el Sticky Bit del directorio '/var/compartido':",
                                listOf("chmod -t /var/compartido", "sudo chmod -t /var/compartido"),
                                "chmod -t + directorio",
                                "Usa -t con chmod para desactivar el Sticky Bit."
                            ),
                            fillFlag(
                                "Completa el comando para añadir SGID al directorio 'ventas': chmod g+",
                                "s ventas",
                                listOf("s"),
                                "s",
                                "g+s activa el Set Group ID sobre el grupo del archivo/directorio."
                            ),
                            predictOutput(
                                "¿Qué significa la 't' en los permisos de /tmp (drwxrwxrwt)?",
                                "El Sticky Bit está activo y cualquiera puede escribir pero solo los dueños pueden borrar sus archivos",
                                "El directorio es temporal y se borra en cada minuto",
                                "El acceso SSH está permitido directamente a esta ruta",
                                "Es un archivo de tipo socket de dominio UNIX",
                                "/tmp usa el Sticky Bit para evitar que un usuario sabotee o borre archivos de otro."
                            ),
                            matchCommand(
                                "¿Qué permiso corre ejecutables como el propietario?",
                                "SUID",
                                "SGID",
                                "Sticky Bit",
                                "chown",
                                "SUID (Set User ID) otorga los privilegios del dueño temporalmente durante la ejecución."
                            )
                        )
                    )
                )
            ),
            CourseUnit(
                id = "adv_docker",
                title = "Docker",
                emoji = "🐳",
                description = "Contenedores y orquestación básica",
                lessons = listOf(
                    Lesson(
                        id = "adv_docker_1",
                        title = "docker run",
                        description = "Ejecuta contenedores",
                        xpReward = 15,
                        questions = listOf(
                            mc(
                                "¿Qué hace docker run?",
                                "Crea y ejecuta un contenedor desde una imagen",
                                "Solo descarga imágenes",
                                "Elimina contenedores",
                                "Lista volúmenes",
                                "docker run descarga la imagen si no existe y lanza un contenedor."
                            ),
                            mc(
                                "¿Qué hace docker run -d?",
                                "Ejecuta el contenedor en segundo plano (detached)",
                                "Elimina el contenedor al salir",
                                "Monta un volumen",
                                "Abre una terminal interactiva",
                                "-d ejecuta en background. -it combina interactivo + terminal."
                            ),
                            mc(
                                "¿Qué hace docker run -p 8080:80?",
                                "Mapea el puerto 8080 del host al 80 del contenedor",
                                "Publica la imagen en Docker Hub",
                                "Protege el contenedor con firewall",
                                "Persiste datos en un volumen",
                                "-p host:contenedor mapea puertos entre host y contenedor."
                            ),
                            cmd(
                                "Escribe el comando para ejecutar nginx en segundo plano mapeando puerto 8080:",
                                listOf(
                                    "docker run -d -p 8080:80 nginx",
                                    "docker run -dp 8080:80 nginx"
                                ),
                                "docker run -d -p host:contenedor imagen",
                                "docker run -d -p 8080:80 nginx lanza nginx accesible en localhost:8080."
                            ),
                            cmd(
                                "Escribe el comando para ejecutar ubuntu de forma interactiva con terminal:",
                                listOf("docker run -it ubuntu", "docker run -it ubuntu bash"),
                                "docker run -it + imagen",
                                "-i mantiene stdin; -t asigna pseudo-TTY para shell interactiva."
                            ),
mc(
                                "¿Qué opción de 'docker run' ejecuta el contenedor en segundo plano (detached)?",
                                "-d",
                                "-it",
                                "-p",
                                "-rm",
                                "-d (detach) inicia el contenedor y lo deja corriendo en segundo plano, liberando la terminal."
                            ),
                            mc(
                                "¿Cómo mapeas el puerto 80 del contenedor al puerto 8080 del host?",
                                "-p 8080:80",
                                "-p 80:8080",
                                "-port 8080->80",
                                "--link 8080:80",
                                "El formato es -p [puerto_host]:[puerto_contenedor]."
                            ),
                            mc(
                                "¿Qué opción se usa para montar un volumen y persistir datos del contenedor?",
                                "-v",
                                "-d",
                                "-mount-volume",
                                "-e",
                                "-v (volume) monta un directorio del host o un volumen administrado en el contenedor."
                            ),
                            mc(
                                "¿Qué opción de 'docker run' elimina el contenedor automáticamente cuando este se detiene?",
                                "--rm",
                                "-d",
                                "-clean",
                                "--remove",
                                "--rm es excelente para contenedores de un solo uso, evitando acumular basura."
                            ),
                            mc(
                                "¿Cómo pasas una variable de entorno como 'DB_PASS=123' a un contenedor con docker run?",
                                "-e DB_PASS=123",
                                "--env-file DB_PASS=123",
                                "-v DB_PASS=123",
                                "-var DB_PASS=123",
                                "-e (env o environment) define variables de entorno dentro del contenedor."
                            ),
                            cmd(
                                "Escribe el comando para ejecutar un contenedor nginx en segundo plano mapeando puerto 80 a 80 del host:",
                                listOf("docker run -d -p 80:80 nginx"),
                                "docker run -d -p 80:80 nginx",
                                "Combina -d (segundo plano) y -p 80:80."
                            ),
                            cmd(
                                "Escribe el comando para ejecutar un contenedor alpino de un solo uso que imprima 'Hola':",
                                listOf("docker run --rm alpine echo Hola"),
                                "docker run --rm alpine echo Hola",
                                "Usa --rm para autolimpieza y agrega la imagen y el comando."
                            ),
                            fillFlag(
                                "Completa la opción para asignar el nombre 'mi_web' al contenedor: docker run --",
                                "name mi_web nginx",
                                listOf("name"),
                                "name",
                                "--name asigna un nombre amigable al contenedor en lugar de uno aleatorio."
                            ),
                            predictOutput(
                                "¿Qué hace 'docker run --name db -e MYSQL_ROOT_PASSWORD=secret -d mysql'?",
                                "Inicia un contenedor de base de datos MySQL en segundo plano con contraseña de root",
                                "Instala MySQL localmente en el host",
                                "Detiene y elimina todas las bases de datos",
                                "Muestra la contraseña de root en consola",
                                "Crea un contenedor llamado db con variables de entorno para inicializar la base de datos."
                            ),
                            matchCommand(
                                "¿Qué opción de Docker asigna una terminal interactiva?",
                                "-it",
                                "-d",
                                "-p",
                                "-v",
                                "-it combina -i (interactivo) y -t (pseudo-TTY) para permitir el uso de una shell."
                            )
                        )
                    ),
                    Lesson(
                        id = "adv_docker_2",
                        title = "docker ps e images",
                        description = "Gestiona contenedores e imágenes",
                        xpReward = 15,
                        questions = listOf(
                            mc(
                                "¿Qué muestra docker ps?",
                                "Contenedores en ejecución",
                                "Todas las imágenes",
                                "Volúmenes del sistema",
                                "Redes configuradas",
                                "docker ps lista contenedores activos. docker ps -a incluye detenidos."
                            ),
                            mc(
                                "¿Qué hace docker images?",
                                "Lista imágenes locales disponibles",
                                "Descarga imágenes de Docker Hub",
                                "Elimina contenedores",
                                "Muestra logs de contenedores",
                                "docker images muestra repositorio, tag, ID y tamaño de imágenes locales."
                            ),
                            mc(
                                "¿Cómo detienes un contenedor en ejecución?",
                                "docker stop ID_o_nombre",
                                "docker kill ID solamente",
                                "docker end ID",
                                "docker rm ID (sin stop)",
                                "docker stop envía SIGTERM. docker kill fuerza con SIGKILL."
                            ),
                            cmd(
                                "Escribe el comando para listar todos los contenedores (incluidos detenidos):",
                                listOf("docker ps -a"),
                                "docker ps -a",
                                "docker ps -a muestra contenedores activos y detenidos."
                            ),
                            cmd(
                                "Escribe el comando para eliminar un contenedor detenido llamado 'mi_contenedor':",
                                listOf("docker rm mi_contenedor"),
                                "docker rm + nombre o ID",
                                "docker rm elimina contenedores detenidos. docker rm -f fuerza en activos."
                            ),
mc(
                                "¿Qué comando lista únicamente los contenedores que se están ejecutando?",
                                "docker ps",
                                "docker ps -a",
                                "docker images",
                                "docker list",
                                "docker ps muestra solo los contenedores activos. Con -a muestra todos, incluidos apagados."
                            ),
                            mc(
                                "¿Qué comando detiene un contenedor en ejecución de forma segura (enviando SIGTERM)?",
                                "docker stop",
                                "docker kill",
                                "docker rm",
                                "docker pause",
                                "docker stop envía SIGTERM para permitir un apagado limpio, y luego SIGKILL si no responde."
                            ),
                            mc(
                                "¿Qué comando elimina una imagen de Docker almacenada en el host?",
                                "docker rmi",
                                "docker rm",
                                "docker image delete",
                                "docker purge",
                                "docker rmi (remove image) elimina imágenes locales. docker rm elimina contenedores."
                            ),
                            mc(
                                "¿Qué comando se usa para ver los logs de un contenedor?",
                                "docker logs",
                                "docker show logs",
                                "journalctl -u docker",
                                "cat /var/log/docker.log",
                                "docker logs muestra la salida estándar (stdout/stderr) generada por el proceso del contenedor."
                            ),
                            mc(
                                "¿Qué comando ejecuta un nuevo comando dentro de un contenedor que ya está corriendo?",
                                "docker exec",
                                "docker run",
                                "docker attach",
                                "docker start",
                                "docker exec permite correr procesos dentro de contenedores activos (ej. docker exec -it mi_cont bash)."
                            ),
                            cmd(
                                "Escribe el comando para ver todos los contenedores (activos e inactivos):",
                                listOf("docker ps -a"),
                                "docker ps con opción de todos",
                                "La opción -a (all) incluye contenedores detenidos."
                            ),
                            cmd(
                                "Escribe el comando para ver los logs en tiempo real (follow) de un contenedor 'app':",
                                listOf("docker logs -f app"),
                                "docker logs -f + nombre",
                                "-f (follow) sigue mostrando nuevos logs en vivo."
                            ),
                            fillFlag(
                                "Completa el comando para eliminar por la fuerza un contenedor activo llamado 'web': docker rm -",
                                "f web",
                                listOf("f"),
                                "f de force",
                                "La opción -f fuerza la detención y borrado de contenedores en ejecución."
                            ),
                            predictOutput(
                                "¿Qué hace 'docker rmi alpine' si hay un contenedor activo usándola?",
                                "Falla indicando que la imagen está siendo usada por un contenedor",
                                "Elimina el contenedor y luego la imagen",
                                "Elimina la imagen y deja el contenedor sin imagen",
                                "Reinstala alpine",
                                "Docker impide borrar imágenes activas para evitar inconsistencias en el estado de ejecución."
                            ),
                            matchCommand(
                                "¿Qué comando lista las imágenes de Docker descargadas?",
                                "docker images",
                                "docker ps",
                                "docker search",
                                "docker history",
                                "docker images (o docker image ls) lista todas las imágenes en el almacenamiento local."
                            )
                        )
                    ),
                    Lesson(
                        id = "adv_docker_3",
                        title = "docker-compose básico",
                        description = "Orquesta múltiples contenedores",
                        xpReward = 20,
                        questions = listOf(
                            mc(
                                "¿Qué es docker-compose?",
                                "Herramienta para definir y ejecutar aplicaciones multi-contenedor",
                                "Un editor de imágenes Docker",
                                "Un firewall para contenedores",
                                "Un sistema de logs",
                                "docker-compose usa un archivo YAML para definir servicios, redes y volúmenes."
                            ),
                            mc(
                                "¿Cuál es el nombre del archivo de configuración de docker-compose?",
                                "docker-compose.yml o compose.yaml",
                                "Dockerfile solamente",
                                "docker.json",
                                "compose.conf",
                                "El archivo define servicios, puertos, volúmenes y variables de entorno."
                            ),
                            mc(
                                "¿Qué hace docker compose up -d?",
                                "Crea e inicia todos los servicios en segundo plano",
                                "Detiene todos los servicios",
                                "Elimina volúmenes",
                                "Muestra logs en tiempo real",
                                "docker compose up -d levanta la stack definida en el archivo compose."
                            ),
                            cmd(
                                "Escribe el comando para iniciar los servicios definidos en docker-compose.yml:",
                                listOf("docker compose up -d", "docker-compose up -d"),
                                "docker compose up -d",
                                "Levanta todos los servicios en background según el archivo compose."
                            ),
                            cmd(
                                "Escribe el comando para detener y eliminar contenedores de la stack compose:",
                                listOf("docker compose down", "docker-compose down"),
                                "docker compose down",
                                "docker compose down detiene y elimina contenedores y redes creadas."
                            ),
mc(
                                "¿Cuál es el nombre por defecto del archivo de configuración de Docker Compose?",
                                "docker-compose.yml",
                                "docker-compose.json",
                                "Composefile",
                                "docker.compose.yaml",
                                "Compose busca por defecto docker-compose.yml (o docker-compose.yaml) en la ruta actual."
                            ),
                            mc(
                                "¿Cómo inicias todos los servicios definidos en el archivo compose en segundo plano?",
                                "docker compose up -d",
                                "docker compose run -d",
                                "docker compose start",
                                "docker compose deploy",
                                "up crea y arranca la stack; -d (detached) la ejecuta en segundo plano."
                            ),
                            mc(
                                "¿Qué comando detiene y remueve contenedores, redes y volúmenes creados por compose?",
                                "docker compose down",
                                "docker compose stop",
                                "docker compose rm",
                                "docker compose destroy",
                                "down limpia de forma completa todos los recursos levantados por el archivo compose."
                            ),
                            mc(
                                "¿Qué sección del archivo docker-compose.yml define las variables que se pasarán al contenedor?",
                                "environment",
                                "variables",
                                "env",
                                "args",
                                "La clave 'environment' permite listar variables en formato KEY: VALUE o KEY=VALUE."
                            ),
                            mc(
                                "¿Qué sección de compose define la dependencia de arranque entre servicios (ej. que la app espere a la DB)?",
                                "depends_on",
                                "links",
                                "require",
                                "after",
                                "depends_on asegura el orden de inicio de los contenedores (pero no valida si el servicio dentro está listo)."
                            ),
                            cmd(
                                "Escribe el comando para ver los logs unificados de toda la stack compose:",
                                listOf("docker compose logs", "docker-compose logs"),
                                "docker compose logs",
                                "Muestra la salida combinada de todos los servicios de la stack."
                            ),
                            cmd(
                                "Escribe el comando para reconstruir (build) las imágenes antes de iniciar la stack:",
                                listOf("docker compose up --build", "docker-compose up --build"),
                                "docker compose up --build",
                                "--build fuerza la reconstrucción de las imágenes declaradas con directiva 'build'."
                            ),
                            fillFlag(
                                "Completa el comando para reiniciar los servicios definidos en compose: docker compose ",
                                "restart",
                                listOf("restart"),
                                "restart",
                                "restart detiene y vuelve a iniciar los contenedores de la stack."
                            ),
                            predictOutput(
                                "¿Qué sucede si corres 'docker compose up' en una carpeta sin docker-compose.yml?",
                                "Docker compose arrojará un error indicando que no encuentra el archivo y detendrá la ejecución",
                                "Creará un contenedor en blanco con una imagen aleatoria",
                                "Descargará docker-compose.yml de internet",
                                "Se inicia en modo interactivo",
                                "El archivo yml es indispensable para definir la stack de microservicios."
                            ),
                            matchCommand(
                                "¿Qué comando descarga imágenes de la stack compose sin arrancar contenedores?",
                                "docker compose pull",
                                "docker compose fetch",
                                "docker compose download",
                                "docker compose update",
                                "pull pre-descarga las imágenes declaradas en el docker-compose.yml."
                            )
                        )
                    )
                )
            ),
            CourseUnit(
                id = "adv_network",
                title = "Red avanzada",
                emoji = "🌐",
                description = "Diagnóstico de red profundo",
                lessons = listOf(
                    Lesson(
                        id = "adv_network_1",
                        title = "netstat y ss",
                        description = "Inspecciona conexiones y puertos",
                        xpReward = 15,
                        questions = listOf(
                            mc(
                                "¿Qué muestra ss -tlnp?",
                                "Puertos TCP en escucha con procesos asociados",
                                "Solo conexiones UDP",
                                "Rutas de red",
                                "Configuración DNS",
                                "ss es el reemplazo moderno de netstat. -t TCP, -l listening, -n numérico, -p proceso."
                            ),
                            mc(
                                "¿Por qué se prefiere ss sobre netstat?",
                                "ss es más rápido y muestra más información del kernel",
                                "netstat no existe en Linux",
                                "ss solo funciona en root",
                                "No hay diferencia práctica",
                                "ss lee información directamente del kernel y es más eficiente."
                            ),
                            mc(
                                "¿Qué muestra netstat -an?",
                                "Todas las conexiones y puertos en formato numérico",
                                "Solo procesos activos",
                                "Solo interfaces de red",
                                "Solo DNS",
                                "netstat -an lista conexiones sin resolver nombres (-n) incluyendo listening."
                            ),
                            cmd(
                                "Escribe el comando para ver puertos TCP en escucha:",
                                listOf("ss -tln", "netstat -tln", "ss -tlnp"),
                                "ss -tln o netstat -tln",
                                "Muestra qué puertos TCP están escuchando conexiones entrantes."
                            ),
                            cmd(
                                "Escribe el comando para ver qué proceso usa el puerto 80:",
                                listOf("sudo ss -tlnp | grep :80", "sudo lsof -i :80", "sudo netstat -tlnp | grep :80"),
                                "ss -tlnp o lsof -i",
                                "ss -tlnp muestra procesos en puertos. lsof -i :80 es otra opción."
                            ),
mc(
                                "¿Qué comando moderno reemplaza al antiguo 'netstat' en la mayoría de distros?",
                                "ss (socket statistics)",
                                "ip route",
                                "nmap",
                                "tcpdump",
                                "ss es mucho más rápido y preciso que netstat porque obtiene información directa del kernel."
                            ),
                            mc(
                                "¿Qué significan las opciones '-tlnp' comúnmente usadas en 'ss' o 'netstat'?",
                                "t (TCP), l (Listening), n (Numeric ports), p (Show PID/Process name)",
                                "t (UDP), l (Local), n (No resolve), p (Protocol)",
                                "t (Traffic), l (Link), n (Network), p (Port)",
                                "t (Time), l (Limit), n (Nodes), p (Packets)",
                                "Es el combo perfecto para ver qué servicios TCP están escuchando en qué puertos y qué proceso los corre."
                            ),
                            mc(
                                "¿Cómo filtras 'ss' para ver solo conexiones UDP en escucha?",
                                "ss -ulnp",
                                "ss -tlnp",
                                "ss -xlnp",
                                "ss -udplisten",
                                "-u (UDP) reemplaza a -t (TCP) para auditar sockets del protocolo UDP."
                            ),
                            mc(
                                "¿Qué hace el comando 'lsof -i'?",
                                "Lista todos los archivos de red abiertos (conexiones de sockets activos)",
                                "Muestra la configuración de las interfaces de red",
                                "Muestra el tráfico de red en vivo",
                                "Cambia la IP del sistema",
                                "lsof (list open files) con -i muestra archivos de internet (sockets de red)."
                            ),
                            mc(
                                "¿Qué comando de lsof busca específicamente qué proceso tiene abierto el puerto 22?",
                                "lsof -i :22",
                                "lsof -p 22",
                                "lsof -port 22",
                                "lsof -file :22",
                                "El formato ':puerto' filtra los sockets por el puerto indicado."
                            ),
                            cmd(
                                "Escribe el comando para listar sockets TCP en escucha de forma numérica con ss:",
                                listOf("ss -tln", "ss -ltn"),
                                "ss -tln o ss -ltn",
                                "-t (tcp), -l (listening), -n (numeric)."
                            ),
                            cmd(
                                "Escribe el comando para ver qué procesos tienen conexiones abiertas filtrando con lsof en el puerto 8080:",
                                listOf("lsof -i :8080", "sudo lsof -i :8080"),
                                "lsof -i :8080",
                                "Muestra PID y comandos asociados al puerto 8080."
                            ),
                            fillFlag(
                                "Completa la opción del comando ss para mostrar los procesos dueños de cada socket: ss -tln",
                                "p",
                                listOf("p"),
                                "p de process",
                                "La opción -p requiere privilegios de sudo para mostrar PIDs de otros usuarios."
                            ),
                            predictOutput(
                                "¿Qué imprime 'ss -tln | grep :22' si el servicio SSH está activo en su puerto por defecto?",
                                "Una línea indicando que hay un socket escuchando en el puerto 22",
                                "ssh: active",
                                "bash: ss: command not found",
                                "Salida vacía",
                                "ss listará la línea de puerto 22 y grep la capturará y resaltará."
                            ),
                            matchCommand(
                                "¿Qué herramienta clásica (hoy obsoleta) listaba conexiones de red?",
                                "netstat",
                                "ss",
                                "ifconfig",
                                "route",
                                "netstat fue la herramienta clásica de sockets durante décadas antes de ser reemplazada por ss."
                            )
                        )
                    ),
                    Lesson(
                        id = "adv_network_2",
                        title = "DNS y traceroute",
                        description = "Resuelve nombres y traza rutas",
                        xpReward = 20,
                        questions = listOf(
                            mc(
                                "¿Qué hace nslookup o dig?",
                                "Consulta registros DNS de un dominio",
                                "Prueba velocidad de red",
                                "Configura el firewall",
                                "Lista interfaces de red",
                                "dig y nslookup resuelven nombres a IPs y consultan registros DNS."
                            ),
                            mc(
                                "¿Qué hace traceroute?",
                                "Muestra la ruta y saltos hasta un host destino",
                                "Mide el ancho de banda",
                                "Configura DNS",
                                "Abre un puerto",
                                "traceroute (o tracepath) muestra cada router intermedio hacia el destino."
                            ),
                            mc(
                                "¿Dónde se configuran servidores DNS en Linux?",
                                "/etc/resolv.conf (o systemd-resolved)",
                                "/etc/hosts solamente",
                                "/etc/passwd",
                                "/var/log/dns",
                                "/etc/resolv.conf define nameservers. /etc/hosts resuelve nombres localmente."
                            ),
                            cmd(
                                "Escribe el comando para consultar el registro A de google.com:",
                                listOf("dig google.com", "dig google.com A", "nslookup google.com"),
                                "dig o nslookup + dominio",
                                "dig google.com consulta el registro DNS del dominio."
                            ),
                            cmd(
                                "Escribe el comando para trazar la ruta hacia 8.8.8.8:",
                                listOf("traceroute 8.8.8.8", "tracepath 8.8.8.8", "traceroute -n 8.8.8.8"),
                                "traceroute o tracepath + IP",
                                "traceroute muestra cada salto (hop) hasta el destino."
                            ),
mc(
                                "¿Qué comando moderno de consulta DNS reemplaza al antiguo 'nslookup'?",
                                "dig (domain information groper)",
                                "host",
                                "dnslookup",
                                "traceroute",
                                "dig devuelve respuestas DNS completas en el formato estructurado oficial de los servidores DNS."
                            ),
                            mc(
                                "¿Cómo consultas con 'dig' el registro MX (servidor de correo) de un dominio?",
                                "dig dominio.com MX",
                                "dig MX dominio.com",
                                "dig dominio.com --type=MX",
                                "dig -mx dominio.com",
                                "El formato estándar es: dig [dominio] [tipo_registro]."
                            ),
                            mc(
                                "¿Qué hace el comando 'dig @8.8.8.8 dominio.com'?",
                                "Consulta el DNS de dominio.com usando específicamente el servidor DNS 8.8.8.8 (Google)",
                                "Registra el dominio.com en el servidor 8.8.8.8",
                                "Prueba el ping hacia 8.8.8.8",
                                "Crea un túnel DNS seguro hacia Google",
                                "El símbolo '@' seguido de una IP fuerza a dig a consultar a ese servidor DNS específico."
                            ),
                            mc(
                                "¿Qué hace el comando 'host IP_ADDRESS' (ej. host 8.8.8.8)?",
                                "Realiza una consulta DNS inversa (obtiene el nombre asociado a la IP)",
                                "Asigna esa IP a la máquina local",
                                "Muestra la ubicación geográfica de la IP",
                                "Inicia un chat con el servidor remoto",
                                "Pasar una IP a 'host' realiza una resolución inversa (PTR record) de forma automática."
                            ),
                            mc(
                                "¿Cuál es el propósito del archivo /etc/resolv.conf?",
                                "Define los servidores de nombres (DNS) que usará el sistema para resolver dominios",
                                "Mapea nombres de host locales a direcciones IP estáticas",
                                "Configura la IP de la interfaz loopback",
                                "Bloquea dominios no deseados",
                                "/etc/resolv.conf contiene las directivas 'nameserver' que indican a qué IPs de DNS acudir."
                            ),
                            cmd(
                                "Escribe el comando dig para consultar el registro TXT de 'github.com':",
                                listOf("dig github.com TXT"),
                                "dig + dominio + tipo",
                                "TXT contiene registros de texto, a menudo usados para verificar propiedad o políticas SPF."
                            ),
                            cmd(
                                "Escribe el comando ping limitado a enviar solo 4 paquetes al host 'google.com':",
                                listOf("ping -c 4 google.com"),
                                "ping -c 4 google.com",
                                "La opción -c (count) evita que ping corra de forma indefinida en sistemas UNIX."
                            ),
                            fillFlag(
                                "Completa el nombre del archivo de mapeo estático de hosts local: /etc/",
                                "hosts",
                                listOf("hosts"),
                                "hosts",
                                "/etc/hosts permite asociar nombres a IPs sin consultar servidores DNS."
                            ),
                            predictOutput(
                                "¿Qué hace 'dig +short google.com'?",
                                "Muestra únicamente las direcciones IP del dominio de forma limpia",
                                "Muestra un resumen de ping de google.com",
                                "Acorta la URL de google.com",
                                "Falla por sintaxis incorrecta",
                                "+short omite todo el formato detallado de dig, devolviendo solo los resultados de resolución."
                            ),
                            matchCommand(
                                "¿Qué comando traza los saltos de routers hacia un destino?",
                                "traceroute",
                                "ping",
                                "dig",
                                "route",
                                "traceroute envía paquetes con TTL incrementales para identificar cada nodo del trayecto."
                            )
                        )
                    )
                )
            ),
            CourseUnit(
                id = "adv_logs",
                title = "Logs y automatización",
                emoji = "⏰",
                description = "Programa tareas y gestiona logs",
                lessons = listOf(
                    Lesson(
                        id = "adv_logs_1",
                        title = "cron",
                        description = "Programa tareas automáticas",
                        xpReward = 15,
                        questions = listOf(
                            mc(
                                "¿Qué es cron?",
                                "Un programador de tareas que ejecuta comandos en horarios definidos",
                                "Un editor de texto",
                                "Un firewall",
                                "Un gestor de paquetes",
                                "cron ejecuta scripts y comandos según expresiones de tiempo en crontab."
                            ),
                            mc(
                                "¿Qué significa la expresión cron '0 2 * * *'?",
                                "Ejecutar a las 2:00 AM todos los días",
                                "Ejecutar cada 2 minutos",
                                "Ejecutar solo los martes",
                                "Ejecutar cada 2 horas",
                                "Formato: minuto hora día-mes mes día-semana. 0 2 * * * = 02:00 diario."
                            ),
                            mc(
                                "¿Cómo editas el crontab del usuario actual?",
                                "crontab -e",
                                "cron -e",
                                "edit cron",
                                "nano /etc/cron",
                                "crontab -e abre el editor para el crontab del usuario actual."
                            ),
                            cmd(
                                "Escribe el comando para listar las tareas cron del usuario actual:",
                                listOf("crontab -l"),
                                "crontab -l",
                                "crontab -l muestra las entradas programadas del usuario."
                            ),
                            cmd(
                                "Escribe el comando para editar el crontab del usuario actual:",
                                listOf("crontab -e"),
                                "crontab -e",
                                "crontab -e abre el crontab en el editor predeterminado."
                            ),
mc(
                                "¿Qué opción de 'crontab' elimina todas las tareas programadas del usuario actual?",
                                "-r (remove)",
                                "-e (edit)",
                                "-l (list)",
                                "-d (delete)",
                                "crontab -r elimina por completo el archivo crontab del usuario. ¡Úsalo con cuidado!"
                            ),
                            mc(
                                "¿Qué representa el primer campo en una expresión de cron (* * * * *)?",
                                "Minuto (0-59)",
                                "Hora (0-23)",
                                "Día del mes (1-31)",
                                "Mes (1-12)",
                                "El orden es: minuto, hora, día del mes, mes, día de la semana."
                            ),
                            mc(
                                "¿Qué expresión de cron ejecuta una tarea todos los días a las 3:30 AM?",
                                "30 3 * * *",
                                "3 30 * * *",
                                "* 3 30 * *",
                                "30 3 0 0 0",
                                "30 (minuto), 3 (hora 3 AM), asteriscos para día, mes y día de la semana."
                            ),
                            mc(
                                "¿Qué significa la directiva '*/15 * * * *' en cron?",
                                "Ejecutar la tarea cada 15 minutos",
                                "Ejecutar el día 15 de cada mes",
                                "Ejecutar a las 15:00 horas",
                                "Ejecutar cada 15 horas",
                                "La barra diagonal (/) representa intervalos de tiempo (ej. cada X minutos/horas)."
                            ),
                            mc(
                                "¿Dónde se almacenan las tareas de cron de todo el sistema organizadas por periodos?",
                                "/etc/cron.daily/, /etc/cron.hourly/, etc.",
                                "/var/spool/cron/",
                                "/etc/crontab.d/",
                                "/var/log/cron/",
                                "Los scripts colocados en esos directorios de /etc son ejecutados automáticamente por run-parts."
                            ),
                            cmd(
                                "Escribe el comando para listar las tareas programadas del usuario actual:",
                                listOf("crontab -l"),
                                "crontab -l",
                                "La opción -l (list) muestra las reglas crontab vigentes del usuario."
                            ),
                            cmd(
                                "Escribe la expresión cron (solo los 5 campos) para ejecutar cada domingo a la medianoche (00:00):",
                                listOf("0 0 * * 0", "0 0 * * 7"),
                                "minuto hora * * dia_semana",
                                "0 minutos, 0 horas, domingos = 0 (o 7)."
                            ),
                            fillFlag(
                                "Completa el comando para editar el crontab del usuario 'operador': sudo crontab -u operador -",
                                "e",
                                listOf("e"),
                                "e de edit",
                                "Usa -u para especificar el usuario y -e para abrir el editor."
                            ),
                            predictOutput(
                                "¿Qué hace la directiva '@reboot /scripts/init.sh' en crontab?",
                                "Ejecuta el script una sola vez al arrancar el sistema",
                                "Reinicia el servidor crontab",
                                "Elimina el crontab al apagar",
                                "Ejecuta el script cada vez que se cae el servicio",
                                "@reboot es un atajo especial de cron para ejecutar tareas en el arranque."
                            ),
                            matchCommand(
                                "¿Qué comando edita las tareas programadas del usuario?",
                                "crontab -e",
                                "crontab -l",
                                "crontab -r",
                                "cron -e",
                                "crontab -e abre el editor seguro para definir programaciones cron."
                            )
                        )
                    ),
                    Lesson(
                        id = "adv_logs_2",
                        title = "logrotate y syslog",
                        description = "Rota y centraliza logs del sistema",
                        xpReward = 20,
                        questions = listOf(
                            mc(
                                "¿Qué hace logrotate?",
                                "Rota, comprime y elimina logs antiguos automáticamente",
                                "Muestra logs en tiempo real",
                                "Cifra logs",
                                "Envía logs por email",
                                "logrotate evita que los logs llenen el disco rotándolos periódicamente."
                            ),
                            mc(
                                "¿Dónde se configura logrotate?",
                                "/etc/logrotate.conf y /etc/logrotate.d/",
                                "/var/log/ solamente",
                                "/etc/syslog.conf únicamente",
                                "/usr/bin/logrotate",
                                "La configuración define frecuencia, compresión y retención de logs."
                            ),
                            mc(
                                "¿Qué sistema gestiona logs en la mayoría de distros modernas?",
                                "systemd-journald (journalctl) y/o rsyslog",
                                "Solo archivos de texto sin gestor",
                                "Docker logs únicamente",
                                "fail2ban",
                                "journald centraliza logs del sistema. rsyslog puede reenviar a servidores remotos."
                            ),
                            cmd(
                                "Escribe el comando para forzar la rotación de logs con logrotate:",
                                listOf("sudo logrotate -f /etc/logrotate.conf", "logrotate -f /etc/logrotate.conf"),
                                "logrotate -f + configuración",
                                "logrotate -f fuerza la rotación según la configuración."
                            ),
                            cmd(
                                "Escribe el comando para ver logs del sistema de las últimas 2 horas:",
                                listOf(
                                    "journalctl --since \"2 hours ago\"",
                                    "sudo journalctl --since \"2 hours ago\""
                                ),
                                "journalctl --since",
                                "journalctl --since filtra entradas por rango de tiempo."
                            ),
mc(
                                "¿Cuál es el propósito principal de 'logrotate'?",
                                "Rotar, comprimir y depurar logs viejos de forma automática para evitar llenar el disco",
                                "Registrar las actividades de inicio de sesión de los usuarios",
                                "Reenviar logs a un servidor remoto a través de la red",
                                "Monitorear errores del kernel en tiempo real",
                                "logrotate evita el crecimiento infinito de logs dividiéndolos, comprimiéndolos y borrando los viejos."
                            ),
                            mc(
                                "¿Dónde se encuentra la configuración global del servicio logrotate?",
                                "/etc/logrotate.conf",
                                "/etc/logrotate.d/",
                                "/var/lib/logrotate.status",
                                "/etc/syslog.conf",
                                "/etc/logrotate.conf define directivas globales y carga archivos de la carpeta /etc/logrotate.d/."
                            ),
                            mc(
                                "En un archivo de configuración de logrotate, ¿qué hace la opción 'compress'?",
                                "Comprime los archivos de logs rotados (normalmente con gzip)",
                                "Comprime la base de datos de logs del sistema",
                                "Reduce el tamaño de las líneas del archivo",
                                "Envía los logs a un zip cifrado",
                                "'compress' ahorra espacio comprimiendo los logs antiguos para optimizar almacenamiento."
                            ),
                            mc(
                                "En logrotate, ¿qué hace la opción 'rotate 4'?",
                                "Mantiene un máximo de 4 logs rotados antes de borrar el más viejo",
                                "Rota los logs cada 4 horas",
                                "Hace la rotación del archivo a través de 4 hilos de procesamiento",
                                "Envía una copia del log a 4 destinos",
                                "Define el historial de retención: al rotar un 5to archivo, el 1ro se elimina permanentemente."
                            ),
                            mc(
                                "¿Qué servicio estándar UNIX se encarga de recolectar y clasificar logs de aplicaciones y kernel?",
                                "rsyslog (o syslogd)",
                                "systemd-journald únicamente",
                                "logrotate",
                                "cron",
                                "rsyslog recolecta logs de múltiples fuentes y los escribe en archivos como /var/log/syslog según reglas."
                            ),
                            cmd(
                                "Escribe el comando para forzar de inmediato la rotación de logs usando su archivo de configuración global:",
                                listOf("sudo logrotate -f /etc/logrotate.conf", "logrotate -f /etc/logrotate.conf"),
                                "logrotate -f + ruta_config",
                                "-f (force) fuerza la rotación omitiendo los tiempos calendarizados."
                            ),
                            cmd(
                                "Escribe la ruta absoluta del archivo de logs generales del sistema en Debian/Ubuntu:",
                                listOf("/var/log/syslog"),
                                "/var/log/syslog",
                                "/var/log/syslog registra la gran mayoría de eventos generales del sistema."
                            ),
                            fillFlag(
                                "Completa el comando para ver el archivo de estado donde logrotate guarda cuándo rotó cada log por última vez: cat /var/lib/logrotate/",
                                "status",
                                listOf("status"),
                                "status",
                                "/var/lib/logrotate/status guarda los timestamps de la última rotación de cada log."
                            ),
                            predictOutput(
                                "¿Qué hace la directiva 'postrotate' en un bloque de logrotate?",
                                "Define comandos que se ejecutan después de rotar los archivos de ese bloque",
                                "Establece el tiempo de espera posterior a rotar",
                                "Envía los logs por correo después del proceso",
                                "Reinicia el servidor completo",
                                "postrotate permite, por ejemplo, recargar un servicio (como nginx) para que empiece a escribir en el nuevo archivo de log."
                            ),
                            matchCommand(
                                "¿Qué demonio centraliza el envío de logs a servidores remotos?",
                                "rsyslog",
                                "syslogd",
                                "journald",
                                "logrotate",
                                "rsyslog permite enviar logs de red mediante protocolos TCP/UDP a servidores centrales."
                            )
                        )
                    )
                )
            ),
            CourseUnit(
                id = "adv_checkpoint",
                title = "Checkpoint",
                emoji = "🏆",
                description = "Repaso del nivel avanzado",
                lessons = listOf(
                    Lesson(
                        id = "checkpoint_advanced",
                        title = "Checkpoint Final",
                        description = "Demuestra dominio del nivel avanzado",
                        xpReward = 50,
                        type = LessonType.CHECKPOINT,
                        questions = listOf(
                            cmd(
                                "Escribe un script one-liner que cuenta archivos .sh en el directorio actual:",
                                listOf("find . -name '*.sh' | wc -l", "ls *.sh 2>/dev/null | wc -l"),
                                "find + wc -l",
                                "find localiza archivos .sh; wc -l cuenta cuántos hay."
                            ),
                            mc(
                                "¿Qué hace systemctl is-enabled nginx?",
                                "Comprueba si nginx está habilitado al arranque",
                                "Inicia nginx",
                                "Muestra logs de nginx",
                                "Reinicia nginx",
                                "is-enabled devuelve enabled o disabled sin cambiar el estado."
                            ),
                            cmd(
                                "Bloquea todo el tráfico entrante excepto SSH (puerto 22) con ufw:",
                                listOf(
                                    "sudo ufw default deny incoming && sudo ufw allow 22 && sudo ufw enable",
                                    "sudo ufw deny incoming; sudo ufw allow 22; sudo ufw enable"
                                ),
                                "ufw default deny + allow 22 + enable",
                                "Deniega entrante por defecto, permite SSH y activa el firewall."
                            ),
                            mc(
                                "¿Qué diferencia hay entre docker stop y docker kill?",
                                "stop envía SIGTERM (graceful); kill envía SIGKILL (forzado)",
                                "No hay diferencia",
                                "kill es más lento",
                                "stop elimina el contenedor",
                                "stop permite limpieza; kill termina inmediatamente sin graceful shutdown."
                            ),
                            cmd(
                                "Escribe el comando para ver logs de un contenedor llamado 'web' en tiempo real:",
                                listOf("docker logs -f web"),
                                "docker logs -f + nombre",
                                "docker logs -f sigue mostrando logs del contenedor en vivo."
                            ),
                            mc(
                                "¿Qué bit de permiso protege archivos en /tmp para que solo su dueño los borre?",
                                "Sticky bit (t)",
                                "SUID (s)",
                                "SGID (s en grupo)",
                                "ACL",
                                "El sticky bit en directorios compartidos evita que usuarios borren archivos ajenos."
                            ),
                            cmd(
                                "Programa un backup diario a las 3:00 AM con crontab (solo la línea cron):",
                                listOf("0 3 * * * /ruta/backup.sh", "0 3 * * * /usr/local/bin/backup.sh"),
                                "minuto hora * * * comando",
                                "0 3 * * * ejecuta el script todos los días a las 03:00."
                            ),
                            mc(
                                "¿Qué sección de un archivo .service define el comando de inicio?",
                                "[Service] con ExecStart",
                                "[Unit]",
                                "[Install]",
                                "[Script]",
                                "ExecStart en [Service] especifica el comando que lanza el servicio."
                            ),
                            cmd(
                                "Consulta qué proceso escucha en el puerto 443:",
                                listOf(
                                    "sudo ss -tlnp | grep :443",
                                    "sudo lsof -i :443",
                                    "sudo netstat -tlnp | grep :443"
                                ),
                                "ss -tlnp o lsof -i",
                                "Identifica el proceso que tiene el puerto 443 en escucha."
                            ),
                            mc(
                                "¿Qué hace fail2ban al detectar intentos fallidos repetidos de SSH?",
                                "Banea la IP atacante mediante reglas de firewall",
                                "Reinicia el servicio SSH",
                                "Envía un email al administrador solamente",
                                "Cifra los logs",
                                "fail2ban añade reglas iptables/ufw para bloquear IPs maliciosas temporalmente."
                            ),
mc(
                                "¿Qué hace el comando 'docker compose up -d'?",
                                "Levanta todos los contenedores de la stack en segundo plano (detached)",
                                "Detiene y remueve los contenedores de la stack",
                                "Muestra los logs del contenedor actual",
                                "Descarga la última versión de Docker Engine",
                                "-d (detach) inicia los servicios del docker-compose.yml en background liberando la terminal."
                            ),
                            mc(
                                "¿Qué comando de systemd recarga la lista de unidades modificadas o nuevas sin reiniciar el sistema?",
                                "sudo systemctl daemon-reload",
                                "sudo systemctl reload-all",
                                "sudo systemctl restart",
                                "sudo systemctl force-reload",
                                "daemon-reload es mandatorio tras crear o editar manualmente archivos de unidad .service."
                            ),
                            mc(
                                "¿Qué puerto usa por defecto el protocolo seguro de SSH?",
                                "22",
                                "80",
                                "443",
                                "8080",
                                "El puerto TCP 22 es el puerto oficial reservado para el servicio de SSH daemon."
                            ),
                            cmd(
                                "Escribe el comando de docker para ver los logs en tiempo real (follow) de un contenedor 'mi_db':",
                                listOf("docker logs -f mi_db"),
                                "docker logs -f + contenedor",
                                "-f (follow) sigue mostrando los nuevos registros conforme ocurren."
                            ),
                            fillFlag(
                                "Completa el comando para desactivar el puerto 80 del firewall ufw: ufw ",
                                "deny 80",
                                listOf("deny 80"),
                                "deny 80",
                                "deny configura el cortafuegos ufw para bloquear el tráfico en ese puerto."
                            )
                        )
                    )
                )
            )
        )
    )
}
