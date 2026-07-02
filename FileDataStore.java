import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

/**
 * Acesso aos dados em arquivo. E o componente I/O-intensive do servico:
 * a cada requisicao o arquivo e ABERTO e LIDO ate a linha pedida.
 *
 * Alem da leitura real, aplicamos uma pequena latencia (IO_LATENCY_MS) que
 * simula um armazenamento lento (disco mecanico / storage de rede). Isso torna
 * o custo de I/O por requisicao mensuravel e estavel, evidenciando a diferenca
 * de vazao entre os tres modelos de threading -- que e justamente o objetivo
 * do exercicio (I/O bloqueante e o gargalo que a concorrencia ajuda a mascarar).
 */
public class FileDataStore {

    // Latencia de I/O simulada por requisicao (ms).
    public static final long IO_LATENCY_MS = 25;

    private final String path;

    public FileDataStore(String path) {
        this.path = path;
    }

    /** Le a linha 'lineNumber' (1-based) do arquivo e a retorna. */
    public String readLine(int lineNumber) throws IOException {
        String found = null;
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line;
            int i = 0;
            while ((line = br.readLine()) != null) {
                i++;
                if (i == lineNumber) {
                    found = line;
                    break;
                }
            }
        }
        // Simula o bloqueio de um I/O de armazenamento lento.
        try {
            Thread.sleep(IO_LATENCY_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return (found != null) ? found : "ERROR: linha " + lineNumber + " nao encontrada";
    }
}
