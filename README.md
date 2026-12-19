# Sistema de Gestión de Citas Médicas
**Evidencia GA7-220501096-AA2-EV02 — Módulos de software codificados y probados**

Richard Medina — ADSO, ficha 3186644 — SENA

## Módulo desarrollado

Se implementa el módulo web de citas médicas: consultar, agendar, reprogramar
y cancelar. La interfaz conserva el encabezado, los colores, los formularios,
la distribución adaptable y los botones de las evidencias de diseño.
El ejercicio utiliza Java, servlets y JSP por exigencia de esta evidencia,
aunque en el plan general se había planteado Node.js.

El modelo de citas conserva los identificadores de paciente y médico, fecha,
hora, motivo y estado definidos en el modelo relacional; el médico se asocia
con su especialidad. El módulo no sustituye al sistema completo: el inicio
de sesión, los medicamentos y los permisos clínicos quedan para su integración.

## Herramientas y ejecución local

Requisitos: JDK 17 o superior, Apache Maven 3.9 y Apache Tomcat 10.1.
No se necesita MySQL para el modo de demostración. Todos los datos son ficticios.

1. Abrir esta carpeta (la que contiene pom.xml) en Visual Studio Code.
2. En la terminal ejecutar:

   ```cmd
   mvn clean test
   mvn package
   ```

3. Copiar `target/sistema-citas-web.war` a la carpeta `webapps` de Tomcat.
4. Iniciar Tomcat con `bin\startup.bat` (Windows) o `bin/startup.sh` (Linux).
5. Abrir http://localhost:8080/sistema-citas-web/ (si Tomcat usa el puerto 8080).
6. Seleccionar médico, fecha futura y hora. Guardar la cita y verificar el listado.
   Probar la modificación, el rechazo de horarios ocupados y la cancelación.

El listado se genera con JSP y JSTL. GET consulta o carga una cita para editar;
POST guarda una nueva cita, actualiza una existente o la marca como cancelada.
El servidor valida fecha, horario, médico y colisiones. Los datos de memoria
se mantienen en la sesión hasta su expiración o reinicio.

## Conexión opcional con MySQL

El repositorio JDBC utiliza las tablas paciente, medico, especialidad y cita
de la base sistema_citas_medicas de las evidencias anteriores. Ejecutar
primero el script SQL de GA6-AA2-EV03 en una base de prueba y contar con al
menos un paciente y un médico asociados a una especialidad.

Antes de iniciar Tomcat, configurar las variables de entorno (ejemplo CMD):

```cmd
set CITAS_DB_URL=jdbc:mysql://localhost:3306/sistema_citas_medicas
set CITAS_DB_USER=usuario_de_prueba
set CITAS_DB_PASSWORD=clave_de_prueba
set CITAS_PACIENTE_ID=1
```

Cambiar el identificador al de un paciente ficticio existente. No guardar
credenciales reales en el código ni utilizar una base clínica. Si no se
define CITAS_DB_URL, se utiliza el modo de memoria. Las consultas JDBC usan
PreparedStatement. El control de disponibilidad es de demostración para una
instancia de la aplicación; una versión en producción requiere transacciones,
restricciones de concurrencia y autenticación efectiva. El modo JDBC no se
ha probado con una instancia MySQL en este entorno.

## Estructura principal

- src/main/java/co/sena/citas/modelo: clases Medico y CitaMedica.
- src/main/java/co/sena/citas/datos: repositorios de memoria y MySQL.
- src/main/java/co/sena/citas/servicio: reglas y validación del agendamiento.
- src/main/java/co/sena/citas/web: CitasServlet (doGet y doPost).
- src/main/webapp: JSP, CSS y JavaScript.
- src/test: pruebas unitarias del servicio de citas.

## Versionamiento

El proyecto contiene un historial Git local. Crear un repositorio vacío en
GitHub que permita acceso al instructor (público con datos ficticios, o
privado con invitación). Desde esta carpeta ejecutar, sustituyendo URL_REAL
por la dirección que GitHub muestra:

```cmd
git remote add origin URL_REAL
git push -u origin main
```

Si Git informa que origin ya existe, comprobarlo con git remote -v y
no sobrescribirlo sin verificar que apunta al repositorio correcto.
Completar ENLACE_REPOSITORIO.txt en la carpeta de entrega con la URL real.
