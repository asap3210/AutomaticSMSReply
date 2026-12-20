# Respuesta automática por SMS (Android)

App Android que, cuando una llamada de uno de los números que eliges suena sin contestar durante
un número de tonos (o de segundos) que tú fijas, envía a ese número un SMS con un mensaje
elegido de tu lista de mensajes predeterminados.

Es la versión SMS de [AutomaticWhatsAppReply](https://github.com/asap3210/AutomaticWhatsAppReply):
misma pantalla y mismos ajustes, pero el mensaje sale por SMS directamente, sin abrir ninguna app
y sin servicio de accesibilidad. Funciona aunque el móvil esté bloqueado.

## Cómo funciona

1. La app escucha el estado del teléfono. Cuando una llamada entrante empieza a sonar, cuenta el tiempo.
2. Si la llamada se contesta, no hace nada.
3. Si deja de sonar sin contestarse (cuelga quien llama o la rechazas), comprueba:
   - que el número está en tu lista, y
   - que ha sonado al menos el umbral configurado (tonos × segundos por tono, o segundos).
4. Envía el SMS con el mensaje elegido para ese número y apunta en el **Registro** si se envió o no.

Detalles importantes:

- **Tonos**: Android no informa de los tonos, así que se calculan a partir del tiempo. En España
  un tono dura unos 5 segundos (ajustable en "Segundos por tono").
- **Coste**: los SMS los envía tu SIM, así que se cobran según tu tarifa.
- **Doble SIM**: se usa la SIM configurada por defecto para SMS en Android.
- **Plan B**: si falta el permiso de SMS o el envío falla (sin cobertura, modo avión...), te deja
  una notificación; al tocarla se abre tu app de mensajes con el SMS ya escrito.
- Los mensajes predeterminados terminan con "(Mensaje automático)" para que quien llama sepa
  que no lo has escrito tú en ese momento. Puedes cambiarlos.

## Instalación

1. Descarga el APK: en GitHub, pestaña **Actions** → última ejecución de "Compilar APK" →
   apartado **Artifacts** → `RespuestaSMS-apk` (es un .zip con el `app-release.apk`).
2. Pásalo al móvil y ábrelo. Android pedirá permitir "instalar apps de origen desconocido".
3. Abre la app y, en la sección **1. Permisos**:
   - **Conceder permisos de llamadas, SMS y notificaciones**. En Android 13 o superior, al estar
     instalada fuera de Play Store, el permiso de SMS o de registro de llamadas puede salir como
     "Ajuste restringido". Ve a Ajustes → Aplicaciones → Respuesta SMS → menú ⋮ →
     **Permitir ajustes restringidos**, y vuelve a concederlos.
   - **Quitar la optimización de batería**, para que Android no cierre la app.
4. En **2. Cuándo enviar** elige tonos o segundos y pulsa **Guardar**.
5. En **3. Mensajes predeterminados** revisa, edita (botón **Editar**), borra o añade mensajes.
6. En **4. Números seleccionados** añade los números (desde la agenda o a mano) y elige qué
   mensaje recibe cada uno. Con **Probar envío** puedes comprobar que el SMS sale.

El **Registro** al final de la pantalla muestra qué ha pasado con cada llamada y cada SMS.

## Compilar

El APK se compila automáticamente en GitHub Actions con cada push. En local:

```
./gradlew assembleRelease
```

Requiere el Android SDK (compileSdk 35) y JDK 17 o superior.
