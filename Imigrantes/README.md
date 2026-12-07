# Projeto Imigrantes

Aplicacao web Java 8 com Servlet, JSP, JDBC e MySQL. O projeto nao usa Hibernate nem frameworks adicionais.

## Preparar o banco

Execute `database/schema.sql` no MySQL para uma instalação nova. Em uma instalação existente, siga a migração adequada em [database/README.md](./database/README.md) e faça backup antes de alterar o banco.

Por padrao, a conexao usa `localhost:3306`, banco `Imigrantes`, usuario `root` e senha `root`, preservando a configuracao local anterior. Para trocar esses valores, defina `IMIGRANTES_DB_URL`, `IMIGRANTES_DB_USER` e `IMIGRANTES_DB_PASSWORD`.

## Executar pelo Eclipse

### Requisitos

- Eclipse IDE for Enterprise Java and Web Developers, com suporte a Maven e Web Tools Platform (WTP).
- JDK 8 ou uma versão mais recente compatível. O projeto compila com nível de linguagem Java 8.
- Apache Tomcat 9. O projeto usa Servlet `javax` 3.1; Tomcat 10 ou superior usa `jakarta.servlet` e não é compatível sem migração.
- MySQL Server em execução.

### 1. Preparar o banco

Para um banco novo, abra no MySQL Workbench e execute `database/schema.sql`; em seguida, execute `database/upgrade-integra.sql` uma vez para criar as tabelas e colunas usadas pelas telas atuais. Para um banco existente, siga as instruções de [database/README.md](./database/README.md) e faça backup antes de aplicar migrações.

O endereço JDBC padrão é `localhost:3306/Imigrantes`, com usuário `root` e senha `root` (somente para ambiente local). Se a sua instalação usar outros valores, configure `IMIGRANTES_DB_URL`, `IMIGRANTES_DB_USER` e `IMIGRANTES_DB_PASSWORD` no ambiente de inicialização do Tomcat no Eclipse. Os mesmos nomes e valores padrão estão em [ConexaoFactory.java](./src/main/java/modelo/factory/conexao/ConexaoFactory.java).

### 2. Importar o projeto

1. Abra o Eclipse e selecione um workspace.
2. Vá em **File > Import... > Maven > Existing Maven Projects** e clique em **Next**.
3. Em **Root Directory**, selecione a pasta `Imigrantes` que contém o arquivo `pom.xml` (não a pasta externa do repositório).
4. Selecione o projeto encontrado e clique em **Finish**.
5. Aguarde o Eclipse baixar as dependências Maven. Se houver erro de dependências, clique com o botão direito no projeto e escolha **Maven > Update Project...**.
6. Confirme em **Project > Properties > Java Compiler** que a conformidade é **1.8** e que o projeto usa um JDK instalado em **Window > Preferences > Java > Installed JREs**.

### 3. Configurar o Tomcat 9

1. Instale o Apache Tomcat 9 localmente, se ainda não estiver instalado.
2. Abra a visualização **Servers** por **Window > Show View > Servers**.
3. Clique com o botão direito na visualização e escolha **New > Server**.
4. Selecione **Apache > Tomcat v9.0 Server**, indique a pasta onde o Tomcat 9 foi instalado e escolha um JDK como JRE do servidor.
5. Finalize o assistente. Clique com o botão direito no servidor criado, escolha **Add and Remove...**, mova o projeto `Imigrantes` para **Configured** e clique em **Finish**.
6. Se precisar configurar variáveis de ambiente, dê um duplo clique no servidor, abra **Open launch configuration** e adicione-as na aba **Environment**. Não grave senhas no repositório.

### 4. Iniciar e abrir a aplicação

1. Clique com o botão direito no servidor Tomcat e escolha **Start** (ou **Debug** para iniciar em modo de depuração).
2. Aguarde no **Console** a mensagem de inicialização concluída sem erros.
3. Abra `http://localhost:8080/Imigrantes/`. A página inicial é pública; crie uma conta ou entre com uma conta existente.

