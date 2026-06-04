# AGENTS.md

DevDock (`com.design_system.opencode`) — plugin de IntelliJ IDEA que abre una tool window dedicada con la CLI de OpenCode corriendo en una terminal embebida.

## Estructura del proyecto

Módulo Gradle único (Kotlin DSL), wrapper de Gradle 9.5.0.

- `build.gradle.kts` — plugin Gradle de IntelliJ Platform v2.5.0; target = IntelliJ IDEA Community 2025.1; dependencia bundled `org.jetbrains.plugins.terminal`; toolchain Java 21.
- `settings.gradle.kts` — `rootProject.name = "Plugin-OpenCode"`. (El id del plugin y el nombre visible difieren, ver Quirks.)
- `src/main/java/com/design_system/OpenCodeToolWindowFactory.java` — único archivo fuente de producción. Registra la tool window `DevDock` (anclada a la derecha) y crea un `TerminalWidget` que auto-ejecuta `opencode`.
- `src/main/resources/META-INF/plugin.xml` — id del plugin `com.design_system.opencode`, nombre visible `DevDock`, `<depends>org.jetbrains.plugins.terminal</depends>`, declara la tool window `DevDock` con icono `/icons/op.png`.
- `src/main/resources/icons/{op.png,opencode.svg,pluginIcon.png}` — `op.png` es el icono de la tool window y está referenciado por ruta en `plugin.xml`; no renombrarlo ni eliminarlo.
- `src/test/` — vacío. No hay tests ni framework de testing configurado.

## Build & ejecución

Todos los comandos se ejecutan desde la raíz del repo con el wrapper.

- `./gradlew build` — solo compila.
- `./gradlew buildPlugin` — produce el JAR distribuible en `build/libs/Plugin-OpenCode-1.0.jar` (instalar vía Settings → Plugins → Install Plugin from Disk).
- `./gradlew runIde` — lanza una IntelliJ sandbox con el plugin preinstalado; bucle principal de desarrollo.
- `./gradlew clean` — borra `build/`.

No hay tareas separadas de lint, formateo, typecheck ni `verifyPlugins` configuradas.

## Verificar antes de commitear

El único chequeo estático disponible es `./gradlew build` — compila el plugin contra el classpath de IntelliJ Platform 2.5.0 y es lo más parecido a CI que tiene este repo. No hay tests ni hooks; después de que `build` pase, hacer una prueba manual con `./gradlew runIde` y confirmar que la tool window `DevDock` se abre correctamente.

## Requisito en runtime

La tool window solo muestra una terminal si la CLI de OpenCode está instalada en el host. La detección está hardcodeada en `OpenCodeToolWindowFactory.isOpenCodeAvailable()` a `%USERPROFILE%\AppData\Roaming\npm\opencode.cmd` invocado con `cmd /c ... --version`. Si la sonda falla, se muestra un panel de "no encontrado" en lugar de la terminal — no hay fallback. El plugin no instala ni actualiza la CLI.

## Quirks con los que un agente puede tropezar

- **Sonda del CLI solo en Windows.** `isOpenCodeAvailable()` usa `USERPROFILE` y `cmd /c`; en macOS/Linux la comprobación siempre falla y solo aparece el panel de "no encontrado". El soporte multiplataforma requiere editar la sonda.
- **Id del plugin vs. nombre del proyecto vs. nombre visible.** Carpeta / proyecto Gradle = `Plugin-OpenCode`; id en `plugin.xml` = `com.design_system.opencode`; etiqueta para el usuario = `DevDock`. No confundirlos al bumpear versiones ni al hacer grep.
- **La versión está duplicada.** `version = "1.0"` en `build.gradle.kts:7` y el bloque `<change-notes>` en `plugin.xml:30`. Mantenerlos sincronizados al publicar.
- **Un solo archivo fuente.** Cualquier comportamiento nuevo va en `OpenCodeToolWindowFactory.java`; no hay capa de servicios, actions ni listeners. Las clases nuevas deben ir bajo `com.design_system` para coincidir con `factoryClass` en `plugin.xml`.
- **El id de la tool window es `DevDock`, no `opencode`.** Cualquier llamada futura a `ToolWindowManager.getToolWindow(...)` debe usar `DevDock`.
- **No hay CI / pre-commit / herramientas de estilo.** No esperar GitHub Actions, hooks, checkstyle, spotless ni detekt. `./gradlew build` + `./gradlew runIde` es el camino completo de verificación.
- **La ruta del icono es crítica.** `plugin.xml:49` referencia `/icons/op.png`; no mover ni renombrar `src/main/resources/icons/op.png`.
