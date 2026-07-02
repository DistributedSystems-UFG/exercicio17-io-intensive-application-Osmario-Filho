import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Cliente de benchmark: mede a vazao (requisicoes por segundo) de um servidor.
 *
 * Uso: java BenchmarkClient <host> <port> <duracaoSeg> <concorrencia>
 *
 * Dispara 'concorrencia' threads clientes que, em loop, abrem uma conexao,
 * enviam "GET <linha aleatoria>", leem a resposta e contam a requisicao ate
 * o tempo acabar. Ao final imprime total de requisicoes e req/s.
 */
public class BenchmarkClient {

    static final int TOTAL_LINES = 1000;

    public static void main(String[] args) throws InterruptedException {
        String host = args.length > 0 ? args[0] : "localhost";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 9001;
        int durationSec = args.length > 2 ? Integer.parseInt(args[2]) : 5;
        int concurrency = args.length > 3 ? Integer.parseInt(args[3]) : 100;

        final long deadline = System.currentTimeMillis() + durationSec * 1000L;
        final AtomicLong ok = new AtomicLong();
        final AtomicLong errors = new AtomicLong();

        Thread[] clients = new Thread[concurrency];
        for (int c = 0; c < concurrency; c++) {
            clients[c] = new Thread(() -> {
                while (System.currentTimeMillis() < deadline) {
                    int line = ThreadLocalRandom.current().nextInt(1, TOTAL_LINES + 1);
                    try (Socket s = new Socket(host, port);
                         PrintWriter out = new PrintWriter(s.getOutputStream(), true);
                         BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()))) {
                        out.println("GET " + line);
                        String resp = in.readLine();
                        if (resp != null && !resp.startsWith("ERROR")) ok.incrementAndGet();
                        else errors.incrementAndGet();
                    } catch (Exception e) {
                        errors.incrementAndGet();
                    }
                }
            });
        }

        long start = System.currentTimeMillis();
        for (Thread t : clients) t.start();
        for (Thread t : clients) t.join();
        double elapsed = (System.currentTimeMillis() - start) / 1000.0;

        long total = ok.get();
        System.out.printf("porta=%d  concorrencia=%d  duracao=%.1fs%n", port, concurrency, elapsed);
        System.out.printf("  requisicoes OK = %d | erros = %d%n", total, errors.get());
        System.out.printf("  VAZAO = %.1f req/s%n", total / elapsed);
    }
}
