# Comprobaciones del módulo

## Ejecutadas en el entorno de elaboración

Se compilaron las clases de modelo, datos (incluido el repositorio JDBC) y
servicio con el compilador Java del JDK 21, usando sintaxis y destino Java 17.
Se ejecutó una comprobación directa del servicio con datos en memoria:

- Agendar y consultar una cita: correcto.
- Reprogramar una cita: correcto.
- Cancelar una cita y conservar su estado: correcto.
- Rechazar médico inexistente y fecha pasada: correcto.
- Rechazar horario ocupado por el médico o paciente: correcto.
- Rechazar la cancelación por otro identificador de paciente: correcto.

También se incluyeron cuatro pruebas automatizadas JUnit para ejecutar
mediante Maven. No se ejecutaron estas pruebas JUnit en este entorno.

## Pendientes de ejecución local

No se dispone aquí de Maven ni de Tomcat con las dependencias servlet/JSP.
Por tanto, falta comprobar el empaquetado WAR completo, los formularios en
el navegador y la integración JDBC con una base de prueba si se activa ese modo.

Pasos de comprobación:
1. Ejecutar mvn clean test y mvn package.
2. Desplegar el WAR y comprobar que GET /citas muestra el formulario y el listado.
3. Agendar una cita futura por POST y verificar el mensaje y listado.
4. Reprogramarla y cancelar; verificar el estado final.
5. Intentar duplicar una cita activa; verificar el mensaje de error.
6. Si se activa MySQL, revisar los registros en la tabla cita de la base de prueba.
