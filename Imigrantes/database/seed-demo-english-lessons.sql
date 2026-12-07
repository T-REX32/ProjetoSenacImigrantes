USE Imigrantes;

DROP PROCEDURE IF EXISTS seed_demo_english_lessons;
DELIMITER $$
CREATE PROCEDURE seed_demo_english_lessons()
BEGIN
    DECLARE v_trilha_id BIGINT DEFAULT 0;
    DECLARE v_trilhas INT DEFAULT 0;
    DECLARE v_professor_id BIGINT DEFAULT 0;
    DECLARE v_professores INT DEFAULT 0;
    DECLARE v_representante_id BIGINT DEFAULT 0;
    DECLARE v_representantes INT DEFAULT 0;
    DECLARE v_sala_id BIGINT DEFAULT 0;
    DECLARE v_horario_id BIGINT DEFAULT 0;
    DECLARE v_total_aulas INT DEFAULT 0;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    SELECT COUNT(*), COALESCE(MAX(id), 0)
    INTO v_trilhas, v_trilha_id
    FROM app_trilha
    WHERE titulo = 'inglês' AND publicada = TRUE;

    SELECT COUNT(*), COALESCE(MAX(u.id), 0)
    INTO v_professores, v_professor_id
    FROM app_usuario u
    JOIN app_professor_voluntario p ON p.usuario_id = u.id
    WHERE u.email = 'professor.voluntario.demo.20261207@example.test'
      AND u.perfil = 'PROFESSOR_VOLUNTARIO';

    SELECT COUNT(*), COALESCE(MAX(u.id), 0)
    INTO v_representantes, v_representante_id
    FROM app_usuario u
    JOIN app_representante r ON r.usuario_id = u.id
    WHERE u.email = 'representante.demo.20261207@example.test'
      AND u.perfil = 'REPRESENTANTE';

    IF v_trilhas <> 1 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'O script requer exatamente uma trilha publicada chamada Inglês.';
    END IF;
    IF v_professores <> 1 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Cadastre primeiro o professor voluntário de demonstração.';
    END IF;
    IF v_representantes <> 1 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Cadastre primeiro o representante de demonstração.';
    END IF;

    START TRANSACTION;

    UPDATE app_trilha
    SET carga_horaria_minutos = 480
    WHERE id = v_trilha_id;

    SELECT COALESCE(MAX(id), 0)
    INTO v_sala_id
    FROM app_sala
    WHERE nome = 'Sala de demonstração ConectWord'
      AND representante_id = v_representante_id;

    IF v_sala_id = 0 THEN
        INSERT INTO app_sala (nome, endereco, capacidade, representante_id)
        VALUES (
            'Sala de demonstração ConectWord',
            'AGENDA FICTÍCIA: confirmar data, horário e endereço antes de divulgação',
            20,
            v_representante_id
        );
        SET v_sala_id = LAST_INSERT_ID();
    END IF;

    INSERT INTO app_horario (sala_id, data, hora_inicio, hora_fim)
    SELECT v_sala_id, '2027-01-12', '10:00:00', '12:00:00'
    FROM DUAL
    WHERE NOT EXISTS (
        SELECT 1 FROM app_horario
        WHERE sala_id = v_sala_id AND data = '2027-01-12'
          AND hora_inicio = '10:00:00' AND hora_fim = '12:00:00'
    );
    SELECT COALESCE(MAX(id), 0) INTO v_horario_id
    FROM app_horario
    WHERE sala_id = v_sala_id AND data = '2027-01-12'
      AND hora_inicio = '10:00:00' AND hora_fim = '12:00:00';
    IF NOT EXISTS (SELECT 1 FROM app_aula WHERE trilha_id = v_trilha_id
                   AND titulo = 'Inglês básico: saudações e apresentações') THEN
        INSERT INTO app_aula (
            titulo, conteudo, duracao_minutos, trilha_id, professor_voluntario_id,
            disponivel, autor_usuario_id, categoria, estado, horario_id, vagas_total
        ) VALUES (
            'Inglês básico: saudações e apresentações',
            'Prática de cumprimentos, apresentações, alfabeto e informações pessoais. Os participantes formarão diálogos curtos usando pronomes pessoais, o verbo to be e perguntas básicas.',
            120, v_trilha_id, v_professor_id, TRUE, v_professor_id, 'INGLES',
            'PUBLICADA', v_horario_id, 16
        );
    END IF;

    INSERT INTO app_horario (sala_id, data, hora_inicio, hora_fim)
    SELECT v_sala_id, '2027-01-19', '10:00:00', '12:00:00'
    FROM DUAL
    WHERE NOT EXISTS (
        SELECT 1 FROM app_horario
        WHERE sala_id = v_sala_id AND data = '2027-01-19'
          AND hora_inicio = '10:00:00' AND hora_fim = '12:00:00'
    );
    SELECT COALESCE(MAX(id), 0) INTO v_horario_id
    FROM app_horario
    WHERE sala_id = v_sala_id AND data = '2027-01-19'
      AND hora_inicio = '10:00:00' AND hora_fim = '12:00:00';
    IF NOT EXISTS (SELECT 1 FROM app_aula WHERE trilha_id = v_trilha_id
                   AND titulo = 'Inglês básico: rotina e horários') THEN
        INSERT INTO app_aula (
            titulo, conteudo, duracao_minutos, trilha_id, professor_voluntario_id,
            disponivel, autor_usuario_id, categoria, estado, horario_id, vagas_total
        ) VALUES (
            'Inglês básico: rotina e horários',
            'Vocabulário de rotina, dias, horários e atividades cotidianas. Atividades em pares para descrever a própria rotina usando simple present e expressões de frequência.',
            120, v_trilha_id, v_professor_id, TRUE, v_professor_id, 'INGLES',
            'PUBLICADA', v_horario_id, 16
        );
    END IF;

    INSERT INTO app_horario (sala_id, data, hora_inicio, hora_fim)
    SELECT v_sala_id, '2027-01-26', '10:00:00', '12:00:00'
    FROM DUAL
    WHERE NOT EXISTS (
        SELECT 1 FROM app_horario
        WHERE sala_id = v_sala_id AND data = '2027-01-26'
          AND hora_inicio = '10:00:00' AND hora_fim = '12:00:00'
    );
    SELECT COALESCE(MAX(id), 0) INTO v_horario_id
    FROM app_horario
    WHERE sala_id = v_sala_id AND data = '2027-01-26'
      AND hora_inicio = '10:00:00' AND hora_fim = '12:00:00';
    IF NOT EXISTS (SELECT 1 FROM app_aula WHERE trilha_id = v_trilha_id
                   AND titulo = 'Inglês básico: lugares e direções') THEN
        INSERT INTO app_aula (
            titulo, conteudo, duracao_minutos, trilha_id, professor_voluntario_id,
            disponivel, autor_usuario_id, categoria, estado, horario_id, vagas_total
        ) VALUES (
            'Inglês básico: lugares e direções',
            'Vocabulário de lugares da cidade, transporte e direções. Prática presencial com mapas e diálogos para pedir e fornecer informações usando preposições de lugar.',
            120, v_trilha_id, v_professor_id, TRUE, v_professor_id, 'INGLES',
            'PUBLICADA', v_horario_id, 16
        );
    END IF;

    INSERT INTO app_horario (sala_id, data, hora_inicio, hora_fim)
    SELECT v_sala_id, '2027-02-02', '10:00:00', '12:00:00'
    FROM DUAL
    WHERE NOT EXISTS (
        SELECT 1 FROM app_horario
        WHERE sala_id = v_sala_id AND data = '2027-02-02'
          AND hora_inicio = '10:00:00' AND hora_fim = '12:00:00'
    );
    SELECT COALESCE(MAX(id), 0) INTO v_horario_id
    FROM app_horario
    WHERE sala_id = v_sala_id AND data = '2027-02-02'
      AND hora_inicio = '10:00:00' AND hora_fim = '12:00:00';
    IF NOT EXISTS (SELECT 1 FROM app_aula WHERE trilha_id = v_trilha_id
                   AND titulo = 'Inglês básico: situações do dia a dia') THEN
        INSERT INTO app_aula (
            titulo, conteudo, duracao_minutos, trilha_id, professor_voluntario_id,
            disponivel, autor_usuario_id, categoria, estado, horario_id, vagas_total
        ) VALUES (
            'Inglês básico: situações do dia a dia',
            'Simulações de situações comuns em serviços, comércio e trabalho. Prática de pedidos educados, perguntas e respostas curtas, com revisão das expressões trabalhadas nas aulas.',
            120, v_trilha_id, v_professor_id, TRUE, v_professor_id, 'INGLES',
            'PUBLICADA', v_horario_id, 16
        );
    END IF;

    SELECT COUNT(*) INTO v_total_aulas
    FROM app_aula
    WHERE trilha_id = v_trilha_id AND disponivel = TRUE;

    UPDATE app_progresso p
    JOIN app_inscricao i ON i.id = p.inscricao_id
    SET p.total_aulas = v_total_aulas,
        p.percentual = CASE
            WHEN v_total_aulas = 0 THEN 0
            ELSE LEAST(100, ROUND(p.aulas_concluidas * 100.0 / v_total_aulas, 2))
        END
    WHERE i.trilha_id = v_trilha_id AND i.status <> 'CANCELADA';

    COMMIT;
END$$
DELIMITER ;

CALL seed_demo_english_lessons();
DROP PROCEDURE seed_demo_english_lessons;