O projeto também pode ser iniciado pelo menu de contexto do projeto em **Run As > Run on Server**, selecionando o Tomcat 9 configurado. Se o Eclipse mostrar outra URL de contexto, confira o caminho exibido no Console ou em **Properties > Web Project Settings**.

### Problemas comuns no Eclipse

- **Run on Server não aparece:** use o Eclipse IDE for Enterprise Java and Web Developers ou instale o suporte WTP.
- **Erro de conexão com MySQL:** confirme que o serviço MySQL está ligado, que o banco `Imigrantes` foi preparado e que as variáveis JDBC correspondem às credenciais locais.
- **Erro de classes Servlet/Jakarta:** confirme que o servidor configurado é Tomcat 9, não Tomcat 10 ou superior.
- **Página 404 ou antiga:** confirme que `Imigrantes` está associado ao servidor e acesse a raiz `/Imigrantes/`. Pare o servidor e inicie-o novamente depois de alterar o projeto.

## Alternativa: compilar e executar pelo terminal

Na raiz do repositorio, gere o WAR:

```powershell
mvn -f .\Imigrantes\pom.xml package
```

Com o Tomcat 9 instalado no local usado neste ambiente, publique e inicie com:

```powershell
$tomcat = "$env:USERPROFILE\.tomcat\apache-tomcat-9.0.124"
Copy-Item .\Imigrantes\target\Imigrantes.war "$tomcat\webapps\Imigrantes.war" -Force
& "$tomcat\bin\catalina.bat" run
```

Mantenha esse terminal aberto e acesse `http://localhost:8080/Imigrantes/`. A raiz do site abre a pagina inicial publica; de la, a pessoa pode criar uma conta ou entrar. O formulario de curso so deve aparecer ao abrir explicitamente `/Imigrantes/curso/novo`.

Se o Tomcat ja estiver rodando, pare-o com `Ctrl+C` antes de iniciar novamente. Se a pagina antiga continuar aparecendo, confirme que o WAR acima foi copiado e que esta acessando a URL raiz terminada em `/Imigrantes/`, nao uma rota de formulario salva nos favoritos.

O site inicial é público. O cadastro permite escolher um único perfil: imigrante, professor formado, voluntário ou representante de instituição/ONG. Perfis não-imigrantes aguardam aprovação; administrador só pode ser atribuído por alguém com acesso ao banco ou por um administrador existente. Veja o procedimento inicial em [database/README.md](./database/README.md).

Para testar os primeiros perfis de professor/voluntário e representante sem aprovação manual, habilite `IMIGRANTES_AUTO_APPROVE_FIRST_PROFILES=true` no ambiente de inicialização do Tomcat (na aba **Environment** da configuração do servidor no Eclipse, ou no PowerShell com `$env:IMIGRANTES_AUTO_APPROVE_FIRST_PROFILES = "true"` antes de iniciar o servidor). A opção está desativada por padrão e não deve ser ligada em produção.

Após entrar, cada perfil vê apenas os módulos autorizados. Imigrantes respondem ao formulário inicial antes de acessar as trilhas e aulas publicadas. O perfil permite alterar nome e senha; CPF e e-mail não são editáveis, e a senha atual é exigida para trocar a senha. As alterações de nome e senha geram auditoria sem registrar valores de senha.

O painel inclui os módulos existentes de trilhas, aulas, inscrições, avaliações, salas, horários, presenças e anúncios. A autorização e o fluxo de aprovação por perfil estão implementados; as demais regras de negócio (mensagens/notificações, tradução, emissão de declaração para voluntário, etc.) não fazem parte deste conjunto de telas ainda.

## Integra (telas novas)

As telas /painel, /minha-trilha, /aulas-presenciais, /conquistas, /mensagens, /feedback e /revisao exigem executar `database/upgrade-integra.sql` uma vez. Detalhes em [INTEGRA.md](./INTEGRA.md).
