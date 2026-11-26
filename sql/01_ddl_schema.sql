-- ============================================================================
-- Projeto ISysHolCol (HolColApp) - Trabalho Prático 2
-- Grupo 4: Edgar Pinto (54026), Miguel Raposo (52573), Martim Ribeiro (54087)
-- SGBD: PostgreSQL
-- Modelo Físico (DDL) + Restrições de Integridade + Triggers de Negócio
-- ============================================================================

DROP SCHEMA IF EXISTS holcol CASCADE;
CREATE SCHEMA holcol;
SET search_path TO holcol;

-- 1. CLIENTE (Super-tipo)
CREATE TABLE CLIENTE (
    Nif INTEGER PRIMARY KEY CHECK (Nif > 100000000 AND Nif <= 999999999),
    Rua VARCHAR(150) NOT NULL,
    Andar INTEGER,
    Numero INTEGER NOT NULL,
    Letra VARCHAR(10),
    CodigoPostal VARCHAR(15) NOT NULL,
    Cidade VARCHAR(80) NOT NULL,
    Pais VARCHAR(80) NOT NULL DEFAULT 'Portugal'
);

-- 2. PESSOA_INDIVIDUAL (Subclasse disjunta de CLIENTE)
CREATE TABLE PESSOA_INDIVIDUAL (
    Nif INTEGER PRIMARY KEY REFERENCES CLIENTE(Nif) ON DELETE CASCADE,
    NomeProprio VARCHAR(60) NOT NULL,
    Apelido VARCHAR(60) NOT NULL,
    DataNascimento DATE NOT NULL CHECK (DataNascimento < CURRENT_DATE),
    NumTelemovel INTEGER NOT NULL,
    Email VARCHAR(120) UNIQUE NOT NULL
);

-- 3. PESSOA_COLETIVA (Subclasse disjunta de CLIENTE)
CREATE TABLE PESSOA_COLETIVA (
    Nif INTEGER PRIMARY KEY REFERENCES CLIENTE(Nif) ON DELETE CASCADE,
    Designacao VARCHAR(150) NOT NULL
);

-- 4. PESSOA_CONTACTO (Entidade Fraca de PESSOA_COLETIVA - Máx. 5 contactos)
CREATE TABLE PESSOA_CONTACTO (
    Nif INTEGER REFERENCES PESSOA_COLETIVA(Nif) ON DELETE CASCADE,
    Nome VARCHAR(100) NOT NULL,
    TextChat VARCHAR(100) NOT NULL,
    PRIMARY KEY (Nif, Nome)
);

-- 5. EMPREGADO (Subclasse de PESSOA_INDIVIDUAL)
CREATE TABLE EMPREGADO (
    Nif INTEGER PRIMARY KEY REFERENCES PESSOA_INDIVIDUAL(Nif) ON DELETE CASCADE,
    NumTelemovelTrabalho INTEGER NOT NULL,
    Nif_Chefe INTEGER REFERENCES EMPREGADO(Nif) ON DELETE SET NULL,
    CONSTRAINT chk_nao_auto_chefe CHECK (Nif <> Nif_Chefe)
);

-- 6. SERVICO (Super-tipo)
CREATE TABLE SERVICO (
    Id SERIAL PRIMARY KEY,
    Designacao VARCHAR(120) NOT NULL,
    DataCriacao DATE NOT NULL DEFAULT CURRENT_DATE,
    DataEliminacao DATE,
    ValorCusto NUMERIC(10, 2) NOT NULL DEFAULT 0.00 CHECK (ValorCusto >= 0),
    TipoCusto VARCHAR(20) NOT NULL CHECK (TipoCusto IN ('Free', 'Premium')),
    Nif_Criador INTEGER NOT NULL REFERENCES CLIENTE(Nif),
    CONSTRAINT chk_datas_servico CHECK (DataEliminacao IS NULL OR DataEliminacao >= DataCriacao),
    CONSTRAINT chk_custo_modelo CHECK (
        (TipoCusto = 'Free' AND ValorCusto = 0.00) OR
        (TipoCusto = 'Premium' AND ValorCusto > 0.00)
    )
);

-- 7. ROOM_TEXT (Subclasse de SERVICO)
CREATE TABLE ROOM_TEXT (
    Id INTEGER PRIMARY KEY REFERENCES SERVICO(Id) ON DELETE CASCADE
);

