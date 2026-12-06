<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn"%>
<%@ include file="/WEB-INF/jspf/topo.jspf" %>
<section class="card">
    <div class="row sp"><div><span class="eyebrow">Nível ${resumo.atual.nivel} de ${resumo.totalRanks}</span><h2><c:out value="${resumo.atual.nome}"/></h2></div>
        <img src="${ctx}/assets/images/integra/89475-integra.svg" alt="" width="64" height="64"></div>
    <p><strong>${resumo.pontos}</strong> pontos · ${resumo.selosConquistados} selo(s)</p>
    <c:choose>
        <c:when test="${not empty resumo.proximo}">
            <div class="meter" style="margin:10px 0 6px" role="progressbar" aria-valuenow="${resumo.percentualRank}" aria-valuemin="0" aria-valuemax="100" aria-label="Progresso para o próximo nível"><span style="width:${resumo.percentualRank}%"></span></div>
            <p class="muted">Faltam ${resumo.faltaParaProximo} pontos para <strong><c:out value="${resumo.proximo.nome}"/></strong>.</p>
        </c:when>
        <c:otherwise><p class="muted">Você chegou ao nível máximo. Parabéns!</p></c:otherwise>
    </c:choose>
    <p class="muted" style="margin-top:10px">Cada aula com presença confirmada vale 10 pontos; concluir uma trilha vale 10 pontos por aula; cada selo dá 25 pontos de bônus (uma única vez). Os níveis mostram o seu aprendizado, nunca a sua situação migratória.</p>
</section>
<div class="grid3">
    <c:forEach var="selo" items="${resumo.selos}">
        <section class="card selo ${selo.conquistado ? '' : 'bloq'}">
            <img src="${ctx}/assets/images/integra/e10a8-integra.svg" alt="" width="56" height="56">
            <div><h3><c:out value="${selo.titulo}"/></h3>
                <p class="muted"><c:out value="${selo.materia}"/> · ${selo.pontosArea}/${selo.alvo} pts</p>
                <div class="meter" style="margin-top:6px"><span style="width:${selo.percentual}%"></span></div>
                <p class="muted" style="font-size:13px;margin-top:4px"><c:choose><c:when test="${selo.conquistado}">Conquistado</c:when><c:otherwise>Faltam ${selo.falta} pts</c:otherwise></c:choose></p>
            </div>
        </section>
    </c:forEach>
</div>
<div class="grid2">
    <section class="card"><h2>Histórico</h2>
        <ul class="lista">
            <c:forEach var="e" items="${resumo.eventos}">
                <li><span><strong><c:out value="${e.titulo}"/></strong><br><span class="muted">${e.tipo} · ${e.quando}<c:if test="${e.bonus > 0}"> · inclui +${e.bonus} de selo</c:if></span></span><span class="pill ok">+${e.total}</span></li>
            </c:forEach>
            <c:if test="${empty resumo.eventos}"><li class="muted">Participe de uma aula presencial para começar a pontuar.</li></c:if>
        </ul>
    </section>
    <section class="card"><h2>Níveis</h2>
        <ol class="ladder">
            <c:forEach var="r" items="${resumo.todosRanks}">
                <li class="${r.nivel == resumo.atual.nivel ? 'atual' : (r.nivel < resumo.atual.nivel ? 'feito2' : '')}"><span>${r.nivel}. <c:out value="${r.nome}"/></span><span>${r.minimo} pts</span></li>
            </c:forEach>
        </ol>
    </section>
</div>
<%@ include file="/WEB-INF/jspf/base.jspf" %>
