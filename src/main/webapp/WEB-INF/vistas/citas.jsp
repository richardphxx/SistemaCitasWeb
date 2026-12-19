<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Sistema de Gestión de Citas Médicas</title>
    <link rel="stylesheet" href="<c:url value='/css/estilos.css'/>">
    <script defer src="<c:url value='/js/citas.js'/>"></script>
</head>
<body>
<div class="contenedor">
    <header class="encabezado"><h1>Sistema de Gestión de Citas Médicas</h1></header>
    <main>
        <h2>Gestión de citas médicas</h2>
        <p class="subtitulo">Paciente de demostración · <c:out value="${modo}"/></p>
        <c:if test="${not empty aviso}"><p class="aviso" role="status"><c:out value="${aviso}"/></p></c:if>
        <c:if test="${not empty error}"><p class="error" role="alert"><c:out value="${error}"/></p></c:if>
        <section class="tarjeta" aria-labelledby="titulo-form">
            <h3 id="titulo-form"><c:choose><c:when test="${not empty edicion}">Reprogramar cita</c:when><c:otherwise>Agendar una cita</c:otherwise></c:choose></h3>
            <form action="<c:url value='/citas'/>" method="post">
                <input type="hidden" name="token" value="<c:out value='${token}'/>">
                <input type="hidden" name="accion" value="guardar">
                <input type="hidden" name="id" value="${empty edicion ? 0 : edicion.id}">
                <div class="campos">
                    <div>
                        <label for="medico">Médico y especialidad</label>
                        <select id="medico" name="medico" required>
                            <option value="">Seleccionar médico</option>
                            <c:forEach var="m" items="${medicos}">
                                <option value="${m.id}" ${not empty edicion and edicion.medico.id eq m.id ? 'selected' : ''}><c:out value="${m.especialidad}"/> — <c:out value="${m.nombre}"/></option>
                            </c:forEach>
                        </select>
                    </div>
                    <div>
                        <label for="fecha">Fecha</label>
                        <input id="fecha" type="date" name="fecha" min="${fechaMinima}" value="${edicion.fecha}" required>
                    </div>
                    <div>
                        <label for="hora">Hora</label>
                        <select id="hora" name="hora" required>
                            <option value="">Seleccionar horario</option>
                            <c:forEach var="h" items="08:00,09:00,10:00,14:00,15:00">
                                <option value="${h}" ${not empty edicion and edicion.hora.toString() eq h ? 'selected' : ''}>${h}</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div>
                        <label for="motivo">Motivo (opcional)</label>
                        <input id="motivo" name="motivo" maxlength="255" value="<c:out value='${edicion.motivo}'/>" placeholder="Motivo de ejemplo">
                    </div>
                </div>
                <div class="acciones">
                    <button class="boton" type="submit">Guardar cita</button>
                    <c:if test="${not empty edicion}"><a class="boton secundario" href="<c:url value='/citas'/>">Descartar cambios</a></c:if>
                </div>
            </form>
        </section>
        <section class="tarjeta" aria-labelledby="titulo-lista">
            <h3 id="titulo-lista">Mis citas programadas</h3>
            <c:choose>
                <c:when test="${empty citas}"><p class="nota">No tienes citas registradas.</p></c:when>
                <c:otherwise>
                    <c:forEach var="cita" items="${citas}">
                        <article class="cita">
                            <p><strong><c:out value="${cita.medico.especialidad}"/> — <c:out value="${cita.medico.nombre}"/></strong></p>
                            <p>Fecha: <c:out value="${cita.fecha}"/> | Hora: <c:out value="${cita.hora}"/> | Estado: <c:out value="${cita.estado}"/></p>
                            <c:if test="${not empty cita.motivo}"><p>Motivo: <c:out value="${cita.motivo}"/></p></c:if>
                            <c:if test="${cita.activa}">
                                <div class="acciones">
                                    <c:url var="urlEditar" value="/citas"><c:param name="editar" value="${cita.id}"/></c:url>
                                    <a class="boton secundario" href="<c:out value='${urlEditar}'/>">Reprogramar</a>
                                    <form action="<c:url value='/citas'/>" method="post" class="form-cancelar">
                                        <input type="hidden" name="token" value="<c:out value='${token}'/>">
                                        <input type="hidden" name="accion" value="cancelar">
                                        <input type="hidden" name="id" value="${cita.id}">
                                        <button class="boton secundario" type="submit">Cancelar cita</button>
                                    </form>
                                </div>
                            </c:if>
                        </article>
                    </c:forEach>
                </c:otherwise>
            </c:choose>
        </section>
    </main>
    <footer>Módulo web de citas · SENA ADSO · Datos de prueba</footer>
</div>
</body>
</html>
