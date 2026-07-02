import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * VERSAO 3 -- Multi-threaded com POOL de threads fixo.
 * (padrao do Slide 35 - Slides 05.2: Executors.newFixedThreadPool)
 *
 * Um numero FIXO de threads (POOL_SIZE) e criado uma unica vez. A thread
 * principal aceita as conexoes e SUBMETE o tratamento ao pool; as tarefas
 * ficam numa fila e sao atendidas pelas threads do pool conforme ficam livres.
 *
 * Vantagens sobre a versao 2:
 *  - Reutiliza threads (sem overhead de criar/destruir por requisicao).
 *  - LIMITA o numero de threads -> uso de recursos previsivel e estavel,
 *    protegendo o servidor contra sobrecarga (backpressure via fila).
 * O preco e que a concorrencia fica limitada a POOL_SIZE requisicoes simultaneas.
 */
public class ThreadPoolServer {

    // Tamanho do pool (numero maximo de requisicoes tratadas em paralelo).
    public static final int POOL_SIZE = 50;

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 9003;
        String dataFile = args.length > 1 ? args[1] : "data.txt";
        int poolSize = args.length > 2 ? Integer.parseInt(args[2]) : POOL_SIZE;
        FileDataStore store = new FileDataStore(dataFile);

        ExecutorService pool = Executors.newFixedThreadPool(poolSize);
        try (ServerSocket server = new ServerSocket(port)) {
            System.out.println("ThreadPoolServer ouvindo na porta " + port
                    + " (pool = " + poolSize + " threads)");
            while (true) {
                Socket socket = server.accept();
                // Submete a tarefa ao pool em vez de criar uma thread nova.
                pool.submit(() -> ServiceHandler.handle(socket, store));
            }
        }
    }
}
