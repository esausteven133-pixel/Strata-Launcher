<div align="center">
  <img src="docs/branding/banner.svg" alt="Strata Launcher" width="100%" />
  <p>
    <a href="https://github.com/esausteven133-pixel/Strata-Launcher/releases"><img alt="Versiones" src="https://img.shields.io/github/v/release/esausteven133-pixel/Strata-Launcher?label=versi%C3%B3n&color=555b61" /></a>
    <a href="LICENSE"><img alt="Licencia MIT" src="https://img.shields.io/badge/licencia-MIT-555b61" /></a>
    <img alt="Android" src="https://img.shields.io/badge/plataforma-Android-555b61" />
  </p>
  <p><strong>Una pantalla de inicio minimalista para Android.</strong></p>
  <p>
    <a href="https://github.com/esausteven133-pixel/Strata-Launcher/releases/latest">Descargar APK</a> ·
    <a href="#capturas">Capturas</a> ·
    <a href="#compilar">Compilar</a> ·
    <a href="https://github.com/esausteven133-pixel/Strata-Launcher/issues/new?template=propuesta.yml">Enviar propuesta</a>
  </p>
</div>

## Acerca de Strata

Strata Launcher organiza tus aplicaciones en una interfaz sobria, con iconografía en escala de grises y una pantalla de inicio personalizable. Incluye vistas de aplicaciones por categoría y elementos de bienvenida, reloj y música.

## Capturas

### Pantalla de inicio

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/home.png" width="160" alt="Inicio" /><br />Inicio</td>
    <td align="center"><img src="docs/screenshots/clock.png" width="160" alt="Reloj" /><br />Reloj</td>
    <td align="center"><img src="docs/screenshots/music.png" width="160" alt="Música" /><br />Música</td>
  </tr>
</table>

### Aplicaciones y categorías

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/contacts.png" width="150" alt="Contactos" /><br />Contactos</td>
    <td align="center"><img src="docs/screenshots/social.png" width="150" alt="Social" /><br />Social</td>
    <td align="center"><img src="docs/screenshots/games.png" width="150" alt="Juegos" /><br />Juegos</td>
    <td align="center"><img src="docs/screenshots/gallery.png" width="150" alt="Galería" /><br />Galería</td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/apps.png" width="150" alt="Apps" /><br />Apps</td>
    <td align="center"><img src="docs/screenshots/tools.png" width="150" alt="Herramientas" /><br />Herramientas</td>
    <td align="center"><img src="docs/screenshots/settings.png" width="150" alt="Ajustes" /><br />Ajustes</td>
    <td></td>
  </tr>
</table>

## Instalar en Android

1. Abre la [página de versiones](https://github.com/esausteven133-pixel/Strata-Launcher/releases/latest).
2. Descarga el archivo APK desde la sección de recursos de la versión.
3. Abre el archivo en tu dispositivo y sigue las indicaciones de Android. Si se solicita, autoriza la instalación desde la aplicación que abriste para descargarlo.
4. Selecciona Strata Launcher como aplicación de inicio en los ajustes de Android.

## Compilar

Requisitos del proyecto reconstruido

- JDK 17
- Android SDK 35
- Gradle 8.9

Desde la raíz del repositorio ejecuta

~~~sh
gradle :app:assembleDebug
~~~

El APK de depuración aparece en `app/build/outputs/apk/debug/`.

## Estructura

| Carpeta | Contenido |
| --- | --- |
| `app/` | Código Java, manifiesto y recursos editables |
| `apk-contents/` | Archivos extraídos del APK original v23 como referencia |
| `docs/` | Capturas y elementos de presentación |
| `release/` | APK distribuido |

El código fuente se reconstruyó a partir del proyecto de trabajo y se ajustó a la base v23. Los archivos extraídos conservan sus metadatos originales. La distribución Strata utiliza el identificador `com.stratalauncher`.

## Comunidad

- [Proponer una función o mejora](https://github.com/esausteven133-pixel/Strata-Launcher/issues/new?template=propuesta.yml)
- [Consultar incidencias](https://github.com/esausteven133-pixel/Strata-Launcher/issues)
- [Guía de contribución](CONTRIBUTING.md)
- [Código de conducta](CODE_OF_CONDUCT.md)

## Licencia

El código fuente se distribuye bajo la [licencia MIT](LICENSE). Los recursos gráficos de terceros conservan sus respectivas licencias. El fondo procede de Pexels, imagen de c1superstar. Consulta la [licencia de Pexels](https://www.pexels.com/license/).