-- 8. ROOM_COLAB (Subclasse de ROOM_TEXT)
CREATE TABLE ROOM_COLAB (
    Id INTEGER PRIMARY KEY REFERENCES ROOM_TEXT(Id) ON DELETE CASCADE
);

-- 9. TEXT_CHAT (Subclasse de ROOM_TEXT)
CREATE TABLE TEXT_CHAT (
    Id INTEGER PRIMARY KEY REFERENCES ROOM_TEXT(Id) ON DELETE CASCADE
);

-- 10. TEXT_BLOG / BlogColab (Subclasse de SERVICO - Apenas Pessoas Individuais podem criar)
CREATE TABLE TEXT_BLOG (
    Id INTEGER PRIMARY KEY REFERENCES SERVICO(Id) ON DELETE CASCADE,
    Nif_Criador_Indiv INTEGER NOT NULL REFERENCES PESSOA_INDIVIDUAL(Nif)
);

-- 11. CONVITE (Associação N:M entre CLIENTE e SERVICO)
CREATE TABLE CONVITE (
    Nif INTEGER REFERENCES CLIENTE(Nif) ON DELETE CASCADE,
    Id INTEGER REFERENCES SERVICO(Id) ON DELETE CASCADE,
    DataConvite DATE NOT NULL DEFAULT CURRENT_DATE,
    DataAdesao DATE,
    DataAbandono DATE,
    PRIMARY KEY (Nif, Id),
    CONSTRAINT chk_data_adesao CHECK (DataAdesao IS NULL OR DataAdesao >= DataConvite),
    CONSTRAINT chk_data_abandono CHECK (DataAbandono IS NULL OR (DataAdesao IS NOT NULL AND DataAbandono >= DataAdesao))
);

-- 12. SESSAO_COLAB (Entidade Fraca de ROOM_COLAB)
CREATE TABLE SESSAO_COLAB (
    Id INTEGER REFERENCES ROOM_COLAB(Id) ON DELETE CASCADE,
    DataHoraInicio TIMESTAMP NOT NULL,
    DataHoraFim TIMESTAMP,
    PRIMARY KEY (Id, DataHoraInicio),
    CONSTRAINT chk_fim_sessao CHECK (DataHoraFim IS NULL OR DataHoraFim > DataHoraInicio)
);

-- 13. PARTICIPA (Associação N:M entre CLIENTE e SESSAO_COLAB)
CREATE TABLE PARTICIPA (
    Nif INTEGER REFERENCES CLIENTE(Nif) ON DELETE CASCADE,
    Id INTEGER,
    DataHoraInicio TIMESTAMP,
    DataHoraEntrada TIMESTAMP NOT NULL,
    DataHoraSaida TIMESTAMP,
    PRIMARY KEY (Nif, Id, DataHoraInicio),
    FOREIGN KEY (Id, DataHoraInicio) REFERENCES SESSAO_COLAB(Id, DataHoraInicio) ON DELETE CASCADE,
    CONSTRAINT chk_entrada_sessao CHECK (DataHoraEntrada >= DataHoraInicio),
    CONSTRAINT chk_saida_sessao CHECK (DataHoraSaida IS NULL OR DataHoraSaida >= DataHoraEntrada)
);

-- 14. TEXTO_DO_BLOG (Entidade Fraca de TEXT_BLOG)
CREATE TABLE TEXTO_DO_BLOG (
    Id INTEGER REFERENCES TEXT_BLOG(Id) ON DELETE CASCADE,
    DataHoraPublicacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    Texto TEXT NOT NULL,
    Nif_Autor INTEGER NOT NULL REFERENCES CLIENTE(Nif),
    PRIMARY KEY (Id, DataHoraPublicacao)
);

-- 15. TEXTO_DO_CHAT (Entidade Fraca de TEXT_CHAT)
CREATE TABLE TEXTO_DO_CHAT (
    Id INTEGER REFERENCES TEXT_CHAT(Id) ON DELETE CASCADE,
    DataHoraPublicacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    Texto TEXT NOT NULL,
    Nif_Autor INTEGER NOT NULL REFERENCES CLIENTE(Nif),
    PRIMARY KEY (Id, DataHoraPublicacao)
);

