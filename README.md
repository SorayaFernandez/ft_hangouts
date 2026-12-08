# ft_hangouts

App Android para gestionar contactos y enviarles SMS. Proyecto de 42 Madrid.

Hecha en **Java** solo con el **SDK de Android**: sin librerías externas (ni AndroidX ni Material Components).

## Funcionalidades

- Crear, editar y borrar contactos (nombre, apellidos, teléfono, correo, dirección, notas y foto)
- Contactos guardados en una base de datos **SQLite propia**
- Pantalla principal con el resumen de cada contacto (avatar, nombre y último mensaje)
- Enviar y recibir SMS, con historial que indica quién envía cada mensaje
- Menú para cambiar el color de la cabecera (se guarda entre sesiones)
- Español por defecto e inglés según el idioma del sistema
- Toast con la hora a la que la app pasó a segundo plano
- Vertical y horizontal

### Bonus

- Foto de perfil en cada contacto
- Contacto creado automáticamente al recibir un SMS de un número desconocido
- Interfaz con principios de Material Design (tema Material del sistema)
- Llamar al contacto desde la app

## Estructura

```
app/src/main/java/com/soraya/fthangouts/
├── HangoutsApp.java        Detecta el paso a segundo plano y muestra el Toast
├── data/                   Base de datos SQLite, modelos y repositorios
├── sms/                    Envío y recepción de SMS
├── ui/                     Pantallas y adaptadores de las listas
└── util/                   Teléfonos, fotos, avatares y color de cabecera
```

