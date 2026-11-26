import java.sql.*;
import java.time.LocalDateTime;

/**
 * Requisito 5: Registar e acompanhar pedidos de ajuda (questão, resposta, validação de chefia).
 */
public class SuporteService {

    public void registarPedidoAjuda(int nifCliente, LocalDateTime dataHoraQuestao, String textoQuestao) throws SQLException {
        String sql = "INSERT INTO MENSAGEM_AJUDA (Nif, DataHoraQuestao, TextoQuestao) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, nifCliente);
            ps.setTimestamp(2, Timestamp.valueOf(dataHoraQuestao));
            ps.setString(3, textoQuestao);
            ps.executeUpdate();
        }
    }

    public void responderPedidoAjuda(int nifCliente, LocalDateTime dataHoraQuestao,
                                     LocalDateTime dataHoraResposta, String mensagemResposta,
                                     int nifEmpregadoResp, Integer nifEmpregadoVal) throws SQLException {
        String sql = "UPDATE MENSAGEM_AJUDA " +
                     "SET DataHoraResposta = ?, MensagemResposta = ?, Nif_Empregado_Resp = ?, Nif_Empregado_Val = ? " +
                     "WHERE Nif = ? AND DataHoraQuestao = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(dataHoraResposta));
            ps.setString(2, mensagemResposta);
            ps.setInt(3, nifEmpregadoResp);
            if (nifEmpregadoVal != null) ps.setInt(4, nifEmpregadoVal);
            else ps.setNull(4, Types.INTEGER);
            ps.setInt(5, nifCliente);
            ps.setTimestamp(6, Timestamp.valueOf(dataHoraQuestao));

            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new SQLException("Pedido de ajuda não encontrado para o cliente e data/hora indicados.");
            }
        }
    }
}
