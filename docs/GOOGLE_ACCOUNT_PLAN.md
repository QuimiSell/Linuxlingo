# Plan: Cuenta Google + Reparar Rachas + Monetización

Documento de diseño para conectar LinuxLingo con Google Sign-In, sincronizar progreso en la nube y ofrecer reparación de rachas como compra opcional.

---

## 1. Objetivo

Permitir que los usuarios:

1. **Inicien sesión con Google** (opcional, no obligatorio para usar la app offline).
2. **Sincronicen su progreso** (XP, lecciones, coronas, logros, racha) entre dispositivos.
3. **Reparen su racha** si perdieron un día, mediante un pago pequeño (sugerido: **USD $0.49 – $0.99** o equivalente local).

La app **sigue funcionando 100% offline** sin cuenta. La cuenta solo añade backup y servicios premium.

---

## 2. Arquitectura propuesta

```
┌─────────────────┐     HTTPS      ┌──────────────────┐     ┌─────────────┐
│  LinuxLingo APK │ ◄────────────► │  Backend API     │ ◄──►│  Firestore  │
│  (Android)      │                │  (Cloud Run /    │     │  o Postgres │
│                 │                │   Firebase Fn)   │     └─────────────┘
│  Local cifrado  │                └────────┬─────────┘
│  EncryptedPrefs │                         │
└─────────────────┘                         ▼
                                   ┌──────────────────┐
                                   │ Google Play      │
                                   │ Billing (IAP)    │
                                   └──────────────────┘
```

### Componentes Android

| Componente | Librería | Uso |
|------------|----------|-----|
| Google Sign-In | `credentials` + `googleid` | Login con cuenta Google |
| Sync | Retrofit/Ktor + WorkManager | Subir/bajar progreso en background |
| Pagos | Google Play Billing Library 7.x | Compra "Reparar racha" (consumible) |
| Token seguro | EncryptedSharedPreferences | Guardar JWT/refresh token |

### Backend (elegir uno)

**Opción A – Firebase (más rápido para MVP)**

- Firebase Auth (Google provider)
- Cloud Firestore: `users/{uid}/progress`
- Cloud Functions: validar compras, aplicar repair streak
- Costo bajo para pocos usuarios

**Opción B – Propio (más control)**

- API REST en Kotlin/Spring o Node en Cloud Run
- PostgreSQL + JWT
- Webhook de Google Play Developer API para verificar compras

**Recomendación:** Firebase para lanzar en 2–3 semanas; migrar a API propia si crece.

---

## 3. Modelo de datos en la nube

```json
{
  "uid": "google_sub_id",
  "email": "usuario@gmail.com",
  "displayName": "Linux Learner",
  "progress": {
    "xp": 1250,
    "level": 13,
    "streak": 14,
    "lastActivityDate": "2026-08-17",
    "hearts": 5,
    "completedLessons": ["basic_intro_1", "..."],
    "lessonCrowns": { "basic_intro_1": 3 },
    "achievements": ["streak_7", "..."],
    "unlockedLevels": ["level_basic", "level_intermediate"],
    "dailyXp": 35,
    "dailyXpDate": "2026-08-17"
  },
  "streakRepair": {
    "lastRepairDate": "2026-08-10",
    "repairsThisMonth": 1
  },
  "updatedAt": "2026-08-17T14:00:00Z",
  "clientVersion": "2.2.0"
}
```

### Reglas de sincronización

- **Estrategia:** último `updatedAt` gana, con merge manual si conflicto grande (mostrar diálogo al usuario).
- **Sync automático:** al completar lección, al abrir app (si hay red), cada 24h con WorkManager.
- **Offline-first:** siempre escribir local primero; cola de sync pendiente.

---

## 4. Flujo: Iniciar sesión con Google

```
Usuario → Perfil → "Conectar con Google"
    → Credential Manager / Google Sign-In
    → ID Token enviado al backend
    → Backend verifica token con Google
    → Crea o recupera usuario
    → Descarga progreso remoto
    → Merge con local (preguntar si hay conflicto)
    → Guarda en EncryptedSharedPreferences
```

### Permisos AndroidManifest (cuando se implemente)

```xml
<uses-permission android:name="android.permission.INTERNET" />
```

> Hoy la app no tiene internet. Este permiso solo se añade cuando el usuario activa la cuenta.

### Dependencias Gradle (futuro)

```kotlin
implementation("androidx.credentials:credentials:1.3.0")
implementation("androidx.credentials:credentials-play-services-auth:1.3.0")
implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")
implementation("com.android.billingclient:billing-ktx:7.0.0")
implementation("androidx.work:work-runtime-ktx:2.9.0")
```

---

## 5. Flujo: Reparar racha (monetización)

### Producto en Google Play Console

