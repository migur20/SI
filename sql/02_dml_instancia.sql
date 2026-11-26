-- ============================================================================
-- Instanciação da Base de Dados (Dados validados no Trabalho 1)
-- ============================================================================
SET search_path TO holcol;

INSERT INTO CLIENTE (Nif, Rua, Andar, Numero, Letra, CodigoPostal, Cidade, Pais) VALUES
(111111111, 'Rua Marquês de Pombal', 1, 10, 'Esq', '1000-001', 'Lisboa', 'Portugal'),
(222222222, 'Avenida da Liberdade', 2, 20, 'Dto', '2000-002', 'Lisboa', 'Portugal'),
(333333333, 'Rua Conselheiro Emídio Navarro', 0, 1, 'A', '1959-007', 'Lisboa', 'Portugal'),
(444444444, 'Taguspark', 3, 100, 'B', '2740-120', 'Oeiras', 'Portugal'),
(999999999, 'Rua do Suporte', 0, 5, 'C', '1000-000', 'Lisboa', 'Portugal');

INSERT INTO PESSOA_INDIVIDUAL (Nif, NomeProprio, Apelido, DataNascimento, NumTelemovel, Email) VALUES
(111111111, 'Edgar', 'Pinto', '2004-05-15', 911111111, '54026@alunos.isel.pt'),
(222222222, 'Miguel', 'Raposo', '2003-08-22', 922222222, '52573@alunos.isel.pt'),
(333333333, 'Filipe', 'Lopko', '2004-01-10', 933333333, '54036@alunos.isel.pt'),
(999999999, 'Luís', 'Osório', '1980-01-01', 999999999, 'luis.osorio@eucolab.pt');

INSERT INTO PESSOA_COLETIVA (Nif, Designacao) VALUES
(444444444, 'Tech ISE Limitada');

INSERT INTO PESSOA_CONTACTO (Nif, Nome, TextChat) VALUES
(444444444, 'Joao Silva', 'joaosilva.corp');

INSERT INTO EMPREGADO (Nif, NumTelemovelTrabalho, Nif_Chefe) VALUES
(999999999, 999999999, NULL);

INSERT INTO SERVICO (Id, Designacao, DataCriacao, DataEliminacao, ValorCusto, TipoCusto, Nif_Criador) VALUES
(1, 'Sala de Projeto SI', '2026-11-01', NULL, 0.00, 'Free', 111111111),
(2, 'Chat Grupo 15', '2026-11-02', NULL, 0.00, 'Free', 222222222),
(3, 'Blog de Engenharia', '2026-11-03', NULL, 5.00, 'Premium', 111111111),
(4, 'Sala Arquitetura Eliminada', '2026-05-01', '2026-07-01', 0.00, 'Free', 333333333);

SELECT setval(pg_get_serial_sequence('holcol.servico', 'id'), 4);

INSERT INTO ROOM_TEXT (Id) VALUES (1), (2), (4);
INSERT INTO ROOM_COLAB (Id) VALUES (1), (4);
INSERT INTO TEXT_CHAT (Id) VALUES (2);
INSERT INTO TEXT_BLOG (Id, Nif_Criador_Indiv) VALUES (3, 111111111);

INSERT INTO CONVITE (Nif, Id, DataConvite, DataAdesao, DataAbandono) VALUES
(222222222, 1, '2026-11-01', '2026-11-01', NULL),
(333333333, 1, '2026-11-01', '2026-11-01', NULL),
(111111111, 2, '2026-11-02', '2026-11-02', NULL),
(333333333, 2, '2026-11-02', '2026-11-02', '2026-11-05');

INSERT INTO SESSAO_COLAB (Id, DataHoraInicio, DataHoraFim) VALUES
(1, '2026-11-05 14:00:00', '2026-11-05 16:00:00'),
(1, '2026-11-06 10:00:00', '2026-11-06 12:00:00');

INSERT INTO PARTICIPA (Nif, Id, DataHoraInicio, DataHoraEntrada, DataHoraSaida) VALUES
(111111111, 1, '2026-11-05 14:00:00', '2026-11-05 14:05:00', '2026-11-05 16:00:00'),
(222222222, 1, '2026-11-05 14:00:00', '2026-11-05 14:00:00', '2026-11-05 16:00:00'),
(333333333, 1, '2026-11-05 14:00:00', '2026-11-05 14:10:00', '2026-11-05 15:30:00');

INSERT INTO TEXTO_DO_BLOG (Id, DataHoraPublicacao, Texto, Nif_Autor) VALUES
(3, '2026-11-04 10:00:00', 'Bem-vindos ao blog da LEIRT', 111111111);

INSERT INTO TEXTO_DO_CHAT (Id, DataHoraPublicacao, Texto, Nif_Autor) VALUES
(2, '2026-11-02 10:00:00', 'Alguem sabe fazer a divisao no RelaX?', 222222222),
(2, '2026-11-02 10:05:00', 'Sim, usamos o operador', 111111111);

INSERT INTO MENSAGEM_AJUDA (Nif, DataHoraQuestao, TextoQuestao, DataHoraResposta, MensagemResposta, Nif_Empregado_Resp, Nif_Empregado_Val) VALUES
(111111111, '2026-11-06 10:00:00', 'Problemas de audio...', '2026-11-06 11:00:00', 'Por favor verifique...', 999999999, 999999999),
(444444444, '2026-11-07 09:00:00', 'Como adiciono metodos?', NULL, NULL, NULL, NULL);

INSERT INTO METODO_PAGAMENTO (Nif, IdMetodo, PorOmissao) VALUES
(111111111, 1, TRUE),
(444444444, 2, TRUE);

INSERT INTO MBWAY (Nif, IdMetodo, NumTelemovel) VALUES
(111111111, 1, 911111111);

INSERT INTO CARTAO_CREDITO (Nif, IdMetodo, Numero, NomeNoCartao, DataValidade, Cvv) VALUES
(444444444, 2, '1234567890123456', 'Tech ISE', '2028-12-31', 123);

INSERT INTO FATURA (IdFatura, DataHoraEmissao, CustoMensal, Nif_Cliente, IdMetodo_Paga, EstadoPagamento) VALUES
(1, '2026-11-07 10:00:00', 5.00, 111111111, 1, 'PAGO');

SELECT setval(pg_get_serial_sequence('holcol.fatura', 'idfatura'), 1);
