# DevDock - Plugin de IntelliJ IDEA para OpenCode

## Introducción

DevDock es un plugin para IntelliJ IDEA que integra OpenCode CLI directamente en el IDE, permitiéndote ejecutar comandos de OpenCode sin necesidad de salir del entorno de desarrollo. El plugin proporciona una terminal integrada dentro de una ventana de herramientas dedicada, facilitando el acceso a las funcionalidades de OpenCode durante el desarrollo.

## Archivos del Proyecto

### plugin.xml
Archivo de configuración principal del plugin ubicado en `src/main/resources/META-INF/plugin.xml`. Define:
- Identificador del plugin: `com.design_system.opencode`
- Nombre visual: "DevDock"
- Proveedor: Design System
- Dependencias: Require el plugin de Terminal de JetBrains
- Configuración de la ventana de herramientas con icono personalizado

### build.gradle.kts
Archivo de configuración de Gradle para la compilación del plugin. Define:
- Grupo: `com.design_system`
- Versión: `1.0`
- Plugin IntelliJ Platform v2.5.0
- Dependencia de IntelliJ IDEA Community 2025.1
- Plugin de Terminal bundled
- Toolchain Java 21

### settings.gradle.kts
Archivo de configuración del proyecto Gradle que define el nombre del proyecto y otros ajustes de contexto.

### OpenCodeToolWindowFactory.java
Clase principal del plugin ubicada en `src/main/java/com/design_system/OpenCodeToolWindowFactory.java`. Implementa:
- Creación de ventana de herramientas en el panel derecho
- Integración con TerminalToolWindowManager de IntelliJ
- Verificación de instalación de OpenCode CLI
- Inicio automático de la terminal con el comando OpenCode
- Notificación visual cuando OpenCode no está instalado

## Comandos Gradle Disponibles

### `./gradlew clean`
Limpia los archivos de compilación generados anteriormente, eliminando el directorio `build/`.

### `./gradlew build`
Compila el proyecto y genera los archivos del plugin sin crear el paquete distribuible.

### `./gradlew runIde`
Ejecuta una instancia de IntelliJ IDEA con el plugin instalado para pruebas y desarrollo.

### `./gradlew buildPlugin`
Genera el archivo JAR distribuible del plugin en `build/libs/Plugin-OpenCode-1.0.jar`.

## Requisitos Previos

- IntelliJ IDEA 2025.1 o superior
- OpenCode CLI instalado en el sistema
- Java 21 configurado

## Instalación

1. Compilar el plugin: `./gradlew buildPlugin`
2. Instalar el JAR generado en IntelliJ IDEA desde Settings > Plugins > Install Plugin from Disk

## Licencia

MIT License - Copyright (c) 2026 Design System