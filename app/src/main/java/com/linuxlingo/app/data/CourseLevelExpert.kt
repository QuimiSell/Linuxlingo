package com.linuxlingo.app.data

import com.linuxlingo.app.data.QuestionBuilders.cmd
import com.linuxlingo.app.data.QuestionBuilders.fillFlag
import com.linuxlingo.app.data.QuestionBuilders.matchCommand
import com.linuxlingo.app.data.QuestionBuilders.mc
import com.linuxlingo.app.data.QuestionBuilders.predictOutput

object CourseLevelExpert {
    val level = CourseLevel(
        id = "level_expert",
        title = "Experto",
        subtitle = "Seguridad, K8s y automatización",
        emoji = "🔐",
        units = listOf(
            CourseUnit(
                id = "expert_sec",
                title = "Seguridad avanzada",
                emoji = "🔒",
                description = "Hardening, SELinux y auditoría",
                lessons = listOf(
                    Lesson(
                        id = "expert_sec_1",
                        title = "Hardening SSH",
                        description = "Fortalece el acceso remoto por SSH",
                        xpReward = 15,
                        questions = listOf(
                            mc(
                                "¿Dónde se configura el servidor SSH en Linux?",
                                "/etc/ssh/sshd_config",
                                "/etc/ssh/ssh_config",
                                "/var/log/ssh/",
                                "/home/.ssh/config",
                                "sshd_config configura el daemon SSH del servidor. ssh_config es para el cliente."
                            ),
                            mc(
                                "¿Qué efecto tiene PermitRootLogin no en sshd_config?",
                                "Impide el login directo como root por SSH",
                                "Permite root solo con clave pública",
                                "Reinicia el servicio SSH automáticamente",
                                "Desactiva el puerto 22",
                                "PermitRootLogin no bloquea acceso root directo, una práctica esencial de hardening."
                            ),
                            mc(
                                "¿Qué hace PasswordAuthentication no en sshd_config?",
                                "Desactiva login por contraseña (solo claves u otros métodos)",
                                "Desactiva todas las conexiones SSH",
                                "Cambia el puerto SSH a 2222",
                                "Elimina usuarios del sistema",
                                "Con PasswordAuthentication no solo se permiten claves SSH u otros métodos seguros."
                            ),
                            cmd(
                                "Escribe el comando para generar un par de claves SSH RSA de 4096 bits:",
                                listOf(
                                    "ssh-keygen -t rsa -b 4096",
                                    "ssh-keygen -t rsa -b 4096 -f ~/.ssh/id_rsa"
                                ),
                                "ssh-keygen -t rsa -b 4096",
                                "ssh-keygen crea la clave privada y pública. -t tipo, -b bits."
                            ),
                            mc(
                                "¿Cómo complementa fail2ban al hardening de SSH?",
                                "Banea IPs tras intentos fallidos repetidos analizando logs de sshd",
                                "Genera claves SSH automáticamente",
                                "Reemplaza sshd_config",
                                "Cifra las sesiones SSH con GPG",
                                "fail2ban protege SSH bloqueando IPs maliciosas tras detectar brute force en logs."
                            ),
                            mc(
                                "¿Qué hace la directiva 'Port' en sshd_config?",
                                "Cambia el puerto por defecto en el que escucha el servidor SSH",
                                "Limita el ancho de banda del puerto SSH",
                                "Redirige puertos locales a puertos remotos",
                                "Bloquea puertos no seguros",
                                "Cambiar el puerto por defecto (22) puede reducir ataques automatizados de fuerza bruta."
                            ),
                            mc(
                                "¿Para qué sirve 'AllowUsers' en sshd_config?",
                                "Permite el acceso SSH solo a los usuarios especificados",
                                "Crea nuevos usuarios en el sistema",
                                "Otorga permisos de sudo a los usuarios",
                                "Permite a los usuarios cambiar su contraseña",
                                "AllowUsers es una lista blanca; solo los usuarios mencionados pueden iniciar sesión por SSH."
                            ),
                            cmd(
                                "Escribe el comando para verificar la sintaxis de sshd_config sin reiniciar el servicio:",
                                listOf("sshd -t", "sudo sshd -t"),
                                "sshd -t",
                                "La opción -t (test) verifica la validez del archivo de configuración de sshd."
                            ),
                            mc(
                                "¿Qué hace 'MaxAuthTries' en sshd_config?",
                                "Limita el número máximo de intentos de autenticación por conexión",
                                "Aumenta la longitud mínima de las contraseñas",
                                "Limita la cantidad de sesiones simultáneas",
                                "Limita el tiempo de conexión activa",
                                "Reducir MaxAuthTries ayuda a mitigar ataques de fuerza bruta al desconectar antes al atacante."
                            ),
                            predictOutput(
                                "Si sshd_config tiene 'PermitEmptyPasswords no', ¿qué pasará si un usuario sin contraseña intenta entrar?",
                                "El acceso será denegado",
                                "El servidor SSH fallará",
                                "Se le pedirá crear una contraseña",
                                "Se permitirá el acceso si es root",
                                "PermitEmptyPasswords no evita el login de cuentas que no tienen contraseña configurada."
                            ),
                            matchCommand(
                                "Asocia cada directiva de sshd_config con su propósito:",
                                mapOf(
                                    "PermitRootLogin" to "Controla el acceso directo del superusuario",
                                    "PasswordAuthentication" to "Habilita/deshabilita login por clave",
                                    "AllowUsers" to "Lista blanca de usuarios permitidos",
                                    "Port" to "Define el puerto de escucha"
                                ),
                                "Estas directivas son pilares del hardening de SSH."
                            ),
                            fillFlag(
                                "Completa el comando para generar una clave Ed25519 (recomendada por seguridad): ssh-keygen ___ ed25519",
                                "-t",
                                listOf("-t"),
                                "Usa -t para especificar el tipo",
                                "Ed25519 es más seguro y rápido que RSA."
                            ),
                            mc(
                                "¿Qué es ssh-agent?",
                                "Un programa que mantiene claves privadas en memoria para no pedir la frase de paso constantemente",
                                "Un sistema de prevención de intrusos",
                                "El demonio del servidor SSH",
                                "Un cliente SSH para Windows",
                                "ssh-agent facilita el uso de claves con frase de paso sin comprometer la comodidad."
                            ),
                            mc(
                                "¿Qué hace ssh-copy-id?",
                                "Copia la clave pública local al archivo authorized_keys del servidor remoto",
                                "Clona el repositorio SSH",
                                "Copia archivos por SCP",
                                "Descarga la clave privada remota",
                                "Es la forma más segura y rápida de instalar tu clave pública en un servidor."
                            ),
                            cmd(
                                "Escribe el comando para reiniciar el servicio SSH en systemd:",
                                listOf("sudo systemctl restart sshd", "sudo systemctl restart ssh", "systemctl restart sshd"),
                                "systemctl restart sshd",
                                "Tras editar sshd_config, es necesario reiniciar o recargar el servicio."
                            )
                        )
                    ),
                    Lesson(
                        id = "expert_sec_2",
                        title = "SELinux y AppArmor",
                        description = "Mandatos de acceso obligatorio en Linux",
                        xpReward = 15,
                        questions = listOf(
                            mc(
                                "¿Qué muestra el comando getenforce?",
                                "El modo actual de SELinux (Enforcing, Permissive o Disabled)",
                                "Los permisos de un archivo",
                                "El estado de AppArmor",
                                "Las reglas de iptables activas",
                                "getenforce devuelve Enforcing, Permissive o Disabled según el estado de SELinux."
                            ),
                            cmd(
                                "Escribe el comando para poner SELinux en modo Permissive temporalmente:",
                                listOf("sudo setenforce 0", "setenforce 0"),
                                "setenforce 0",
                                "setenforce 0 = Permissive (solo registra). setenforce 1 = Enforcing."
                            ),
                            mc(
                                "¿Qué muestra aa-status?",
                                "El estado de AppArmor: perfiles cargados y en modo enforce",
                                "El estado de SELinux",
                                "Los puertos abiertos del sistema",
                                "Los usuarios con sudo",
                                "aa-status lista perfiles AppArmor activos y si están en enforce o complain."
                            ),
                            cmd(
                                "Escribe el comando para cambiar el contexto SELinux de 'app.conf' a httpd_sys_content_t:",
                                listOf(
                                    "sudo chcon -t httpd_sys_content_t app.conf",
                                    "chcon -t httpd_sys_content_t app.conf"
                                ),
                                "chcon -t tipo_contexto archivo",
                                "chcon cambia el contexto SELinux de un archivo. restorecon restaura el contexto por defecto."
                            ),
                            cmd(
                                "Escribe el comando para restaurar contextos SELinux por defecto en /var/www:",
                                listOf(
                                    "sudo restorecon -Rv /var/www",
                                    "restorecon -Rv /var/www"
                                ),
                                "restorecon -Rv + ruta",
                                "restorecon -Rv recorre (-R) y muestra cambios (-v) aplicando contextos del policy."
                            ),
                            mc(
                                "¿Qué comando muestra el estado detallado de SELinux, incluyendo políticas y modo?",
                                "sestatus",
                                "getenforce",
                                "semanage",
                                "selinux-status",
                                "sestatus proporciona información más detallada que getenforce, incluyendo el punto de montaje de SELinux."
                            ),
                            mc(
                                "¿Qué es 'audit2allow' en SELinux?",
                                "Una herramienta que genera reglas de políticas a partir de mensajes de denegación en los logs",
                                "Un comando para deshabilitar la auditoría",
                                "Un módulo del kernel para red",
                                "Un sistema de control de versiones",
                                "audit2allow lee logs de auditd y crea módulos de políticas para permitir acciones bloqueadas."
                            ),
                            fillFlag(
                                "Completa el comando para ver denegaciones de SELinux en los logs usando ausearch: ausearch -m ___",
                                "AVC",
                                listOf("AVC"),
                                "Las denegaciones se marcan como Access Vector Cache",
                                "Los mensajes AVC indican bloqueos de SELinux."
                            ),
                            cmd(
                                "Escribe el comando para poner un perfil de AppArmor en modo de queja (complain) 'usr.sbin.nginx':",
                                listOf("sudo aa-complain usr.sbin.nginx", "aa-complain usr.sbin.nginx"),
                                "aa-complain perfil",
                                "El modo complain no bloquea acciones, pero registra violaciones a la política."
                            ),
                            cmd(
                                "Escribe el comando para poner un perfil de AppArmor en modo restrictivo (enforce) 'usr.sbin.nginx':",
                                listOf("sudo aa-enforce usr.sbin.nginx", "aa-enforce usr.sbin.nginx"),
                                "aa-enforce perfil",
                                "El modo enforce aplica las restricciones del perfil y bloquea violaciones."
                            ),
                            mc(
                                "¿Qué comando gestiona configuraciones de SELinux como booleanos y mapeo de puertos?",
                                "semanage",
                                "setsebool",
                                "chcon",
                                "apparmor_parser",
                                "semanage es la herramienta principal de gestión para configurar políticas SELinux persistentes."
                            ),
                            predictOutput(
                                "Si cambias el contexto de un archivo con 'chcon' y luego ejecutas 'restorecon', ¿qué ocurre?",
                                "El archivo vuelve al contexto definido por defecto en la política de SELinux",
                                "El archivo mantiene el contexto modificado",
                                "El archivo se elimina",
                                "El sistema entra en kernel panic",
                                "restorecon lee la política y sobreescribe cualquier cambio manual hecho con chcon."
                            ),
                            matchCommand(
                                "Asocia el comando de SELinux con su acción:",
                                mapOf(
                                    "getenforce" to "Muestra el modo actual",
                                    "setenforce" to "Cambia el modo temporalmente",
                                    "sestatus" to "Muestra estado detallado",
                                    "semanage" to "Gestiona políticas persistentes"
                                ),
                                "Conocer estas herramientas es clave para administrar SELinux."
                            ),
                            mc(
                                "¿Dónde se configura permanentemente el modo de SELinux (Enforcing, Permissive, Disabled)?",
                                "/etc/selinux/config",
                                "/etc/sysconfig/selinux",
                                "/etc/selinux.conf",
                                "/boot/grub/grub.cfg",
                                "Editar este archivo requiere un reinicio para que los cambios surtan efecto, especialmente al habilitar/deshabilitar."
                            ),
                            cmd(
                                "Escribe el comando para ver todos los booleanos de SELinux y su estado:",
                                listOf("getsebool -a", "sudo getsebool -a"),
                                "getsebool -a",
                                "Los booleanos permiten cambiar políticas de SELinux en tiempo de ejecución sin compilar nuevas reglas."
                            )
                        )
                    ),
                    Lesson(
                        id = "expert_sec_3",
                        title = "Cifrado y auditoría",
                        description = "openssl, GPG, auditd y escaneo con nmap",
                        xpReward = 20,
                        questions = listOf(
                            mc(
                                "¿Qué hace openssl genrsa -out clave.pem 2048?",
                                "Genera una clave privada RSA de 2048 bits en clave.pem",
                                "Cifra un archivo con RSA",
                                "Verifica un certificado SSL",
                                "Genera un hash SHA-256",
                                "openssl genrsa crea claves privadas. openssl req crea solicitudes de certificado."
                            ),
                            cmd(
                                "Escribe el comando para listar las claves públicas GPG del usuario:",
                                listOf("gpg --list-keys", "gpg -k", "gpg --list-public-keys"),
                                "gpg --list-keys o gpg -k",
                                "gpg --list-keys muestra claves públicas. gpg --list-secret-keys para privadas."
                            ),
                            mc(
                                "¿Qué es auditd en Linux?",
                                "El demonio que registra eventos de auditoría del sistema",
                                "Un antivirus de red",
                                "Un gestor de certificados SSL",
                                "Un firewall de aplicación",
                                "auditd (Linux Audit) registra accesos a archivos, cambios de permisos y eventos de seguridad."
                            ),
                            cmd(
                                "Escribe el comando para buscar eventos de auditoría de las últimas 24 horas:",
                                listOf(
                                    "sudo ausearch -ts today",
                                    "ausearch -ts today",
                                    "sudo ausearch -ts recent"
                                ),
                                "ausearch -ts today",
                                "ausearch consulta logs de auditd. -ts today filtra desde hoy."
                            ),
                            mc(
                                "¿Qué hace nmap -sV 192.168.1.1?",
                                "Escanea el host e intenta detectar versiones de servicios en puertos abiertos",
                                "Cifra el tráfico hacia ese host",
                                "Instala un agente de auditoría",
                                "Bloquea el host en el firewall",
                                "nmap escanea puertos. -sV detecta versiones de servicios. -sS hace SYN scan."
                            ),
                            mc(
                                "¿Para qué se utiliza 'openssl req -new -key privada.pem -out csr.pem'?",
                                "Para generar una solicitud de firma de certificado (CSR)",
                                "Para firmar un certificado autofirmado",
                                "Para cifrar un archivo",
                                "Para cambiar la contraseña de una clave",
                                "El CSR se envía a una Autoridad Certificadora (CA) para obtener un certificado SSL válido."
                            ),
                            cmd(
                                "Escribe el comando para cifrar simétricamente un archivo 'doc.txt' usando gpg:",
                                listOf("gpg -c doc.txt", "gpg --symmetric doc.txt"),
                                "gpg -c archivo",
                                "Esto creará doc.txt.gpg cifrado con una contraseña, sin necesidad de claves públicas."
                            ),
                            cmd(
                                "Escribe el comando para descifrar 'doc.txt.gpg' con gpg:",
                                listOf("gpg -d doc.txt.gpg", "gpg --decrypt doc.txt.gpg"),
                                "gpg -d archivo",
                                "Te pedirá la contraseña (o la clave privada si fue cifrado asimétricamente) y mostrará el contenido."
                            ),
                            mc(
                                "En nmap, ¿qué hace la opción '-O'?",
                                "Intenta detectar el sistema operativo del objetivo",
                                "Realiza un escaneo de puertos UDP",
                                "Oculta la IP de origen",
                                "Omite el descubrimiento de host (ping)",
                                "La detección de OS (-O) analiza cómo la pila TCP/IP del objetivo responde a ciertos paquetes."
                            ),
                            mc(
                                "¿Qué hace la opción '-A' en nmap?",
                                "Habilita detección de OS, versión, escaneo de scripts y traceroute (Agresivo)",
                                "Analiza todo el tráfico de la red",
                                "Realiza un escaneo anónimo",
                                "Ataca los puertos descubiertos",
                                "-A es un escaneo exhaustivo ('agresivo') muy útil para auditorías rápidas."
                            ),
                            fillFlag(
                                "Completa el comando para escanear un puerto específico (ej. 80) con nmap: nmap ___ 80 localhost",
                                "-p",
                                listOf("-p"),
                                "-p indica el o los puertos a escanear",
                                "Puedes usar -p 80,443 o rangos como -p 1-1024."
                            ),
                            mc(
                                "¿Qué herramienta permite crear reglas personalizadas para auditd?",
                                "auditctl",
                                "ausearch",
                                "aureport",
                                "iptables",
                                "auditctl se usa para añadir, borrar o listar reglas en tiempo real. Las reglas permanentes van en /etc/audit/audit.rules."
                            ),
                            matchCommand(
                                "Asocia la herramienta con su función:",
                                mapOf(
                                    "auditd" to "Demonio que registra eventos",
                                    "ausearch" to "Busca en los logs de auditoría",
                                    "aureport" to "Genera resúmenes de auditoría",
                                    "auditctl" to "Configura reglas del kernel"
                                ),
                                "Este es el ecosistema principal del framework de auditoría de Linux."
                            ),
                            cmd(
                                "Escribe el comando para generar un resumen de eventos de auditoría (reporte):",
                                listOf("aureport", "sudo aureport"),
                                "aureport",
                                "aureport resume los logs de auditd, por ejemplo, intentos de login fallidos."
                            ),
                            predictOutput(
                                "Si ejecutas 'nmap -sn 192.168.1.0/24', ¿qué hará nmap?",
                                "Descubrirá qué hosts están vivos en la red sin escanear puertos (Ping Scan)",
                                "Escaneará todos los puertos de todos los hosts",
                                "Realizará un ataque SYN Flood",
                                "Escaneará vulnerabilidades SMB",
                                "-sn (antes -sP) es útil para saber rápidamente qué IPs están en uso en la subred."
                            )
                        )
                    )
                )
            ),
            CourseUnit(
                id = "expert_k8s",
                title = "Kubernetes",
                emoji = "☸️",
                description = "Orquestación de contenedores con K8s",
                lessons = listOf(
                    Lesson(
                        id = "expert_k8s_1",
                        title = "Conceptos K8s",
                        description = "Pods, nodes, kubectl y minikube",
                        xpReward = 15,
                        questions = listOf(
                            mc(
                                "¿Qué es un Pod en Kubernetes?",
                                "La unidad mínima de despliegue: uno o más contenedores que comparten red y almacenamiento",
                                "Un nodo físico del cluster",
                                "Un archivo de configuración YAML",
                                "Un servicio de red externo",
                                "Un Pod agrupa contenedores que se despliegan y escalan juntos en el mismo contexto."
                            ),
                            mc(
                                "¿Qué es un Node en Kubernetes?",
                                "Una máquina worker (o master) donde se ejecutan los Pods",
                                "Un tipo de volumen persistente",
                                "Un namespace del cluster",
                                "Un comando de kubectl",
                                "Los Nodes son las máquinas del cluster. Los Pods se programan en Nodes."
                            ),
                            mc(
                                "¿Qué hace kubectl?",
                                "Es la CLI para interactuar con clusters Kubernetes",
                                "Instala Docker en el sistema",
                                "Compila imágenes de contenedores",
                                "Gestiona usuarios Linux locales",
                                "kubectl comunica con el API server del cluster para gestionar recursos."
                            ),
                            cmd(
                                "Escribe el comando para iniciar un cluster Kubernetes local con minikube:",
                                listOf("minikube start"),
                                "minikube start",
                                "minikube start crea un cluster K8s local para desarrollo y pruebas."
                            ),
                            mc(
                                "¿Qué es minikube?",
                                "Una herramienta para ejecutar un cluster Kubernetes local de un solo nodo",
                                "Un orquestador de producción multi-nodo",
                                "Un módulo de Ansible para K8s",
                                "Un firewall para contenedores",
                                "minikube facilita aprender y probar Kubernetes en tu máquina local."
                            ),
                            mc(
                                "¿Qué componente del Control Plane expone la API de Kubernetes?",
                                "kube-apiserver",
                                "kube-scheduler",
                                "kube-controller-manager",
                                "etcd",
                                "El apiserver es el front-end del plano de control; todos los comandos kubectl pasan por él."
                            ),
                            mc(
                                "¿Qué es 'etcd' en Kubernetes?",
                                "Un almacén clave-valor distribuido que guarda el estado de todo el clúster",
                                "El motor de contenedores (como Docker)",
                                "El balanceador de carga de red",
                                "Un tipo de volumen persistente",
                                "etcd es crítico; si se pierde su data, se pierde el estado del clúster."
                            ),
                            mc(
                                "¿Qué hace el 'kube-scheduler'?",
                                "Asigna Pods recién creados a los Nodos adecuados según recursos y políticas",
                                "Reinicia Pods que fallan",
                                "Enruta tráfico de red a los Pods",
                                "Crea copias de seguridad de etcd",
                                "El scheduler decide 'dónde' se ejecutará el Pod."
                            ),
                            mc(
                                "¿Qué componente se ejecuta en cada Nodo y asegura que los contenedores estén corriendo en un Pod?",
                                "kubelet",
                                "kube-proxy",
                                "containerd",
                                "coredns",
                                "El kubelet es el 'capitán' del nodo; recibe órdenes del Control Plane y gestiona los contenedores."
                            ),
                            mc(
                                "¿Qué es 'kube-proxy'?",
                                "Un proxy de red en cada nodo que mantiene reglas de red y permite la comunicación con los Services",
                                "Un proxy inverso para exponer aplicaciones a internet",
                                "Un servidor VPN para el clúster",
                                "Un cliente para descargar imágenes",
                                "kube-proxy gestiona iptables/IPVS para enrutar tráfico hacia los Pods correctos."
                            ),
                            matchCommand(
                                "Asocia el componente de Kubernetes con su ubicación:",
                                mapOf(
                                    "kube-apiserver" to "Control Plane (Master)",
                                    "kubelet" to "Worker Node",
                                    "kube-proxy" to "Worker Node",
                                    "etcd" to "Control Plane (Master)"
                                ),
                                "Entender dónde se ejecuta cada componente es vital para la arquitectura de K8s."
                            ),
                            cmd(
                                "Escribe el comando para ver la versión cliente y servidor de Kubernetes usando kubectl:",
                                listOf("kubectl version", "kubectl version --short"),
                                "kubectl version",
                                "Muestra la versión de tu CLI y la del clúster al que estás conectado."
                            ),
                            cmd(
                                "Escribe el comando para detener tu clúster minikube:",
                                listOf("minikube stop"),
                                "minikube stop",
                                "Detiene la máquina virtual/contenedor, pero conserva el estado del clúster para luego."
                            ),
                            cmd(
                                "Escribe el comando para ver el estado de tu clúster minikube:",
                                listOf("minikube status"),
                                "minikube status",
                                "Te indica si el apiserver, kubelet y otros componentes locales están corriendo."
                            ),
                            fillFlag(
                                "Completa el comando para ver información detallada del clúster: kubectl ___ -info",
                                "cluster",
                                listOf("cluster"),
                                "kubectl cluster-info muestra direcciones del master y servicios clave",
                                "Es útil para verificar rápidamente la conexión al clúster."
                            )
                        )
                    ),
                    Lesson(
                        id = "expert_k8s_2",
                        title = "Deployments y Pods",
                        description = "Gestiona workloads con kubectl",
                        xpReward = 15,
                        questions = listOf(
                            cmd(
                                "Escribe el comando para listar todos los Pods en el namespace actual:",
                                listOf("kubectl get pods", "kubectl get po"),
                                "kubectl get pods",
                                "kubectl get pods muestra Pods del namespace activo. -A para todos los namespaces."
                            ),
                            mc(
                                "¿Qué hace kubectl apply -f deployment.yaml?",
                                "Crea o actualiza recursos definidos en el archivo YAML",
                                "Solo valida el YAML sin aplicarlo",
                                "Elimina los recursos del archivo",
                                "Exporta el estado actual a YAML",
                                "kubectl apply -f aplica declaraciones. Es idempotente: crea o actualiza según el estado."
                            ),
                            cmd(
                                "Escribe el comando para ver detalles del Pod llamado 'web-7d4f9':",
                                listOf("kubectl describe pod web-7d4f9", "kubectl describe po web-7d4f9"),
                                "kubectl describe pod + nombre",
                                "describe muestra eventos, estado, contenedores, IPs y errores del Pod."
                            ),
                            cmd(
                                "Escribe el comando para ver logs del Pod 'web-7d4f9':",
                                listOf(
                                    "kubectl logs web-7d4f9",
                                    "kubectl logs pod/web-7d4f9"
                                ),
                                "kubectl logs + nombre del pod",
                                "kubectl logs muestra salida de contenedores. -f sigue en tiempo real."
                            ),
                            mc(
                                "¿Qué diferencia hay entre kubectl get y kubectl describe?",
                                "get muestra resumen tabular; describe muestra detalles completos y eventos",
                                "describe solo funciona con Deployments",
                                "get elimina recursos; describe los crea",
                                "No hay diferencia",
                                "get es rápido para listar. describe es útil para diagnosticar problemas."
                            ),
                            mc(
                                "¿Qué recurso gestiona las réplicas subyacentes de un Deployment?",
                                "ReplicaSet",
                                "DaemonSet",
                                "StatefulSet",
                                "ConfigMap",
                                "Un Deployment gestiona un ReplicaSet, el cual a su vez asegura que el número deseado de Pods esté corriendo."
                            ),
                            cmd(
                                "Escribe el comando para escalar el deployment 'web' a 5 réplicas:",
                                listOf("kubectl scale deployment web --replicas=5", "kubectl scale deploy web --replicas=5"),
                                "kubectl scale deployment + nombre + --replicas=X",
                                "Scale permite ajustar rápidamente la capacidad horizontal."
                            ),
                            cmd(
                                "Escribe el comando para eliminar el pod 'nginx-pod':",
                                listOf("kubectl delete pod nginx-pod", "kubectl delete po nginx-pod"),
                                "kubectl delete pod + nombre",
                                "Si el pod es parte de un Deployment, el ReplicaSet creará uno nuevo automáticamente."
                            ),
                            predictOutput(
                                "Si eliminas un Pod que es gestionado por un Deployment con 3 réplicas deseadas, ¿qué pasará?",
                                "Kubernetes creará un nuevo Pod inmediatamente para mantener 3 réplicas",
                                "El Deployment quedará con 2 réplicas permanentemente",
                                "Todo el Deployment se eliminará",
                                "El nodo se reiniciará",
                                "Esta es la propiedad auto-healing (sanación automática) de Kubernetes."
                            ),
                            cmd(
                                "Escribe el comando para ejecutar '/bin/sh' interactivamente en el pod 'ubuntu-pod':",
                                listOf("kubectl exec -it ubuntu-pod -- /bin/sh", "kubectl exec -ti ubuntu-pod -- /bin/sh"),
                                "kubectl exec -it + pod + -- /bin/sh",
                                "Similar a docker exec, permite entrar al contenedor para depuración."
                            ),
                            cmd(
                                "Escribe el comando para ver el historial de rollouts del deployment 'web':",
                                listOf("kubectl rollout history deployment web", "kubectl rollout history deploy web"),
                                "kubectl rollout history deployment + nombre",
                                "Permite ver las revisiones anteriores para poder hacer rollback si es necesario."
                            ),
                            mc(
                                "¿Cómo se hace un rollback (deshacer) a la versión anterior de un Deployment 'web'?",
                                "kubectl rollout undo deployment web",
                                "kubectl rollback deployment web",
                                "kubectl scale down deployment web",
                                "kubectl delete pods --all",
                                "rollout undo vuelve a la revisión anterior (ReplicaSet previo), ideal si una actualización falla."
                            ),
                            mc(
                                "¿Qué es un DaemonSet en Kubernetes?",
                                "Asegura que todos (o algunos) los Nodos ejecuten una copia de un Pod",
                                "Un Pod que se ejecuta una sola vez y termina",
                                "Un balanceador de carga externo",
                                "Un conjunto de Pods con almacenamiento persistente único",
                                "Útil para agentes de monitorización (Prometheus) o logs (Fluentd) en cada nodo."
                            ),
                            matchCommand(
                                "Asocia el controlador de Kubernetes con su uso:",
                                mapOf(
                                    "Deployment" to "Aplicaciones stateless escalables",
                                    "StatefulSet" to "Bases de datos o apps con estado",
                                    "DaemonSet" to "Agentes en cada nodo",
                                    "Job" to "Tareas de una sola ejecución"
                                ),
                                "Elegir el controlador adecuado es fundamental para el diseño en K8s."
                            ),
                            fillFlag(
                                "Completa el comando para generar el YAML base de un pod nginx sin crearlo: kubectl run nginx --image=nginx --dry-run=___ -o yaml",
                                "client",
                                listOf("client"),
                                "--dry-run=client no contacta al servidor, solo genera la salida",
                                "Es una técnica excelente para generar plantillas YAML rápidamente."
                            )
                        )
                    ),
                    Lesson(
                        id = "expert_k8s_3",
                        title = "Services y namespaces",
                        description = "Expone Pods y organiza el cluster",
                        xpReward = 20,
                        questions = listOf(
                            cmd(
                                "Escribe el comando para exponer un Deployment 'web' como Service NodePort en puerto 80:",
                                listOf(
                                    "kubectl expose deployment web --type=NodePort --port=80",
                                    "kubectl expose deploy web --type=NodePort --port=80"
                                ),
                                "kubectl expose deployment + --type=NodePort",
                                "kubectl expose crea un Service que apunta a los Pods del Deployment."
                            ),
                            cmd(
                                "Escribe el comando para listar todos los Services del namespace actual:",
                                listOf("kubectl get svc", "kubectl get services"),
                                "kubectl get svc",
                                "kubectl get svc muestra Services con tipo, cluster-ip y puertos expuestos."
                            ),
                            cmd(
                                "Escribe el comando para crear un namespace llamado 'desarrollo':",
                                listOf(
                                    "kubectl create namespace desarrollo",
                                    "kubectl create ns desarrollo"
                                ),
                                "kubectl create namespace + nombre",
                                "Los namespaces aíslan recursos lógicamente. kubectl get ns lista todos."
                            ),
                            mc(
                                "¿Qué es un Service en Kubernetes?",
                                "Una abstracción que expone un conjunto de Pods como servicio de red estable",
                                "Un tipo de volumen persistente",
                                "Un nodo del cluster",
                                "Un archivo de configuración del kubelet",
                                "Los Services proveen IP/DNS estables para acceder a Pods dinámicos."
                            ),
                            mc(
                                "¿Para qué se usan namespaces en Kubernetes?",
                                "Para aislar y organizar recursos lógicamente dentro del mismo cluster",
                                "Para cifrar datos entre aplicaciones",
                                "Para reemplazar la necesidad de RBAC",
                                "Para ejecutar Pods sin contenedores",
                                "Namespaces permiten separar entornos (dev, staging, prod) en un mismo cluster."
                            ),
                            mc(
                                "¿Qué tipo de Service expone la aplicación de forma predeterminada solo dentro del clúster?",
                                "ClusterIP",
                                "NodePort",
                                "LoadBalancer",
                                "ExternalName",
                                "ClusterIP asigna una IP virtual accesible solo por otros Pods en el clúster."
                            ),
                            mc(
                                "¿Qué tipo de Service abre un puerto específico en todos los Nodos para acceso externo?",
                                "NodePort",
                                "ClusterIP",
                                "LoadBalancer",
                                "Ingress",
                                "NodePort mapea un puerto alto (30000-32767) del host físico hacia el Service."
                            ),
                            mc(
                                "En la nube (AWS, GCP), ¿qué Service aprovisiona un balanceador de red nativo del proveedor?",
                                "LoadBalancer",
                                "NodePort",
                                "ClusterIP",
                                "ExternalName",
                                "LoadBalancer crea recursos en el proveedor cloud para enrutar tráfico externo al clúster."
                            ),
                            mc(
                                "¿Qué recurso gestiona el enrutamiento HTTP/HTTPS externo hacia los Services, permitiendo dominios y certificados?",
                                "Ingress",
                                "Egress",
                                "NetworkPolicy",
                                "LoadBalancer",
                                "Ingress actúa como un proxy inverso inteligente basado en reglas L7 (rutas URL/hosts)."
                            ),
                            cmd(
                                "Escribe el comando para listar los Services en todos los namespaces:",
                                listOf("kubectl get svc -A", "kubectl get services --all-namespaces"),
                                "kubectl get svc -A",
                                "La flag -A (o --all-namespaces) lista recursos globalmente."
                            ),
                            fillFlag(
                                "Completa el comando para cambiar al namespace 'dev' por defecto en tu contexto: kubectl config set-context --current --___=dev",
                                "namespace",
                                listOf("namespace"),
                                "--namespace ajusta el ns por defecto",
                                "Te ahorra escribir -n dev en cada comando kubectl."
                            ),
                            matchCommand(
                                "Asocia el tipo de Service con su accesibilidad:",
                                mapOf(
                                    "ClusterIP" to "Solo interno al clúster",
                                    "NodePort" to "Accesible por IP_del_nodo:Puerto",
                                    "LoadBalancer" to "Balanceador nativo en la nube"
                                ),
                                "Conocer cómo exponer tu app es crucial para el tráfico de red en K8s."
                            ),
                            cmd(
                                "Escribe el comando para eliminar un namespace llamado 'test' (¡Cuidado, elimina todo dentro!):",
                                listOf("kubectl delete namespace test", "kubectl delete ns test"),
                                "kubectl delete namespace + nombre",
                                "Eliminar un namespace borra en cascada todos los Pods, Services y deployments dentro."
                            ),
                            mc(
                                "¿Cómo saben los Services a qué Pods enviar el tráfico?",
                                "Usando selectores de etiquetas (label selectors) que coinciden con las etiquetas (labels) de los Pods",
                                "Usando las direcciones IP de los Pods codificadas en el YAML",
                                "Por el nombre del Pod de forma exacta",
                                "Por la imagen del contenedor",
                                "Los selectores (ej. app: frontend) permiten a los Services enrutar tráfico dinámicamente a Pods que cambian."
                            ),
                            cmd(
                                "Escribe el comando para listar namespaces:",
                                listOf("kubectl get ns", "kubectl get namespaces"),
                                "kubectl get ns",
                                "ns es el alias corto de namespaces."
                            )
                        )
                    )
                )
            ),
            CourseUnit(
                id = "expert_ansible",
                title = "Ansible",
                emoji = "🤖",
                description = "Automatización de infraestructura",
                lessons = listOf(
                    Lesson(
                        id = "expert_ansible_1",
                        title = "Inventario y ad-hoc",
                        description = "Hosts, inventario y comandos ad-hoc",
                        xpReward = 15,
                        questions = listOf(
                            mc(
                                "¿Qué es un inventario en Ansible?",
                                "Un archivo o fuente que lista los hosts a administrar y sus grupos",
                                "Un registro de logs de Ansible",
                                "Un módulo para copiar archivos",
                                "Un playbook compilado",
                                "El inventario define qué máquinas Ansible puede gestionar y cómo agruparlas."
                            ),
                            cmd(
                                "Escribe el comando ad-hoc para hacer ping a todos los hosts del inventario:",
                                listOf("ansible all -m ping", "ansible all -m ansible.builtin.ping"),
                                "ansible all -m ping",
                                "ansible all -m ping verifica conectividad SSH y Python en los hosts remotos."
                            ),
                            cmd(
                                "Escribe el comando para ejecutar ping usando el inventario inventory.ini:",
                                listOf(
                                    "ansible -i inventory.ini all -m ping",
                                    "ansible all -i inventory.ini -m ping"
                                ),
                                "ansible -i inventario + all -m ping",
                                "-i inventory.ini indica el archivo de inventario personalizado."
                            ),
                            mc(
                                "¿Qué hace el módulo ping de Ansible?",
                                "Verifica que el host es alcanzable y Ansible puede ejecutar módulos en él",
                                "Envía paquetes ICMP de red",
                                "Instala el demonio pingd",
                                "Reinicia el servicio SSH",
                                "El módulo ping de Ansible no usa ICMP; verifica conectividad de gestión Ansible."
                            ),
                            mc(
                                "¿Cuál es el formato básico de inventory.ini?",
                                "Grupos con [nombre] y hosts listados debajo, opcionalmente con variables",
                                "Solo una lista de IPs sin grupos",
                                "Archivo JSON obligatorio",
                                "Un script Python ejecutable",
                                "Ejemplo: [webservers] host1 ansible_host=192.168.1.10"
                            ),
                            mc(
                                "¿Para qué sirve el archivo ansible.cfg?",
                                "Define configuraciones globales para Ansible, como el inventario por defecto, usuarios y timeouts",
                                "Es un playbook cifrado",
                                "Instala Ansible en el sistema",
                                "Contiene las claves SSH privadas",
                                "ansible.cfg puede estar en /etc/ansible, en el home, o en el directorio del proyecto."
                            ),
                            cmd(
                                "Escribe el comando para ver la estructura de grupos del inventario de forma gráfica:",
                                listOf("ansible-inventory --graph", "ansible-inventory -i inventory.ini --graph"),
                                "ansible-inventory --graph",
                                "Muestra un árbol de cómo se relacionan los grupos y los hosts."
                            ),
                            fillFlag(
                                "Completa el comando ad-hoc para usar elevación de privilegios (sudo): ansible all -m ping -___",
                                "b",
                                listOf("-b", "--become"),
                                "-b o --become indica a Ansible que cambie de usuario (usualmente a root)",
                                "Esencial para comandos que requieren permisos de administrador."
                            ),
                            cmd(
                                "Escribe el comando ad-hoc para ejecutar 'uptime' en todos los hosts usando el módulo command:",
                                listOf("ansible all -m command -a uptime", "ansible all -a uptime"),
                                "ansible all -a 'uptime'",
                                "El módulo 'command' es el por defecto, así que puedes omitir -m si quieres."
                            ),
                            mc(
                                "¿Qué directorio especial se usa para definir variables para un grupo específico de hosts?",
                                "group_vars",
                                "host_vars",
                                "vars_dir",
                                "env_vars",
                                "Si tienes un grupo [webservers], el archivo group_vars/webservers.yml cargará variables para ellos automáticamente."
                            ),
                            mc(
                                "¿Qué directorio especial se usa para definir variables para un host específico?",
                                "host_vars",
                                "group_vars",
                                "node_vars",
                                "inventory_vars",
                                "host_vars/nombre_del_host.yml define variables únicas para esa máquina."
                            ),
                            matchCommand(
                                "Asocia la flag del comando ansible ad-hoc con su propósito:",
                                mapOf(
                                    "-m" to "Especifica el módulo a usar",
                                    "-a" to "Pasa argumentos al módulo",
                                    "-b" to "Eleva privilegios (become)",
                                    "-i" to "Especifica el archivo de inventario"
                                ),
                                "Dominar estas flags permite usar Ansible rápidamente sin escribir playbooks."
                            ),
                            mc(
                                "¿Qué módulo ad-hoc usarías para ejecutar un comando de shell complejo que incluye tuberías (|)?",
                                "shell",
                                "command",
                                "script",
                                "raw",
                                "El módulo 'command' no soporta tuberías o redirecciones; 'shell' sí, ya que ejecuta a través de /bin/sh."
                            ),
                            cmd(
                                "Escribe el comando ad-hoc para reiniciar el servidor remoto (usando el módulo reboot) con become:",
                                listOf("ansible all -b -m reboot", "ansible all -m reboot --become"),
                                "ansible all -b -m reboot",
                                "Este módulo reinicia la máquina y espera a que vuelva a estar online."
                            ),
                            predictOutput(
                                "Si ejecutas 'ansible webservers -a ls' y un host no tiene python instalado, ¿qué pasará?",
                                "Fallará la conexión para ese host, ya que Ansible (excepto módulo raw) requiere python remoto",
                                "Ansible instalará python automáticamente",
                                "Ejecutará el comando de todos modos",
                                "Mostrará un error de sintaxis YAML",
                                "Ansible es agentless pero depende de Python en el objetivo para ejecutar sus módulos normales."
                            )
                        )
                    ),
                    Lesson(
                        id = "expert_ansible_2",
                        title = "Playbooks",
                        description = "Automatiza con YAML: tasks y handlers",
                        xpReward = 15,
                        questions = listOf(
                            mc(
                                "¿Qué comando ejecuta un playbook de Ansible?",
                                "ansible-playbook",
                                "ansible-run",
                                "ansible-execute",
                                "kubectl apply",
                                "ansible-playbook lee el YAML y ejecuta plays, tasks y handlers en orden."
                            ),
                            cmd(
                                "Escribe el comando para ejecutar el playbook site.yml:",
                                listOf("ansible-playbook site.yml"),
                                "ansible-playbook + archivo",
                                "ansible-playbook site.yml ejecuta todos los plays definidos en el archivo."
                            ),
                            mc(
                                "¿Cómo se definen tareas en un playbook Ansible?",
                                "Como lista YAML bajo tasks: con módulos y parámetros",
                                "Como scripts Bash en línea",
                                "Solo en archivos .sh externos",
                                "Con bloques Python obligatorios",
                                "Ejemplo: tasks: - name: Instalar nginx apt: name=nginx state=present"
                            ),
                            mc(
                                "¿Qué son los handlers en Ansible?",
                                "Tareas que solo se ejecutan cuando otra tarea las notifica (notify)",
                                "Tareas que se ejecutan en paralelo siempre",
                                "Módulos obsoletos de Ansible",
                                "Variables de entorno del sistema",
                                "Handlers típicos: reiniciar un servicio tras cambiar su configuración."
                            ),
                            cmd(
                                "Escribe el comando para ejecutar site.yml con inventory.ini:",
                                listOf(
                                    "ansible-playbook -i inventory.ini site.yml",
                                    "ansible-playbook site.yml -i inventory.ini"
                                ),
                                "ansible-playbook -i inventario playbook",
                                "-i especifica inventario. También puedes usar --limit para un subconjunto de hosts."
                            ),
                            mc(
                                "¿Para qué sirve la palabra clave 'become: yes' en un playbook?",
                                "Para ejecutar tareas con privilegios elevados (sudo/root)",
                                "Para iniciar el servicio Ansible",
                                "Para habilitar la paralelización extrema",
                                "Para convertirse en un cluster de K8s",
                                "Puedes poner 'become: yes' a nivel de play o a nivel de tarea."
                            ),
                            fillFlag(
                                "Completa el comando para hacer un 'dry-run' (simulación) de un playbook: ansible-playbook site.yml --___",
                                "check",
                                listOf("check", "C"),
                                "--check o -C simula los cambios sin aplicarlos",
                                "Muy útil para previsualizar qué modificará Ansible en los servidores."
                            ),
                            mc(
                                "¿Qué estructura de control permite iterar sobre una lista en Ansible (loop)?",
                                "loop (o with_items en versiones antiguas)",
                                "for_each",
                                "iterate_over",
                                "repeat",
                                "Ejemplo: loop: - paquete1 - paquete2 en una tarea apt."
                            ),
                            mc(
                                "¿Qué cláusula se usa en Ansible para condiciones if (ejecutar tarea solo si se cumple algo)?",
                                "when:",
                                "if:",
                                "condition:",
                                "only_if:",
                                "Ejemplo: when: ansible_os_family == 'Debian' asegura que un apt solo corra en distros compatibles."
                            ),
                            cmd(
                                "Escribe el comando para comprobar la sintaxis YAML de un playbook sin ejecutarlo:",
                                listOf("ansible-playbook --syntax-check site.yml", "ansible-playbook site.yml --syntax-check"),
                                "ansible-playbook --syntax-check playbook.yml",
                                "Verifica la indentación y estructura correcta de tu playbook."
                            ),
                            mc(
                                "¿Qué son los Roles en Ansible?",
                                "Estructuras de directorios que empaquetan variables, tareas y handlers de forma reutilizable",
                                "Permisos RBAC para los usuarios remotos",
                                "Módulos de seguridad de Linux",
                                "Servidores físicos de aprovisionamiento",
                                "Los roles permiten compartir automatizaciones complejas (ej. rol de Nginx, rol de MySQL)."
                            ),
                            predictOutput(
                                "Si una tarea tiene 'ignore_errors: yes' y falla, ¿qué hace Ansible?",
                                "Continúa con la siguiente tarea del playbook",
                                "Detiene la ejecución inmediatamente",
                                "Inicia una restauración del sistema",
                                "Elimina el host del inventario",
                                "Por defecto, Ansible aborta en el host donde falla una tarea. ignore_errors evita esto."
                            ),
                            matchCommand(
                                "Asocia la cláusula de tarea YAML con su propósito:",
                                mapOf(
                                    "name" to "Descripción legible de la tarea",
                                    "become" to "Eleva privilegios",
                                    "when" to "Ejecución condicional",
                                    "loop" to "Iteración sobre elementos"
                                ),
                                "Estos elementos conforman la lógica básica de automatización en Ansible."
                            ),
                            mc(
                                "¿Qué es 'gather_facts' en un play de Ansible?",
                                "Una fase inicial que recolecta información del host remoto (SO, IPs, memoria) en variables 'ansible_*'",
                                "Un módulo para descargar logs",
                                "Un comando ad-hoc",
                                "Una auditoría de seguridad automatizada",
                                "Puedes desactivarlo (gather_facts: no) para acelerar plays que no requieran esta información."
                            ),
                            cmd(
                                "Escribe la sintaxis para usar la variable 'paquete' en un string de Ansible (Jinja2):",
                                listOf("{{ paquete }}", "\"{{ paquete }}\""),
                                "{{ variable }}",
                                "Ansible usa la sintaxis Jinja2 para la interpolación de variables."
                            )
                        )
                    ),
                    Lesson(
                        id = "expert_ansible_3",
                        title = "Módulos útiles",
                        description = "copy, apt, service y user",
                        xpReward = 20,
                        questions = listOf(
                            mc(
                                "¿Qué hace el módulo copy de Ansible?",
                                "Copia archivos del controlador al host remoto (o entre rutas remotas)",
                                "Copia solo directorios vacíos",
                                "Copia archivos solo en localhost",
                                "Elimina archivos remotos",
                                "copy transfiere archivos y puede gestionar permisos y ownership."
                            ),
                            mc(
                                "¿Qué hace el módulo apt de Ansible?",
                                "Gestiona paquetes en sistemas Debian/Ubuntu (instalar, actualizar, eliminar)",
                                "Gestiona paquetes RPM en RHEL",
                                "Configura repositorios Git",
                                "Compila software desde fuente",
                                "apt: name=nginx state=present instala nginx. state=latest actualiza."
                            ),
                            mc(
                                "¿Qué hace el módulo service de Ansible?",
                                "Gestiona servicios del sistema: start, stop, restart, enable, disable",
                                "Solo muestra el estado de servicios",
                                "Crea archivos .service de systemd",
                                "Reemplaza systemctl permanentemente",
                                "service: name=nginx state=started enabled=yes inicia y habilita nginx."
                            ),
                            cmd(
                                "Escribe un comando ad-hoc para instalar nginx con el módulo apt en todos los hosts:",
                                listOf(
                                    "ansible all -m apt -a 'name=nginx state=present'",
                                    "ansible all -m ansible.builtin.apt -a 'name=nginx state=present'"
                                ),
                                "ansible all -m apt -a parámetros",
                                "Ad-hoc con -m apt instala paquetes sin necesidad de un playbook completo."
                            ),
                            mc(
                                "¿Qué hace el módulo user de Ansible?",
                                "Crea, modifica o elimina cuentas de usuario en hosts remotos",
                                "Lista solo usuarios locales del controlador",
                                "Cambia la contraseña root del kernel",
                                "Gestiona claves SSH del servidor Ansible",
                                "user: name=deploy state=present groups=developers crea usuario deploy."
                            ),
                            mc(
                                "¿Qué módulo crea directorios, symlinks o elimina archivos?",
                                "file",
                                "copy",
                                "folder",
                                "system",
                                "file: path=/tmp/test state=directory crea una carpeta. state=absent la borra."
                            ),
                            mc(
                                "¿En qué se diferencia el módulo 'template' del módulo 'copy'?",
                                "template procesa el archivo fuente con Jinja2 (reemplazando variables) antes de copiarlo",
                                "No hay diferencia, son alias",
                                "template solo copia a localhost",
                                "template descarga desde internet",
                                "template es ideal para archivos de configuración dinámicos (ej. nginx.conf que depende del host)."
                            ),
                            mc(
                                "¿Qué hace el módulo 'lineinfile'?",
                                "Asegura que una línea específica de texto exista (o no) en un archivo",
                                "Copia un archivo línea por línea",
                                "Comprime archivos de texto",
                                "Crea gráficos de líneas",
                                "Es útil para modificar configuraciones (ej. añadir un usuario a sudoers) sin sobrescribir todo el archivo."
                            ),
                            cmd(
                                "Escribe el módulo (solo el nombre) usado para clonar repositorios Git:",
                                listOf("git"),
                                "git",
                                "git: repo=https://... dest=/var/www clone repositorios fácilmente."
                            ),
                            mc(
                                "¿Qué hace el módulo 'fetch' de Ansible?",
                                "Descarga archivos desde los hosts remotos al controlador de Ansible",
                                "Descarga paquetes desde internet al host remoto",
                                "Copia archivos del controlador al remoto",
                                "Inicia una conexión SSH inversa",
                                "fetch es lo opuesto a copy. Útil para recolectar logs o backups centralizados."
                            ),
                            predictOutput(
                                "Si usas 'apt: name=curl state=absent', ¿qué ocurrirá en el host?",
                                "El paquete curl será desinstalado si estaba presente",
                                "El paquete curl será instalado",
                                "curl se actualizará a la última versión",
                                "El host ocultará curl del path",
                                "state=absent se usa para garantizar que algo (paquetes, archivos, usuarios) sea eliminado."
                            ),
                            matchCommand(
                                "Asocia el módulo Ansible con su tarea:",
                                mapOf(
                                    "systemd" to "Gestiona servicios modernos en Linux",
                                    "cron" to "Gestiona tareas programadas",
                                    "user" to "Gestiona cuentas del sistema",
                                    "file" to "Modifica permisos y directorios"
                                ),
                                "Saber qué módulo usar es la base del éxito con Ansible."
                            ),
                            fillFlag(
                                "Completa para descargar un archivo de internet al host remoto: ___: url=http://... dest=/tmp/file",
                                "get_url",
                                listOf("get_url"),
                                "El módulo get_url funciona como curl o wget",
                                "Es ideal para descargar binarios o scripts."
                            ),
                            cmd(
                                "Escribe el módulo (solo nombre) para ejecutar scripts en el host remoto transfiriéndolos primero:",
                                listOf("script"),
                                "script",
                                "El módulo script copia un bash/python local al remoto y lo ejecuta automáticamente."
                            ),
                            mc(
                                "¿Qué módulo usarías para extraer un archivo .tar.gz en el host remoto?",
                                "unarchive",
                                "extract",
                                "tar",
                                "unzip",
                                "unarchive puede extraer un archivo local copiándolo al remoto, o uno que ya exista remotamente."
                            )
                        )
                    )
                )
            ),
            CourseUnit(
                id = "expert_checkpoint",
                title = "Checkpoint",
                emoji = "🏆",
                description = "Repaso del nivel experto",
                lessons = listOf(
                    Lesson(
                        id = "checkpoint_expert",
                        title = "Checkpoint Final",
                        description = "Demuestra dominio del nivel experto",
                        xpReward = 75,
                        type = LessonType.CHECKPOINT,
                        questions = listOf(
                            cmd(
                                "Escribe el comando para desactivar login por contraseña en SSH (línea de sshd_config):",
                                listOf("PasswordAuthentication no"),
                                "PasswordAuthentication no",
                                "Tras editar sshd_config, reinicia con systemctl restart sshd."
                            ),
                            mc(
                                "¿Qué devuelve getenforce cuando SELinux está activo y aplicando políticas?",
                                "Enforcing",
                                "Permissive",
                                "Disabled",
                                "Complain",
                                "Enforcing bloquea acciones no permitidas. Permissive solo registra."
                            ),
                            cmd(
                                "Escribe el comando para buscar eventos de auditoría del usuario root:",
                                listOf(
                                    "sudo ausearch -ua root",
                                    "ausearch -ua root",
                                    "sudo ausearch -ui root"
                                ),
                                "ausearch -ua + usuario",
                                "ausearch consulta logs de auditd filtrando por usuario audit ID."
                            ),
                            mc(
                                "¿Cuál es la unidad mínima de despliegue en Kubernetes?",
                                "Pod",
                                "Deployment",
                                "Node",
                                "Service",
                                "Un Pod agrupa contenedores. Deployments gestionan réplicas de Pods."
                            ),
                            cmd(
                                "Escribe el comando para aplicar un archivo de configuración K8s deployment.yaml:",
                                listOf("kubectl apply -f deployment.yaml"),
                                "kubectl apply -f",
                                "kubectl apply -f crea o actualiza recursos declarados en el YAML."
                            ),
                            cmd(
                                "Escribe el comando para crear un namespace 'produccion' en Kubernetes:",
                                listOf(
                                    "kubectl create namespace produccion",
                                    "kubectl create ns produccion"
                                ),
                                "kubectl create namespace",
                                "Los namespaces aíslan recursos. kubectl get ns lista todos los namespaces."
                            ),
                            mc(
                                "¿Qué hace kubectl expose deployment?",
                                "Crea un Service que expone los Pods del Deployment a la red",
                                "Elimina el Deployment",
                                "Exporta logs del Deployment",
                                "Copia el Deployment a otro namespace",
                                "expose crea un Service con selector apuntando a los Pods del Deployment."
                            ),
                            cmd(
                                "Escribe el comando ad-hoc Ansible para verificar conectividad con todos los hosts:",
                                listOf("ansible all -m ping"),
                                "ansible all -m ping",
                                "El módulo ping verifica que Ansible puede ejecutar módulos en los hosts."
                            ),
                            mc(
                                "¿Qué módulo Ansible instala paquetes en Debian/Ubuntu?",
                                "apt",
                                "yum",
                                "dnf",
                                "pacman",
                                "apt para Debian/Ubuntu. yum/dnf para RHEL/Fedora. package es genérico."
                            ),
                            mc(
                                "¿Qué son los handlers en un playbook Ansible?",
                                "Tareas ejecutadas solo cuando otra tarea hace notify tras un cambio",
                                "Tareas que fallan silenciosamente",
                                "Variables globales del inventario",
                                "Módulos de cifrado GPG",
                                "Handlers evitan reiniciar servicios innecesariamente si no hubo cambios."
                            ),
                            predictOutput(
                                "Si defines 'PermitRootLogin prohibit-password', ¿cómo podrá root iniciar sesión por SSH?",
                                "Solo mediante autenticación de clave pública, no con contraseña",
                                "Con contraseña temporal",
                                "Nunca, está totalmente bloqueado",
                                "Usando autenticación biométrica",
                                "Es más seguro que 'yes' pero permite a los administradores entrar con sus claves."
                            ),
                            fillFlag(
                                "Completa el comando para escanear versiones de servicios con nmap: nmap -s_ 192.168.1.1",
                                "V",
                                listOf("V"),
                                "-sV es el escaneo de versiones",
                                "Viene de 'Version'."
                            ),
                            matchCommand(
                                "Asocia el recurso de K8s con su mejor descripción:",
                                mapOf(
                                    "Pod" to "Contenedores ejecutándose juntos",
                                    "Service" to "IP estable y balanceo para Pods",
                                    "Deployment" to "Controlador de actualizaciones y réplicas",
                                    "Ingress" to "Reglas de acceso HTTP/S desde fuera"
                                ),
                                "Estos son los componentes fundamentales para desplegar web apps en K8s."
                            ),
                            cmd(
                                "Escribe el comando para ver los logs del contenedor en un pod K8s:",
                                listOf("kubectl logs", "kubectl logs pod"),
                                "kubectl logs + pod_name",
                                "Añade -f para verlos en vivo (tail)."
                            ),
                            mc(
                                "En un playbook de Ansible, ¿para qué se usa 'gather_facts: no'?",
                                "Para acelerar la ejecución omitiendo la recolección de variables del sistema remoto",
                                "Para ocultar errores",
                                "Para evitar usar sudo",
                                "Para compilar módulos nativos",
                                "Si no necesitas condicionales basados en OS o IPs remotos, desactivarlo ahorra mucho tiempo."
                            )
                        )
                    )
                )
            )
        )
    )
}
