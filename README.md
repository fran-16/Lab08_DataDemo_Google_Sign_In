# Lab 08 - DataDemo Google Sign-In

Aplicacion Android desarrollada sobre el Lab 07 DataDemo Retrofit Auth Nav.

## Funcionalidades

- Login con email y password contra API REST.
- Registro de usuarios.
- Boton "Continuar con Google" usando Credential Manager.
- Envio del Google ID Token al endpoint `POST /auth/google`.
- Persistencia de tokens JWT en DataStore.
- Navegacion anidada con grafo de autenticacion y grafo principal.
- Captura GNSS, fotos, videos y audio.
- Perfil con registros locales/nube, sincronizacion, notificaciones y preferencias.

## Configuracion Google

Antes de probar el boton de Google, reemplaza en:

`app/src/main/java/com/rezzalab/demodata/data/remote/NetworkConstants.kt`

la constante:

`GOOGLE_WEB_CLIENT_ID`

por el Web Client ID creado en Google Cloud Console.

Tambien crea una credencial Android en Google Cloud con:

- Package name: `com.rezzalab.demodata`
- SHA-1 debug: `83:22:C6:37:82:63:8D:F2:6D:6C:A6:6C:89:63:E3:8D:E1:3E:C5:6D`

## Ejecucion

Abrir el proyecto en Android Studio, sincronizar Gradle y ejecutar el modulo `app`.
