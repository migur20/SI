import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Aplicação Cliente Console - HolColApp (ISysHolCol)
 * Trabalho Prático 2 - Sistemas de Informação (LEIRT - ISEL)
 * Implementação 100% JDBC puro (sem Embedded SQL).
 */
public class HolColApp {

    private static final Scanner scanner = new Scanner(System.in);
    private static final ClienteService clienteService = new ClienteService();
    private static final ServicoService servicoService = new ServicoService();
    private static final AtividadeService atividadeService = new AtividadeService();
    private static final FaturacaoService faturacaoService = new FaturacaoService();
    private static final SuporteService suporteService = new SuporteService();
    private static final ConsultasService consultasService = new ConsultasService();

    public static void main(String[] args) {
        System.out.println("====================================================");
        System.out.println("   HolColApp - Sistema de Informação ISysHolCol     ");
        System.out.println("====================================================");

        boolean sair = false;
        while (!sair) {
            System.out.println(" Escolha uma opção:");
            System.out.println("1. Registar Cliente e Métodos de Pagamento");
            System.out.println("2. Criar Serviço e Gerir Membros / Eliminação");
            System.out.println("3. Registar Atividade de Colaboração (Sessões / Textos)");
            System.out.println("4. Processar Faturação Mensal de um Cliente");
            System.out.println("5. Registar e Acompanhar Pedido de Ajuda");
            System.out.println("6. Executar Interrogações SQL (Relatório)");
            System.out.println("0. Sair");
            System.out.print("Opção: ");

            String opcao = scanner.nextLine().trim();
            try {
                switch (opcao) {
                    case "1" -> menuRegistarCliente();
                    case "2" -> menuGerirServico();
                    case "3" -> menuAtividadeColaboracao();
                    case "4" -> menuFaturacao();
                    case "5" -> menuPedidoAjuda();
                    case "6" -> consultasService.executarTodasConsultas();
                    case "0" -> sair = true;
                    default -> System.out.println("Opção inválida.");
                }
            } catch (Exception e) {
                System.err.println("[ERRO] " + e.getMessage());
            }
        }
        System.out.println("Aplicação terminada.");
    }

    private static void menuRegistarCliente() throws SQLException {
        System.out.print("Tipo de cliente (1-Individual, 2-Coletiva): ");
        String tipo = scanner.nextLine().trim();
        System.out.print("NIF (9 dígitos): ");
        int nif = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Rua: ");
        String rua = scanner.nextLine().trim();
        System.out.print("Andar (enter para vazio): ");
        String andarStr = scanner.nextLine().trim();
        Integer andar = andarStr.isEmpty() ? null : Integer.parseInt(andarStr);
        System.out.print("Número: ");
        int numero = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Letra: ");
        String letra = scanner.nextLine().trim();
        System.out.print("Código Postal: ");
        String cp = scanner.nextLine().trim();
        System.out.print("Cidade: ");
        String cidade = scanner.nextLine().trim();
        System.out.print("País: ");
        String pais = scanner.nextLine().trim();

        List<ClienteService.MetodoPagamentoDTO> metodos = lerMetodosPagamento();

        if ("1".equals(tipo)) {
            System.out.print("Nome Próprio: ");
            String nome = scanner.nextLine().trim();
            System.out.print("Apelido: ");
            String apelido = scanner.nextLine().trim();
            System.out.print("Data Nascimento (YYYY-MM-DD): ");
            LocalDate dn = LocalDate.parse(scanner.nextLine().trim());
            System.out.print("Telemóvel: ");
            int tel = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Email: ");
            String email = scanner.nextLine().trim();

            clienteService.registarPessoaIndividual(nif, rua, andar, numero, letra, cp, cidade, pais,
                    nome, apelido, dn, tel, email, metodos);
            System.out.println("Pessoa Individual registada com sucesso!");
        } else {
            System.out.print("Designação da Empresa: ");
            String desig = scanner.nextLine().trim();
            List<ClienteService.ContactoDTO> contactos = new ArrayList<>();
            System.out.print("Quantas pessoas de contacto deseja adicionar (0 a 5)? ");
            int qtd = Integer.parseInt(scanner.nextLine().trim());
            for (int i = 1; i <= qtd; i++) {
                System.out.print("Nome Contacto " + i + ": ");
                String cNome = scanner.nextLine().trim();
                System.out.print("TextChat Contacto " + i + ": ");
                String cChat = scanner.nextLine().trim();
                contactos.add(new ClienteService.ContactoDTO(cNome, cChat));
            }
            clienteService.registarPessoaColetiva(nif, rua, andar, numero, letra, cp, cidade, pais,
                    desig, contactos, metodos);
            System.out.println("Pessoa Coletiva registada com sucesso!");
        }
    }

