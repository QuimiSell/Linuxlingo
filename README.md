# LinuxLingo 🐧 v2.5 (Senior Edition)

App Android **100% offline** estilo Duolingo + Terminal Real para aprender Linux de **0 a Experto**.

## 📦 APK Generado

**`LinuxLingo.apk`** — Compatible con Android 13+ (Compilado y firmado en Debug).

---

## 🚀 Novedades de la Versión 2.5 (Nivel Senior & "WOOOOW")

### 1. 📟 Consola / Terminal Sandbox Interactiva (Playground)
- **Motor UNIX Virtual (`VirtualLinuxEngine`)**: Árbol de archivos real en memoria (`/home/usuario`, `/etc`, `/var/log`, `/bin`, `/proc`, `/tmp`).
- **Tuberías (Pipes `|`) y Redirecciones (`>`, `>>`)**: Ejecuta cadenas complejas como `cat /etc/passwd | grep usuario` o `echo 'texto' >> notas.txt`.
- **Hacker Toolbar para Móvil**: Barra de herramientas rápida con botón `Tab ⇥` (autocompletado interactivo de comandos y rutas), `|`, `/`, `-`, `~`, `..`, `sudo`, `grep`, y flechas de historial `↑`/`↓`.
- **5 Temas Visuales**: Cyberpunk Neon, Matrix Hacker, Dracula Dark, Retro Amber CRT y Ubuntu Terminal.
- **Manuales integrados**: `man <comando>` y `tldr <comando>` accesibles directamente desde la consola.

### 2. 🚨 Misiones & Incidentes SysAdmin (Modo CTF)
- Enfréntate a emergencias reales de administración de sistemas y seguridad:
  - **Servidor Web Bloqueado**: Localiza y elimina archivos de socket residuales en `/tmp`.
  - **Alerta 100% Disco Lleno**: Inspecciona `/var/log` y neutraliza logs desbordados.
  - **Proceso Minero Rogue**: Usa `ps aux` para cazar procesos maliciosos de CPU y mátalos con `kill -9`.
  - **Fuga de Seguridad en /etc/shadow**: Restaura permisos estrictos `0600` con `chmod`.
  - **Script de Despliegue Inerte**: Otorga permisos de ejecución `+x` en entornos DevOps.
  - **Fuga de Credencial SSH**: Rastrea y borra claves privadas ocultas en `/tmp`.

### 3. 📚 Manual de Bolsillo (Chuletario Interactivo)
- Buscador instantáneo de comandos con sintaxis, banderas más utilizadas y recetas de la vida real.
- Botón para copiar comandos al portapapeles con un solo toque.

### 4. 🧪 Suite de Pruebas Unitarias Automatizadas
- Cobertura con **JUnit** para:
  - Sistema de archivos virtual y cálculo de permisos octales (`VirtualFileSystemTest`).
  - Motor de ejecución de tuberías, redirecciones y procesos (`VirtualLinuxEngineTest`).
  - Resolución de misiones e incidentes (`SysAdminMissionsTest`).
  - Algoritmo de repaso espaciado SM-2 (`SpacedRepetitionTest`).

---

## 4 niveles · 54 lecciones · ~285 preguntas

| Nivel | Lecciones | Contenido |
|-------|-----------|-----------|
| 🐧 Básico | 14 | Linux, terminal, archivos, procesos, red |
| 💻 Intermedio | 13 | Pipes, grep/find, vim, sudo, tar |
| 🚀 Avanzado | 17 | Bash, systemd, seguridad, Docker, cron |
| 🔐 **Experto** | **10** | **Seguridad avanzada, Kubernetes, Ansible** |

---

## 🔒 Seguridad de la app

- 🔒 Progreso cifrado con **EncryptedSharedPreferences** (AES-256).
- 🚫 Sin permiso de internet (100% offline y privado).
- 🚫 Backup y transferencia de datos desactivados.
- 🛡️ Tráfico cleartext bloqueado.
- 📵 Pantalla segura durante quizzes (anti-captura).
- 📦 ProGuard activado en release.

---

## 🛠️ Comandos de Desarrollo

```powershell
$env:JAVA_HOME = "C:\Users\smlopez\.jdks\jbr-17.0.14"
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
cd LinuxLingo

# Ejecutar pruebas unitarias
.\gradlew.bat testDebugUnitTest

# Recompilar APK y actualizar
.\gradlew.bat assembleDebug
Copy-Item app\build\outputs\apk\debug\app-debug.apk LinuxLingo.apk -Force
```
