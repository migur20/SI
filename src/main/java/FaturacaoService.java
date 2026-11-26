import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;

/**
 * Requisito 4: Processar a faturação mensal de um cliente e registar o resultado do pagamento automático.
 */
public class FaturacaoService {

    public int processarFaturacaoMensal(int nifCliente, int ano, int mes, boolean pagamentoComSucesso) throws SQLException {
        LocalDate inicioMes = LocalDate.of(ano, mes, 1);
        LocalDate fimMes = inicioMes.withDayOfMonth(inicioMes.lengthOfMonth());

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // 1. Verificar se o cliente é Empregado (isenção de faturação)
                boolean isEmpregado = false;
                try (PreparedStatement psEmp = conn.prepareStatement("SELECT 1 FROM EMPREGADO WHERE Nif = ?")) {
                    psEmp.setInt(1, nifCliente);
                    try (ResultSet rs = psEmp.executeQuery()) {
                        isEmpregado = rs.next();
                    }
                }

                // 2. Apurar custo total dos serviços criados pelo cliente ativos nesse mês
                BigDecimal custoTotal = BigDecimal.ZERO;
                if (!isEmpregado) {
                    String sqlCusto = "SELECT COALESCE(SUM(ValorCusto), 0.00) FROM SERVICO " +
                                      "WHERE Nif_Criador = ? AND TipoCusto = 'Premium' " +
                                      "AND DataCriacao <= ? AND (DataEliminacao IS NULL OR DataEliminacao >= ?)";
                    try (PreparedStatement psCusto = conn.prepareStatement(sqlCusto)) {
                        psCusto.setInt(1, nifCliente);
                        psCusto.setDate(2, Date.valueOf(fimMes));
                        psCusto.setDate(3, Date.valueOf(inicioMes));
                        try (ResultSet rs = psCusto.executeQuery()) {
                            if (rs.next()) {
                                custoTotal = rs.getBigDecimal(1);
                            }
                        }
                    }
                }

                // 3. Obter método de pagamento por omissão (caso exista custo > 0)
                Integer idMetodoOmissao = null;
                String sqlMetodo = "SELECT IdMetodo FROM METODO_PAGAMENTO WHERE Nif = ? ORDER BY PorOmissao DESC, IdMetodo ASC LIMIT 1";
                try (PreparedStatement psMet = conn.prepareStatement(sqlMetodo)) {
                    psMet.setInt(1, nifCliente);
                    try (ResultSet rs = psMet.executeQuery()) {
                        if (rs.next()) {
                            idMetodoOmissao = rs.getInt(1);
                        }
                    }
                }

                // 4. Determinar estado da fatura
                String estadoPagamento;
                if (isEmpregado || custoTotal.compareTo(BigDecimal.ZERO) == 0) {
                    estadoPagamento = "ISENTO";
                } else if (idMetodoOmissao != null && pagamentoComSucesso) {
                    estadoPagamento = "PAGO";
                } else {
                    estadoPagamento = "FALHADO";
                }

                // 5. Emitir fatura
                String sqlFatura = "INSERT INTO FATURA (DataHoraEmissao, CustoMensal, Nif_Cliente, IdMetodo_Paga, EstadoPagamento) " +
                                   "VALUES (CURRENT_TIMESTAMP, ?, ?, ?, ?) RETURNING IdFatura";
                int idFatura;
                try (PreparedStatement psFat = conn.prepareStatement(sqlFatura)) {
                    psFat.setBigDecimal(1, custoTotal);
                    psFat.setInt(2, nifCliente);
                    if (idMetodoOmissao != null) psFat.setInt(3, idMetodoOmissao);
                    else psFat.setNull(3, Types.INTEGER);
                    psFat.setString(4, estadoPagamento);
                    try (ResultSet rs = psFat.executeQuery()) {
                        rs.next();
                        idFatura = rs.getInt(1);
                    }
                }

                conn.commit();
                return idFatura;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }
}
