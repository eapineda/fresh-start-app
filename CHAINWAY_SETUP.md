# Chainway C72 UHF Scanner App - Setup Instructions

Esta app está lista para compilar en APK para tu Chainway C72. Sigue estos pasos:

## 1. Requisitos Previos
- **Android Studio** instalado
- **Git** instalado
- **Node.js** y npm instalados
- El **SDK oficial de Chainway** (archivo JAR o AAR)

## 2. Exportar y Clonar el Proyecto

1. En Lovable, haz clic en el botón **"Export to Github"** en la esquina superior derecha
2. Conecta tu cuenta de GitHub y exporta el proyecto
3. En tu computadora, clona el repositorio:
   ```bash
   git clone <tu-repo-url>
   cd <nombre-del-proyecto>
   ```

## 3. Instalar Dependencias

```bash
npm install
```

## 4. Inicializar Capacitor

```bash
npx cap init
```

Cuando te lo pida, usa estos valores:
- **App ID**: `app.lovable.ab2a432cc53e48c5992ba4b1b3feee3c`
- **App Name**: `Chainway C72 Scanner`

## 5. Agregar la Plataforma Android

```bash
npx cap add android
npx cap update android
```

## 6. Integrar el SDK de Chainway

### A. Obtener el SDK
- Descarga el SDK oficial de Chainway desde su sitio web o contacta con su soporte
- Busca el archivo JAR o AAR (normalmente llamado algo como `DeviceAPI.jar` o `chainway-uhf-sdk.aar`)

### B. Agregar el SDK al Proyecto Android

1. Copia el archivo SDK a la carpeta de librerías:
   ```bash
   mkdir -p android/app/libs
   cp /ruta/al/sdk/DeviceAPI.jar android/app/libs/
   ```

2. Edita `android/app/build.gradle` y agrega en la sección `dependencies`:
   ```gradle
   dependencies {
       // ... otras dependencias ...
       implementation files('libs/DeviceAPI.jar')
   }
   ```

### C. Configurar Permisos

El archivo `android/app/src/main/AndroidManifest.xml` ya debería tener estos permisos, pero verifica:
```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
```

## 7. Build del Proyecto Web

```bash
npm run build
```

## 8. Sincronizar con Android

```bash
npx cap sync android
```

## 9. Abrir en Android Studio

```bash
npx cap open android
```

O manualmente abre la carpeta `android/` en Android Studio.

## 10. Compilar el APK

### Opción A: Debug APK (para testing)
1. En Android Studio: `Build > Build Bundle(s) / APK(s) > Build APK(s)`
2. El APK estará en: `android/app/build/outputs/apk/debug/app-debug.apk`

### Opción B: Release APK (para producción)
1. Genera un keystore (primera vez):
   ```bash
   keytool -genkey -v -keystore chainway-release.keystore -alias chainway -keyalg RSA -keysize 2048 -validity 10000
   ```

2. Edita `android/app/build.gradle` y agrega:
   ```gradle
   android {
       signingConfigs {
           release {
               storeFile file("../../chainway-release.keystore")
               storePassword "tu_password"
               keyAlias "chainway"
               keyPassword "tu_password"
           }
       }
       buildTypes {
           release {
               signingConfig signingConfigs.release
               minifyEnabled false
               proguardFiles getDefaultProguardFile('proguard-android.txt'), 'proguard-rules.pro'
           }
       }
   }
   ```

3. En Android Studio: `Build > Generate Signed Bundle / APK > APK`
4. El APK firmado estará en: `android/app/build/outputs/apk/release/app-release.apk`

## 11. Instalar en el C72

### Via USB:
```bash
adb install android/app/build/outputs/apk/debug/app-debug.apk
```

### Via Android Studio:
1. Conecta el C72 via USB
2. Habilita "Developer Options" y "USB Debugging" en el C72
3. En Android Studio: `Run > Run 'app'`

## Configuración del Lector UHF

La app está configurada para:
- **Potencia**: 30 dBm (máximo alcance ~5 metros)
- **Session**: 1 (lectura rápida)
- **Target**: A
- **Power On**: Automático al abrir la app
- **Trigger físico**: Soportado (botones L1/R1 del C72)

## Solución de Problemas

### El lector no enciende
- Verifica que el SDK JAR esté correctamente agregado en `libs/`
- Comprueba los logs de Android Studio (Logcat) para errores específicos

### No lee tags
- Asegúrate de que los tags sean EPC Gen2
- Verifica que estén dentro del rango de 5 metros
- Comprueba la batería del C72

### El trigger físico no funciona
- Verifica que el plugin esté correctamente registrado
- Comprueba los KeyCodes en el código si tu C72 usa diferentes códigos

## Actualizaciones Futuras

Cada vez que hagas cambios en Lovable:
1. `git pull` para obtener los cambios
2. `npm run build`
3. `npx cap sync android`
4. Recompila el APK

## Soporte

- **Documentación Capacitor**: https://capacitorjs.com/docs/android
- **SDK Chainway**: Contacta al soporte de Chainway
- **Lovable Docs**: https://docs.lovable.dev/
