# GastosMensuales App

**GastosMensuales** es una aplicación de Android moderna y estética diseñada para ayudarte a rastrear tus gastos mensuales de manera simple y eficiente. Construida con tecnologías modernas como Jetpack Compose y Room Database, ofrece una experiencia de usuario fluida y agradable con un tema violeta personalizado.

## Características

*   **Registro de Gastos**: Agrega gastos fácilmente ingresando el monto y una descripción opcional.
*   **Vista Mensual**: Visualiza el total acumulado de tus gastos del mes actual en la pantalla principal.
*   **Reporte Detallado**: Accede a un reporte mensual detallado donde puedes ver, editar y eliminar gastos individuales.
*   **Navegación Intuitiva**: Cambia entre meses anteriores y futuros para revisar tu historial de gastos.
*   **Soporte Local**: Totalmente localizada al español y optimizada para moneda chilena (CLP) sin decimales.
*   **Tema Personalizado**: Interfaz de usuario atractiva con un tema "Violeta Real" y modo oscuro/claro.
*   **Gestión de Datos**: Todos los datos se guardan localmente en tu dispositivo para mayor privacidad.

## Tecnologías Utilizadas

*   **Lenguaje**: Kotlin
*   **UI Toolkit**: Jetpack Compose (Material 3)
*   **Base de Datos**: Room Database
*   **Arquitectura**: MVVM (Model-View-ViewModel)
*   **Navegación**: Navigation Compose
*   **Asincronía**: Kotlin Coroutines & Flow

## Cómo ejecutar

1.  Abre **Android Studio**.
2.  Selecciona **Open** o **Import Project**.
3.  Navega a la carpeta del proyecto y selecciónala.
4.  Espera a que Gradle termine de sincronizar las dependencias.
5.  Conecta un dispositivo Android o inicia un emulador (API 24+).
6.  Presiona el botón **Run** (triángulo verde) en la barra de herramientas.

## Estructura del Proyecto

*   `ui/`: Contiene todas las pantallas y componentes de la interfaz de usuario (MainScreen, ReportScreen, Theme).
*   `data/`: Define la base de datos, entidades (Expense) y objetos de acceso a datos (DAO).
*   `ExpenseViewModel`: Gestiona la lógica de negocio y el estado de la UI.
*   `tests/`: Tests unitarios y de instrumentación para garantizar la estabilidad.

## Testing

El proyecto incluye tests automatizados:
*   **Unit Tests**: Ejecuta `./gradlew test` para verificar la lógica del ViewModel.
*   **Instrumentation Tests**: Ejecuta `./gradlew connectedAndroidTest` para verificar la base de datos Room en un dispositivo/emulador.
