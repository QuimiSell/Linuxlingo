package com.linuxlingo.app.data

import com.linuxlingo.app.engine.terminal.VirtualDirectory
import com.linuxlingo.app.engine.terminal.VirtualFile
import com.linuxlingo.app.engine.terminal.VirtualLinuxEngine
import com.linuxlingo.app.engine.terminal.VirtualProcess
import com.linuxlingo.app.engine.terminal.toPsStart

data class SysAdminMission(
    val id: String,
    val title: String,
    val category: String,
    val difficulty: String,
    val emoji: String,
    val xpReward: Int,
    val scenario: String,
    val objective: String,
    val hint: String,
    val solutionExplanation: String,
    val setup: (VirtualLinuxEngine) -> Unit,
    val isResolved: (VirtualLinuxEngine) -> Boolean
)

object SysAdminMissions {

    val allMissions: List<SysAdminMission> = listOf(
        SysAdminMission(
            id = "mission_nginx_lock",
            title = "Servidor Web Bloqueado",
            category = "Rescate de Servidor",
            difficulty = "Básico",
            emoji = "🚨",
            xpReward = 40,
            scenario = "Los clientes reportan que Nginx no puede arrancar tras un reinicio inesperado. Un archivo socket de bloqueo huérfano en /tmp está impidiendo el inicio.",
            objective = "Encuentra el archivo de bloqueo '/tmp/nginx.lock' y elimínalo usando 'sudo rm': lo creó root y /tmp protege los archivos ajenos.",
            hint = "Verifica los archivos en /tmp con 'ls /tmp' y luego bórralo con 'sudo rm /tmp/nginx.lock'.",
            solutionExplanation = "Cuando un daemon crashea, puede dejar archivos .lock o .pid residuales que impiden arrancar nuevas instancias.",
            setup = { engine ->
                val tmp = engine.fs.findNode("/tmp") as? VirtualDirectory ?: engine.fs.mkdirPath("/tmp")
                engine.fs.touch(tmp, "nginx.lock", "pid=620\nstatus=locked\n", owner = "root", group = "root")
            },
            isResolved = { engine ->
                engine.fs.findNode("/tmp/nginx.lock") == null
            }
        ),

        SysAdminMission(
            id = "mission_disk_full",
            title = "Alerta 100% Disco Lleno",
            category = "Almacenamiento",
            difficulty = "Básico",
            emoji = "💾",
            xpReward = 45,
            scenario = "El monitor de Prometheus arrojó alerta crítica: el disco está casi al 100% de capacidad debido a un log descontrolado en /var/log.",
            objective = "Inspecciona /var/log, identifica el log desbordado 'crash_dump.log' y elimínalo o vacíalo con sudo para liberar espacio.",
            hint = "Usa 'ls -lh /var/log' para ver los tamaños y elimina el responsable con 'sudo rm', o vacíalo con 'sudo truncate -s 0'.",
            solutionExplanation = "La rotación de logs (logrotate) previene que archivos como crash_dump.log saturen las particiones del sistema.",
            setup = { engine ->
                val logDir = engine.fs.findNode("/var/log") as? VirtualDirectory ?: engine.fs.mkdirPath("/var/log")
                engine.fs.touch(logDir, "crash_dump.log", "ERROR: core dumped...\n".repeat(500), owner = "root", group = "root")
            },
            isResolved = { engine ->
                // El objetivo admite eliminarlo o vaciarlo
                val log = engine.fs.findNode("/var/log/crash_dump.log")
                log == null || (log as? VirtualFile)?.content?.isBlank() == true
            }
        ),

        SysAdminMission(
            id = "mission_rogue_miner",
            title = "Proceso Minero Rogue",
            category = "Seguridad",
            difficulty = "Intermedio",
            emoji = "⛏️",
            xpReward = 50,
            scenario = "La CPU del servidor está al 100% continuamente. El equipo de ciberseguridad sospecha de un binario minero no autorizado en segundo plano.",
            objective = "Usa 'ps aux' para encontrar el proceso minero, anota su PID y termínalo inmediatamente con 'sudo kill -9 <PID>': es de otro usuario.",
            hint = "Ejecuta 'ps aux' o 'ps aux | grep miner' para localizar el PID del proceso 'xmrig_miner', luego usa 'sudo kill -9 <PID>'.",
            solutionExplanation = "Los procesos rebeldes que consumen recursos deben terminarse con SIGKILL (-9) si no responden a la señal amable de terminación.",
            setup = { engine ->
                engine.processTable.addProcess(
                    VirtualProcess(
                        pid = 777,
                        user = "nobody",
                        cpu = 98.5,
                        mem = 12.4,
                        vsz = 89000,
                        rss = 45000,
                        tty = "?",
                        stat = "R",
                        start = engine.now().minusHours(2).toPsStart(engine.now()),
                        time = "118:12",
                        command = "./xmrig_miner --stratum=pool.supportxmr.com",
                        isProtected = false
                    )
                )
            },
            isResolved = { engine ->
                engine.processTable.findByPid(777) == null
            }
        ),

        SysAdminMission(
            id = "mission_shadow_permissions",
            title = "Fuga de Seguridad en /etc/shadow",
            category = "Hardening",
            difficulty = "Avanzado",
            emoji = "🛡️",
            xpReward = 60,
            scenario = "Un administrador descuidado ejecutó 'chmod 777' en archivos críticos del sistema. El archivo '/etc/shadow' (que contiene los hashes de contraseñas) ahora es legible por cualquier usuario.",
            objective = "Restaura la seguridad cambiando los permisos de '/etc/shadow' a 600 (o 640) usando 'sudo chmod 600 /etc/shadow'.",
            hint = "El archivo es de root: ejecuta 'sudo chmod 600 /etc/shadow' o 'sudo chmod 640 /etc/shadow' para blindarlo.",
            solutionExplanation = "/etc/shadow NUNCA debe ser legible por usuarios normales. Sus permisos estrictos deben ser 0600 (rw-------) o 0640 propiedad de root:shadow.",
            setup = { engine ->
                val shadow = engine.fs.findNode("/etc/shadow")
                if (shadow != null) {
                    shadow.permissions = 0x1FF // 0777 octal
                }
            },
            isResolved = { engine ->
                val shadow = engine.fs.findNode("/etc/shadow")
                shadow != null && (shadow.permissions == 0x180 || shadow.permissions == 0x1A0) // 0600 or 0640
            }
        ),

        SysAdminMission(
            id = "mission_deploy_script",
            title = "Script de Despliegue Inerte",
            category = "DevOps",
            difficulty = "Básico",
            emoji = "🚀",
            xpReward = 40,
            scenario = "El pipeline de integración continua falló con 'Permission denied' al intentar ejecutar el script de despliegue en /home/usuario/proyectos/deploy.sh.",
            objective = "Otorga permisos de ejecución al script 'deploy.sh' en /home/usuario/proyectos usando 'chmod +x' o 'chmod 755'.",
            hint = "Navega a proyectos con 'cd proyectos' y ejecuta 'chmod +x deploy.sh'.",
            solutionExplanation = "En Linux, los archivos recién creados suelen carecer del bit de ejecución (x). Es obligatorio añadirlo con chmod +x.",
            setup = { engine ->
                val proyectos = engine.fs.findNode("/home/usuario/proyectos") as? VirtualDirectory
                    ?: engine.fs.mkdirPath("/home/usuario/proyectos")
                engine.fs.touch(proyectos, "deploy.sh", "#!/bin/bash\necho 'Desplegando versión 2.5...'\n", permissions = 0x1A4)
            },
            isResolved = { engine ->
                val script = engine.fs.findNode("/home/usuario/proyectos/deploy.sh")
                script != null && (script.permissions and 0x49 != 0) // has executable bit set
            }
        ),

        SysAdminMission(
            id = "mission_hidden_ssh_key",
            title = "Fuga de Credencial SSH",
            category = "Forense",
            difficulty = "Avanzado",
            emoji = "🕵️",
            xpReward = 65,
            scenario = "Se sospecha que un atacante dejó una copia de una clave SSH privada oculta en el directorio /tmp llamada '.stolen_key'.",
            objective = "Localiza el archivo oculto en /tmp y elimínalo permanentemente con 'sudo rm /tmp/.stolen_key'.",
            hint = "Los archivos que empiezan por '.' son ocultos. Usa 'ls -la /tmp' para verlos y bórralo con 'sudo rm': pertenece a www-data, la cuenta por la que entró.",
            solutionExplanation = "Los atacantes frecuentemente esconden artefactos maliciosos usando prefijos de punto (.) en directorios con permiso de escritura pública como /tmp.",
            setup = { engine ->
                val tmp = engine.fs.findNode("/tmp") as? VirtualDirectory ?: engine.fs.mkdirPath("/tmp")
                engine.fs.touch(tmp, ".stolen_key", "-----BEGIN OPENSSH PRIVATE KEY-----\nsecret_token_1234\n-----END OPENSSH PRIVATE KEY-----\n", permissions = 0x180, owner = "www-data", group = "www-data")
            },
            isResolved = { engine ->
                engine.fs.findNode("/tmp/.stolen_key") == null
            }
        )
    )

    fun getById(id: String): SysAdminMission? = allMissions.find { it.id == id }
}
