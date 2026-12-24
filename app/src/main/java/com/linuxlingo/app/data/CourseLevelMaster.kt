package com.linuxlingo.app.data

object CourseLevelMaster {
    val level = CourseLevel(
        id = CourseData.LEVEL_MASTER,
        title = "Maestría",
        subtitle = "Kernel Internals & Google SRE",
        emoji = "🎓",
        units = listOf(
            CourseUnit(
                id = "master_kernel",
                title = "Kernel Internals y Syscalls",
                emoji = "🧠",
                description = "Llamadas al sistema, arquitectura del kernel, /proc y /sys a bajo nivel",
                lessons = emptyList()
            ),
            CourseUnit(
                id = "master_tracing",
                title = "Tracing y Observabilidad (strace & eBPF)",
                emoji = "🔬",
                description = "Depuración sin código fuente, strace, lsof, perf y bpftrace",
                lessons = emptyList()
            ),
            CourseUnit(
                id = "master_containers",
                title = "Namespaces y cgroups v2",
                emoji = "📦",
                description = "Construyendo contenedores desde cero sin Docker usando unshare y cgroups",
                lessons = emptyList()
            ),
            CourseUnit(
                id = "master_memory",
                title = "Gestión de Memoria y OOM Killer",
                emoji = "⚡",
                description = "Page Cache, VFS, Inodes, swapiness y el algoritmo del OOM Killer",
                lessons = emptyList()
            ),
            CourseUnit(
                id = "master_network",
                title = "Networking Profundo y TCP Kernel",
                emoji = "🌐",
                description = "TIME_WAIT, tcpdump, socket buffers y tuning de sysctl",
                lessons = emptyList()
            ),
            CourseUnit(
                id = "master_capstone",
                title = "Examen Final de Maestría",
                emoji = "👑",
                description = "Certificación definitiva Linux SRE Master",
                lessons = listOf(
                    Lesson(
                        id = CourseData.CHECKPOINT_MASTER,
                        title = "Certificación Linux Master",
                        description = "Demuestra tu dominio absoluto de Linux Kernel, SysAdmin y SRE",
                        xpReward = 150,
                        type = LessonType.CHECKPOINT,
                        questions = listOf(
                            QuestionBuilders.mc("¿Cuál es la función principal de una syscall en Linux?", "Permitir a un proceso de usuario solicitar servicios privilegiados al kernel", "Reiniciar la terminal", "Borrar memoria caché", "Descargar paquetes de internet", "Las syscalls (como read, write, open, clone) son la única puerta de entrada al espacio de kernel."),
                            QuestionBuilders.cmd("Ejecuta strace para interceptar las syscalls del comando ls:", listOf("strace ls", "strace -c ls"), "strace ls", "strace muestra cada llamada al sistema invocada por el proceso."),
                            QuestionBuilders.mc("¿Qué subsistema del kernel se encarga de forzar el cierre de procesos cuando se agota la memoria física y swap?", "OOM Killer (Out Of Memory Killer)", "Systemd", "Cron", "Bash", "El OOM Killer evalúa oom_score y termina el proceso más costoso para preservar el sistema."),
                            QuestionBuilders.cmd("Inspecciona la configuración del scheduler y parámetros de memoria del kernel con sysctl:", listOf("sysctl -a", "sudo sysctl -a"), "sysctl -a", "sysctl permite consultar y tunear parámetros del kernel en caliente."),
                            QuestionBuilders.mc("¿Qué tecnología moderna permite ejecutar programas en el kernel sin modificar su código fuente ni cargar módulos tradicionales?", "eBPF (Extended Berkeley Packet Filter)", "Telnet", "FTP", "Samba", "eBPF revoluciona la observabilidad, seguridad y networking de Linux en producción."),
                            QuestionBuilders.matchCommand("Herramienta para rastrear llamadas al sistema en tiempo real", "strace", "top", "lsof", "cat", "strace es indispensable para diagnóstico avanzado."),
                            QuestionBuilders.cmd("Muestra los descriptores de archivos abiertos en el sistema:", listOf("lsof", "sudo lsof"), "lsof", "lsof (List Open Files) muestra sockets, pipes y archivos bloqueados.")
                        )
                    )
                )
            )
        )
    )
}
