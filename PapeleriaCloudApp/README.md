# PapeleriaCloudApp - Android Studio + Firebase

Proyecto móvil para papelería con Firebase.

## Cambios agregados
- Login moderno con imagen/ilustración de papelería.
- Ya NO muestra usuarios ni contraseñas en pantalla.
- Ya NO muestra el botón visible de crear usuarios base.
- Botón de cerrar sesión en panel ADM.
- Botón de cerrar sesión en panel vendedor.
- Validación de sesión: si no hay usuario, regresa al login.
- Firebase Auth con correo/contraseña.
- Botón Google preparado con Firebase Auth. Para que funcione debes activar Google y agregar SHA-1 en Firebase.
- Firestore para productos, ventas, stock y roles.
- Storage para módulo de impresiones.
- API JSON con Retrofit y RecyclerView.

## Usuarios recomendados en Firebase Authentication
Crea manualmente estos usuarios en Firebase > Authentication > Usuarios:

ADM:
- Correo: adm@papeleria.com
- Contraseña: Admin123*

VENDEDOR:
- Correo: vendedor@papeleria.com
- Contraseña: Venta123*

Después, en Firestore crea o revisa la colección `users` con documentos que tengan:

Para ADM:
```
email: adm@papeleria.com
role: admin
```

Para Vendedor:
```
email: vendedor@papeleria.com
role: seller
```

Si no creas los documentos en `users`, la app detecta por correo: `adm...` entra como administrador y los demás como vendedor.

## Firebase necesario
1. Authentication > Método de acceso > Email/Password activado.
2. Firestore Database creado en modo prueba.
3. Storage creado en modo prueba.
4. `google-services.json` dentro de `app/google-services.json`.
5. El paquete debe ser exactamente: `com.example.papeleriacloud`.

## Google Sign-In
Para que el botón de Google funcione:
1. Firebase > Authentication > Método de acceso > Google > Activar.
2. Android Studio > Gradle > app > signingReport.
3. Copia el SHA-1.
4. Firebase > Configuración del proyecto > Tu app Android > Agregar huella digital.
5. Descarga otra vez `google-services.json`.
6. Reemplázalo en `app/google-services.json`.
7. Sync Project with Gradle Files.

## Firestore reglas temporales para pruebas
```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /{document=**} {
      allow read, write: if request.auth != null;
    }
  }
}
```

## Storage reglas temporales para pruebas
```
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    match /{allPaths=**} {
      allow read, write: if request.auth != null;
    }
  }
}
```

## Nota WhatsApp
Cambia el número del botón WhatsApp en:
`app/src/main/java/com/example/papeleriacloud/activities/SellerActivity.kt`

Busca:
`5210000000000`

y reemplázalo por tu número real con clave de país.
