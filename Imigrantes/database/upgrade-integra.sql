-- =====================================================================
-- Upgrade "Integra": revisão de conteúdo, aulas presenciais com vagas,
-- pontuação por área, chat professor/imigrante e feedback por aula.
--
-- Este script PULA o que já existe (colunas e tabelas), então é seguro
-- rodar em bancos que já têm parte dessas colunas (estado, autor_usuario_id,
-- revisor_id, comentario_revisao, revisada_em, horario_id, vagas_total).
-- Também completa app_feedback_aula de versões antigas, adicionando nota se faltar.
--
-- COMO USAR:
--   1. Faça backup do banco Imigrantes.
--   2. Cole TUDO numa aba conectada do MySQL Workbench e clique no primeiro
--      raio (sem texto selecionado).
--   3. Só depois publique o WAR novo.
-- O script também ativa inscrições de trilha que estavam pendentes; nada é apagado.
-- =====================================================================
USE Imigrantes;
SET SQL_SAFE_UPDATES = 0;

DROP PROCEDURE IF EXISTS integra_add_coluna;
DELIMITER $$
CREATE PROCEDURE integra_add_coluna(IN p_tabela VARCHAR(64), IN p_coluna VARCHAR(64), IN p_definicao VARCHAR(300))
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                   WHERE table_schema = DATABASE() AND table_name = p_tabela AND column_name = p_coluna) THEN
        SET @ddl = CONCAT('ALTER TABLE ', p_tabela, ' ADD COLUMN ', p_coluna, ' ', p_definicao);
        PREPARE stmt FROM @ddl;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END$$
DELIMITER ;

-- 1) Trilhas: categoria, autoria e fluxo de revisão
CALL integra_add_coluna('app_trilha', 'categoria', 'VARCHAR(80) NULL');
CALL integra_add_coluna('app_trilha', 'estado', "VARCHAR(20) NOT NULL DEFAULT 'RASCUNHO'");
CALL integra_add_coluna('app_trilha', 'autor_usuario_id', 'BIGINT NULL');
CALL integra_add_coluna('app_trilha', 'revisor_id', 'BIGINT NULL');
CALL integra_add_coluna('app_trilha', 'comentario_revisao', 'TEXT NULL');
CALL integra_add_coluna('app_trilha', 'revisada_em', 'TIMESTAMP NULL');

-- 2) Aulas: categoria, autoria, revisão e encontro presencial (horário já cadastrado + vagas)
CALL integra_add_coluna('app_aula', 'categoria', 'VARCHAR(80) NULL');
CALL integra_add_coluna('app_aula', 'estado', "VARCHAR(20) NOT NULL DEFAULT 'RASCUNHO'");
CALL integra_add_coluna('app_aula', 'autor_usuario_id', 'BIGINT NULL');
CALL integra_add_coluna('app_aula', 'revisor_id', 'BIGINT NULL');
CALL integra_add_coluna('app_aula', 'comentario_revisao', 'TEXT NULL');
CALL integra_add_coluna('app_aula', 'revisada_em', 'TIMESTAMP NULL');
CALL integra_add_coluna('app_aula', 'horario_id', 'BIGINT NULL');
CALL integra_add_coluna('app_aula', 'vagas_total', 'INT NOT NULL DEFAULT 0');

DROP PROCEDURE IF EXISTS integra_add_coluna;

-- 3) Conteúdo que já estava publicado continua publicado; autoria das aulas antigas
UPDATE app_trilha SET estado = 'PUBLICADA' WHERE publicada = TRUE AND estado = 'RASCUNHO';
UPDATE app_aula SET estado = 'PUBLICADA' WHERE disponivel = TRUE AND estado = 'RASCUNHO';
UPDATE app_aula SET autor_usuario_id = professor_voluntario_id
 WHERE autor_usuario_id IS NULL AND professor_voluntario_id IS NOT NULL;

-- 3.1) Inscrição em trilha é imediata; apenas a inscrição em aula presencial depende de vagas
ALTER TABLE app_inscricao ALTER COLUMN status SET DEFAULT 'ATIVA';
UPDATE app_inscricao SET status = 'ATIVA' WHERE status = 'PENDENTE';

