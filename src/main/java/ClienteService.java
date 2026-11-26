import java.sql.*;
import java.time.LocalDate;
import java.util.List;

/**
 * Requisito 1: Registar um cliente (singular ou coletivo), contactos (até 5) e métodos de pagamento.
 * Utiliza transações explícitas e PreparedStatement (JDBC puro).
 */
public class ClienteService {

    public static class ContactoDTO {
        public final String nome;
        public final String textChat;
        public ContactoDTO(String nome, String textChat) {
            this.nome = nome;
            this.textChat = textChat;
        }
    }

    public static class MetodoPagamentoDTO {
        public final int idMetodo;
        public final boolean porOmissao;
        public final String tipo; // "MBWAY" ou "CARTAO"
        public final Integer numTelemovel; // para MBWAY
        public final String numeroCartao;
        public final String nomeNoCartao;
        public final LocalDate dataValidade;
        public final Integer cvv;

        public MetodoPagamentoDTO(int idMetodo, boolean porOmissao, int numTelemovel) {
            this.idMetodo = idMetodo;
            this.porOmissao = porOmissao;
            this.tipo = "MBWAY";
            this.numTelemovel = numTelemovel;
            this.numeroCartao = null;
            this.nomeNoCartao = null;
            this.dataValidade = null;
            this.cvv = null;
        }

        public MetodoPagamentoDTO(int idMetodo, boolean porOmissao, String numeroCartao,
                                  String nomeNoCartao, LocalDate dataValidade, int cvv) {
            this.idMetodo = idMetodo;
            this.porOmissao = porOmissao;
            this.tipo = "CARTAO";
            this.numTelemovel = null;
            this.numeroCartao = numeroCartao;
            this.nomeNoCartao = nomeNoCartao;
            this.dataValidade = dataValidade;
            this.cvv = cvv;
        }
    }

    public void registarPessoaIndividual(int nif, String rua, Integer andar, int numero, String letra,
                                         String codigoPostal, String cidade, String pais,
                                         String nomeProprio, String apelido, LocalDate dataNasc,
                                         int numTelemovel, String email,
                                         List<MetodoPagamentoDTO> metodos) throws SQLException {
        String sqlCliente = "INSERT INTO CLIENTE (Nif, Rua, Andar, Numero, Letra, CodigoPostal, Cidade, Pais) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        String sqlPI = "INSERT INTO PESSOA_INDIVIDUAL (Nif, NomeProprio, Apelido, DataNascimento, NumTelemovel, Email) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement psCli = conn.prepareStatement(sqlCliente)) {
                    psCli.setInt(1, nif);
                    psCli.setString(2, rua);
                    if (andar != null) psCli.setInt(3, andar); else psCli.setNull(3, Types.INTEGER);
                    psCli.setInt(4, numero);
                    psCli.setString(5, letra);
                    psCli.setString(6, codigoPostal);
                    psCli.setString(7, cidade);
                    psCli.setString(8, pais);
                    psCli.executeUpdate();
                }

                try (PreparedStatement psPI = conn.prepareStatement(sqlPI)) {
                    psPI.setInt(1, nif);
                    psPI.setString(2, nomeProprio);
                    psPI.setString(3, apelido);
                    psPI.setDate(4, Date.valueOf(dataNasc));
                    psPI.setInt(5, numTelemovel);
                    psPI.setString(6, email);
                    psPI.executeUpdate();
                }

                inserirMetodosPagamento(conn, nif, metodos);
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void registarPessoaColetiva(int nif, String rua, Integer andar, int numero, String letra,
                                       String codigoPostal, String cidade, String pais,
                                       String designacao, List<ContactoDTO> contactos,
                                       List<MetodoPagamentoDTO> metodos) throws SQLException {
        if (contactos != null && contactos.size() > 5) {
            throw new IllegalArgumentException("Uma Pessoa Coletiva pode ter no máximo 5 pessoas de contacto.");
        }

        String sqlCliente = "INSERT INTO CLIENTE (Nif, Rua, Andar, Numero, Letra, CodigoPostal, Cidade, Pais) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        String sqlPC = "INSERT INTO PESSOA_COLETIVA (Nif, Designacao) VALUES (?, ?)";
        String sqlContacto = "INSERT INTO PESSOA_CONTACTO (Nif, Nome, TextChat) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement psCli = conn.prepareStatement(sqlCliente)) {
                    psCli.setInt(1, nif);
                    psCli.setString(2, rua);
                    if (andar != null) psCli.setInt(3, andar); else psCli.setNull(3, Types.INTEGER);
                    psCli.setInt(4, numero);
                    psCli.setString(5, letra);
                    psCli.setString(6, codigoPostal);
                    psCli.setString(7, cidade);
                    psCli.setString(8, pais);
                    psCli.executeUpdate();
                }

                try (PreparedStatement psPC = conn.prepareStatement(sqlPC)) {
                    psPC.setInt(1, nif);
                    psPC.setString(2, designacao);
                    psPC.executeUpdate();
                }

                if (contactos != null) {
                    try (PreparedStatement psCont = conn.prepareStatement(sqlContacto)) {
                        for (ContactoDTO c : contactos) {
                            psCont.setInt(1, nif);
                            psCont.setString(2, c.nome);
                            psCont.setString(3, c.textChat);
                            psCont.executeUpdate();
                        }
                    }
                }

                inserirMetodosPagamento(conn, nif, metodos);
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private void inserirMetodosPagamento(Connection conn, int nif, List<MetodoPagamentoDTO> metodos) throws SQLException {
        if (metodos == null || metodos.isEmpty()) return;

        long omissaoCount = metodos.stream().filter(m -> m.porOmissao).count();
        if (omissaoCount > 1) {
            throw new IllegalArgumentException("Apenas um método de pagamento pode ser definido por omissão.");
        }

        String sqlMP = "INSERT INTO METODO_PAGAMENTO (Nif, IdMetodo, PorOmissao) VALUES (?, ?, ?)";
        String sqlMB = "INSERT INTO MBWAY (Nif, IdMetodo, NumTelemovel) VALUES (?, ?, ?)";
        String sqlCC = "INSERT INTO CARTAO_CREDITO (Nif, IdMetodo, Numero, NomeNoCartao, DataValidade, Cvv) VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement psMP = conn.prepareStatement(sqlMP);
             PreparedStatement psMB = conn.prepareStatement(sqlMB);
             PreparedStatement psCC = conn.prepareStatement(sqlCC)) {

            for (MetodoPagamentoDTO m : metodos) {
                psMP.setInt(1, nif);
                psMP.setInt(2, m.idMetodo);
                psMP.setBoolean(3, m.porOmissao);
                psMP.executeUpdate();

                if ("MBWAY".equalsIgnoreCase(m.tipo)) {
                    psMB.setInt(1, nif);
                    psMB.setInt(2, m.idMetodo);
                    psMB.setInt(3, m.numTelemovel);
                    psMB.executeUpdate();
                } else if ("CARTAO".equalsIgnoreCase(m.tipo)) {
                    psCC.setInt(1, nif);
                    psCC.setInt(2, m.idMetodo);
                    psCC.setString(3, m.numeroCartao);
                    psCC.setString(4, m.nomeNoCartao);
                    psCC.setDate(5, Date.valueOf(m.dataValidade));
                    psCC.setInt(6, m.cvv);
                    psCC.executeUpdate();
                } else {
                    throw new IllegalArgumentException("Tipo de método de pagamento inválido: " + m.tipo);
                }
            }
        }
    }
}
