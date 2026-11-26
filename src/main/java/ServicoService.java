import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;

/**
 * Requisito 2: Criar serviços (RoomColab, TextChat, BlogColab), gerir convites/adesões/abandonos e eliminação.
 */
public class ServicoService {

    public int criarServico(String designacao, LocalDate dataCriacao, BigDecimal valorCusto,
                            String tipoCusto, int nifCriador, String subtipoServico) throws SQLException {
        String sqlServico = "INSERT INTO SERVICO (Designacao, DataCriacao, ValorCusto, TipoCusto, Nif_Criador) " +
                            "VALUES (?, ?, ?, ?, ?) RETURNING Id";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Validar regra: BlogColab (TEXT_BLOG) apenas pode ser criado por Pessoa Individual
                if ("BLOGCOLAB".equalsIgnoreCase(subtipoServico)) {
                    String chkPI = "SELECT 1 FROM PESSOA_INDIVIDUAL WHERE Nif = ?";
                    try (PreparedStatement psChk = conn.prepareStatement(chkPI)) {
                        psChk.setInt(1, nifCriador);
                        try (ResultSet rs = psChk.executeQuery()) {
                            if (!rs.next()) {
                                throw new SQLException("Apenas pessoas singulares podem criar um serviço BlogColab.");
                            }
                        }
                    }
                }

                int novoId;
                try (PreparedStatement psServ = conn.prepareStatement(sqlServico)) {
                    psServ.setString(1, designacao);
                    psServ.setDate(2, Date.valueOf(dataCriacao));
                    psServ.setBigDecimal(3, valorCusto);
                    psServ.setString(4, tipoCusto);
                    psServ.setInt(5, nifCriador);
                    try (ResultSet rs = psServ.executeQuery()) {
                        rs.next();
                        novoId = rs.getInt(1);
                    }
                }

                if ("ROOMCOLAB".equalsIgnoreCase(subtipoServico)) {
                    executarInsertId(conn, "INSERT INTO ROOM_TEXT (Id) VALUES (?)", novoId);
                    executarInsertId(conn, "INSERT INTO ROOM_COLAB (Id) VALUES (?)", novoId);
                } else if ("TEXTCHAT".equalsIgnoreCase(subtipoServico)) {
                    executarInsertId(conn, "INSERT INTO ROOM_TEXT (Id) VALUES (?)", novoId);
                    executarInsertId(conn, "INSERT INTO TEXT_CHAT (Id) VALUES (?)", novoId);
                } else if ("BLOGCOLAB".equalsIgnoreCase(subtipoServico)) {
                    String sqlBlog = "INSERT INTO TEXT_BLOG (Id, Nif_Criador_Indiv) VALUES (?, ?)";
                    try (PreparedStatement psBlog = conn.prepareStatement(sqlBlog)) {
                        psBlog.setInt(1, novoId);
                        psBlog.setInt(2, nifCriador);
                        psBlog.executeUpdate();
                    }
                } else {
                    throw new IllegalArgumentException("Subtipo de serviço inválido: " + subtipoServico);
                }

                conn.commit();
                return novoId;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private void executarInsertId(Connection conn, String sql, int id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public void enviarConvite(int nifConvidado, int idServico, LocalDate dataConvite) throws SQLException {
        String sql = "INSERT INTO CONVITE (Nif, Id, DataConvite) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, nifConvidado);
            ps.setInt(2, idServico);
            ps.setDate(3, Date.valueOf(dataConvite));
            ps.executeUpdate();
        }
    }

    public void registarAdesao(int nifConvidado, int idServico, LocalDate dataAdesao) throws SQLException {
        String sql = "UPDATE CONVITE SET DataAdesao = ? WHERE Nif = ? AND Id = ? AND DataAdesao IS NULL";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(dataAdesao));
            ps.setInt(2, nifConvidado);
            ps.setInt(3, idServico);
            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new SQLException("Convite inexistente ou adesão já registada.");
            }
        }
    }

    public void registarAbandono(int nifMembro, int idServico, LocalDate dataAbandono) throws SQLException {
        String sql = "UPDATE CONVITE SET DataAbandono = ? WHERE Nif = ? AND Id = ? AND DataAdesao IS NOT NULL AND DataAbandono IS NULL";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(dataAbandono));
            ps.setInt(2, nifMembro);
            ps.setInt(3, idServico);
            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new SQLException("Membro não ativo ou abandono já registado.");
            }
        }
    }

    public void eliminarServico(int idServico, int nifCriador, LocalDate dataEliminacao) throws SQLException {
        String sql = "UPDATE SERVICO SET DataEliminacao = ? WHERE Id = ? AND Nif_Criador = ? AND DataEliminacao IS NULL";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(dataEliminacao));
            ps.setInt(2, idServico);
            ps.setInt(3, nifCriador);
            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new SQLException("Serviço não encontrado, já eliminado, ou NIF não corresponde ao criador.");
            }
        }
    }
}
