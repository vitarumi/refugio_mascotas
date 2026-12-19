Sistema de Gestión de Refugio de Mascotas

Aplicación de escritorio en JavaFX conectada a Oracle Database mediante JDBC, aplicando arquitectura en capas (MVC + DAO + Repository) e inyección de dependencias.

## Requisitos previos
* Java 17 o superior
* Maven
* Oracle Database XE (puerto `1521`, SID `xe`)

## Configuración de Base de Datos
1. Ejecutar el script SQL incluido en el proyecto en Oracle SQL Developer para crear la tabla `MASCOTA`.
2. Verificar las credenciales en `src/main/java/cl/duoc/refugio/util/ConexionBD.java`:
    * **URL:** `jdbc:oracle:thin:@localhost:1521:xe`
    * **Usuario:** `SYSTEM`
    * **Contraseña:** `777`
      *(Modificar usuario y contraseña según la configuración local de Oracle).*

## Ejecución
Ejecutar la clase principal `cl.duoc.refugio.app.App` desde IntelliJ IDEA o mediante Maven (`mvn javafx:run`).