import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.nio.file.attribute.FileTime;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Servidor {
    private static final int PORTA = 5000;
    private static final int TIMEOUT_MS = 10_000;
    private static final String TOKEN_VALIDO = "TOKEN_INSTITUICAO_2026";
    private static final Path ARQUIVO_DADOS = Paths.get("dados.txt");
    private static final Path ARQUIVO_LOG = Paths.get("auditoria.log");
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final Map<String, String> dadosPublicos = new ConcurrentHashMap<>();
    private static FileTime ultimaModificacaoDados = FileTime.fromMillis(0);

    public static void main(String[] args) {
        carregarDadosSeNecessario();
        Runtime.getRuntime().addShutdownHook(new Thread(() ->
                System.out.println("\n[SISTEMA] Servidor encerrado com segurança.")));

        System.out.println("=== SERVIDOR MULTITHREAD DE CONSULTA ATIVO (PORTA " + PORTA + ") ===");

        try (ServerSocket serverSocket = new ServerSocket(PORTA)) {
            while (!serverSocket.isClosed()) {
                Socket clientSocket = serverSocket.accept();
                new Thread(() -> atenderCliente(clientSocket)).start();
            }
        } catch (IOException e) {
            System.err.println("[ERRO FATAL] Falha ao iniciar servidor na porta " + PORTA + ": " + e.getMessage());
        }
    }

    private static void atenderCliente(Socket clientSocket) {
        String ipCliente = clientSocket.getInetAddress().getHostAddress();
        try (Socket socket = clientSocket) {
            socket.setSoTimeout(TIMEOUT_MS);

            try (BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                 PrintWriter saida = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)) {

                String pacoteRecebido = entrada.readLine();
                if (pacoteRecebido == null || pacoteRecebido.isBlank()) {
                    return;
                }

                System.out.println("\n[REDE - " + ipCliente + "] Pacote cifrado (AES-CBC): " + pacoteRecebido);

                String requisicao = SegurancaUtil.descriptografar(pacoteRecebido);
                System.out.println("[SEGURANÇA] Conteúdo decifrado: " + requisicao);

                String resposta = processarConsulta(requisicao, ipCliente);
                saida.println(SegurancaUtil.criptografar(resposta));
            }
        } catch (Exception e) {
            registrarAuditoria(ipCliente, "ERRO_SEGURANCA", e.getMessage());
            System.err.println("[ALERTA - " + ipCliente + "] Requisição rejeitada: " + e.getMessage());
        }
    }

    private static synchronized void carregarDadosSeNecessario() {
        try {
            if (!Files.exists(ARQUIVO_DADOS)) {
                String conteudoInicial = String.join(System.lineSeparator(),
                        "1=HORÁRIO DE FUNCIONAMENTO: Segunda a Sexta, das 08h00 às 18h00. Sábados, das 08h00 às 12h00.",
                        "2=SERVIÇOS DISPONÍVEIS: Atendimento ao público, conferência de pedidos, encomendas e suporte administrativo.",
                        "3=CANAIS OFICIAIS: Telefone/WhatsApp: (62) 3200-0000 | E-mail: atendimento@instituicao.com.br",
                        "4=PROCEDIMENTOS INTERNOS: Solicitações feitas até 14h são processadas no mesmo dia."
                );
                Files.writeString(ARQUIVO_DADOS, conteudoInicial, StandardCharsets.UTF_8);
            }

            FileTime modificacaoAtual = Files.getLastModifiedTime(ARQUIVO_DADOS);
            if (!modificacaoAtual.equals(ultimaModificacaoDados)) {
                dadosPublicos.clear();
                for (String linha : Files.readAllLines(ARQUIVO_DADOS, StandardCharsets.UTF_8)) {
                    if (linha.isBlank() || linha.startsWith("#")) {
                        continue;
                    }
                    String[] kv = linha.split("=", 2);
                    if (kv.length == 2) {
                        dadosPublicos.put(kv[0].trim(), kv[1].trim());
                    }
                }
                ultimaModificacaoDados = modificacaoAtual;
                System.out.println("[SISTEMA] Base sincronizada (" + dadosPublicos.size() + " registros) em " + ARQUIVO_DADOS.toAbsolutePath());
            }
        } catch (IOException e) {
            System.err.println("[ERRO] Falha ao ler " + ARQUIVO_DADOS + ": " + e.getMessage());
        }
    }

    private static String processarConsulta(String requisicao, String ipCliente) {
        String[] partes = requisicao.split("\\|", 2);
        if (partes.length != 2 || !TOKEN_VALIDO.equals(partes[0])) {
            registrarAuditoria(ipCliente, "ACESSO_NEGADO", "Token inválido");
            return "ACESSO NEGADO: Token de autenticação inválido ou não autorizado.";
        }

        carregarDadosSeNecessario();
        String opcao = partes[1].trim();
        registrarAuditoria(ipCliente, "CONSULTA_AUTORIZADA", "Opção solicitada: " + opcao);
        return dadosPublicos.getOrDefault(opcao, "Opção inválida. Escolha uma opção de 1 a 4.");
    }

    private static synchronized void registrarAuditoria(String ip, String status, String detalhe) {
        String timestamp = LocalDateTime.now().format(FORMATO_DATA);
        String detalheSeguro = (detalhe == null ? "Sem detalhes" : detalhe).replaceAll("[\\r\\n]", " ");
        String linhaLog = String.format("[%s] IP=%s | STATUS=%s | %s%n", timestamp, ip, status, detalheSeguro);
        try {
            Files.writeString(ARQUIVO_LOG, linhaLog, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ignored) {
        }
    }
}