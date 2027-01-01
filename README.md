# Strata Launcher

Un launcher minimalista para Android con fondo personalizable, widgets de bienvenida, música y reloj.

[Descargar APK](https://github.com/esausteven133-pixel/Strata-Launcher/releases/tag/v23) · [Enviar una propuesta](https://github.com/esausteven133-pixel/Strata-Launcher/issues/new?template=propuesta.yml)

## Vista previa

![Inicio](docs/screenshots/home.png)

![Música](docs/screenshots/music.png)

![Reloj](docs/screenshots/clock.png)

![Contactos](docs/screenshots/contacts.png)

![Juegos](docs/screenshots/games.png)



![Galería](docs/screenshots/gallery.png)

![Apps](docs/screenshots/apps.png)

![Herramientas](docs/screenshots/tools.png)

![Ajustes](docs/screenshots/settings.png)

![Social](docs/screenshots/social.png)

## Compilar

Instala JDK 17, Android SDK 35 y Gradle 8.9. Desde la raíz ejecuta `gradle :app:assembleDebug`. El APK de depuración se genera en `app/build/outputs/apk/debug/`.

## Estructura

- `app/` contiene el código Java, manifiesto y recursos editables.
- `apk-contents/` conserva los archivos extraídos del APK original v23 como referencia.
- `release/` contiene el APK distribuido.
- `docs/screenshots/` contiene las capturas.

El código fuente se reconstruyó a partir del proyecto de trabajo y se ajustó a la base v23. El APK original extraído conserva sus metadatos originales. La nueva distribución usa el identificador `com.stratalauncher` y el certificado Strata Launcher.

## Participar

Abre una [propuesta](https://github.com/esausteven133-pixel/Strata-Launcher/issues/new?template=propuesta.yml) para sugerir funciones o mejoras. También puedes enviar cambios mediante pull requests.

## Licencia

El código fuente se distribuye bajo MIT. Los recursos gráficos de terceros conservan sus respectivas licencias. El fondo procede de Pexels, imagen de c1superstar. Consulta su licencia en https://www.pexels.com/license/.

