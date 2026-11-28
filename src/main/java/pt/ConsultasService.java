package pt;

import java.sql.*;

/**
 * Execução das interrogações SQL do Trabalho 2 (equivalentes à Álgebra Relacional do Trabalho 1).
 */
public class ConsultasService {

    public void executarTodasConsultas() throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            System.out.println("--- (a) NIF e Email dos clientes em Lisboa ---");
            imprimirQuery(conn,
                "SELECT c.Nif, pi.Email FROM CLIENTE c INNER JOIN PESSOA_INDIVIDUAL pi ON c.Nif = pi.Nif WHERE c.Cidade = 'Lisboa'");

            System.out.println("--- (b) Pessoas Coletivas e Contactos ---");
            imprimirQuery(conn,
                "SELECT pc.Designacao, pcon.Nome, pcon.TextChat FROM PESSOA_COLETIVA pc INNER JOIN PESSOA_CONTACTO pcon ON pc.Nif = pcon.Nif");

            System.out.println("--- (c) Pessoas Singulares criadoras de TEXT_BLOG ---");
            imprimirQuery(conn,
                "SELECT pi.Nif, pi.NomeProprio, pi.Apelido, s.Designacao FROM PESSOA_INDIVIDUAL pi " +
                "INNER JOIN TEXT_BLOG tb ON pi.Nif = tb.Nif_Criador_Indiv INNER JOIN SERVICO s ON tb.Id = s.Id");

            System.out.println("--- (d) Clientes associados a ROOM_COLAB (Criadores e Convidados) ---");
            imprimirQuery(conn,
                "SELECT DISTINCT s.Nif_Criador AS Nif FROM SERVICO s INNER JOIN ROOM_COLAB rc ON s.Id = rc.Id " +
                "UNION SELECT DISTINCT conv.Nif FROM CONVITE conv INNER JOIN ROOM_COLAB rc ON conv.Id = rc.Id WHERE conv.DataAdesao IS NOT NULL");

            System.out.println("--- (e) Criadores de serviços que nunca participaram numa SESSAO_COLAB ---");
            imprimirQuery(conn,
                "SELECT DISTINCT s.Nif_Criador AS Nif FROM SERVICO s WHERE NOT EXISTS (SELECT 1 FROM PARTICIPA p WHERE p.Nif = s.Nif_Criador)");

            System.out.println("--- (f) Clientes que participaram em TODAS as sessões da ROOM_COLAB Id=1 ---");
            imprimirQuery(conn,
                "SELECT DISTINCT p1.Nif FROM PARTICIPA p1 WHERE p1.Id = 1 AND NOT EXISTS (" +
                "SELECT sc.DataHoraInicio FROM SESSAO_COLAB sc WHERE sc.Id = 1 AND NOT EXISTS (" +
                "SELECT 1 FROM PARTICIPA p2 WHERE p2.Nif = p1.Nif AND p2.Id = sc.Id AND p2.DataHoraInicio = sc.DataHoraInicio))");
        }
    }

    private void imprimirQuery(Connection conn, String sql) throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            ResultSetMetaData meta = rs.getMetaData();
            int cols = meta.getColumnCount();
            while (rs.next()) {
                StringBuilder sb = new StringBuilder();
                for (int i = 1; i <= cols; i++) {
                    sb.append(meta.getColumnLabel(i)).append("=").append(rs.getObject(i));
                    if (i < cols) sb.append(" | ");
                }
                System.out.println(sb);
                System.out.flush();
            }
        }
    }
}