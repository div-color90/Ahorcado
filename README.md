# El Ahorcado (Jetpack Compose)

Proyecto del 1.er trimestre de **Programación Multimedia y Dispositivos Móviles (PMDM)**,
2.º CFGS Desarrollo de Aplicaciones Multiplataforma.

**Autor:** Angee Carrión Ordóñez

## Descripción

Juego del ahorcado para Android hecho con Kotlin y Jetpack Compose (Material 3).
El jugador escribe su nombre, elige categoría y dificultad y adivina palabras letra a letra.
Al terminar ve su puntuación y un resumen de las palabras jugadas, y puede compartir el resultado.

## Funcionalidades

- Tres categorías (Animales, Informática, Deportes) con 20 o más palabras cada una.
- Tres dificultades: Fácil (8 intentos), Normal (6) y Difícil (4).
- Pistas opcionales: revelan una letra a cambio de un intento.
- Puntuación: 20 puntos por palabra más 5 por cada intento sobrante.
- Resumen de palabras (LazyColumn) y botón para compartir la puntuación (Intent implícito).
- Ajustes: tema claro u oscuro en vivo, 5 o 10 palabras por partida, pistas y categoría visible.
- Textos en español e inglés y diseño adaptable a vertical y horizontal.

## Arquitectura

UI (Compose) → ViewModel (StateFlow) → Datos (Set en memoria)

    com.dam.ahorcado
    ├── data/model          Category, Difficulty
    ├── data/words          AnimalWords, ComputerWords, SportWords
    ├── data                GameConstants
    ├── ui/navigation       Rutas, AppNavHost
    ├── ui/screens          Home, Game, Result, Settings
    ├── ui/theme            Color, Type, Shape, Theme
    └── viewmodel           GameViewModel, SettingsViewModel

- `GameViewModel` contiene toda la lógica y lo comparten Juego y Resultado.
- `SettingsViewModel` guarda los ajustes y el tema se aplica en vivo.
- Navegación con Navigation Compose y argumentos de ruta.

## Cómo ejecutarlo

1. Clona el repositorio: `https://github.com/div-color90/Ahorcado.git`
2. Ábrelo con Android Studio (versión reciente).
3. Espera a que Gradle sincronice (puede pedir instalar el SDK 36).
4. Elige un emulador o un móvil con Android 7.0 (API 24) o superior.
5. Pulsa **Run**.

## Requisitos

- Android Studio con soporte para Jetpack Compose
- Android SDK 37
- minSdk 24

## Notas

Las palabras y los ajustes se guardan solo en memoria, así que se pierden al cerrar la app.