    private static List<ClienteService.MetodoPagamentoDTO> lerMetodosPagamento() {
        List<ClienteService.MetodoPagamentoDTO> lista = new ArrayList<>();
        System.out.print("Quantos métodos de pagamento deseja registar? ");
        int n = Integer.parseInt(scanner.nextLine().trim());
        for (int i = 1; i <= n; i++) {
            System.out.print("Método #" + i + " - Tipo (MBWAY / CARTAO): ");
            String t = scanner.nextLine().trim();
            System.out.print("Por omissão? (true/false): ");
            boolean omissao = Boolean.parseBoolean(scanner.nextLine().trim());
            if ("MBWAY".equalsIgnoreCase(t)) {
                System.out.print("Número Telemóvel MBWAY: ");
                int tel = Integer.parseInt(scanner.nextLine().trim());
                lista.add(new ClienteService.MetodoPagamentoDTO(i, omissao, tel));
            } else {
                System.out.print("Número Cartão: ");
                String num = scanner.nextLine().trim();
                System.out.print("Nome no Cartão: ");
                String nome = scanner.nextLine().trim();
                System.out.print("Data Validade (YYYY-MM-DD): ");
                LocalDate val = LocalDate.parse(scanner.nextLine().trim());
                System.out.print("CVV: ");
                int cvv = Integer.parseInt(scanner.nextLine().trim());
                lista.add(new ClienteService.MetodoPagamentoDTO(i, omissao, num, nome, val, cvv));
            }
        }
        return lista;
    }

    private static void menuGerirServico() throws SQLException {
        System.out.println("1-Criar Serviço | 2-Convidar | 3-Aderir | 4-Abandonar | 5-Eliminar Serviço");
        String op = scanner.nextLine().trim();
        switch (op) {
            case "1" -> {
                System.out.print("Subtipo (ROOMCOLAB / TEXTCHAT / BLOGCOLAB): ");
                String sub = scanner.nextLine().trim();
                System.out.print("Designação: ");
                String desig = scanner.nextLine().trim();
                System.out.print("Tipo Custo (Free / Premium): ");
                String tc = scanner.nextLine().trim();
                System.out.print("Valor Custo (ex: 0.00 ou 5.00): ");
                BigDecimal vc = new BigDecimal(scanner.nextLine().trim());
                System.out.print("NIF do Criador: ");
                int nif = Integer.parseInt(scanner.nextLine().trim());
                int id = servicoService.criarServico(desig, LocalDate.now(), vc, tc, nif, sub);
                System.out.println("Serviço criado com Id = " + id);
            }
            case "2" -> {
                System.out.print("NIF Convidado: ");
                int nif = Integer.parseInt(scanner.nextLine().trim());
                System.out.print("ID Serviço: ");
                int id = Integer.parseInt(scanner.nextLine().trim());
                servicoService.enviarConvite(nif, id, LocalDate.now());
                System.out.println("Convite registado.");
            }
            case "3" -> {
                System.out.print("NIF Convidado: ");
                int nif = Integer.parseInt(scanner.nextLine().trim());
                System.out.print("ID Serviço: ");
                int id = Integer.parseInt(scanner.nextLine().trim());
                servicoService.registarAdesao(nif, id, LocalDate.now());
                System.out.println("Adesão registada.");
            }
            case "4" -> {
                System.out.print("NIF Membro: ");
                int nif = Integer.parseInt(scanner.nextLine().trim());
                System.out.print("ID Serviço: ");
                int id = Integer.parseInt(scanner.nextLine().trim());
                servicoService.registarAbandono(nif, id, LocalDate.now());
                System.out.println("Abandono registado.");
            }
            case "5" -> {
                System.out.print("ID Serviço: ");
                int id = Integer.parseInt(scanner.nextLine().trim());
                System.out.print("NIF Criador: ");
                int nif = Integer.parseInt(scanner.nextLine().trim());
                servicoService.eliminarServico(id, nif, LocalDate.now());
                System.out.println("Serviço eliminado.");
            }
        }
    }

