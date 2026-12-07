<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn"%>
<%@ include file="/WEB-INF/jspf/topo.jspf" %>
<c:choose>
<c:when test="${empty contatos}">
    <section class="card empty-state">
        <span class="empty-icon"><span class="ico ico-chat" aria-hidden="true"></span></span>
        <h2>Suas conversas começam com uma conexão</h2>
        <p>Quando você estiver inscrito(a) em uma trilha ou aula, poderá conversar aqui com o professor responsável.</p>
        <div class="row">
            <a class="btn" href="${ctx}/minha-trilha">Explorar trilhas</a>
            <a class="btn sec" href="${ctx}/aulas-presenciais">Ver aulas presenciais</a>
        </div>
    </section>
</c:when>
<c:otherwise>
<section class="card chat">
    <nav class="contatos" aria-label="Conversas">
        <c:forEach var="c" items="${contatos}">
            <a href="${ctx}/mensagens?com=${c.id}" <c:if test="${c.id == contato.id}">aria-current="true"</c:if>>
                <span><c:out value="${c.nome}"/></span><c:if test="${c.naoLidas > 0}"><span class="badge">${c.naoLidas}</span></c:if>
            </a>
        </c:forEach>
    </nav>
    <div class="conversa">
        <header><c:out value="${contato.nome}"/></header>
        <div class="mensagens" data-mensagens tabindex="0" aria-live="polite" aria-label="Mensagens">
            <c:forEach var="m" items="${conversa}">
                <div class="bolha ${m.minha ? 'minha' : ''}"><c:out value="${m.conteudo}"/><small>${m.enviadaEm}</small></div>
            </c:forEach>
            <c:if test="${empty conversa}"><p class="muted">Nenhuma mensagem ainda. Diga olá!</p></c:if>
        </div>
        <form class="enviar" method="post" action="${ctx}/mensagens" data-uma-vez data-validar>
            <input type="hidden" name="csrf" value="${csrf}"><input type="hidden" name="para" value="${contato.id}">
            <div class="campo"><label class="vh" for="mensagem">Mensagem</label>
                <textarea id="mensagem" name="mensagem" maxlength="1000" rows="2" required data-caixa placeholder="Escreva sua mensagem"></textarea>
                <small class="muted" data-contador aria-hidden="true"></small></div>
            <button class="btn" type="submit">Enviar</button>
        </form>
    </div>
</section>
</c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/jspf/base.jspf" %>
