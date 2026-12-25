# LinuxSellQ 🐧⚔️ v3.0 (Interactive Edition)

App Android **100% offline** diseñada para dominar Linux desde **0 hasta Administrador Experto / DevOps**, combinando micro-teoría guiada paso a paso, ejercicios interactivos por fichas y un emulador de terminal virtual real.

## 📦 APK Generado

**`LinuxSellQ.apk`** — Compatible con Android 13+ (Compilado y firmado en Debug).

---

## 🚀 Innovaciones de LinuxSellQ 3.0

### 1. 💡 Micro-Aprendizaje Interactivo Paso a Paso
- **Tarjetas de Concepto Clave (`THEORY`)**: Cada módulo introduce conceptos en dosis digeribles y claras con sintaxis resaltada, aplicaciones reales en entornos de producción y consejos técnicos ninja.
- **Botón "Continuar ➔" / "Siguiente"**: Ritmo personalizado y sin penalizaciones al estudiar los conceptos esenciales.
- **Ejecución en Vivo en la Tarjeta Teórica**: Botón `▶ Probar en vivo` dentro de la tarjeta de concepto para ejecutar el comando en el motor virtual de Linux y observar la salida real de inmediato.

### 2. 🧩 Ensamblador de Comandos por Fichas Táctiles (Token Builder)
- **Construcción Táctil de Comandos (`ASSEMBLE_COMMAND`)**: Toca fichas de binarios, parámetros, banderas y rutas para construir sintaxis Linux de manera intuitiva y sin fricción de teclado en pantalla.
- **Fichas Señuelo / Distractores**: Fichas señuelo para entrenar la precisión en opciones de comandos (`-r` vs `-rf`, rutas absolutas vs relativas).
- **Slot Táctil Reversible**: Toca cualquier ficha colocada en la consola para devolverla al banco de fichas con animación fluida.

### 3. 🎉 Cajón de Retroalimentación Instantánea (Feedback Drawer)
- **Retroalimentación en Tiempo Real**: Al pulsar "Comprobar", se despliega una bandeja dinámica inferior con respuesta instantánea:
  - 🟢 **Acierto**: Resalte verde esmeralda, mensajes de maestría ("¡Excelente!", "¡Impecable!", "¡Nivel Hacker!") y resumen pedagógico.
  - 🔴 **Error**: Resalte carmesí con la solución esperada en formato terminal y la explicación de por qué falló.
- **Flujo Continuo**: Botón "CONTINUAR" ergonómico y táctil para una sesión de estudio ininterrumpida.

### 4. 🏆 Celebración RPG y Ruta de Maestría (0 a Experto)
- **Pantalla de Celebración**: Contador de experiencia (XP) animado, racha de días de fuego 🔥, coronas de maestría 👑 y acceso directo a la siguiente lección.
- **Ruta de Aprendizaje Gamificada**: 4 niveles jerárquicos (Básico 🐧, Intermedio 💻, Avanzado 🚀, Experto 🔐), selector de lecciones desbloqueables e interfaz moderna Dark Mode Cyber Glass.

### 5. 🚨 Incidente del Día
- **Un servidor averiado distinto cada fecha**, generado sin internet: proceso descontrolado, disco lleno o permisos rotos (9 averías).
- Solo se muestra el síntoma. La causa se investiga con `top`, `journalctl`, `find`, `du`, `ls -l`...
- **Panel en vivo** de CPU, disco y servicio, e informe final con rango (S, A, B, C) para compartir.
- **Permisos reales**: lo que no pertenece a `usuario` necesita `sudo`, como en un servidor de verdad.

### 6. 🎬 Modo Grabación
- En **Terminal > Misiones > Grabar una lección** se elige cualquiera de las 9 averías o una **lección propia**: un título y sus comandos, uno por línea. Las lecciones propias viajan en el respaldo.
- Pantalla limpia y letra grande: cada toque en la consola teclea y ejecuta el siguiente comando, a velocidad lenta, normal o rápida.
- La flecha circular repite la toma desde cero y Atrás sale de ella. Grabar no modifica el progreso.

---

## 5 niveles · 140 lecciones · 16 módulos temáticos en Básico (100% Completo) · ~1,000 preguntas

| Nivel | Lecciones | Módulos Temáticos y Contenido |
|-------|-----------|--------------------------------|
| 🐧 **Básico** | **100** | **16 Módulos Desplegables**: Fundamentos del Sistema, Navegación FHS, Manipulación de Archivos, Lectura y Paginación, Permisos y Seguridad, Redes y Conectividad (IPs, ping, curl, wget, ss, DNS, SSH, scp), Procesos y Memoria, Gestión de Paquetes (APT/dpkg), **Ayuda y Documentación (man, --help, tldr)**, **Hardware y Sistema (lscpu, lsblk, lshw, lspci, lsusb, uptime)**, **Variables y Entorno ($PATH, export, alias, .bashrc)**, **Editor de Terminal Nano**, **Redirecciones I/O (>, >>, <, 2>, /dev/null, \|)**, **Filtros de Texto (grep, sort, uniq, tee)**, **Compresión y Empaquetado (tar, gzip, zip)** y Evaluación Checkpoint Integral |
| 💻 Intermedio | 13 | Pipes `\|`, filtros `grep`/`awk`/`sed`, editores `nano`/`vim`, `sudo`, empaquetado `tar` |
| 🚀 Avanzado | 17 | Scripts Bash, servicios `systemd`, endurecimiento de seguridad, Docker, `cron` |
| 🔐 **Experto** | **10** | **Firewalls iptables/nftables, Kubernetes, orquestación Ansible, CI/CD** |

---

## 🔒 Seguridad y Privacidad

- 🔒 Progreso cifrado con **EncryptedSharedPreferences** (AES-256).
- 🚫 Sin permiso de internet (100% offline, seguro y privado).
- 🚫 Respaldos inseguros desactivados (exportación manual en JSON, sin cifrar).
- 🛡️ Tráfico cleartext bloqueado a nivel de manifiesto.
- 🎬 Capturas y grabación de pantalla permitidas, para poder crear tutoriales.
- 📦 ProGuard / R8 activado para compilaciones de producción.

---

## 🛠️ Comandos de Desarrollo

```powershell
$env:JAVA_HOME = "C:\Users\smlopez\.jdks\jbr-17.0.14"
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"

# Ejecutar todas las pruebas unitarias
.\gradlew.bat testDebugUnitTest

# Recompilar APK
.\gradlew.bat assembleDebug
Copy-Item app\build\outputs\apk\debug\app-debug.apk LinuxSellQ.apk -Force
```
