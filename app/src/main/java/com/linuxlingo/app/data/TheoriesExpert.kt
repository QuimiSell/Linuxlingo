package com.linuxlingo.app.data

import com.linuxlingo.app.data.QuestionBuilders.theory

object TheoriesExpert {
    val catalog: Map<String, List<Question>> = mapOf(
        "expert_sec_1" to listOf(
            theory(
                title = "🛡️ Hardening Extremo de Servidores SSH",
                concept = "La configuración de `/etc/ssh/sshd_config` separa un servidor vulnerable de una fortaleza inexpugnable. Las reglas obligatorias en producción son:\n• `PermitRootLogin no`: Impide que nadie intente ingresar como root directamente.\n• `PasswordAuthentication no`: Elimina contraseñas en texto; solo se aceptan llaves criptográficas.\n• `X11Forwarding no`: Deshabilita reenvío gráfico innecesario.\n• `MaxAuthTries 3`: Limita los intentos antes de cerrar la conexión.",
                codeSnippet = "sudo sshd -t",
                outputSnippet = "",
                proTip = "💡 'sshd -t' comprueba la sintaxis de tu sshd_config. Si no devuelve nada, la sintaxis es válida y puedes reiniciar el servicio con seguridad."
            ),
            theory(
                title = "🔑 Criptografía Moderna con Ed25519",
                concept = "Las llaves RSA de 2048 bits se consideran obsoletas para nuevos despliegues. El estándar de la industria es **Ed25519** (curva elíptica):\n• `ssh-keygen -t ed25519 -C \"devops@empresa.com\"`:\n  - Claves ultra cortas (fáciles de copiar en configs).\n  - Generación y verificación en microsegundos.\n  - Máxima resistencia a ataques de canal lateral.",
                codeSnippet = "cat ~/.ssh/id_ed25519.pub",
                outputSnippet = "ssh-ed25519 AAAAC3NzaC1lZDI1NTE5AAAAIHqK7d8F9pL2v1w0x4y3z5a6b7c8d9e0f1g2h3i4j5k6 devops@empresa.com",
                proTip = "💡 La llave privada (`~/.ssh/id_ed25519`) NUNCA sale de tu máquina y DEBE tener permisos 'chmod 600'."
            )
        ),
        "expert_sec_2" to listOf(
            theory(
                title = "🏰 Control de Acceso Obligatorio: SELinux y AppArmor",
                concept = "Incluso si un hacker obtiene acceso como root mediante una vulnerabilidad en un servicio web, MAC (Mandatory Access Control) limita qué puede tocar en el sistema:\n• **SELinux (RHEL/CentOS/Fedora)**: Asigna etiquetas de contexto (`system_u:object_r:httpd_sys_content_t:s0`).\n  - `getenforce`: Muestra el estado (Enforcing, Permissive, Disabled).\n  - `setenforce 0`: Modo permisivo temporal para depuración.\n• **AppArmor (Ubuntu/Debian)**: Perfiles basados en rutas (`/etc/apparmor.d/`).\n  - `sudo aa-status`: Muestra perfiles activos en modo enforce o complain.",
                codeSnippet = "getenforce",
                outputSnippet = "Enforcing",
                proTip = "💡 NUNCA desactives SELinux/AppArmor en producción. Usa 'audit2allow' o 'aa-logprof' para generar las reglas que necesita tu aplicación."
            )
        ),
        "expert_sec_3" to listOf(
            theory(
                title = "🕵️ Auditoría Forense y Cifrado: auditd y LUKS",
                concept = "• **auditd (Linux Audit Daemon)**: Registra eventos de seguridad a nivel del kernel con valor probatorio legal:\n  - `/etc/audit/rules.d/audit.rules`: Define reglas de monitoreo.\n  - `ausearch -f /etc/shadow`: Busca quién intentó leer o modificar el archivo de contraseñas.\n  - `aureport --auth`: Genera resúmenes ejecutivos de intentos de inicio de sesión.\n• **LUKS (Linux Unified Key Setup)**: Cifrado transparente de bloques de disco para proteger datos en reposo.",
                codeSnippet = "sudo aureport --auth | head -n 4",
                outputSnippet = "Authentication Report\n======================================================\n# date time acct host term exe success event\n======================================================\n1. 10/30/2026 10:00:01 admin 192.168.1.100 ssh /usr/sbin/sshd yes 142",
                proTip = "💡 Las bitácoras de auditd en '/var/log/audit/audit.log' son inmutables por diseño para que los atacantes no puedan borrar sus huellas."
            )
        ),
        "expert_k8s_1" to listOf(
            theory(
                title = "☸️ Arquitectura Kubernetes: El Cerebro del Clúster",
                concept = "Kubernetes orquesta miles de contenedores distribuidos en clústeres:\n• **Control Plane (Master)**:\n  - `API Server`: Punto central de comunicación REST.\n  - `etcd`: Base de datos clave-valor distribuida con el estado deseado.\n  - `kube-scheduler`: Asigna pods a los nodos con recursos disponibles.\n  - `kube-controller-manager`: Vigila que el estado real coincida con el deseado.\n• **Worker Nodes**:\n  - `kubelet`: Agente local que habla con el motor de contenedores (containerd/CRI-O).\n  - `kube-proxy`: Gestiona el enrutamiento de red y balanceo de carga.",
                codeSnippet = "kubectl get nodes",
                outputSnippet = "NAME             STATUS   ROLES           AGE   VERSION\ncontrol-plane    Ready    control-plane   30d   v1.30.2\nworker-node-01   Ready    <none>          30d   v1.30.2\nworker-node-02   Ready    <none>          30d   v1.30.2",
                proTip = "💡 'kubectl' es el cliente de línea de comandos que se comunica exclusivamente mediante JSON/YAML con el API Server."
            )
        ),
        "expert_k8s_2" to listOf(
            theory(
                title = "📦 Workloads en K8s: Pods y Deployments",
                concept = "• **Pod**: La unidad mínima de computación en K8s; envuelve uno o más contenedores que comparten almacenamiento e IP local.\n• **Deployment**: Controlador declarativo que gestiona réplicas, actualizaciones progresivas (Rolling Updates) y autorrecuperación.\n• Comandos clave:\n  - `kubectl get pods -A`: Lista pods en todos los namespaces.\n  - `kubectl apply -f deployment.yaml`: Despliega la configuración declarativa.\n  - `kubectl logs -f <pod-name>`: Inspecciona los logs de la app.",
                codeSnippet = "kubectl get pods -l app=nginx",
                outputSnippet = "NAME                     READY   STATUS    RESTARTS   AGE\nnginx-6799fc88d8-7k2m9   1/1     Running   0          12m\nnginx-6799fc88d8-p4w8z   1/1     Running   0          12m",
                proTip = "💡 Para depurar un Pod en vivo: 'kubectl exec -it <pod-name> -- sh'."
            )
        ),
        "expert_k8s_3" to listOf(
            theory(
                title = "🌐 Exposición y Aislamiento: Services y Namespaces",
                concept = "Los Pods son efímeros y cambian de IP al reiniciarse. Para darles una IP estática y balancear carga usamos **Services**:\n• `ClusterIP`: IP interna accesible solo dentro del clúster (por defecto).\n• `NodePort`: Abre un puerto dedicado (30000-32767) en cada nodo físico.\n• `LoadBalancer`: Conecta con el balanceador de carga de tu proveedor Cloud (AWS ALB, GCP Cloud LB).\n• **Namespaces**: Dividen un clúster físico en entornos virtuales aislados (`production`, `staging`).",
                codeSnippet = "kubectl get svc -n production",
                outputSnippet = "NAME            TYPE           CLUSTER-IP      EXTERNAL-IP     PORT(S)\nweb-service     LoadBalancer   10.96.120.45    35.240.10.15    80:31245/TCP",
                proTip = "💡 Establece tu namespace por defecto en la sesión actual con: 'kubectl config set-context --current --namespace=production'."
            )
        ),
        "expert_ansible_1" to listOf(
            theory(
                title = "🤖 Automatización Sin Agentes: Arquitectura Ansible",
                concept = "Ansible gestiona flotas de cientos de servidores remotos sin instalar ningún software cliente en ellos (Agentless):\n• Se comunica exclusivamente a través de **SSH** y requiere únicamente Python en el servidor destino.\n• **Inventario (`hosts.ini`)**: Lista organizada de servidores categorizados en grupos (`[webservers]`, `[databases]`).\n• **Comandos Ad-hoc**: Ejecutan una acción inmediata en toda una flota sin escribir playbooks.",
                codeSnippet = "ansible webservers -i hosts.ini -m ping",
                outputSnippet = "web1.prod | SUCCESS => {\n    \"changed\": false,\n    \"ping\": \"pong\"\n}\nweb2.prod | SUCCESS => {\n    \"changed\": false,\n    \"ping\": \"pong\"\n}",
                proTip = "💡 El resultado '\"changed\": false' indica que el comando se ejecutó y no tuvo que alterar el estado del sistema."
            )
        ),
        "expert_ansible_2" to listOf(
            theory(
                title = "📜 Infraestructura como Código: Playbooks YAML",
                concept = "Los Playbooks describen en formato YAML el estado deseado de tus máquinas bajo el principio de **Idempotencia**: puedes correr el playbook 100 veces y solo aplicará cambios si el servidor no está en el estado correcto.\nEstructura:\n• `hosts`: A qué grupo de máquinas aplica.\n• `become: yes`: Ejecuta con privilegios de sudo.\n• `tasks`: Lista secuencial de tareas que invocan módulos.",
                codeSnippet = "ansible-playbook -i hosts.ini deploy.yml --check",
                outputSnippet = "PLAY [Deploy Web Platform] *************************************\nTASK [Gathering Facts] ******************************************\nok: [web1.prod]\nTASK [Ensure Nginx is installed] ********************************\nok: [web1.prod]\nPLAY RECAP *****************************************************\nweb1.prod : ok=2 changed=0 unreachable=0 failed=0",
                proTip = "💡 Usa '--check' para ejecutar un simulacro (Dry Run) sin aplicar ningún cambio real en los servidores de producción."
            )
        ),
        "expert_ansible_3" to listOf(
            theory(
                title = "🧰 Módulos Esenciales de Ansible en Producción",
                concept = "Ansible cuenta con cientos de módulos especializados idempotentes:\n• `ansible.builtin.apt`: `name=nginx state=present update_cache=yes`.\n• `ansible.builtin.service`: `name=nginx state=started enabled=yes`.\n• `ansible.builtin.copy` y `template`: Copia archivos o renderiza plantillas Jinja2 con variables dinámicas (`{{ variable }}`).\n• `ansible.builtin.user`: Crea usuarios de sistema con llaves SSH autorizadas.",
                codeSnippet = "ansible all -i hosts.ini -m apt -a \"name=curl state=latest\" --become",
                outputSnippet = "srv1.prod | CHANGED => {\n    \"changed\": true,\n    \"status\": \"installed curl\"\n}",
                proTip = "💡 Evita usar el módulo 'command' o 'shell' cuando exista un módulo nativo como 'apt' o 'service'; los módulos nativos son 100% idempotentes."
            )
        ),
        "checkpoint_expert" to listOf(
            theory(
                title = "🏆 Checkpoint Nivel Experto: El Examen Supremo DevOps",
                concept = "¡Has llegado a la cima de la administración de sistemas Linux! Este examen final pone a prueba tus competencias en endurecimiento de seguridad criptográfica SSH, políticas SELinux, despliegue de microservicios en clústeres Kubernetes con kubectl y automatización de flotas con Ansible.",
                codeSnippet = "echo \"¡Listo para el Checkpoint de Nivel Experto DevOps!\"",
                outputSnippet = "¡Listo para el Checkpoint de Nivel Experto DevOps!",
                proTip = "💡 En el nivel experto, la precisión es absoluta: verifica nombres de directivas en sshd_config, manifiestos YAML y estados idempotentes de Ansible."
            )
        )
    )
}
