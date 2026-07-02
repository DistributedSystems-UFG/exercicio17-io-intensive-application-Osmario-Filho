import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

/**
 * Logica de tratamento de UMA requisicao, compartilhada pelos tres servidores.
 *
 * Interface do servico (protocolo texto sobre TCP, uma requisicao por conexao):
 *   Requisicao:  "GET <n>\n"   -> pede a linha n do arquivo
 *   Resposta:    "<conteudo da linha>\n"
 *
 * Essa e a operacao que permite ao cliente LER dados do arquivo no servidor.
 */
public class ServiceHandler {

    public static void handle(Socket socket, FileDataStore store) {
        try (Socket s = socket;
             BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
             PrintWriter out = new PrintWriter(s.getOutputStream(), true)) {

            String request = in.readLine();
            int lineNumber = parseLineNumber(request);
            String data = store.readLine(lineNumber);   // acesso I/O ao arquivo
            out.println(data);

        } catch (IOException e) {
            // Conexao encerrada/erro de I/O: ignora esta requisicao.
        }
    }

    private static int parseLineNumber(String request) {
        if (request != null && request.startsWith("GET ")) {
            try {
                return Integer.parseInt(request.substring(4).trim());
            } catch (NumberFormatException ignored) {
            }
        }
        return 1; // requisicao malformada -> linha 1 por padrao
    }
}
