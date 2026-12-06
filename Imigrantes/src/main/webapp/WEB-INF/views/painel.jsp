<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn"%>
<%@ include file="/WEB-INF/jspf/topo.jspf" %>
<c:set var="perfil" value="${sessionScope.usuarioLogado.perfil}"/>
<c:if test="${param.boasVindas == '1'}"><div class="notice ok" role="status">Formulário recebido. Sua área de aprendizagem está pronta.</div></c:if>
<section class="hero">
    <div>
        <span class="eyebrow">Bem-vindo(a) à Integra</span>
        <h1>Olá, <c:out value="${fn:substringBefore(sessionScope.usuarioLogado.nome, ' ')}"/>.</h1>
        <p>
            <c:choose>
                <c:when test="${perfil == 'IMIGRANTE'}">Aprenda no seu ritmo, participe das aulas presenciais e conquiste novos níveis.</c:when>
                <c:when test="${perfil == 'PROFESSOR_FORMADO'}">Crie conteúdo, revise o trabalho de outros professores e acompanhe seus alunos.</c:when>
                <c:when test="${perfil == 'PROFESSOR_VOLUNTARIO'}">Prepare suas aulas, envie para revisão e converse com quem está aprendendo.</c:when>
                <c:when test="${perfil == 'REPRESENTANTE'}">Organize os espaços e horários da sua instituição.</c:when>
                <c:otherwise>Acompanhe e gerencie a plataforma.</c:otherwise>
            </c:choose>
        </p>
    </div>
    <img src="${ctx}/assets/images/integra/cultural-connections.png" alt="" width="320" height="220">
</section>

<c:if test="${perfil == 'IMIGRANTE'}">
    <div class="grid2">
        <section class="card">
            <h2>Continue de onde parou</h2>
            <c:choose>
                <c:when test="${not empty trilhaAtual}">
                    <p><strong><c:out value="${trilhaAtual.titulo}"/></strong></p>
                    <p class="muted">${trilhaAtual.concluidas} de ${trilhaAtual.total} aulas concluídas</p>
                    <div class="meter" role="progressbar" aria-valuenow="${trilhaAtual.percentual}" aria-valuemin="0" aria-valuemax="100" aria-label="Progresso da trilha"><span style="width:${trilhaAtual.percentual}%"></span></div>
                    <p style="margin-top:14px"><a class="btn" href="${ctx}/minha-trilha?inscricao=${trilhaAtual.inscricaoId}">Abrir minha trilha</a></p>
                </c:when>
                <c:otherwise>
                    <p class="muted">Você ainda não está em nenhuma trilha.</p>
                    <p style="margin-top:14px"><a class="btn" href="${ctx}/minha-trilha">Ver trilhas disponíveis</a></p>
                </c:otherwise>
            </c:choose>
        </section>
        <section class="card">
            <h2>Próximas aulas presenciais</h2>
            <c:forEach var="aula" items="${proximas}">
                <p><strong><c:out value="${aula.titulo}"/></strong><br><span class="muted">${aula.data} · <c:out value="${aula.horario}"/></span></p>
            </c:forEach>
            <c:if test="${empty proximas}"><p class="muted">Nenhuma aula aberta no momento.</p></c:if>
            <p style="margin-top:14px"><a class="btn sec" href="${ctx}/aulas-presenciais">Ver todas</a></p>
        </section>
    </div>
    <section class="card">
        <h2>Suas conquistas</h2>
        <p class="muted">Nível ${resumoLateral.atual.nivel} · <c:out value="${resumoLateral.atual.nome}"/> · ${resumoLateral.pontos} pontos</p>
        <p style="margin-top:14px"><a class="btn sec" href="${ctx}/conquistas">Ver conquistas</a></p>
    </section>
</c:if>

<c:if test="${perfil == 'PROFESSOR_FORMADO' or perfil == 'PROFESSOR_VOLUNTARIO'}">
    <div class="grid3">
        <section class="card"><h2>Meu conteúdo</h2><p class="muted">Rascunhos, revisões e publicações.</p><p style="margin-top:14px"><a class="btn" href="${ctx}/revisao">Abrir</a></p></section>
        <section class="card"><h2>Mensagens</h2><p class="muted">${naoLidas} não lida(s).</p><p style="margin-top:14px"><a class="btn sec" href="${ctx}/mensagens">Abrir</a></p></section>
        <c:if test="${perfil == 'PROFESSOR_FORMADO'}">
            <section class="card"><h2>Aguardando revisão</h2><p class="muted">${filaRevisao} item(ns) de outros professores.</p><p style="margin-top:14px"><a class="btn sec" href="${ctx}/revisao">Revisar</a></p></section>
        </c:if>
    </div>
</c:if>

<c:if test="${perfil == 'REPRESENTANTE' or perfil == 'ADMINISTRADOR'}">
    <section class="card"><h2>Gestão</h2><p class="muted">Acesse os módulos que o seu perfil pode administrar.</p><p style="margin-top:14px"><a class="btn" href="${ctx}/gestao">Abrir gestão</a></p></section>
</c:if>
<%@ include file="/WEB-INF/jspf/base.jspf" %>