| Campo | Valor sugerido |
|-------|----------------|
| Product ID | `streak_repair` |
| Tipo | Consumible (se puede comprar varias veces) |
| Precio | $0.49 – $0.99 USD |
| Nombre | "Reparar racha" |
| Descripción | "Recupera tu racha si perdiste un día de práctica" |

### Lógica de negocio

1. Usuario pierde racha (no practicó ayer ni hoy antes de medianoche local).
2. En Perfil o popup: **"¿Perdiste tu racha de X días? Repárala por $0.69"**.
3. Usuario compra → Google Play Billing confirma.
4. App envía `purchaseToken` al backend.
5. Backend verifica con [Google Play Developer API](https://developers.google.com/android-publisher).
6. Si válido: `streak` = streak anterior + 1 (o restaurar valor guardado en `lastStreakBeforeBreak`).
7. Máximo **2 reparaciones por mes** (anti-abuso).

### Alternativa gratuita (retención)

- 1 reparación gratis al mes para usuarios con cuenta Google.
- Reparaciones extra de pago.

---

## 6. Seguridad

| Riesgo | Mitigación |
|--------|------------|
| Progreso falsificado | Backend valida; no confiar solo en el cliente |
| Compras falsas | Verificar `purchaseToken` server-side |
| Robo de cuenta | Solo Google OAuth; sin contraseñas propias |
| Datos en tránsito | HTTPS obligatorio (TLS 1.2+) |
| Token en dispositivo | EncryptedSharedPreferences (ya implementado) |
| GDPR / privacidad | Política de privacidad; borrar cuenta y datos |

### Política de privacidad (requerida para Play + Google Sign-In)

Debe declarar:

- Qué datos se recogen (email, progreso del juego).
- Que no se venden datos a terceros.
- Cómo solicitar eliminación de cuenta.

---

## 7. Pantallas nuevas (UI)

### Perfil → sección "Cuenta"

```
┌─────────────────────────────────┐
│  🔐 Cuenta                      │
│  [ Conectar con Google ]        │
│  o                              │
│  ✅ conectado como user@gmail   │
│  Última sync: hace 2 min        │
│  [ Sincronizar ahora ]          │
└─────────────────────────────────┘
```

### Diálogo racha perdida

```
┌─────────────────────────────────┐
│  💔 Perdiste tu racha de 12 días │
│                                 │
│  [ Reparar – $0.69 ]            │
│  [ Empezar de nuevo ]           │
└─────────────────────────────────┘
```

---

## 8. Plan de implementación por fases

### Fase 1 – Infraestructura (1 semana)

- [ ] Crear proyecto Firebase o API en Cloud Run
- [ ] Configurar Google Cloud Console + OAuth Client ID (Android)
- [ ] Endpoint `POST /auth/google` y `GET/PUT /progress`
- [ ] Política de privacidad (URL pública)

### Fase 2 – Login y sync (1 semana)

- [ ] Pantalla conectar Google en Perfil
- [ ] SyncService + WorkManager
- [ ] Merge local/remoto con diálogo de conflicto
- [ ] Añadir permiso INTERNET (solo cuando usuario conecta cuenta)

### Fase 3 – Billing racha (1 semana)

- [ ] Producto `streak_repair` en Play Console
- [ ] Integrar Play Billing Library
- [ ] Backend verificación de compra
- [ ] UI reparar racha + límites mensuales

### Fase 4 – QA y lanzamiento

- [ ] Pruebas con cuentas de prueba de Play Billing
- [ ] Pruebas offline → online → offline
- [ ] Actualizar listing de Play Store

---

## 9. Costos estimados

| Servicio | Costo mensual (usuarios pequeños) |
|----------|-------------------------------------|
| Firebase Spark (free tier) | $0 hasta ~50k lecturas/día |
| Cloud Run (si API propia) | ~$0–5 con poco tráfico |
| Google Play (comisión) | 15% en primeros $1M/año (programa reducido) |
| Dominio + privacidad | ~$10/año |

**Ingreso ejemplo:** 100 reparaciones/mes × $0.69 × 85% ≈ **$58/mes** (después de comisión Google).

---

## 10. Checklist legal (Google Play)

- [ ] Política de privacidad enlazada en Play Console
- [ ] Declarar uso de datos de cuenta Google
- [ ] Configurar "Data safety" en Play Console
- [ ] Producto in-app registrado y aprobado
- [ ] Cuenta de comerciante Google Play activa

---

## 11. Resumen

| Función | Sin cuenta | Con Google |
|---------|------------|------------|
| Curso offline | ✅ | ✅ |
| Progreso local cifrado | ✅ | ✅ |
| Backup en nube | ❌ | ✅ |
| Multi-dispositivo | ❌ | ✅ |
| Reparar racha (pago) | ❌ | ✅ |

La implementación puede hacerse **sin romper** el modo offline actual: la cuenta y el internet son opt-in.

---

*Documento creado para LinuxLingo v2.2 – solo planificación, sin implementar backend aún.*