-- 4) Histórico de revisões (comentários nunca são apagados)
CREATE TABLE IF NOT EXISTS app_revisao_historico (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tipo VARCHAR(10) NOT NULL,
    conteudo_id BIGINT NOT NULL,
    decisao VARCHAR(20) NOT NULL,
    usuario_id BIGINT NOT NULL,
    comentario TEXT NULL,
    enviado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_app_revisao_conteudo (tipo, conteudo_id, criado_em),
    CONSTRAINT ck_app_revisao_tipo CHECK (tipo IN ('TRILHA','AULA')),
    CONSTRAINT ck_app_revisao_decisao CHECK (decisao IN ('ENVIADA','APROVADA','AJUSTES','ARQUIVADA','REABERTA')),
    CONSTRAINT fk_app_revisao_usuario FOREIGN KEY (usuario_id) REFERENCES app_usuario (id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 5) Inscrição em aula presencial (controla as vagas)
CREATE TABLE IF NOT EXISTS app_inscricao_aula (
    id BIGINT NOT NULL AUTO_INCREMENT,
    aula_id BIGINT NOT NULL,
    imigrante_id BIGINT NOT NULL,
    criada_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_app_inscricao_aula (aula_id, imigrante_id),
    CONSTRAINT fk_app_inscricao_aula_aula FOREIGN KEY (aula_id)
        REFERENCES app_aula (id) ON DELETE CASCADE,
    CONSTRAINT fk_app_inscricao_aula_imigrante FOREIGN KEY (imigrante_id)
        REFERENCES app_imigrante (usuario_id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 6) Chat entre imigrante e professor responsável
CREATE TABLE IF NOT EXISTS app_mensagem (
    id BIGINT NOT NULL AUTO_INCREMENT,
    remetente_id BIGINT NOT NULL,
    destinatario_id BIGINT NOT NULL,
    conteudo VARCHAR(1000) NOT NULL,
    enviada_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    lida_em TIMESTAMP NULL,
    PRIMARY KEY (id),
    KEY idx_app_mensagem_destino (destinatario_id, lida_em),
    KEY idx_app_mensagem_par (remetente_id, destinatario_id, enviada_em),
    CONSTRAINT ck_app_mensagem_pessoas CHECK (remetente_id <> destinatario_id),
    CONSTRAINT fk_app_mensagem_remetente FOREIGN KEY (remetente_id) REFERENCES app_usuario (id) ON DELETE CASCADE,
    CONSTRAINT fk_app_mensagem_destinatario FOREIGN KEY (destinatario_id) REFERENCES app_usuario (id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 7) Feedback do imigrante por aula (identificado para o professor responsável)
CREATE TABLE IF NOT EXISTS app_feedback_aula (
    id BIGINT NOT NULL AUTO_INCREMENT,
    aula_id BIGINT NOT NULL,
    imigrante_id BIGINT NOT NULL,
    nota TINYINT NOT NULL,
    comentario VARCHAR(1000) NULL,
    criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_app_feedback_aula (aula_id, imigrante_id),
    CONSTRAINT ck_app_feedback_nota CHECK (nota BETWEEN 1 AND 5),
    CONSTRAINT fk_app_feedback_aula FOREIGN KEY (aula_id) REFERENCES app_aula (id) ON DELETE CASCADE,
    CONSTRAINT fk_app_feedback_imigrante FOREIGN KEY (imigrante_id)
        REFERENCES app_imigrante (usuario_id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- A tabela pode existir de uma versão anterior do sistema sem guardar a nota.
-- Em vez de reconstruí-la, acrescenta a coluna como NULL e preserva as avaliações antigas.
DROP PROCEDURE IF EXISTS integra_add_feedback_nota;
DELIMITER $$
CREATE PROCEDURE integra_add_feedback_nota()
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                   WHERE table_schema = DATABASE()
                     AND table_name = 'app_feedback_aula'
                     AND column_name = 'nota') THEN
        ALTER TABLE app_feedback_aula ADD COLUMN nota TINYINT NULL AFTER imigrante_id;
    END IF;
END$$
DELIMITER ;
CALL integra_add_feedback_nota();
DROP PROCEDURE integra_add_feedback_nota;

-- Compatibiliza tabelas antigas que registravam a data em criado_em.
DROP PROCEDURE IF EXISTS integra_ensure_feedback_enviado_em;
DELIMITER $$
CREATE PROCEDURE integra_ensure_feedback_enviado_em()
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                   WHERE table_schema = DATABASE()
                     AND table_name = 'app_feedback_aula'
                     AND column_name = 'enviado_em') THEN
        ALTER TABLE app_feedback_aula ADD COLUMN enviado_em TIMESTAMP NULL;
        IF EXISTS (SELECT 1 FROM information_schema.columns
                   WHERE table_schema = DATABASE()
                     AND table_name = 'app_feedback_aula'
                     AND column_name = 'criado_em') THEN
            SET @ddl = 'UPDATE app_feedback_aula SET enviado_em = criado_em WHERE enviado_em IS NULL';
            PREPARE stmt FROM @ddl;
            EXECUTE stmt;
            DEALLOCATE PREPARE stmt;
        END IF;
        UPDATE app_feedback_aula SET enviado_em = CURRENT_TIMESTAMP WHERE enviado_em IS NULL;
        ALTER TABLE app_feedback_aula MODIFY COLUMN enviado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP;
    END IF;
END$$
DELIMITER ;
CALL integra_ensure_feedback_enviado_em();
DROP PROCEDURE integra_ensure_feedback_enviado_em;

SET SQL_SAFE_UPDATES = 1;
