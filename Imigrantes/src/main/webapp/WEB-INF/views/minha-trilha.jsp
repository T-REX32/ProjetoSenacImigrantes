<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn"%>
<%@ include file="/WEB-INF/jspf/topo.jspf" %>
<div class="track-layout">
    <section class="card track-current">
        <c:choose>
            <c:when test="${not empty selecionada}">
                <div class="track-banner">
                    <div><span class="eyebrow">Trilha atual</span>
                        <h2><c:out value="${selecionada.titulo}"/></h2>
                        <p class="muted"><c:out value="${selecionada.descricao}"/></p>
                    </div>
                    <img src="${ctx}/assets/images/integra/learning.png" alt="" width="140" height="120">
                </div>
                <div class="row sp" style="margin:14px 0 6px"><span>${selecionada.concluidas} de ${selecionada.total} aulas</span><strong>${selecionada.percentual}%</strong></div>
                <div class="meter" role="progressbar" aria-valuenow="${selecionada.percentual}" aria-valuemin="0" aria-valuemax="100" aria-label="Progresso da trilha"><span style="width:${selecionada.percentual}%"></span></div>
                <h3 class="section-title">Aulas da trilha</h3>
                <ul class="lista lesson-list">
                    <c:forEach var="aula" items="${aulasTrilha}">
                        <li class="lesson-card">
                            <div class="lesson-heading">
                                <span class="${aula.concluida ? 'feito' : 'aberto'} lesson-name"><c:out value="${aula.titulo}"/></span>
                                <span class="pill ${aula.presencial ? 'ok' : ''}"><c:out value="${aula.presencial ? 'Presencial' : 'Formato a definir'}"/></span>
                            </div>
                            <p class="lesson-description"><c:choose>
                                <c:when test="${not empty aula.descricao}"><c:out value="${aula.descricao}"/></c:when>
                                <c:otherwise>A descrição desta aula será exibida aqui quando cadastrada.</c:otherwise>
                            </c:choose></p>
                            <div class="lesson-meta">
                                <span>${aula.duracao} min</span>
                                <c:if test="${aula.presencial}">
                                    <c:choose>
                                        <c:when test="${not empty aula.data and not empty aula.horaInicio}">
                                            <span>${aula.data} · ${aula.horaInicio}<c:if test="${not empty aula.horaFim}">–${aula.horaFim}</c:if></span>
                                            <c:if test="${not empty aula.local}"><span><c:out value="${aula.local}"/></span></c:if>
                                            <c:if test="${not empty aula.endereco}"><span><c:out value="${aula.endereco}"/></span></c:if>
                                        </c:when>
                                        <c:otherwise><span>Horário e local a definir</span></c:otherwise>
                                    </c:choose>
                                    <span>${aula.vagasLivres} de ${aula.vagas} vaga(s) disponíveis</span>
                                </c:if>
                            </div>
                        </li>
                    </c:forEach>
                </ul>
                <c:if test="${empty aulasTrilha}">
                    <div class="empty-state compact-empty lesson-empty">
                        <span class="empty-icon"><span class="ico ico-book" aria-hidden="true"></span></span>
                        <h3>Aulas em preparação</h3>
                        <p>As descrições, horários, locais e vagas presenciais aparecerão aqui quando as aulas forem cadastradas.</p>
                    </div>
                </c:if>
                <p class="feedback-privacy" style="margin-top:14px">A conclusão das aulas é registrada pela equipe da plataforma.</p>
            </c:when>
            <c:otherwise>
                <div class="empty-state"><span class="empty-icon"><span class="ico ico-book" aria-hidden="true"></span></span>
                    <h2>Você ainda não está em nenhuma trilha</h2>
                    <p>Escolha uma das trilhas disponíveis para começar a sua jornada de aprendizagem.</p>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
    <div class="stack track-sidebar">
        <c:if test="${fn:length(minhasTrilhas) > 1}">
            <section class="card"><span class="eyebrow">Em andamento</span><h2>Minhas trilhas</h2>
                <ul class="lista">
                    <c:forEach var="t" items="${minhasTrilhas}">
                        <li><a href="${ctx}/minha-trilha?inscricao=${t.inscricaoId}"><strong><c:out value="${t.titulo}"/></strong></a><span class="pill">${t.percentual}%</span></li>
                    </c:forEach>
                </ul>
            </section>
        </c:if>
        <section class="card"><span class="eyebrow">Descubra</span><h2>Trilhas disponíveis</h2>
            <ul class="lista">
                <c:forEach var="t" items="${disponiveis}">
                    <li class="available-track">
                        <div class="available-track-heading">
                            <span><strong><c:out value="${t.titulo}"/></strong><br><span class="muted">${t.horas} h</span></span>
                            <a class="btn sec peq" href="${ctx}/gestao/inscricoes?acao=novo&amp;trilha_id=${t.id}">Inscrever-me</a>
                        </div>
                        <c:choose>
                            <c:when test="${not empty t.aulas}">
                                <details class="lesson-preview">
                                    <summary>Ver aulas e informações presenciais (${fn:length(t.aulas)})</summary>
                                    <ul class="lista lesson-list lesson-list-preview">
                                        <c:forEach var="aula" items="${t.aulas}">
                                            <li class="lesson-card">
                                                <div class="lesson-heading">
                                                    <strong class="lesson-name"><c:out value="${aula.titulo}"/></strong>
                                                    <span class="pill ${aula.presencial ? 'ok' : ''}"><c:out value="${aula.presencial ? 'Presencial' : 'Formato a definir'}"/></span>
                                                </div>
                                                <p class="lesson-description"><c:choose>
                                                    <c:when test="${not empty aula.descricao}"><c:out value="${aula.descricao}"/></c:when>
                                                    <c:otherwise>A descrição desta aula será exibida aqui quando cadastrada.</c:otherwise>
                                                </c:choose></p>
                                                <div class="lesson-meta">
                                                    <span>${aula.duracao} min</span>
                                                    <c:if test="${aula.presencial}">
                                                        <c:choose>
                                                            <c:when test="${not empty aula.data and not empty aula.horaInicio}">
                                                                <span>${aula.data} · ${aula.horaInicio}<c:if test="${not empty aula.horaFim}">–${aula.horaFim}</c:if></span>
                                                                <c:if test="${not empty aula.local}"><span><c:out value="${aula.local}"/></span></c:if>
                                                                <c:if test="${not empty aula.endereco}"><span><c:out value="${aula.endereco}"/></span></c:if>
                                                            </c:when>
                                                            <c:otherwise><span>Horário e local a definir</span></c:otherwise>
                                                        </c:choose>
                                                        <span>${aula.vagasLivres} de ${aula.vagas} vaga(s) disponíveis</span>
                                                    </c:if>
                                                </div>
                                            </li>
                                        </c:forEach>
                                    </ul>
                                </details>
                            </c:when>
                            <c:otherwise><p class="muted lesson-not-ready">As aulas desta trilha ainda estão sendo preparadas.</p></c:otherwise>
                        </c:choose>
                    </li>
                </c:forEach>
                <c:if test="${empty disponiveis}"><li class="muted">Nenhuma trilha nova no momento.</li></c:if>
            </ul>
        </section>
    </div>
</div>
<%@ include file="/WEB-INF/jspf/base.jspf" %>