-- 16. MENSAGEM_AJUDA (Entidade Fraca de CLIENTE)
CREATE TABLE MENSAGEM_AJUDA (
    Nif INTEGER REFERENCES CLIENTE(Nif) ON DELETE CASCADE,
    DataHoraQuestao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    TextoQuestao TEXT NOT NULL,
    DataHoraResposta TIMESTAMP,
    MensagemResposta TEXT,
    Nif_Empregado_Resp INTEGER REFERENCES EMPREGADO(Nif),
    Nif_Empregado_Val INTEGER REFERENCES EMPREGADO(Nif),
    PRIMARY KEY (Nif, DataHoraQuestao),
    CONSTRAINT chk_resposta_questao CHECK (DataHoraResposta IS NULL OR DataHoraResposta >= DataHoraQuestao)
);

-- 17. METODO_PAGAMENTO (Entidade Fraca de CLIENTE)
CREATE TABLE METODO_PAGAMENTO (
    Nif INTEGER REFERENCES CLIENTE(Nif) ON DELETE CASCADE,
    IdMetodo INTEGER NOT NULL,
    PorOmissao BOOLEAN NOT NULL DEFAULT FALSE,
    PRIMARY KEY (Nif, IdMetodo)
);

-- 18. MBWAY (Subclasse disjunta de METODO_PAGAMENTO)
CREATE TABLE MBWAY (
    Nif INTEGER,
    IdMetodo INTEGER,
    NumTelemovel INTEGER NOT NULL,
    PRIMARY KEY (Nif, IdMetodo),
    FOREIGN KEY (Nif, IdMetodo) REFERENCES METODO_PAGAMENTO(Nif, IdMetodo) ON DELETE CASCADE
);

-- 19. CARTAO_CREDITO (Subclasse disjunta de METODO_PAGAMENTO)
CREATE TABLE CARTAO_CREDITO (
    Nif INTEGER,
    IdMetodo INTEGER,
    Numero VARCHAR(19) NOT NULL,
    NomeNoCartao VARCHAR(100) NOT NULL,
    DataValidade DATE NOT NULL,
    Cvv INTEGER NOT NULL CHECK (Cvv BETWEEN 100 AND 9999),
    PRIMARY KEY (Nif, IdMetodo),
    FOREIGN KEY (Nif, IdMetodo) REFERENCES METODO_PAGAMENTO(Nif, IdMetodo) ON DELETE CASCADE
);

-- 20. FATURA (Entidade Fraca de CLIENTE; estendida com EstadoPagamento para o Trabalho 2)
CREATE TABLE FATURA (
    IdFatura SERIAL PRIMARY KEY,
    DataHoraEmissao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CustoMensal NUMERIC(10, 2) NOT NULL CHECK (CustoMensal >= 0),
    Nif_Cliente INTEGER NOT NULL REFERENCES CLIENTE(Nif),
    IdMetodo_Paga INTEGER,
    EstadoPagamento VARCHAR(20) NOT NULL DEFAULT 'PENDENTE'
        CHECK (EstadoPagamento IN ('PENDENTE', 'PAGO', 'FALHADO', 'ISENTO')),
    FOREIGN KEY (Nif_Cliente, IdMetodo_Paga) REFERENCES METODO_PAGAMENTO(Nif, IdMetodo)
);

-- ============================================================================
-- TRIGGERS PARA REGRAS DE NEGÓCIO NÃO SUPORTADAS POR CONSTRAINTS SIMPLES
-- ============================================================================

-- Regra 1: Disjunção entre PESSOA_INDIVIDUAL e PESSOA_COLETIVA
CREATE OR REPLACE FUNCTION fn_chk_disjuncao_cliente() RETURNS TRIGGER AS $$
BEGIN
    IF TG_TABLE_NAME = 'pessoa_individual' THEN
        IF EXISTS (SELECT 1 FROM holcol.PESSOA_COLETIVA WHERE Nif = NEW.Nif) THEN
            RAISE EXCEPTION 'Violação de disjunção: NIF % já existe como Pessoa Coletiva.', NEW.Nif;
        END IF;
    ELSIF TG_TABLE_NAME = 'pessoa_coletiva' THEN
        IF EXISTS (SELECT 1 FROM holcol.PESSOA_INDIVIDUAL WHERE Nif = NEW.Nif) THEN
            RAISE EXCEPTION 'Violação de disjunção: NIF % já existe como Pessoa Individual.', NEW.Nif;
        END IF;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_disj_pi BEFORE INSERT OR UPDATE ON PESSOA_INDIVIDUAL
