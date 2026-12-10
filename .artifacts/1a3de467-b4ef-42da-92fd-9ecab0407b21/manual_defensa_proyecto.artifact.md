# 🛡️ Manual de Defensa y Explicación para el Profesor - ToDoListApp

Este manual está diseñado para que puedas explicar con seguridad cada parte de tu aplicación durante la revisión o examen, respondiendo con argumentos técnicos sólidos y sencillos.

---

## 🥇 1. Preferencias con DataStore y Caché Síncrona (Prioridad Máxima)
> **¿Qué te preguntará el profesor?**: *"¿Cómo guardas las preferencias del usuario (modo oscuro, idioma, notificaciones) y cómo garantizas que no se pierdan ni tarden en cargar?"*

* **¿Cómo funciona?**:
  - Utilizamos **Jetpack Preferences DataStore** (`androidx.datastore:datastore-preferences`), que es el sucesor moderno, seguro y asíncrono de `SharedPreferences`.
  - Está encapsulado en la clase `SettingsDataStore.kt`. Utiliza **Flows** de Kotlin (`darkModeFlow`, `languageFlow`, `notificationsFlow`) para observar cambios en tiempo real y funciones `suspend` (`saveDarkMode`, `saveLanguage`, `saveNotifications`) para escribir en segundo plano mediante `context.dataStore.edit`.
* **El truco del inicio instantáneo (Caché síncrona)**:
  - Como DataStore es asíncrono, al abrir la app (*Splash Screen* / `InterfazCarga.kt`) se leía tarde y la pantalla parpadeaba en oscuro.
  - Para solucionarlo, cuando el usuario guarda su preferencia en `SettingsDataStore.kt`, también guardamos una copia en una caché rápida de **SharedPreferences** (`user_settings_sync`). Al abrir la app, `InterfazCarga` lee esa caché de forma **síncrona e instantánea** antes de dibujar la vista (`setContentView`), aplicando el tema claro u oscuro sin ningún retraso ni parpadeo.

---

## 📱 2. Uso de Sensores Físicos (Acelerómetro y Proximidad)
> **¿Qué te preguntará el profesor?**: *"¿Qué sensores integraste, cómo funcionan y para qué sirven en la app?"*

* **¿Qué sensores usamos?**:
  1. **Acelerómetro (`Sensor.TYPE_ACCELEROMETER`)**:
     - **¿Qué hace?**: Detecta el movimiento y la aceleración del teléfono en los ejes X, Y y Z mediante la fórmula de magnitud `sqrt(x*x + y*y + z*z)`.
     - **Utilidad en la app**: Al tocar cualquier tarea de la lista para seleccionarla y **agitar el teléfono** con energía, la app detecta el movimiento y manda esa tarea seleccionada directamente a la papelera.
  2. **Sensor de Proximidad (`Sensor.TYPE_PROXIMITY`)**:
     - **¿Qué hace?**: Detecta si hay un objeto físico cerca del sensor superior (cámara frontal).
     - **Utilidad en la app**: Al **pasar la mano por encima de la parte superior del teléfono**, el sensor detecta el cambio de distancia e **inicia automáticamente el diálogo para crear una nueva tarea**, sin necesidad de presionar ningún botón táctil.
* **Ciclo de vida**:
  - Se registran en `onResume()` usando `sensorManager.registerListener(this, sensor, ...)` y se desregistran obligatoriamente en `onPause()` para ahorrar batería y evitar fugas de memoria (*memory leaks*).

---

## 🧪 3. Pruebas Unitarias y Evidencia (Punto 9)
> **¿Qué te preguntará el profesor?**: *"¿Dónde están tus pruebas y qué estás probando?"*

* **¿Cómo funciona?**:
  - Las pruebas unitarias locales se encuentran en `ExampleUnitTest.kt` (dentro de la carpeta `src/test`).
  - Escribimos pruebas automatizadas con **JUnit** que validan la lógica de negocio y la integridad de los modelos de datos principales de la app, como la creación correcta de una `Tarea` y un `Usuario` (verificando que los IDs, títulos, correos y estados booleanos coincidan).
* **Cómo defenderlo**:
  - *"Profesor, ejecutamos las pruebas unitarias localmente en la máquina virtual de desarrollo mediante JUnit y todas pasan en verde exitosamente, validando la consistencia de nuestras entidades de datos antes de interactuar con Room"*.

---

## 🗄️ 4. Persistencia Local con Room (Punto 2)
> **¿Qué te preguntará el profesor?**: *"¿Cómo aseguras que los datos no se borren al cerrar la app y cómo separas la información de cada usuario?"*

* **¿Cómo funciona?**:
  - Utilizamos **Room Database** (`AppDatabase.kt`), una capa de abstracción sobre SQLite.
  - Tenemos 3 entidades principales: `Usuario`, `Tarea` y `Categoria`.
  - **Aislamiento por usuario**: Cada tarea y categoría tiene una columna obligatoria llamada `usuarioId`. Al iniciar sesión, guardamos el ID del usuario en `SharedPreferences` (`ID_USUARIO_LOGUEADO`). Todas las consultas SQL en los DAOs (`TareaDao`, `CategoriaDao`) filtran estrictamente por ese `usuarioId` (`WHERE usuarioId = :userId`), asegurando que ningún usuario vea la información de otro.

---

## 🌐 5. Consumo de API REST con Retrofit (Punto 6)
> **¿Qué te preguntará el profesor?**: *"¿Cómo se conecta tu app con un servidor externo?"*

* **¿Cómo funciona?**:
  - Utilizamos **Retrofit** (`RetrofitClient.kt` y `ApiService.kt`) junto con convertidores Gson para consumir endpoints HTTP.
  - Implementamos operaciones CRUD completas (GET, POST, PATCH, DELETE) para sincronizar usuarios y tareas en la nube.
  - **Manejo de errores / Resiliencia offline (Punto 7)**: Todas las peticiones de red están protegidas con bloques `try-catch` y corrutinas en `Dispatchers.IO`. Si el usuario no tiene internet, la app no se bloquea ni crashea; realiza la operación localmente en Room y muestra un `Toast` indicando que se guardó en modo offline.

---

## 📐 6. Arquitectura, Layouts y Calidad de Código (Puntos 4, 5 y 8)
> **¿Qué te preguntará el profesor?**: *"¿Cómo está estructurado el código y cómo evitas congelar la interfaz?"*

* **Separación de componentes**:
  - **UI**: Activities (`InterfazLista`, `InterfazLogin`, etc.) y Adaptadores de RecyclerView.
  - **Dominio/Lógica**: Corrutinas de Kotlin (`lifecycleScope.launch`, `Dispatchers.IO`) para mantener el hilo principal (*Main Thread*) libre de tareas pesadas (como leer la base de datos o hacer llamadas de red).
  - **Datos**: Clases DAO, Base de datos Room y DTOs de Retrofit organizados limpiamente en la carpeta `database/`.
* **Experiencia de usuario (UX)**:
  - Diseño responsivo con `ConstraintLayout` y `DrawerLayout`.
  - Soporte multi-idioma completo mediante archivos de recursos localizados (`values/strings.xml`, `values-en/strings.xml`, `values-ja/strings.xml`).
