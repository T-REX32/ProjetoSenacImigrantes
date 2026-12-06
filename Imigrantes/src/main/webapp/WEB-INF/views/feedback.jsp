<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn"%>
<%@ include file="/WEB-INF/jspf/topo.jspf" %>
<c:set var="perfil" value="${sessionScope.usuarioLogado.perfil}"/>
<c:if test="${perfil == 'IMIGRANTE'}">
    <section class="card">
        <h2>Avaliar uma aula</h2>
        <p class="muted">Você pode avaliar aulas em que a sua presença foi confirmada. <strong>O professor responsável verá o seu nome</strong> junto com a sua avaliação.</p>
        <c:choose>
            <c:when test="${not empty pendentes}">
                <form class="stack" style="margin-top:14px" method="post" action="${ctx}/feedback" data-uma-vez data-validar>
                    <input type="hidden" name="csrf" value="${csrf}">
                    <div class="campo"><label for="aula">Aula</label>
                        <select id="aula" name="aula" required>
                            <c:forEach var="p" items="${pendentes}"><option value="${p.key}"><c:out value="${p.value}"/></option></c:forEach>
                        </select></div>
                    <fieldset class="estrelas"><legend class="vh">Nota de 1 a 5</legend>
                        <c:forEach var="n" begin="1" end="5"><label><input type="radio" name="nota" value="${n}" required><span>${n}</span></label></c:forEach>
                    </fieldset>
                    <div class="campo"><label for="comentario">Comentário (opcional)</label><textarea id="comentario" name="comentario" maxlength="1000"></textarea></div>
                    <div><button class="btn" type="submit">Enviar feedback</button></div>
                </form>
            </c:when>
            <c:otherwise><p class="vazio" style="margin-top:14px">Nenhuma aula aguardando o seu feedback.</p></c:otherwise>
        </c:choose>
    </section>
    <section class="card"><h2>Feedbacks que você enviou</h2>
        <ul class="lista">
            <c:forEach var="f" items="${enviados}"><li><span><strong><c:out value="${f.aulaTitulo}"/></strong><br><span class="muted"><c:out value="${f.comentario}"/> · ${f.data}</span></span><span class="nota">${f.nota}/5</span></li></c:forEach>
            <c:if test="${empty enviados}"><li class="muted">Você ainda não enviou feedback.</li></c:if>
        </ul>
    </section>
</c:if>
<c:if test="${perfil == 'PROFESSOR_FORMADO' or perfil == 'PROFESSOR_VOLUNTARIO'}">
    <section class="card"><h2>Feedback dos alunos</h2>
        <p class="muted">Aparecem aqui os feedbacks das aulas das trilhas e aulas que você criou.</p>
        <ul class="lista" style="margin-top:12px">
            <c:forEach var="f" items="${recebidos}"><li><span><strong><c:out value="${f.aulaTitulo}"/></strong> · <c:out value="${f.imigrante}"/><br><span class="muted"><c:out value="${f.comentario}"/> · ${f.data}</span></span><span class="nota">${f.nota}/5</span></li></c:forEach>
            <c:if test="${empty recebidos}"><li class="muted">Nenhum feedback recebido ainda.</li></c:if>
        </ul>
    </section>
</c:if>
<%@ include file="/WEB-INF/jspf/base.jspf" %>