FOR EACH ROW EXECUTE FUNCTION fn_chk_disjuncao_cliente();

CREATE TRIGGER trg_disj_pc BEFORE INSERT OR UPDATE ON PESSOA_COLETIVA
FOR EACH ROW EXECUTE FUNCTION fn_chk_disjuncao_cliente();

-- Regra 2: Máximo de 5 pessoas de contacto por Pessoa Coletiva
CREATE OR REPLACE FUNCTION fn_chk_max_contactos() RETURNS TRIGGER AS $$
DECLARE
    total INTEGER;
BEGIN
    SELECT COUNT(*) INTO total FROM holcol.PESSOA_CONTACTO WHERE Nif = NEW.Nif;
    IF total >= 5 THEN
        RAISE EXCEPTION 'Uma Pessoa Coletiva não pode registar mais de 5 pessoas de contacto (NIF %).', NEW.Nif;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_max_contactos BEFORE INSERT ON PESSOA_CONTACTO
FOR EACH ROW EXECUTE FUNCTION fn_chk_max_contactos();

-- Regra 3: Modelo Free limitado a no máximo 4 membros (1 criador + 3 convidados ativos)
CREATE OR REPLACE FUNCTION fn_chk_limite_free() RETURNS TRIGGER AS $$
DECLARE
    v_tipo VARCHAR(20);
    v_ativos INTEGER;
BEGIN
    SELECT TipoCusto INTO v_tipo FROM holcol.SERVICO WHERE Id = NEW.Id;
    IF v_tipo = 'Free' AND NEW.DataAdesao IS NOT NULL AND NEW.DataAbandono IS NULL THEN
        SELECT COUNT(*) INTO v_ativos
        FROM holcol.CONVITE
        WHERE Id = NEW.Id AND DataAdesao IS NOT NULL AND DataAbandono IS NULL AND Nif <> NEW.Nif;
        IF v_ativos >= 3 THEN
            RAISE EXCEPTION 'Serviço Free (Id=%) atingiu o limite máximo de 4 membros (1 criador + 3 convidados).', NEW.Id;
        END IF;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_limite_free BEFORE INSERT OR UPDATE ON CONVITE
FOR EACH ROW EXECUTE FUNCTION fn_chk_limite_free();

-- Regra 4: Apenas o criador ou membros com adesão ativa podem participar em sessões ou publicar textos
CREATE OR REPLACE FUNCTION fn_chk_membro_ativo() RETURNS TRIGGER AS $$
DECLARE
    v_nif INTEGER;
    v_criador INTEGER;
    v_membro BOOLEAN;
BEGIN
    IF TG_TABLE_NAME = 'participa' THEN
        v_nif := NEW.Nif;
    ELSE
        v_nif := NEW.Nif_Autor;
    END IF;

    SELECT Nif_Criador INTO v_criador FROM holcol.SERVICO WHERE Id = NEW.Id;
    IF v_criador = v_nif THEN
        RETURN NEW;
    END IF;

    SELECT EXISTS (
        SELECT 1 FROM holcol.CONVITE
        WHERE Id = NEW.Id AND Nif = v_nif AND DataAdesao IS NOT NULL AND DataAbandono IS NULL
    ) INTO v_membro;

    IF NOT v_membro THEN
        RAISE EXCEPTION 'Cliente % não é criador nem membro ativo do serviço %.', v_nif, NEW.Id;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_membro_participa BEFORE INSERT OR UPDATE ON PARTICIPA
FOR EACH ROW EXECUTE FUNCTION fn_chk_membro_ativo();

CREATE TRIGGER trg_membro_blog BEFORE INSERT OR UPDATE ON TEXTO_DO_BLOG
FOR EACH ROW EXECUTE FUNCTION fn_chk_membro_ativo();

CREATE TRIGGER trg_membro_chat BEFORE INSERT OR UPDATE ON TEXTO_DO_CHAT
FOR EACH ROW EXECUTE FUNCTION fn_chk_membro_ativo();
