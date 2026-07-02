import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * VERSAO 1 -- Single-threaded.
 *
 * Uma unica thread aceita e trata as conexoes, UMA DE CADA VEZ. Enquanto uma
 * requisicao esta bloqueada no I/O do arquivo, todas as outras conexoes ficam
 * na fila esperando. A vazao maxima e ~ 1 / (tempo de I/O por requisicao),
 * independentemente de quantos clientes tentem se conectar em paralelo.
 */
public class SingleThreadedServer {

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 9001;
        String dataFile = args.length > 1 ? args[1] : "data.txt";
        FileDataStore store = new FileDataStore(dataFile);

        try (ServerSocket server = new ServerSocket(port)) {
            System.out.println("SingleThreadedServer ouvindo na porta " + port);
            while (true) {
                Socket socket = server.accept();
                // Trata na PROPRIA thread principal -> serializa tudo.
                ServiceHandler.handle(socket, store);
            }
        }
    }
}
