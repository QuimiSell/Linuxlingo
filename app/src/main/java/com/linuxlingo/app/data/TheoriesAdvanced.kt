package com.linuxlingo.app.data

import com.linuxlingo.app.data.QuestionBuilders.theory

object TheoriesAdvanced {
    val catalog: Map<String, List<Question>> = mapOf(
        "adv_bash_1" to listOf(
            theory(
                title = "🐚 Fundamentos de Scripts Bash: El Shebang y Variables",
                concept = "Un script de Bash inicia siempre con el **Shebang** `#!/bin/bash`, indicando al kernel qué intérprete ejecutará el código.\n• Asignación: `NOMBRE=\"Servidor\"` (¡SIN espacios alrededor del signo igual `=`).\n• Uso: `echo \"Conectando a \$NOMBRE\"`.\n• Variables especiales:\n  - `\$?`: Código de salida (Exit Code) del comando anterior (0 = éxito, >0 = error).\n  - `\$\$`: PID del script en ejecución.",
                codeSnippet = "STATUS=ready && echo \"El sistema está \$STATUS (Exit: \$?)\"",
                outputSnippet = "El sistema está ready (Exit: 0)",
                proTip = "💡 Usa siempre comillas dobles al expandir variables: \"\$VAR\". Si \$VAR contiene espacios, sin comillas romperá tu script."
            ),
            theory(
                title = "🔒 Comillas Dobles vs Comillas Simples",
                concept = "• Comillas dobles `\"\$VAR\"`: Permiten la expansión de variables y comandos.\n• Comillas simples `'\$VAR'`: Tratan el texto de forma estrictamente literal (imprime el símbolo de dólar tal cual).",
                codeSnippet = "PRECIO=100 && echo \"Total: \$PRECIO\" && echo 'Total: \$PRECIO'",
                outputSnippet = "Total: 100\nTotal: \$PRECIO",
                proTip = "💡 Usa comillas simples para expresiones regulares o scripts de awk para evitar que Bash intente interpretar los signos \$."
            )
        ),
        "adv_bash_2" to listOf(
            theory(
                title = "🔀 Estructuras de Control: Condicionales if y Bucles for",
                concept = "• **Condicional if**:\n  `if [ -f \"/etc/hosts\" ]; then`\n    `echo \"El archivo existe\"`\n  `fi`\n  - `-f`: Verifica si es un archivo regular.\n  - `-d`: Verifica si es un directorio.\n  - `-z`: Verifica si una cadena de texto está vacía.\n• **Bucle for**:\n  `for item in 1 2 3; do echo \$item; done`",
                codeSnippet = "for s in nginx redis; do echo \"Revisando servicio: \$s\"; done",
                outputSnippet = "Revisando servicio: nginx\nRevisando servicio: redis",
                proTip = "💡 Deja SIEMPRE un espacio después de '[' y antes de ']': '[ -f archivo ]'. En Bash, '[' es en realidad un comando ejecutable."
            )
        ),
        "adv_bash_3" to listOf(
            theory(
                title = "🧩 Funciones y Argumentos en Bash",
                concept = "Las funciones organizan la lógica en bloques reutilizables:\n• Argumentos posicionales:\n  - `\$1`, `\$2`: Primer y segundo argumento pasado a la función.\n  - `\$@`: Todos los argumentos pasados como lista.\n  - `\$#`: Número total de argumentos recibidos.\n• En Bash, `return` solo devuelve códigos numéricos de 0 a 255. Para devolver texto, usa `echo` y captura la salida.",
                codeSnippet = "saludar() { echo \"Hola, \$1. Total args: \$#\"; }; saludar \"DevOps\"",
                outputSnippet = "Hola, DevOps. Total args: 1",
                proTip = "💡 Usa 'set -e' al inicio de tus scripts para que se detengan automáticamente al primer comando que falle."
            )
        ),
        "adv_systemd_1" to listOf(
            theory(
                title = "⚙️ Gestión de Servicios Modernos: systemctl",
                concept = "`systemd` es el sistema de inicio y administrador de servicios estándar en Linux (PID 1):\n• `sudo systemctl start nginx`: Inicia el servicio ahora.\n• `sudo systemctl stop nginx`: Detiene el servicio.\n• `sudo systemctl restart nginx`: Reinicia el servicio por completo.\n• `sudo systemctl reload nginx`: Recarga la configuración sin cortar conexiones activas.\n• `sudo systemctl enable nginx`: Hace que arranque automáticamente al encender el servidor.\n• `systemctl status nginx`: Inspecciona si está activo (Active: running) o fallido.",
                codeSnippet = "systemctl is-active nginx",
                outputSnippet = "active",
                proTip = "💡 'systemctl enable --now servicio' habilita para el arranque Y lo inicia en ese mismo instante en un solo comando."
            )
        ),
        "adv_systemd_2" to listOf(
            theory(
                title = "📜 Bitácoras Centralizadas: journalctl",
                concept = "`journalctl` consulta los registros binarios indexados de systemd, eliminando la necesidad de buscar en múltiples archivos planos:\n• `journalctl -u nginx`: Muestra exclusivamente los logs del servicio nginx.\n• `journalctl -u nginx -f`: Sigue los logs en tiempo real (follow).\n• `journalctl -p err -b`: Muestra solo errores y alertas ocurridos desde el último arranque de la máquina (boot).",
                codeSnippet = "journalctl -u nginx -n 3 --no-pager",
                outputSnippet = "Oct 30 10:00:01 systemd[1]: Starting nginx.service - A high performance web server...\nOct 30 10:00:02 systemd[1]: Started nginx.service - A high performance web server.",
                proTip = "💡 Agrega '--no-pager' a journalctl para volcar la salida directa a la terminal sin entrar en el visor interactivo de less."
            )
        ),
        "adv_systemd_3" to listOf(
            theory(
                title = "🛠️ Crear Servicios Personalizados en systemd",
                concept = "Para convertir cualquier script o binario (Node, Python, Go) en un servicio robusto que se reinicie automáticamente si crashea, crea un archivo `/etc/systemd/system/mi-app.service`:\n• `[Unit]`: Descripción y dependencias de red.\n• `[Service]`: `ExecStart=/usr/bin/node /app/server.js`, `Restart=always`, `User=www-data`.\n• `[Install]`: `WantedBy=multi-user.target`.\nTras crearlo, ejecuta `sudo systemctl daemon-reload` para que systemd lea el nuevo archivo.",
                codeSnippet = "sudo systemctl daemon-reload && sudo systemctl restart mi-app",
                outputSnippet = "",
                proTip = "💡 Usa siempre rutas absolutas en 'ExecStart' (ej: '/usr/bin/python3' en lugar de 'python3')."
            )
        ),
        "adv_security_1" to listOf(
            theory(
                title = "🛡️ Cortafuegos en Linux: UFW e iptables",
                concept = "• **UFW (Uncomplicated Firewall)**: Interfaz intuitiva sobre netfilter:\n  - `sudo ufw enable`: Enciende el cortafuegos.\n  - `sudo ufw allow 22/tcp`: Permite tráfico SSH.\n  - `sudo ufw allow 80,443/tcp`: Permite HTTP y HTTPS.\n  - `sudo ufw status verbose`: Muestra las reglas activas.\n• **iptables**: Motor de filtrado de paquetes a bajo nivel organizado en tablas (FILTER, NAT) y cadenas (INPUT, OUTPUT, FORWARD).",
                codeSnippet = "sudo ufw status",
                outputSnippet = "Status: active\nTo                         Action      From\n--                         ------      ----\n22/tcp                     ALLOW       Anywhere\n80/tcp                     ALLOW       Anywhere",
                proTip = "💡 REGLA DE ORO: ¡Abre siempre el puerto 22 de SSH ANTES de ejecutar 'ufw enable', o te quedarás bloqueado fuera de tu servidor remoto!"
            )
        ),
        "adv_security_2" to listOf(
            theory(
                title = "🚨 Bloqueo Anti Fuerza Bruta: fail2ban",
                concept = "`fail2ban` monitorea continuamente archivos de log (`/var/log/auth.log`) en busca de intentos fallidos de autenticación SSH. Si una IP supera el límite configurado (ej: 5 intentos en 10 minutos), agrega automáticamente una regla a iptables para bloquear esa IP durante horas o días.",
                codeSnippet = "sudo fail2ban-client status sshd",
                outputSnippet = "Status for the jail: sshd\n|- Filter\n|  `- Currently failed: 2\n`- Actions\n   |- Currently banned: 1\n   `- Banned IP list:   198.51.100.24",
                proTip = "💡 Puedes desbanear manualmente una IP bloqueada por error con: 'sudo fail2ban-client set sshd unbanip <IP>'."
            )
        ),
        "adv_security_3" to listOf(
            theory(
                title = "🔑 Permisos Especiales: SUID, SGID y Sticky Bit",
                concept = "Permisos avanzados para casos de seguridad específicos:\n• **SUID (`chmod 4755` o `u+s`)**: El archivo se ejecuta con los privilegios del usuario dueño (ej: `/usr/bin/passwd` corre como root para poder escribir en `/etc/shadow`).\n• **SGID (`chmod 2755` o `g+s`)**: Nuevos archivos creados en la carpeta heredan el grupo padre.\n• **Sticky Bit (`chmod 1777` o `+t`)**: En `/tmp`, cualquiera puede escribir pero SOLO el dueño puede borrar su propio archivo.",
                codeSnippet = "ls -ld /tmp /usr/bin/passwd",
                outputSnippet = "drwxrwxrwt 14 root root 4096 Oct 30 10:00 /tmp\n-rwsr-xr-x  1 root root 68208 Mar 14  2024 /usr/bin/passwd",
                proTip = "💡 Audita regularmente binarios con SUID en tu servidor con: 'find / -perm -4000 -type f 2>/dev/null'."
            )
        ),
        "adv_docker_1" to listOf(
            theory(
                title = "🐳 Contenedores en Producción: docker run",
                concept = "Docker aísla aplicaciones empaquetándolas con sus dependencias:\n• `docker run -d -p 8080:80 --name mi_web nginx`:\n  - `-d` (detached): Corre en segundo plano sin ocupar la terminal.\n  - `-p 8080:80`: Mapea el puerto del host (8080) al puerto interno del contenedor (80).\n  - `--name`: Asigna un nombre amigable.\n  - `-v /host/datos:/datos`: Monta un volumen persistente.",
                codeSnippet = "docker run -d --name cache -p 6379:6379 redis:alpine",
                outputSnippet = "9f8e7d6c5b4a... (Contenedor creado y corriendo)",
                proTip = "💡 Agrega '--restart unless-stopped' para que Docker levante automáticamente el contenedor si el servidor se reinicia."
            )
        ),
        "adv_docker_2" to listOf(
            theory(
                title = "🕹️ Inspección y Ejecución: docker ps y exec",
                concept = "• `docker ps`: Lista contenedores en ejecución.\n• `docker ps -a`: Muestra todos los contenedores (incluyendo los apagados o con error).\n• `docker logs -f <nombre>`: Sigue los logs de la app dentro del contenedor.\n• `docker exec -it <nombre> bash`: Abre una shell interactiva dentro del contenedor vivo.",
                codeSnippet = "docker ps --format \"table {{.ID}}\t{{.Image}}\t{{.Status}}\"",
                outputSnippet = "CONTAINER ID   IMAGE          STATUS\n9f8e7d6c5b4a   redis:alpine   Up 25 minutes",
                proTip = "💡 Para limpiar imágenes viejas y contenedores huérfanos sin uso, ejecuta 'docker system prune -f'."
            )
        ),
        "adv_docker_3" to listOf(
            theory(
                title = "🎼 Orquestación Local: docker-compose",
                concept = "En lugar de escribir comandos `docker run` larguísimos, defines tu infraestructura multi-servicio en un archivo declarativo `docker-compose.yml`:\n• `docker compose up -d`: Descarga imágenes, crea redes internas y levanta todos los servicios en background.\n• `docker compose down`: Apaga y destruye los contenedores preservando los volúmenes.\n• `docker compose restart`: Reinicia la pila completa.",
                codeSnippet = "docker compose up -d",
                outputSnippet = "[+] Running 3/3\n ✔ Network app_default    Created\n ✔ Container app-db-1     Started\n ✔ Container app-web-1    Started",
                proTip = "💡 En Docker Compose moderno, usa 'docker compose' (con espacio) en lugar del viejo ejecutable 'docker-compose'."
            )
        ),
        "adv_network_1" to listOf(
            theory(
                title = "🌐 Diagnóstico de Sockets: ss vs netstat",
                concept = "Para verificar qué proceso está escuchando en qué puerto, `ss` lee directamente del kernel siendo infinitamente más rápido que `netstat` en servidores con miles de conexiones:\n• `ss -tulpn`: Muestra puertos abiertos con PID.\n• `ss -s`: Resumen global de estadísticas de sockets (TCP establecidos, sockets timewait).",
                codeSnippet = "ss -s",
                outputSnippet = "Total: 420\nTCP:   45 (estab 12, closed 18, orphaned 0, timewait 15)",
                proTip = "💡 Si 'ss' muestra el puerto en LISTEN pero no puedes conectar desde fuera, revisa el cortafuegos (ufw/iptables) o el bind address (0.0.0.0 vs 127.0.0.1)."
            )
        ),
        "adv_network_2" to listOf(
            theory(
                title = "🛰️ Resolución DNS Avanzada: dig y traceroute",
                concept = "• `dig +noall +answer midominio.com A`: Consulta únicamente la respuesta limpia del registro A (IPv4).\n• `dig @8.8.8.8 midominio.com`: Consulta directamente a los servidores de Google omitiendo tu caché local.\n• `traceroute -I midominio.com`: Usa paquetes ICMP para rastrear cada router del camino.",
                codeSnippet = "dig +short MX google.com",
                outputSnippet = "10 smtp.google.com.",
                proTip = "💡 Si sospechas que un proveedor DNS está desactualizado, consulta directamente a los servidores autoritativos con 'dig @ns1.proveedor.com'."
            )
        ),
        "adv_logs_1" to listOf(
            theory(
                title = "⏰ Automatización Programada: cron y crontab",
                concept = "El demonio `cron` ejecuta comandos de forma programada periódicamente. Cada usuario gestiona su tabla con `crontab -e`.\nLa sintaxis se basa en 5 campos de tiempo:\n`[minuto] [hora] [día del mes] [mes] [día de la semana]`\n• `0 2 * * * /backup.sh`: Corre todos los días a las 02:00 AM.\n• `*/15 * * * *`: Cada 15 minutos.\n• `0 0 * * 0`: Todos los domingos a medianoche.",
                codeSnippet = "crontab -l",
                outputSnippet = "0 3 * * * /opt/scripts/backup_db.sh >> /var/log/backup.log 2>&1",
                proTip = "💡 cron ejecuta con un \$PATH mínimo. Usa SIEMPRE rutas absolutas para todos los comandos y binarios dentro de tu crontab."
            )
        ),
        "adv_logs_2" to listOf(
            theory(
                title = "🔄 Rotación de Bitácoras: logrotate",
                concept = "Sin mantenimiento, un servidor web colapsaría el disco duro con archivos de log de decenas de Gigabytes. `logrotate` se ejecuta diariamente desde cron:\n• Lee archivos de configuración en `/etc/logrotate.d/nginx`.\n• Rota los logs (`access.log` → `access.log.1`).\n• Comprime los anteriores con gzip (`access.log.2.gz`).\n• Elimina bitácoras con más de N días o semanas.",
                codeSnippet = "sudo logrotate -d /etc/logrotate.d/nginx",
                outputSnippet = "reading config file /etc/logrotate.d/nginx\nAllocating hash table for state file, size 64 entries\nHandling 1 logs...",
                proTip = "💡 Usa '-d' (debug) para simular qué haría logrotate sin modificar ningún archivo real en disco."
            )
        ),
        "checkpoint_advanced" to listOf(
            theory(
                title = "🏆 Checkpoint Nivel Avanzado: Evaluación de Maestría",
                concept = "¡Has alcanzado el dominio de ingeniería avanzada en Linux! En este examen integral pondrás a prueba tu habilidad construyendo scripts de automatización Bash, controlando demonios y servicios con systemctl, configurando cortafuegos con UFW y gestionando contenedores con Docker.",
                codeSnippet = "echo \"¡Listo para el Checkpoint de Nivel Avanzado!\"",
                outputSnippet = "¡Listo para el Checkpoint de Nivel Avanzado!",
                proTip = "💡 Atención al código de salida (\$?), a los parámetros posicionales (\$1, \$@) y a las banderas de systemctl y docker."
            )
        )
    )
}
