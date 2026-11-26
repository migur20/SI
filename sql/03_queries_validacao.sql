-- ============================================================================
-- Interrogações SQL (Validação das Expressões de Álgebra Relacional + Opcionais)
-- ============================================================================
SET search_path TO holcol;

-- (a) Quais são o NIF e o email dos clientes cuja cidade da morada é Lisboa?
SELECT c.Nif, pi.Email
FROM CLIENTE c
INNER JOIN PESSOA_INDIVIDUAL pi ON c.Nif = pi.Nif
WHERE c.Cidade = 'Lisboa';

-- (b) Quais são as designações das pessoas coletivas e os nomes e TextChat dos respetivos contactos?
SELECT pc.Designacao, pcon.Nome, pcon.TextChat
FROM PESSOA_COLETIVA pc
INNER JOIN PESSOA_CONTACTO pcon ON pc.Nif = pcon.Nif;

-- (c) Quais são as pessoas singulares que criaram serviços TEXT_BLOG, indicando o NIF, nome, apelido e designação do serviço?
SELECT pi.Nif, pi.NomeProprio, pi.Apelido, s.Designacao
FROM PESSOA_INDIVIDUAL pi
INNER JOIN TEXT_BLOG tb ON pi.Nif = tb.Nif_Criador_Indiv
INNER JOIN SERVICO s ON tb.Id = s.Id;

-- (d) Quais são todos os clientes associados a serviços ROOM_COLAB, incluindo tanto os respetivos criadores como os clientes que aderiram por convite?
SELECT DISTINCT s.Nif_Criador AS Nif
FROM SERVICO s
INNER JOIN ROOM_COLAB rc ON s.Id = rc.Id
UNION
SELECT DISTINCT conv.Nif
FROM CONVITE conv
INNER JOIN ROOM_COLAB rc ON conv.Id = rc.Id
WHERE conv.DataAdesao IS NOT NULL;

-- (e) Quais são os clientes que criaram pelo menos um serviço, mas nunca participaram numa sessão SESSAO_COLAB?
SELECT DISTINCT s.Nif_Criador AS Nif
FROM SERVICO s
WHERE NOT EXISTS (
    SELECT 1
    FROM PARTICIPA p
    WHERE p.Nif = s.Nif_Criador
);

-- (f) Quais são os clientes que participaram em todas as sessões realizadas numa determinada ROOM_COLAB (ex.: Id = 1)?
SELECT DISTINCT p1.Nif
FROM PARTICIPA p1
WHERE p1.Id = 1
  AND NOT EXISTS (
      SELECT sc.DataHoraInicio
      FROM SESSAO_COLAB sc
      WHERE sc.Id = 1
        AND NOT EXISTS (
            SELECT 1
            FROM PARTICIPA p2
            WHERE p2.Nif = p1.Nif
              AND p2.Id = sc.Id
              AND p2.DataHoraInicio = sc.DataHoraInicio
        )
  );

-- (Opcional 1) NIF, Fatura e Telemóvel dos clientes que pagaram faturas via MBWAY
SELECT f.Nif_Cliente AS Nif, f.IdFatura, m.NumTelemovel
FROM FATURA f
INNER JOIN MBWAY m ON f.Nif_Cliente = m.Nif AND f.IdMetodo_Paga = m.IdMetodo;

-- (Opcional 2) Designação dos serviços e nome próprio dos seus criadores (Pessoas Individuais) com custo > 0
SELECT s.Designacao, pi.NomeProprio
FROM SERVICO s
INNER JOIN PESSOA_INDIVIDUAL pi ON s.Nif_Criador = pi.Nif
WHERE s.ValorCusto > 0;

-- (Opcional 3) Nomes próprios e telemóveis de trabalho dos empregados que responderam a mensagens de ajuda
SELECT DISTINCT pi.NomeProprio, e.NumTelemovelTrabalho
FROM MENSAGEM_AJUDA ma
INNER JOIN EMPREGADO e ON ma.Nif_Empregado_Resp = e.Nif
INNER JOIN PESSOA_INDIVIDUAL pi ON e.Nif = pi.Nif;

-- (Opcional 4) Total faturado por cliente (com LEFT JOIN, GROUP BY, HAVING e ORDER BY)
SELECT c.Nif, c.Cidade, COALESCE(SUM(f.CustoMensal), 0) AS TotalFaturado
FROM CLIENTE c
LEFT JOIN FATURA f ON c.Nif = f.Nif_Cliente
GROUP BY c.Nif, c.Cidade
HAVING COALESCE(SUM(f.CustoMensal), 0) >= 0
ORDER BY TotalFaturado DESC;
