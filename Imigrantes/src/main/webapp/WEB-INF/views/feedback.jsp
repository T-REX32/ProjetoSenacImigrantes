<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn"%>
<%@ include file="/WEB-INF/jspf/topo.jspf" %>
<c:set var="perfil" value="${sessionScope.usuarioLogado.perfil}"/>
<c:if test="${perfil == 'IMIGRANTE'}">
    <div class="feedback-layout">
        <section class="card feedback-panel">
            <header><span class="eyebrow">Compartilhe sua experiência</span><h2>Avaliar uma aula</h2>
                <p>A avaliação é liberada depois que a equipe confirma sua presença na aula.</p>
            </header>
            <c:choose>
                <c:when test="${not empty pendentes}">
                    <form class="feedback-form" method="post" action="${ctx}/feedback" data-uma-vez data-validar>
                        <input type="hidden" name="csrf" value="${csrf}">
                        <div class="campo"><label for="aula">Aula</label>
                            <select id="aula" name="aula" required>
                                <c:forEach var="p" items="${pendentes}"><option value="${p.key}"><c:out value="${p.value}"/></option></c:forEach>
                            </select></div>
                        <fieldset class="estrelas"><legend class="vh">Nota de 1 a 5</legend>
                            <c:forEach var="n" begin="1" end="5"><label><input type="radio" name="nota" value="${n}" required><span>${n}</span></label></c:forEach>
                        </fieldset>
                        <div class="campo"><label for="comentario">Comentário (opcional)</label><textarea id="comentario" name="comentario" maxlength="1000"></textarea></div>
                        <p class="feedback-privacy">Seu nome será exibido ao professor responsável junto com a avaliação.</p>
                        <div><button class="btn" type="submit">Enviar feedback</button></div>
                    </form>
                </c:when>
                <c:otherwise>
                    <div class="empty-state">
                        <span class="empty-icon"><span class="ico ico-star" aria-hidden="true"></span></span>
                        <h3>Nenhuma aula para avaliar agora</h3>
                        <p>Inscreva-se em uma aula presencial. Depois que sua presença for confirmada, você poderá enviar uma avaliação por aqui.</p>
                        <a class="btn" href="${ctx}/aulas-presenciais">Explorar aulas presenciais</a>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>
        <section class="card feedback-panel">
            <header><span class="eyebrow">Sua voz importa</span><h2>Feedbacks que você enviou</h2>
                <p>Suas avaliações anteriores ficam reunidas aqui.</p>
            </header>
            <c:choose>
                <c:when test="${not empty enviados}">
                    <div class="rating-list">
                        <c:forEach var="f" items="${enviados}">
                            <article class="rating-card"><div><strong><c:out value="${f.aulaTitulo}"/></strong><p><c:out value="${f.comentario}"/></p><p>${f.data}</p></div>
                                <c:if test="${not empty f.nota}"><span class="rating-score" aria-label="Nota ${f.nota} de 5">${f.nota}/5</span></c:if>
                            </article>
                        </c:forEach>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="empty-state">
                        <span class="empty-icon"><span class="ico ico-chat" aria-hidden="true"></span></span>
                        <h3>Ainda não há feedbacks para mostrar</h3>
                        <p>Quando você avaliar uma aula com presença confirmada, ela aparecerá nesta lista.</p>
                        <a class="btn sec" href="${ctx}/aulas-presenciais">Ver aulas presenciais</a>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>
    </div>
</c:if>
<c:if test="${perfil == 'PROFESSOR_FORMADO' or perfil == 'PROFESSOR_VOLUNTARIO'}">
    <section class="card feedback-panel">
        <header><span class="eyebrow">Acompanhe suas aulas</span><h2>Feedback dos alunos</h2>
            <p>Aparecem aqui as avaliações recebidas nas aulas que você criou.</p>
        </header>
        <c:choose>
            <c:when test="${not empty recebidos}">
                <div class="rating-list">
                    <c:forEach var="f" items="${recebidos}">
                        <article class="rating-card"><div><strong><c:out value="${f.aulaTitulo}"/></strong><p>De <c:out value="${f.imigrante}"/></p><p><c:out value="${f.comentario}"/></p><p>${f.data}</p></div>
                            <c:if test="${not empty f.nota}"><span class="rating-score" aria-label="Nota ${f.nota} de 5">${f.nota}/5</span></c:if>
                        </article>
                    </c:forEach>
                </div>
            </c:when>
            <c:otherwise>
                <div class="empty-state"><span class="empty-icon"><span class="ico ico-chat" aria-hidden="true"></span></span>
                    <h3>Nenhum feedback recebido ainda</h3><p>As avaliações aparecerão aqui quando os alunos enviarem feedback após as aulas.</p>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
</c:if>
<%@ include file="/WEB-INF/jspf/base.jspf" %>
