# ⚽ Tres en Raya Online

Juego de **tres en raya multijugador en red** para Android, hecho con **Kotlin y Jetpack Compose**, con tema azul y amarillo. Dos jugadores en dispositivos distintos juegan en tiempo real gracias a **Firebase Realtime Database**.

## ✨ Características

- Multijugador en tiempo real entre dos dispositivos
- Lobby con lista de **partidas disponibles** (sin copiar códigos)
- Inicio de sesión **anónimo** con Firebase Authentication
- Detección de ganador y empate, con **resaltado de la línea ganadora**
- **Revancha** y botón para volver al lobby
- Aviso cuando **el rival abandona** la partida
- Borrado automático de partidas abandonadas
- Interfaz en Jetpack Compose con colores azul y amarillo

<img width="108" height="240" alt="1000090450" src="https://github.com/user-attachments/assets/dcce9a2f-e3a9-4c61-a296-c8173bdbbbfd" />

<img width="108" height="240" alt="1000090451" src="https://github.com/user-attachments/assets/ba5037bc-b08f-4495-8629-41027dc949c2" />

<img width="108" height="240" alt="1000090459" src="https://github.com/user-attachments/assets/8e0450a4-2abd-4627-af5b-6227ffcf3443" />

## 🛠️ Tecnologías

| Área | Tecnología |
|---|---|
| Lenguaje | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Arquitectura | Clean Architecture (domain / data / presentation) |
| Inyección de dependencias | Hilt (KSP) |
| Backend | Firebase Realtime Database |
| Autenticación | Firebase Auth (anónima) |
| Asincronía | Coroutines + Flow |
| Navegación | Navigation Compose |
| Imágenes | Coil (soporte GIF) |

## 🏗️ Arquitectura

```
com.example.tresenrayas
├── di/                    # Módulos de Hilt (AppModule, RepositoryModule)
├── domain/                # Kotlin puro, sin dependencias de Android
│   ├── model/             # Game, Board, Player, CellValue, GameStatus, OpenGame
│   ├── repository/        # Interfaces (GameRepository, AuthRepository)
│   └── usecase/           # Lógica de negocio
├── data/
│   ├── remote/            # GameRemoteDataSource, GameDto
│   └── repository/        # Implementaciones de los repositorios
└── ui/
    ├── theme/             # Colores y tema
    └── presentation/      # Pantallas y ViewModels (splash, lobby, game, navigation)
```

La regla de dependencias apunta siempre hacia adentro: `presentation` y `data` conocen a `domain`, pero `domain` no conoce a nadie.

### Principios SOLID aplicados

- **S**: cada caso de uso tiene una sola responsabilidad (`MakeMoveUseCase`, `CheckWinnerUseCase`, `RematchUseCase`...).
- **O**: se puede cambiar Firebase por otro backend sin tocar el dominio.
- **L**: cualquier implementación de `GameRepository` es intercambiable.
- **I**: interfaces pequeñas y específicas (`GameRepository`, `AuthRepository`).
- **D**: los ViewModels y casos de uso dependen de interfaces, no de Firebase.

### Patrones de diseño

- **Repository**: abstrae la fuente de datos.
- **Observer**: Firebase + `Flow` para escuchar cambios en tiempo real.
- **Dependency Injection**: Hilt arma el grafo de dependencias.
- **State**: los ViewModels exponen estados inmutables a la UI.
- **DTO / Mapper**: `GameDto` se convierte al modelo de dominio.

## 🎮 Cómo se juega

1. Abrí la app y escribí tu nombre.
2. Tocá **Crear partida** y esperá a un rival, o elegí una partida de la lista de **Partidas disponibles**.
3. Juegan por turnos: empieza ✕ (amarillo) y sigue ○ (blanco).
4. Gana quien complete una fila, columna o diagonal.
5. Al terminar, elegí **Revancha** o **Volver al lobby**.

## 🚀 Cómo ejecutarlo

### Requisitos

- Android Studio (Giraffe o superior)
- JDK 17
- Dispositivo o emulador con Android 7.0 (API 24) o superior
- Cuenta de Google para Firebase

### Configuración de Firebase

1. Creá un proyecto en [Firebase Console](https://console.firebase.google.com).
2. Agregá una app Android con el package `com.example.tresenrayas`.
3. Descargá `google-services.json` y copialo en la carpeta `app/`.
4. Activá **Authentication → Método de acceso → Anónimo**.
5. Creá una **Realtime Database** y publicá estas reglas:

```json
{
  "rules": {
    "games": {
      ".indexOn": ["status"],
      ".read": "auth != null",
      "$gameId": {
        ".write": "auth != null && ( (!data.exists() && newData.child('playerXId').val() === auth.uid) || data.child('playerXId').val() === auth.uid || data.child('playerOId').val() === auth.uid || (data.child('status').val() === 'WAITING' && !data.child('playerOId').exists() && newData.child('playerOId').val() === auth.uid) )",
        "status": {
          ".validate": "newData.isString() && (newData.val() === 'WAITING' || newData.val() === 'PLAYING')"
        }
      }
    }
  }
}
```

### Compilar

1. Abrí el proyecto en Android Studio y esperá la sincronización de Gradle.
2. **Build → Rebuild Project**.
3. Corré la app en **dos dispositivos o emuladores** para probar el multijugador.

## 🔒 Seguridad y limitaciones

- Las reglas exigen sesión iniciada y que solo los dos jugadores modifiquen su partida.
- Las reglas **no validan los turnos ni el contenido de las celdas**. Para blindarlo haría falta una Cloud Function que valide cada jugada.
- Dos jugadores que toquen la misma partida a la vez pueden pisarse; se solucionaría con una transacción de Firebase.

## 🗺️ Próximos pasos

- [ ] Tests unitarios del dominio (`CheckWinnerUseCase`, `MakeMoveUseCase`)
- [ ] Transacción al unirse a una partida
- [ ] Alternar quién empieza en cada revancha y marcador
- [ ] Firebase App Check
- [ ] Mover el mapeo `GameDto → Game` a una clase `GameMapper`

## 📄 Licencia

Proyecto personal con fines educativos.
