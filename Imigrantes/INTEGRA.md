# Integra: o que foi acrescentado

Nada foi removido ou movido. Os arquivos antigos continuam onde estavam; só 8 arquivos existentes receberam
pequenas alterações (lista no fim). Tudo segue o padrão do projeto (Servlet + JSP + DAO/DAOImpl + JDBC + MySQL).

## Como rodar
1. Faça backup do banco `Imigrantes`.
2. Execute `database/upgrade-integra.sql` (depois do `schema.sql`). Ele só cria colunas e tabelas novas e **pula o que já existe** (estado, autor_usuario_id, revisor_id, comentario_revisao, revisada_em, horario_id, vagas_total).
3. `mvn -f .\Imigrantes\pom.xml package`, copie o WAR para o Tomcat 9 e acesse `/Imigrantes/`. Depois do login você cai em `/painel`.

## Telas novas (JSP em `WEB-INF/views`, layout em `WEB-INF/jspf`)
| Rota | Quem acessa | O que faz |
|---|---|---|
| `/painel` | todos | visão geral por perfil |
| `/minha-trilha` | imigrante | progresso nas trilhas (somente leitura) |
| `/aulas-presenciais` | imigrante, professores, admin | filtro por categoria, inscrição com controle de vagas; professor confirma presença |
| `/conquistas` | imigrante | pontos, 10 níveis, 3 selos, histórico |
| `/mensagens` | imigrante e professores | chat imigrante <-> professor responsável |
| `/feedback` | imigrante envia; professores leem | feedback identificado, só de aula com presença confirmada |
| `/revisao` | professores | RASCUNHO -> EM_REVISAO -> PUBLICADA; formado revisa; histórico de comentários |

JavaScript (`assets/js/integra.js`) só ajuda o front: menu no celular, filtro visual, confirmações, contador do chat.
Nenhuma regra (pontos, permissão, vagas) está no JavaScript.

## Regras implementadas (sempre no servidor)
- Pontos: presença confirmada = 10 por aula distinta; trilha concluída = 10 x nº de aulas; selo = +25 uma vez. Calculado a partir do banco, não há saldo gravado.
- Professor nunca publica direto. Autor edita só em RASCUNHO. Revisor tem de ser professor formado e diferente do autor.
- Decisão negativa: volta a RASCUNHO com comentário obrigatório; nada é excluído; histórico fica em `app_revisao_historico`.
- Aula presencial: o autor escolhe um horário já cadastrado (que já traz a sala) e as vagas (`vagas_total`, 0 = sem encontro presencial; <= capacidade, sem conflito de sala nem de professor).
- Representante: login, perfil e a gestão de salas/horários que já existia. Sem chat, sem progresso, sem feedback.
- Todos os POSTs novos exigem token CSRF.

## Pendências (NÃO implementadas de propósito)
- Chat com o representante e vínculo imigrante-instituição (o banco não tem essa relação).
- O representante hoje ainda cadastra salas/horários (já era assim no projeto). Se o grupo decidir que ele não deve, é uma linha em `PermissaoUsuario`.
- Conclusão de aula continua sendo registrada pelo administrador (fluxo existente).

## Arquivos existentes que foram alterados
`AutenticacaoFilter` (confere as rotas novas), `PermissaoUsuario` (regras novas; `/listar` e `/nova-aula...` agora só admin,
porque listavam rascunhos), `GestaoServlet` e `GestaoDAO` (posse, rascunho obrigatório, campos novos de categoria/horário/vagas),
`LoginServlet` e `FormularioInicialServlet` (redirecionam para `/painel`), `gestao.jsp` (professor não vê "Publicada/Disponibilizada"),
`web.xml` (declara Servlet 3.1, necessário para as anotações `@WebServlet`).

## Checklist de teste
1. Rodar o script SQL sem erro. 2. Login como imigrante: `/painel`, `/conquistas` (0 pontos, nível 1).
3. Professor voluntário: criar aula em `/revisao` > Nova aula, escolher horário e vagas, enviar para revisão.
4. Professor formado (outra conta): aprovar em `/revisao`; tentar aprovar a própria aula deve falhar.
5. Imigrante: inscrever-se na aula; professor confirma presença (só depois do horário); pontos sobem; feedback libera.
6. Chat: só aparece depois que o imigrante está inscrito em algo do professor.
