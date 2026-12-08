# ft_hangouts

Aplicación Android para guardar contactos y hablar con ellos por SMS, desarrollada en Java como parte del currículo de **42 Madrid**.

## Demo
[Grabación de pantalla desde 2026-12-08 19-43-07.webm](https://github.com/user-attachments/assets/50243284-e6ac-4725-bbf4-e60d179544cb)

---

## Índice

- [Sobre el proyecto](#sobre-el-proyecto)
- [Funcionalidades](#funcionalidades)
- [Tecnologías](#tecnologías)
- [Estructura del proyecto](#estructura-del-proyecto)
- [Base de datos](#base-de-datos)
- [Cómo funciona por dentro](#cómo-funciona-por-dentro)
- [Instalación y ejecución](#instalación-y-ejecución)
- [Cómo probarlo](#cómo-probarlo)
- [Permisos](#permisos)
- [Autora](#autora)

## Sobre el proyecto

El objetivo de ft_hangouts es entender cómo funciona una aplicación móvil y cómo se relaciona con el sistema operativo Android: el ciclo de vida de las actividades, los permisos en tiempo de ejecución, los cambios de configuración (idioma, orientación) y la comunicación con el sistema a través de *broadcasts*.

La app permite crear una agenda propia, independiente de la agenda del teléfono, e intercambiar SMS con cada contacto guardado.

Una condición del subject es no usar **ninguna librería externa**, así que todo está construido con el SDK de Android: no hay AndroidX, ni Material Components, ni ninguna dependencia en `build.gradle`.

## Funcionalidades

### Parte obligatoria

| Funcionalidad | Descripción |
|---|---|
| Crear contacto | Formulario con nombre, apellidos, teléfono, correo, dirección y notas |
| Editar contacto | Mismo formulario, con los datos cargados y validación de campos |
| Borrar contacto | Con confirmación; se borran también su conversación y su foto |
| Pantalla principal | Lista con avatar, nombre y último mensaje de cada contacto |
| Detalle | Al pulsar un contacto se abre su ficha completa |
| Enviar SMS | Desde la conversación de cada contacto |
| Recibir SMS | Los mensajes de contactos guardados aparecen en su conversación, aunque la app esté cerrada |
| Historial | Burbujas diferenciadas con el remitente, el destinatario y la hora |
| Color de cabecera | Menú con 8 colores; la elección se guarda entre sesiones |
| Dos idiomas | Español por defecto e inglés; cambia según el idioma del sistema |
| Toast de segundo plano | Al volver a la app se muestra cuándo pasó a segundo plano |
| Orientación | Funciona en vertical y horizontal sin perder datos |
| Icono | Logo de 42 |

### Bonus

- **Foto de perfil** para cada contacto, elegida desde la galería.
- **Contacto automático**: si llega un SMS de un número desconocido, se crea un contacto con el número como nombre.
- **Interfaz Material Design** usando el tema Material del propio sistema.
- **Llamar** a un contacto directamente desde la app.

## Tecnologías

- **Lenguaje:** Java 17
- **SDK:** Android (minSdk 26 · targetSdk 34)
- **Base de datos:** SQLite (`SQLiteOpenHelper`)
- **Build:** Gradle 8.7 · Android Gradle Plugin 8.5
- **IDE:** Android Studio

## Estructura del proyecto

```
ft_hangouts/
├── app/src/main/
│   ├── AndroidManifest.xml
│   ├── java/com/sofernan/fthangouts/
│   │   ├── HangoutsApp.java            Control del paso a segundo plano
│   │   ├── data/
│   │   │   ├── HangoutsContract.java   Nombres de tablas y columnas
│   │   │   ├── DatabaseHelper.java     Creación de la base de datos
│   │   │   ├── Contact.java            Modelo de contacto
│   │   │   ├── Message.java            Modelo de mensaje
│   │   │   ├── ContactRepository.java  Operaciones sobre contactos
│   │   │   └── MessageRepository.java  Operaciones sobre mensajes
│   │   ├── sms/
│   │   │   ├── SmsReceiver.java        Recepción de SMS entrantes
│   │   │   └── SmsSender.java          Envío de SMS
│   │   ├── ui/
│   │   │   ├── BaseActivity.java       Lógica común a todas las pantallas
│   │   │   ├── MainActivity.java       Lista de contactos
│   │   │   ├── ContactDetailActivity.java
│   │   │   ├── ContactEditActivity.java
│   │   │   ├── ConversationActivity.java
│   │   │   ├── ContactAdapter.java
│   │   │   ├── MessageAdapter.java
│   │   │   └── ColorPickerDialog.java
│   │   └── util/
│   │       ├── AvatarUtils.java        Foto o iniciales del contacto
│   │       ├── DataNotifier.java       Aviso interno de datos nuevos
│   │       ├── HeaderColor.java        Paleta y preferencia de color
│   │       ├── PhoneUtils.java         Comparación de números
│   │       └── PhotoStorage.java       Guardado de fotos de perfil
│   └── res/
│       ├── layout/                     Pantallas en vertical
│       ├── layout-land/                Ficha de contacto en horizontal
│       ├── values/                     Textos en español (por defecto)
│       └── values-en/                  Textos en inglés
└── build.gradle
```

## Base de datos

La app no usa la agenda del sistema. Tiene su propia base de datos `hangouts.db` con dos tablas:

**contacts**

| Columna | Tipo | Notas |
|---|---|---|
| `_id` | INTEGER | Clave primaria |
| `first_name` | TEXT | Obligatorio |
| `last_name` | TEXT | |
| `phone` | TEXT | Obligatorio y único por contacto |
| `email` | TEXT | Se valida el formato |
| `address` | TEXT | |
| `notes` | TEXT | |
| `photo_path` | TEXT | Ruta de la foto en la memoria interna |

**messages**

| Columna | Tipo | Notas |
|---|---|---|
| `_id` | INTEGER | Clave primaria |
| `contact_id` | INTEGER | Clave foránea a `contacts` con `ON DELETE CASCADE` |
| `body` | TEXT | Texto del mensaje |
| `date` | INTEGER | Fecha en milisegundos |
| `outgoing` | INTEGER | `1` si es enviado, `0` si es recibido |

## Cómo funciona por dentro

**Segundo plano y Toast.** `HangoutsApp` registra un `ActivityLifecycleCallbacks` y cuenta las actividades visibles. Cuando el contador llega a 0, la app ha pasado a segundo plano y se guarda la hora en `SharedPreferences`. Cuando vuelve a 1, se muestra el Toast. Los giros de pantalla se descartan con `isChangingConfigurations()`, porque en ellos la actividad se destruye y se recrea pero la app nunca deja de estar visible.

**Recepción de SMS.** `SmsReceiver` está declarado en el manifest y escucha `SMS_RECEIVED`, así que recibe mensajes aunque la app esté cerrada. Reconstruye los SMS largos que llegan en varias partes y busca al remitente comparando los últimos 9 dígitos (así `+34 600 11 22 33` y `600112233` son el mismo número). Si no lo encuentra, crea el contacto. Después avisa a las pantallas abiertas para que se actualicen al momento.

**Color de cabecera.** Todas las actividades heredan de `BaseActivity`, que aplica el color guardado a la barra de acciones y a la barra de estado, y ofrece el menú para cambiarlo. Cada pantalla tiñe además sus propios botones con ese color.

**Idiomas.** Los textos están en `values/strings.xml` (español, por defecto) y `values-en/strings.xml` (inglés). Android elige uno según el idioma del sistema, y las fechas se formatean con el `Locale` del dispositivo.

**Fotos.** La imagen elegida se copia a la memoria interna de la app, reducida a 512 px y con la orientación EXIF corregida. Así no depende de que siga existiendo en la galería.

## Instalación y ejecución

### Requisitos

- Android Studio
- Un emulador o un móvil Android con Android 8.0 o superior
- En Linux, KVM activado para que el emulador vaya fluido

### Pasos

1. Clonar el repositorio:
   ```bash
   git clone <url-del-repositorio> ft_hangouts
   ```
2. Abrir Android Studio → **Open** → seleccionar la carpeta `ft_hangouts`.
3. Esperar a que termine el **Gradle Sync**.
4. Crear un dispositivo virtual en **Device Manager** (por ejemplo, Pixel 7 con API 34).
5. Pulsar **Run ▶**.
6. Aceptar los permisos de SMS la primera vez que se abre la app.

## Cómo probarlo

| Qué probar | Cómo |
|---|---|
| Recibir un SMS | En el emulador: **⋯ → Phone**, escribir el número y el texto → **Send Message** |
| Contacto automático | Enviar un SMS desde un número que no esté guardado |
| Enviar un SMS | Abrir un segundo emulador y usar su puerto como número (por ejemplo, `5556`) |
| Toast | Pulsar inicio y volver a abrir la app |
| Orientación | Girar el emulador con los botones de rotación |
| Idioma | Ajustes → System → Languages → poner English el primero |
| Color de cabecera | Menú **⋮ → Color de cabecera** |

## Permisos

| Permiso | Para qué se usa |
|---|---|
| `SEND_SMS` | Enviar mensajes a los contactos |
| `RECEIVE_SMS` | Recibir mensajes y guardarlos en la conversación |
| `CALL_PHONE` | Llamar directamente desde la app. Si se deniega, se abre el marcador con el número escrito |

Todos se piden en tiempo de ejecución. La app sigue funcionando como agenda aunque se denieguen.

## Autora

**Soraya Fernández** · [`sofernan`](https://profile.intra.42.fr/users/sofernan) · 42 Madrid
