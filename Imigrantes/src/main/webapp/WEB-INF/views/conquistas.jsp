<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn"%>
<%@ include file="/WEB-INF/jspf/topo.jspf" %>

<section class="achievement-summary">
    <div class="achievement-copy">
        <span class="eyebrow">Sua jornada · rank ${resumo.atual.nivel} de ${resumo.totalRanks}</span>
        <h2><c:out value="${resumo.atual.nome}"/></h2>
        <p>Seu esforço merece ser celebrado.</p>
        <p class="achievement-total"><strong>${resumo.pontos}</strong> pontos <span aria-hidden="true">·</span> ${resumo.selosConquistados}/${fn:length(resumo.selos)} selos</p>
        <c:choose>
            <c:when test="${not empty resumo.proximo}">
                <div class="achievement-progress">
                    <div class="row sp"><span>Próximo: <c:out value="${resumo.proximo.nome}"/></span><span>Faltam ${resumo.faltaParaProximo} pontos</span></div>
                    <div class="meter" role="progressbar" aria-valuenow="${resumo.percentualRank}" aria-valuemin="0" aria-valuemax="100" aria-label="Progresso para ${resumo.proximo.nome}">
                        <span style="width:${resumo.percentualRank}%"></span>
                    </div>
                </div>
            </c:when>
            <c:otherwise><p class="achievement-max">Você alcançou o rank máximo. Parabéns!</p></c:otherwise>
        </c:choose>
        <details class="rank-details">
            <summary>Conheça os 10 ranks</summary>
            <ol class="ladder">
                <c:forEach var="rank" items="${resumo.todosRanks}">
                    <li class="${rank.nivel == resumo.atual.nivel ? 'atual' : (rank.nivel < resumo.atual.nivel ? 'feito2' : '')}">
                        <span>${rank.nivel}. <c:out value="${rank.nome}"/></span><span>${rank.minimo} pts</span>
                    </li>
                </c:forEach>
            </ol>
        </details>
    </div>
    <div class="achievement-hero-medal ${resumo.selosConquistados > 0 ? 'earned' : ''}" aria-hidden="true">
        <span class="seal-shape"><span class="ico ico-chat"></span></span>
        <c:if test="${resumo.selosConquistados > 0}"><span class="seal-check">✓</span></c:if>
    </div>
</section>

<section class="achievement-collection" aria-labelledby="collection-title">
    <div class="collection-heading">
        <h2 id="collection-title">Sua coleção de histórias</h2>
        <div class="collection-filters" role="group" aria-label="Filtrar selos">
            <button class="chip" type="button" data-conquista-filtro="todos" aria-pressed="true">Todos</button>
            <button class="chip" type="button" data-conquista-filtro="conquistados" aria-pressed="false">Conquistados</button>
            <button class="chip" type="button" data-conquista-filtro="jornada" aria-pressed="false">Em jornada</button>
        </div>
    </div>
    <div class="badge-grid">
        <c:forEach var="selo" items="${resumo.selos}">
            <article class="badge-card ${selo.conquistado ? 'earned' : ''}" data-conquista-estado="${selo.conquistado ? 'conquistado' : 'jornada'}">
                <span class="badge-status">
                    <c:choose><c:when test="${selo.conquistado}">Conquistado</c:when><c:otherwise>Em jornada</c:otherwise></c:choose>
                </span>
                <span class="badge-medal" aria-hidden="true">
                    <span class="seal-shape"><span class="ico ico-${selo.area == 'PORTUGUES' ? 'chat' : (selo.area == 'MATEMATICA' ? 'book' : 'globe')}"></span></span>
                    <c:if test="${selo.conquistado}"><span class="seal-check">✓</span></c:if>
                </span>
                <h3><c:out value="${selo.titulo}"/></h3>
                <p><c:out value="${selo.materia}"/> · bônus de 25 pontos</p>
                <div class="badge-progress">
                    <div class="meter" role="progressbar" aria-valuenow="${selo.percentual}" aria-valuemin="0" aria-valuemax="100" aria-label="Progresso de ${selo.titulo}">
                        <span style="width:${selo.percentual}%"></span>
                    </div>
                    <span>${selo.pontosArea} / ${selo.alvo} pontos na área</span>
                </div>
            </article>
        </c:forEach>
    </div>
    <p class="collection-empty" data-conquista-vazio hidden>Nenhum selo corresponde a este filtro.</p>
</section>

<section class="next-milestone card">
    <c:choose>
        <c:when test="${not empty proximoSelo}">
            <span class="eyebrow">Seu próximo marco</span>
            <h2><c:out value="${proximoSelo.titulo}"/></h2>
            <p class="muted"><c:out value="${proximoSelo.materia}"/> · ${proximoSelo.pontosArea} de ${proximoSelo.alvo} pontos na área.</p>
            <div class="milestone-progress">
                <div class="meter" role="progressbar" aria-valuenow="${proximoSelo.percentual}" aria-valuemin="0" aria-valuemax="100" aria-label="Progresso do próximo selo">
                    <span style="width:${proximoSelo.percentual}%"></span>
                </div>
                <strong>Faltam ${proximoSelo.falta} pontos para alcançar a meta.</strong>
            </div>
            <div class="milestone-actions">
                <a class="milestone-link" href="${ctx}/aulas-presenciais">
                    <span class="milestone-icon"><span class="ico ico-calendar" aria-hidden="true"></span></span>
                    <span><strong>Participe de uma aula presencial</strong><small>A presença confirmada pela equipe gera pontos.</small></span>
                    <span class="btn peq">Ver aulas</span>
                </a>
                <a class="milestone-link" href="${ctx}/minha-trilha">
                    <span class="milestone-icon"><span class="ico ico-book" aria-hidden="true"></span></span>
                    <span><strong>Avance na sua trilha</strong><small>Trilhas concluídas também contam para sua jornada.</small></span>
                    <span class="btn peq">Minha trilha</span>
                </a>
            </div>
        </c:when>
        <c:otherwise>
            <span class="eyebrow">Sua coleção</span>
            <h2>Você conquistou todos os selos!</h2>
            <p class="muted">Continue aprendendo e celebrando cada etapa da sua jornada.</p>
            <p class="milestone-actions"><a class="btn" href="${ctx}/minha-trilha">Ver minha trilha</a> <a class="btn sec" href="${ctx}/aulas-presenciais">Explorar aulas</a></p>
        </c:otherwise>
    </c:choose>
</section>

<details class="achievement-history">
    <summary>Regras e histórico de pontos</summary>
    <div class="history-content">
        <p class="muted">Presença confirmada vale 10 pontos por aula; a conclusão de uma trilha vale 10 pontos por aula; cada selo conquistado acrescenta 25 pontos uma única vez.</p>
        <ul class="lista">
            <c:forEach var="evento" items="${resumo.eventos}">
                <li>
                    <span><strong><c:out value="${evento.titulo}"/></strong><br>
                        <span class="muted">${evento.tipo} · ${evento.quando}<c:if test="${evento.bonus > 0}"> · inclui +${evento.bonus} de selo</c:if></span>
                    </span>
                    <span class="pill ok">+${evento.total}</span>
                </li>
            </c:forEach>
            <c:if test="${empty resumo.eventos}"><li class="muted">Seu histórico aparecerá aqui quando você começar a pontuar.</li></c:if>
        </ul>
    </div>
</details>
<p class="achievement-disclaimer">Seus selos celebram sua jornada de aprendizagem e não equivalem a certificados.</p>

<%@ include file="/WEB-INF/jspf/base.jspf" %>
