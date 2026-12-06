<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn"%>
<%@ include file="/WEB-INF/jspf/topo.jspf" %>
<c:set var="perfil" value="${sessionScope.usuarioLogado.perfil}"/>
<section class="card">
    <div class="row sp"><div><h2>Criar conteúdo</h2>
        <p class="muted">Todo conteúdo nasce como rascunho. Para publicar, envie para revisão de outro professor formado.</p></div>
        <div class="row">
            <c:if test="${perfil == 'PROFESSOR_FORMADO'}"><a class="btn sec" href="${ctx}/gestao/trilhas?acao=novo">Nova trilha</a></c:if>
            <a class="btn" href="${ctx}/gestao/aulas?acao=novo">Nova aula</a>
        </div></div>
</section>

<c:if test="${perfil == 'PROFESSOR_FORMADO'}">
    <section class="card"><h2>Aguardando a sua revisão</h2>
        <c:forEach var="item" items="${fila}">
            <article class="stack" style="padding:14px 0;border-top:1px solid var(--line)">
                <div class="row sp"><strong>${item.tipoRotulo}: <c:out value="${item.titulo}"/></strong><span class="muted">Autor(a): <c:out value="${item.autor}"/></span></div>
                <c:if test="${not empty item.historico}">
                    <details class="hist"><summary>Histórico de revisões</summary><ul>
                        <c:forEach var="h" items="${item.historico}"><li>${h.quando} · ${h.decisao} · <c:out value="${h.usuario}"/><c:if test="${not empty h.comentario}"> — <c:out value="${h.comentario}"/></c:if></li></c:forEach>
                    </ul></details>
                </c:if>
                <div class="row">
                    <form method="post" action="${ctx}/revisao" data-uma-vez data-confirmar="Aprovar e publicar este conteúdo?">
                        <input type="hidden" name="csrf" value="${csrf}"><input type="hidden" name="acao" value="aprovar"><input type="hidden" name="tipo" value="${item.tipo}"><input type="hidden" name="id" value="${item.id}">
                        <button class="btn peq" type="submit">Aprovar e publicar</button></form>
                </div>
                <form class="stack" method="post" action="${ctx}/revisao" data-validar>
                    <input type="hidden" name="csrf" value="${csrf}"><input type="hidden" name="acao" value="ajustes"><input type="hidden" name="tipo" value="${item.tipo}"><input type="hidden" name="id" value="${item.id}">
                    <div class="campo"><label for="c-${item.tipo}-${item.id}">Solicitar ajustes (comentário obrigatório)</label>
                        <textarea id="c-${item.tipo}-${item.id}" name="comentario" maxlength="2000" required></textarea></div>
                    <div><button class="btn sec peq" type="submit">Devolver para rascunho</button></div>
                </form>
            </article>
        </c:forEach>
        <c:if test="${empty fila}"><p class="muted">Nenhum conteúdo aguardando revisão.</p></c:if>
    </section>
</c:if>

<section class="card"><h2>Meu conteúdo</h2>
    <c:forEach var="item" items="${meus}">
        <article class="stack" style="padding:14px 0;border-top:1px solid var(--line)">
            <div class="row sp"><strong>${item.tipoRotulo}: <c:out value="${item.titulo}"/></strong>
                <span class="pill ${item.status == 'PUBLICADA' ? 'ok' : (item.status == 'EM_REVISAO' ? 'terra' : '')}">
                    <c:choose><c:when test="${item.status == 'EM_REVISAO'}">Em revisão</c:when><c:when test="${item.status == 'PUBLICADA'}">Publicada</c:when><c:when test="${item.status == 'ARQUIVADA'}">Arquivada</c:when><c:otherwise>Rascunho</c:otherwise></c:choose>
                </span></div>
            <c:if test="${item.status == 'RASCUNHO' and not empty item.comentario}"><div class="ajuste"><strong>Ajustes solicitados:</strong> <c:out value="${item.comentario}"/></div></c:if>
            <div class="row">
                <c:if test="${item.status == 'RASCUNHO'}">
                    <a class="btn sec peq" href="${ctx}/gestao/${item.modulo}?acao=editar&amp;id=${item.id}">Editar</a>
                    <form method="post" action="${ctx}/revisao" data-uma-vez data-confirmar="Enviar para revisão? Depois do envio não é possível editar.">
                        <input type="hidden" name="csrf" value="${csrf}"><input type="hidden" name="acao" value="enviar"><input type="hidden" name="tipo" value="${item.tipo}"><input type="hidden" name="id" value="${item.id}">
                        <button class="btn peq" type="submit">Enviar para revisão</button></form>
                </c:if>
                <c:if test="${item.status == 'PUBLICADA' or item.status == 'ARQUIVADA'}">
                    <form method="post" action="${ctx}/revisao" data-uma-vez data-confirmar="Reabrir como rascunho? O conteúdo sai do ar até ser revisado de novo.">
                        <input type="hidden" name="csrf" value="${csrf}"><input type="hidden" name="acao" value="reabrir"><input type="hidden" name="tipo" value="${item.tipo}"><input type="hidden" name="id" value="${item.id}">
                        <button class="btn sec peq" type="submit">Reabrir como rascunho</button></form>
                </c:if>
                <c:if test="${item.status != 'ARQUIVADA'}">
                    <form method="post" action="${ctx}/revisao" data-uma-vez data-confirmar="Arquivar este conteúdo?">
                        <input type="hidden" name="csrf" value="${csrf}"><input type="hidden" name="acao" value="arquivar"><input type="hidden" name="tipo" value="${item.tipo}"><input type="hidden" name="id" value="${item.id}">
                        <button class="btn perigo peq" type="submit">Arquivar</button></form>
                </c:if>
            </div>
            <c:if test="${not empty item.historico}">
                <details class="hist"><summary>Histórico de revisões</summary><ul>
                    <c:forEach var="h" items="${item.historico}"><li>${h.quando} · ${h.decisao} · <c:out value="${h.usuario}"/><c:if test="${not empty h.comentario}"> — <c:out value="${h.comentario}"/></c:if></li></c:forEach>
                </ul></details>
            </c:if>
        </article>
    </c:forEach>
    <c:if test="${empty meus}"><p class="muted">Você ainda não criou conteúdo.</p></c:if>
</section>
<%@ include file="/WEB-INF/jspf/base.jspf" %>
