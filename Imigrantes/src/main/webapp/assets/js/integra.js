/* Integra - JavaScript SOMENTE de apoio ao front-end (usabilidade).
   Não calcula pontos, não decide permissões e não substitui nenhuma validação do servidor. */
(function () {
  'use strict';

  // Menu lateral no celular
  var botao = document.querySelector('[data-menu-toggle]');
  if (botao) {
    botao.addEventListener('click', function () {
      var aberto = document.body.classList.toggle('menu-aberto');
      botao.setAttribute('aria-expanded', aberto ? 'true' : 'false');
    });
    document.addEventListener('keydown', function (e) {
      if (e.key === 'Escape' && document.body.classList.contains('menu-aberto')) {
        document.body.classList.remove('menu-aberto');
        botao.setAttribute('aria-expanded', 'false');
        botao.focus();
      }
    });
  }

  // Filtro das aulas por categoria (os dados já vieram completos do servidor)
  var chips = document.querySelectorAll('[data-filtro]');
  var cartoes = document.querySelectorAll('[data-categoria]');
  var vazio = document.querySelector('[data-filtro-vazio]');
  chips.forEach(function (chip) {
    chip.addEventListener('click', function () {
      var alvo = chip.getAttribute('data-filtro');
      chips.forEach(function (c) { c.setAttribute('aria-pressed', c === chip ? 'true' : 'false'); });
      var visiveis = 0;
      cartoes.forEach(function (cartao) {
        var mostrar = alvo === 'TODAS' || cartao.getAttribute('data-categoria') === alvo;
        cartao.hidden = !mostrar;
        if (mostrar) { visiveis++; }
      });
      if (vazio) { vazio.hidden = visiveis !== 0; }
    });
  });

  // Filtros da coleção de selos (o estado e o progresso continuam vindo do servidor)
  var filtrosConquistas = document.querySelectorAll('[data-conquista-filtro]');
  var selos = document.querySelectorAll('[data-conquista-estado]');
  var vazioConquistas = document.querySelector('[data-conquista-vazio]');
  filtrosConquistas.forEach(function (filtro) {
    filtro.addEventListener('click', function () {
      var alvo = filtro.getAttribute('data-conquista-filtro');
      var visiveis = 0;
      filtrosConquistas.forEach(function (item) {
        item.setAttribute('aria-pressed', item === filtro ? 'true' : 'false');
      });
      selos.forEach(function (selo) {
        var mostrar = alvo === 'todos' || selo.getAttribute('data-conquista-estado') ===
          (alvo === 'conquistados' ? 'conquistado' : 'jornada');
        selo.hidden = !mostrar;
        if (mostrar) { visiveis++; }
      });
      if (vazioConquistas) { vazioConquistas.hidden = visiveis !== 0; }
    });
  });

  // Confirmação antes de ações que mudam o estado do conteúdo
  document.querySelectorAll('form[data-confirmar]').forEach(function (form) {
    form.addEventListener('submit', function (e) {
      if (!window.confirm(form.getAttribute('data-confirmar'))) { e.preventDefault(); }
    });
  });

  // Evita envio duplo e mostra o estado do botão
  document.querySelectorAll('form[data-uma-vez]').forEach(function (form) {
    form.addEventListener('submit', function (e) {
      if (e.defaultPrevented) { return; }
      var envio = form.querySelector('button[type="submit"]');
      if (envio) { envio.disabled = true; }
    });
  });

  // Chat: rolar até a última mensagem, contador de caracteres e Ctrl+Enter para enviar
  var lista = document.querySelector('[data-mensagens]');
  if (lista) { lista.scrollTop = lista.scrollHeight; }
  var caixa = document.querySelector('[data-caixa]');
  if (caixa) {
    var contador = document.querySelector('[data-contador]');
    var atualizar = function () {
      if (contador) { contador.textContent = caixa.value.length + '/' + caixa.maxLength; }
    };
    caixa.addEventListener('input', atualizar);
    caixa.addEventListener('keydown', function (e) {
      if (e.key === 'Enter' && (e.ctrlKey || e.metaKey) && caixa.value.trim()) { caixa.form.requestSubmit ? caixa.form.requestSubmit() : caixa.form.submit(); }
    });
    atualizar();
  }

  // Mensagens de validação em português nos formulários
  document.querySelectorAll('form[data-validar] [required]').forEach(function (campo) {
    campo.addEventListener('invalid', function () {
      campo.setCustomValidity(campo.validity.valueMissing ? 'Preencha este campo.' : '');
    });
    campo.addEventListener('input', function () { campo.setCustomValidity(''); });
  });

  // Aviso de sucesso some sozinho (o de erro permanece)
  var aviso = document.querySelector('[data-aviso-ok]');
  if (aviso) { window.setTimeout(function () { aviso.hidden = true; }, 6000); }
})();
