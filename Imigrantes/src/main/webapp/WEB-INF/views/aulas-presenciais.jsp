<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn"%>
<%@ include file="/WEB-INF/jspf/topo.jspf" %>
<c:set var="perfil" value="${sessionScope.usuarioLogado.perfil}"/>
<c:if test="${perfil == 'PROFESSOR_FORMADO' or perfil == 'PROFESSOR_VOLUNTARIO'}">
    <p class="muted">Aulas presenciais pelas quais você é responsável. Para criar ou alterar sala, horário e vagas, edite a aula (em rascunho) em <a href="${ctx}/revisao"><u>Meu conteúdo</u></a>. A presença só pode ser confirmada depois que a aula começar.</p>
    <c:forEach var="aula" items="${minhasAulas}">
        <section class="card">
            <div class="row sp"><h2><c:out value="${aula.titulo}"/></h2><span class="pill">${aula.ocupadas}/${aula.vagas} inscritos</span></div>
            <p class="muted">${aula.data} · <c:out value="${aula.horario}"/> · <c:out value="${aula.local}"/></p>
            <ul class="lista" style="margin-top:14px">
                <c:forEach var="p" items="${aula.participantes}">
                    <li><span><c:out value="${p.nome}"/></span>
                        <c:choose>
                            <c:when test="${p.presente}"><span class="pill ok">Presença confirmada</span></c:when>
                            <c:when test="${aula.encontroRealizado}">
                                <form method="post" action="${ctx}/aulas-presenciais" data-uma-vez>
                                    <input type="hidden" name="csrf" value="${csrf}"><input type="hidden" name="acao" value="presenca">
                                    <input type="hidden" name="aula" value="${aula.id}"><input type="hidden" name="imigrante" value="${p.imigranteId}">
                                    <button class="btn peq" type="submit">Confirmar presença</button>
                                </form>
                            </c:when>
                            <c:otherwise><span class="muted">Aguardando a aula</span></c:otherwise>
                        </c:choose>
                    </li>
                </c:forEach>
                <c:if test="${empty aula.participantes}"><li class="muted">Ainda não há inscritos.</li></c:if>
            </ul>
        </section>
    </c:forEach>
    <c:if test="${empty minhasAulas}"><div class="vazio">Você ainda não tem aulas presenciais.</div></c:if>
</c:if>

<c:if test="${perfil == 'IMIGRANTE' or perfil == 'ADMINISTRADOR'}">
    <div class="chips" role="group" aria-label="Filtrar por categoria">
        <button class="chip" type="button" data-filtro="TODAS" aria-pressed="true">Todas</button>
        <button class="chip" type="button" data-filtro="PORTUGUES" aria-pressed="false">Português</button>
        <button class="chip" type="button" data-filtro="TRABALHO_RENDA" aria-pressed="false">Trabalho e renda</button>
        <button class="chip" type="button" data-filtro="MATEMATICA" aria-pressed="false">Matemática</button>
        <button class="chip" type="button" data-filtro="INGLES" aria-pressed="false">Inglês</button>
    </div>
    <div class="stack">
        <c:forEach var="aula" items="${aulas}">
            <article class="card aula" data-categoria="${aula.categoria}">
                <div class="data"><strong>${aula.dia}</strong><span>${aula.mes}</span></div>
                <div>
                    <span class="pill terra"><c:out value="${aula.categoriaRotulo}"/></span>
                    <h3><c:out value="${aula.titulo}"/></h3>
                    <div class="meta">
                        <span>${aula.data} · <c:out value="${aula.horario}"/></span>
                        <span><c:out value="${aula.local}"/></span>
                        <c:if test="${not empty aula.professor}"><span>Professor(a): <c:out value="${aula.professor}"/></span></c:if>
                    </div>
                </div>
                <div class="acoes stack" style="justify-items:end">
                    <span class="pill ${aula.vagasLivres == 0 ? 'erro' : 'ok'}">${aula.vagasLivres} vaga(s)</span>
                    <c:if test="${perfil == 'IMIGRANTE'}">
                        <form method="post" action="${ctx}/aulas-presenciais" data-uma-vez>
                            <input type="hidden" name="csrf" value="${csrf}"><input type="hidden" name="aula" value="${aula.id}">
                            <c:choose>
                                <c:when test="${aula.inscrito}"><input type="hidden" name="acao" value="cancelar"><button class="btn sec peq" type="submit">Cancelar inscrição</button></c:when>
                                <c:when test="${aula.vagasLivres == 0}"><button class="btn peq" type="button" disabled>Esgotada</button></c:when>
                                <c:otherwise><input type="hidden" name="acao" value="inscrever"><button class="btn peq" type="submit">Inscrever-me</button></c:otherwise>
                            </c:choose>
                        </form>
                    </c:if>
                </div>
            </article>
        </c:forEach>
    </div>
    <div class="vazio" <c:if test="${not empty aulas}">hidden</c:if> data-filtro-vazio>Nenhuma aula encontrada.</div>
</c:if>
<%@ include file="/WEB-INF/jspf/base.jspf" %>
