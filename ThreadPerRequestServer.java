import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * VERSAO 2 -- Multi-threaded com uma thread NOVA por requisicao.
 *
 * A thread principal so aceita conexoes; para cada conexao aceita, cria e
 * inicia uma thread dedicada que trata a requisicao. Varios I/Os ficam
 * bloqueados em paralelo, entao a vazao cresce muito em relacao a versao serial.
 *
 * Custo: criar/destruir uma thread por requisicao tem overhead, e sob carga
 * alta o numero de threads e ILIMITADO -- pode esgotar memoria/CPU e degradar
 * ou derrubar o servidor. E o problema que o pool (versao 3) resolve.
 */
public class ThreadPerRequestServer {

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 9002;
        String dataFile = args.length > 1 ? args[1] : "data.txt";
        FileDataStore store = new FileDataStore(dataFile);

        try (ServerSocket server = new ServerSocket(port)) {
            System.out.println("ThreadPerRequestServer ouvindo na porta " + port);
            while (true) {
                Socket socket = server.accept();
                // Uma thread nova por requisicao.
                new Thread(() -> ServiceHandler.handle(socket, store)).start();
            }
        }
    }
}
