import java.sql.*;
import java.time.LocalDateTime;

/**
 * Requisito 3: Registar atividade de colaboração (Sessões RoomColab, Participações, Textos Chat/Blog).
 */
public class AtividadeService {

    public void registarSessaoColab(int idRoomColab, LocalDateTime inicio, LocalDateTime fim) throws SQLException {
        String sql = "INSERT INTO SESSAO_COLAB (Id, DataHoraInicio, DataHoraFim) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idRoomColab);
            ps.setTimestamp(2, Timestamp.valueOf(inicio));
            if (fim != null) ps.setTimestamp(3, Timestamp.valueOf(fim));
            else ps.setNull(3, Types.TIMESTAMP);
            ps.executeUpdate();
        }
    }

    public void registarParticipacao(int nifParticipante, int idRoomColab, LocalDateTime inicioSessao,
                                     LocalDateTime entrada, LocalDateTime saida) throws SQLException {
        String sql = "INSERT INTO PARTICIPA (Nif, Id, DataHoraInicio, DataHoraEntrada, DataHoraSaida) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, nifParticipante);
            ps.setInt(2, idRoomColab);
            ps.setTimestamp(3, Timestamp.valueOf(inicioSessao));
            ps.setTimestamp(4, Timestamp.valueOf(entrada));
            if (saida != null) ps.setTimestamp(5, Timestamp.valueOf(saida));
            else ps.setNull(5, Types.TIMESTAMP);
            ps.executeUpdate();
        }
    }

    public void publicarTextoChat(int idTextChat, LocalDateTime dataHoraPub, String texto, int nifAutor) throws SQLException {
        String sql = "INSERT INTO TEXTO_DO_CHAT (Id, DataHoraPublicacao, Texto, Nif_Autor) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idTextChat);
            ps.setTimestamp(2, Timestamp.valueOf(dataHoraPub));
            ps.setString(3, texto);
            ps.setInt(4, nifAutor);
            ps.executeUpdate();
        }
    }

    public void publicarTextoBlog(int idTextBlog, LocalDateTime dataHoraPub, String texto, int nifAutor) throws SQLException {
        String sql = "INSERT INTO TEXTO_DO_BLOG (Id, DataHoraPublicacao, Texto, Nif_Autor) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idTextBlog);
            ps.setTimestamp(2, Timestamp.valueOf(dataHoraPub));
            ps.setString(3, texto);
            ps.setInt(4, nifAutor);
            ps.executeUpdate();
        }
    }
}
