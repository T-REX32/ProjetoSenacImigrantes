<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn"%>
<%@ include file="/WEB-INF/jspf/topo.jspf" %>
<div class="grid2" style="grid-template-columns: 1.4fr 1fr">
    <section class="card">
        <c:choose>
            <c:when test="${not empty selecionada}">
                <span class="eyebrow">Trilha atual</span>
                <h2><c:out value="${selecionada.titulo}"/></h2>
                <p class="muted"><c:out value="${selecionada.descricao}"/></p>
                <div class="row sp" style="margin:14px 0 6px"><span>${selecionada.concluidas} de ${selecionada.total} aulas</span><strong>${selecionada.percentual}%</strong></div>
                <div class="meter" role="progressbar" aria-valuenow="${selecionada.percentual}" aria-valuemin="0" aria-valuemax="100" aria-label="Progresso da trilha"><span style="width:${selecionada.percentual}%"></span></div>
                <c:if test="${selecionada.status == 'PENDENTE'}"><p class="notice" style="margin-top:14px">Sua inscrição aguarda confirmação da equipe.</p></c:if>
                <h3 style="margin:22px 0 10px">Aulas</h3>
                <ul class="lista">
                    <c:forEach var="aula" items="${aulasTrilha}">
                        <li><span class="${aula.concluida ? 'feito' : 'aberto'}"><c:out value="${aula.titulo}"/></span><span class="muted">${aula.duracao} min</span></li>
                    </c:forEach>
                    <c:if test="${empty aulasTrilha}"><li class="muted">Esta trilha ainda não tem aulas disponíveis.</li></c:if>
                </ul>
                <p class="muted" style="margin-top:12px">A conclusão das aulas é registrada pela equipe da plataforma.</p>
            </c:when>
            <c:otherwise>
                <h2>Você ainda não está em nenhuma trilha</h2>
                <p class="muted">Escolha uma das trilhas disponíveis ao lado para começar.</p>
            </c:otherwise>
        </c:choose>
    </section>
    <div class="stack">
        <c:if test="${fn:length(minhasTrilhas) > 1}">
            <section class="card"><h2>Minhas trilhas</h2>
                <ul class="lista">
                    <c:forEach var="t" items="${minhasTrilhas}">
                        <li><a href="${ctx}/minha-trilha?inscricao=${t.inscricaoId}"><c:out value="${t.titulo}"/></a><span class="pill">${t.percentual}%</span></li>
                    </c:forEach>
                </ul>
            </section>
        </c:if>
        <section class="card"><h2>Trilhas disponíveis</h2>
            <ul class="lista">
                <c:forEach var="t" items="${disponiveis}">
                    <li><span><strong><c:out value="${t.titulo}"/></strong><br><span class="muted">${t.horas} h</span></span>
                        <a class="btn sec peq" href="${ctx}/gestao/inscricoes?acao=novo">Inscrever-me</a></li>
                </c:forEach>
                <c:if test="${empty disponiveis}"><li class="muted">Nenhuma trilha nova no momento.</li></c:if>
            </ul>
        </section>
    </div>
</div>
<%@ include file="/WEB-INF/jspf/base.jspf" %>
