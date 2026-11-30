import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class Cliente {
    private static final String HOST = "127.0.0.1";
    private static final int PORTA = 5000;
    private static final String TOKEN_VALIDO = "TOKEN_INSTITUICAO_2026";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("==================================================");
        System.out.println("   TERMINAL DE CONSULTA INSTITUCIONAL (CLIENTE)   ");
        System.out.println("==================================================");

        while (true) {
            System.out.println("\nSelecione uma opção:");
            System.out.println("1 - Horário de Funcionamento");
            System.out.println("2 - Serviços Disponíveis");
            System.out.println("3 - Canais de Contato Oficiais");
            System.out.println("4 - Procedimentos Internos");
            System.out.println("5 - [Teste de Segurança] Simular acesso com Token inválido");
            System.out.println("0 - Encerrar");
            System.out.print("Opção: ");

            String opcao = scanner.nextLine().trim();
            if ("0".equals(opcao)) {
                System.out.println("Terminal encerrado.");
                break;
            }

            if ("5".equals(opcao)) {
                enviarConsulta("TOKEN_INVALIDO_999", "1");
            } else {
                enviarConsulta(TOKEN_VALIDO, opcao);
            }
        }
        scanner.close();
    }

    private static void enviarConsulta(String token, String opcao) {
        try (Socket socket = new Socket(HOST, PORTA);
             PrintWriter saida = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
             BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {

            String mensagemCifrada = SegurancaUtil.criptografar(token + "|" + opcao);
            saida.println(mensagemCifrada);

            String respostaDecifrada = SegurancaUtil.descriptografar(entrada.readLine());
            System.out.println("\n--------------------------------------------------");
            System.out.println(respostaDecifrada);
            System.out.println("--------------------------------------------------");

        } catch (ConnectException e) {
            System.err.println("\n[ERRO] Servidor indisponível na porta " + PORTA + ".");
        } catch (Exception e) {
            System.err.println("\n[ERRO] Falha na comunicação: " + e.getMessage());
        }
    }
}