    private static void menuAtividadeColaboracao() throws SQLException {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        System.out.println("1-Criar Sessão RoomColab | 2-Registar Participação | 3-Publicar no Chat | 4-Publicar no Blog");
        String op = scanner.nextLine().trim();
        switch (op) {
            case "1" -> {
                System.out.print("ID RoomColab: ");
                int id = Integer.parseInt(scanner.nextLine().trim());
                System.out.print("Início (yyyy-MM-dd HH:mm): ");
                LocalDateTime ini = LocalDateTime.parse(scanner.nextLine().trim(), fmt);
                System.out.print("Fim (yyyy-MM-dd HH:mm): ");
                LocalDateTime fim = LocalDateTime.parse(scanner.nextLine().trim(), fmt);
                atividadeService.registarSessaoColab(id, ini, fim);
                System.out.println("Sessão registada.");
            }
            case "2" -> {
                System.out.print("NIF Participante: ");
                int nif = Integer.parseInt(scanner.nextLine().trim());
                System.out.print("ID RoomColab: ");
                int id = Integer.parseInt(scanner.nextLine().trim());
                System.out.print("Início da Sessão (yyyy-MM-dd HH:mm): ");
                LocalDateTime ini = LocalDateTime.parse(scanner.nextLine().trim(), fmt);
                System.out.print("Entrada (yyyy-MM-dd HH:mm): ");
                LocalDateTime ent = LocalDateTime.parse(scanner.nextLine().trim(), fmt);
                System.out.print("Saída (yyyy-MM-dd HH:mm): ");
                LocalDateTime sai = LocalDateTime.parse(scanner.nextLine().trim(), fmt);
                atividadeService.registarParticipacao(nif, id, ini, ent, sai);
                System.out.println("Participação registada.");
            }
            case "3" -> {
                System.out.print("ID TextChat: ");
                int id = Integer.parseInt(scanner.nextLine().trim());
                System.out.print("NIF Autor: ");
                int nif = Integer.parseInt(scanner.nextLine().trim());
                System.out.print("Texto: ");
                String txt = scanner.nextLine().trim();
                atividadeService.publicarTextoChat(id, LocalDateTime.now(), txt, nif);
                System.out.println("Mensagem publicada no Chat.");
            }
            case "4" -> {
                System.out.print("ID BlogColab: ");
                int id = Integer.parseInt(scanner.nextLine().trim());
                System.out.print("NIF Autor: ");
                int nif = Integer.parseInt(scanner.nextLine().trim());
                System.out.print("Texto: ");
                String txt = scanner.nextLine().trim();
                atividadeService.publicarTextoBlog(id, LocalDateTime.now(), txt, nif);
                System.out.println("Artigo publicado no Blog.");
            }
        }
    }

    private static void menuFaturacao() throws SQLException {
        System.out.print("NIF Cliente: ");
        int nif = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Ano (ex: 2026): ");
        int ano = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Mês (1-12): ");
        int mes = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Simular pagamento automático bem-sucedido? (true/false): ");
        boolean sucesso = Boolean.parseBoolean(scanner.nextLine().trim());
        int idFatura = faturacaoService.processarFaturacaoMensal(nif, ano, mes, sucesso);
        System.out.println("Fatura emitida e processada com IdFatura = " + idFatura);
    }

    private static void menuPedidoAjuda() throws SQLException {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        System.out.println("1-Submeter Pedido de Ajuda | 2-Responder / Validar Pedido");
        String op = scanner.nextLine().trim();
        if ("1".equals(op)) {
            System.out.print("NIF Cliente: ");
            int nif = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Questão: ");
            String q = scanner.nextLine().trim();
            suporteService.registarPedidoAjuda(nif, LocalDateTime.now(), q);
            System.out.println("Pedido de ajuda submetido.");
        } else {
            System.out.print("NIF Cliente do Pedido: ");
            int nif = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Data/Hora da Questão (yyyy-MM-dd HH:mm): ");
            LocalDateTime dtQ = LocalDateTime.parse(scanner.nextLine().trim(), fmt);
            System.out.print("Resposta: ");
            String resp = scanner.nextLine().trim();
            System.out.print("NIF Empregado Responsável: ");
            int nifResp = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("NIF Empregado Validador/Chefia (enter se não aplicável): ");
            String valStr = scanner.nextLine().trim();
            Integer nifVal = valStr.isEmpty() ? null : Integer.parseInt(valStr);
            suporteService.responderPedidoAjuda(nif, dtQ, LocalDateTime.now(), resp, nifResp, nifVal);
            System.out.println("Resposta registada com sucesso.");
        }
    }
}
