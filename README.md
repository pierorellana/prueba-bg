# Banco Demo

Aplicación bancaria **ficticia** para una prueba técnica: app Android (Kotlin + Jetpack Compose) y servicio
backend (ASP.NET Core .NET 10). Todos los datos son sintéticos y todo se ejecuta en local; no hay usuarios,
cuentas, credenciales ni dinero reales.

Las instrucciones de la prueba están en [`INSTRUCCIONES_CANDIDATO.md`](INSTRUCCIONES_CANDIDATO.md).

## Software necesario

- .NET SDK 10
- Android Studio 2026.2 o posterior (incluye el JDK), con la plataforma Android 37 instalada
- Un emulador Android (API 26 o superior)

## Backend

Desde la raíz del repositorio:

```bash
dotnet restore backend/BancoDemo.Api
```

```bash
dotnet run --project backend/BancoDemo.Api --urls http://localhost:5080
```

Base URL: `http://localhost:5080`. Los datos viven en memoria y se restablecen al reiniciar el servicio.

## App Android

1. Inicia el backend.
2. Abre la carpeta `android/` en Android Studio y espera la sincronización de Gradle.
3. Inicia un emulador y ejecuta la configuración `app`.
4. Ingresa con el usuario ficticio **`demo`** y la contraseña **`demo123`**.

Desde el emulador, la app usa `http://10.0.2.2:5080/` (el `localhost` del equipo anfitrión). Si necesitas otra
dirección, pásala como propiedad de Gradle, por ejemplo para un dispositivo físico:

```bash
adb reverse tcp:5080 tcp:5080
```

```bash
cd android && ./gradlew installDebug -PbancoDemoApiBaseUrl=http://localhost:5080/
```

Para usar `./gradlew` en la terminal, `JAVA_HOME` debe apuntar a un JDK; en macOS puedes usar el de Android Studio:

```bash
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
```

## Áreas de la aplicación

- Inicio de sesión de demostración
- Inicio
- Movimientos
- Transferencias programadas (listar, crear, ver detalle y cancelar)

## Video explicativo

Demostración del funcionamiento, un escenario alternativo, la organización del código y una dificultad resuelta.

[![Ver video explicativo](https://drive.google.com/thumbnail?id=13AvMM-KJT0CzHp3yMWidxc0mzupIUUat&sz=w1000)](https://drive.google.com/file/d/13AvMM-KJT0CzHp3yMWidxc0mzupIUUat/view?usp=sharing)

Si la imagen no carga, abre el video aquí: [Ver video en Google Drive](https://drive.google.com/file/d/13AvMM-KJT0CzHp3yMWidxc0mzupIUUat/view?usp=sharing)

El análisis de la solución está en [`ANALISIS.txt`](ANALISIS.txt).

## Pruebas

```bash
dotnet test backend/BancoDemo.Api.Tests
```

```bash
cd android && ./gradlew testDebugUnitTest
```

```bash
cd android && ./gradlew connectedDebugAndroidTest
```

## Aviso

Proyecto de demostración: datos ficticios y ejecución exclusivamente local. No lo conectes a servicios externos
ni a entornos productivos, y no reutilices su inicio de sesión de ejemplo en aplicaciones reales.
