# ToDoListApp

Aplicación avanzada de gestión de tareas (ToDoList) desarrollada en Kotlin para Android, implementando arquitectura limpia, persistencia local con Room, preferencias asíncronas con DataStore, consumo de servicios web con Retrofit, internacionalización (Español, Inglés, Japonés), soporte para sensores físicos y validación de UI interactiva (proximidad y acelerometro).

---
## Enlace de descarga para la apk de la app

https://drive.google.com/file/d/1PB7S20nzm5N_dSG3bvEbSWpKLATN9GSk/view?usp=sharing

---

## Características Principales
1. **Gestión Completa de Tareas y Categorías:**
   - Crear, consultar, editar, completar y eliminar tareas y categorías.
   - Validación en tiempo real contra nombres y colores duplicados.
   - Papelera de reciclaje con función de restauración y borrado definitivo.
2. **Integración con API REST (Retrofit + OkHttp):**
   - Sincronización híbrida de datos con servidor backend. (Swagger UI)
   - Métodos implementados: GET, POST, PATCH y DELETE para usuarios y tareas.
   - DTOs protegidos con @Keep y @SerializedName para evitar problemas de ofuscación de código en APKs.
   - Restauración automática de usuario y tareas al reinstalar la aplicación.
3. **Persistencia Local (Room Database):**
   - Base de datos relacional local con entidades (Usuario, Tarea con apiId, Categoria) y DAOs optimizados.
   - Los datos sobreviven al cierre y reinicio del dispositivo.
4. **Preferencias Asíncronas (Jetpack DataStore)**:
   - Almacenamiento persistente y reactivo para el modo oscuro/claro, preferencias de idioma y estado de notificaciones.
5. **Experiencia de Usuario Mejorada (UI/UX):**
   - Diálogos interactivos que no se cierran al cometer un error de validación (resaltado con .error y .requestFocus())
6. **Sensores Físicos Integrados:**
   - Acelerómetro (Sensor.TYPE_ACCELEROMETER): Detección de agitación (shake) para mover la tarea seleccionada a la papelera.
   - Sensor de Proximidad (Sensor.TYPE_PROXIMITY): Detección del gesto de pasar la mano cerca del dispositivo para abrir el diálogo de nueva tarea.
6. **Internacionalización (i18n)**:
   - Soporte multidioma completo (Español `es`, Inglés `en`, Japonés `ja`).

---

##  Arquitectura y Separación de Componentes
El proyecto sigue principios de arquitectura limpia y separación de responsabilidades:
- **Capa de UI**: Actividades (Activity), Adaptadores (RecyclerView Adapter) y Layouts XML optimizados.
- **Capa de Lógica / Dominio**: Corrutinas de Kotlin (lifecycleScope, Dispatchers.IO) para operaciones asíncronas sin bloquear el hilo principal.
- **Capa de Datos**: Repositorios locales (Room), almacenamiento de preferencias (DataStore) y cliente de red (Retrofit).
- **Estructura de paquetes (api.dto)**:
   - ApiService.kt: Definición de endpoints de Retrofit.
   - RetrofitClient.kt: Cliente de red configurado con OkHttpClient e IP base.
   - User.kt & CreateUser.kt & UpdateUser.kt: Modelos DTO de usuario.
   - TaskDto.kt & CreateTask.kt & UpdateTask.kt: Modelos DTO de tareas.

---

##  Guía de Instalación y Ejecución
1. Clona el repositorio en tu máquina local.
2. Abre el proyecto en **Android Studio** (versión Jellyfish / Koala o superior recomendada).
3. Sincroniza el proyecto con Gradle (`Sync Project with Gradle Files`).
4. Conecta un dispositivo Android físico o inicia un Emulador con soporte para API 24 o superior.
5. Ejecuta la aplicación (`Run 'app'`).

---

##  Conclusiones de equipo
Trabajar en este proyecto nos enseñó a entender y el como trabajar en el entorno de desarrollo de android studio para crear una aplicación (To do list) en el ecosistema Android. Llegó a ser complicado y confuso en varias ocasiones debido a que también tuvimos que aprender un lenguaje (kotlin) y una metodología diferente a la que estamos acostumbrados para lograrlo, además de entender como usar una API (Swagger) para una app de forma local.

Consideramos que fue grato el aprendizaje que obtuvimos este cuatrimestre, ahora gracias a lo aprendido, estaremos listos si se nos presenta una situación en donde debamos de crear una app movil.
