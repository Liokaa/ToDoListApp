# ToDoListApp 📱📝

Aplicación avanzada de gestión de tareas (ToDoList) desarrollada en Kotlin para Android, implementando arquitectura limpia, persistencia local con Room, preferencias asíncronas con DataStore, consumo de servicios web con Retrofit, internacionalización (Español, Inglés, Japonés), y soporte para múltiples sensores físicos (Acelerómetro y Sensor de Luz).

---

## Características Principales

1. **Gestión Completa de Tareas**:
   - Crear, consultar, editar, completar y eliminar tareas de forma fluida.
   - Categorización de tareas y papelera  de reciclaje con restauración.
2. **Persistencia Local (Room Database)**:
   - Base de datos relacional local con entidades (`Usuario`, `Tarea`, `Categoria`) y DAOs optimizados.
   - Los datos y la sesión del usuario sobreviven al cierre y reinicio de la aplicación.
3. **Preferencias Asíncronas (Jetpack DataStore)**:
   - Almacenamiento persistente y reactivo para el modo oscuro/claro, preferencias de idioma y estado de notificaciones.
4. **Consumo de API REST (Retrofit)**:
   - Sincronización y peticiones HTTP con Retrofit (creación, actualización y eliminación de tareas/usuarios).
5. **Sensores Físicos Integrados**:
   - **Acelerómetro (`Sensor.TYPE_ACCELEROMETER`)**: Detecta movimientos de agitación (*shake*) para acciones rápidas.
   - **Sensor de Luz Ambiental (`Sensor.TYPE_LIGHT`)**: Monitorea las condiciones lumínicas del entorno.
6. **Internacionalización (i18n)**:
   - Soporte multidioma completo (Español `es`, Inglés `en`, Japonés `ja`).

---

##  Arquitectura y Separación de Componentes
El proyecto sigue principios de arquitectura limpia y separación de responsabilidades:
- **Capa de UI**: Actividades (`Activity`), Adaptadores (`RecyclerView Adapter`) y Layouts XML optimizados.
- **Capa de Lógica / Dominio**: Corrutinas de Kotlin (`lifecycleScope`, `Dispatchers.IO`) para operaciones asíncronas sin bloquear el hilo principal.
- **Capa de Datos**: Repositorios locales (Room), almacenamiento de preferencias (DataStore) y cliente de red (Retrofit).

---

##  Guía de Instalación y Ejecución
1. Clona el repositorio en tu máquina local.
2. Abre el proyecto en **Android Studio** (versión Jellyfish / Koala o superior recomendada).
3. Sincroniza el proyecto con Gradle (`Sync Project with Gradle Files`).
4. Conecta un dispositivo Android físico o inicia un Emulador con soporte para API 24 o superior.
5. Ejecuta la aplicación (`Run 'app'`).

---

##  Conclusiones de equipo
Trabajar en este proyecto nos enseñó a entender y el como trabajar en el entorno de desarrollo de android studio para crear una aplicación (To do list) en el ecosistema Android. Llegó a ser complicado y confuso en varias ocasiones debido a que también tuvimos que aprender un lenguaje (kotlin) y una metodología diferente a la que estamos acostumbrados para lograrlo, además de entender como usar una API para una app de forma local.

Consideramos que fue grato el aprendizaje que obtuvimos este cuatrimestre, ahora gracias a lo aprendido, estaremos listos si se nos presenta una situación en donde debamos de crear una app movil.
