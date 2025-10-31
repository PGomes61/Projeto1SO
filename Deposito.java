import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Semaphore;

// Classe que gerencia os recursos
// compartilhados entre os empacotadores e o trem
public class Deposito {

    private final int N;
    
    // Os empacotadores dão acquire(), o trem dá release(N)
    private final Semaphore espacos_disponiveis_deposito;

    // Os empacotadores dão release(), o trem dá acquire(N)
    private final Semaphore caixas_prontas;

    // Recurso compartilhado: num_caixas_atual
    private final Semaphore mutex;

    // Recurso compartilhado
    private int num_caixas_atual;
    
    // Variáveis de status para a GUI 
    private String status_trem;
    private final Map<Integer, String> status_empacotadores;

    public Deposito(int M, int N) {
        this.N = N;
        this.num_caixas_atual = 0;
        this.espacos_disponiveis_deposito = new Semaphore(M); 
        this.caixas_prontas = new Semaphore(0); 
        this.mutex = new Semaphore(1); 

        // Inicia status
        this.status_trem = "Parado em A";
        this.status_empacotadores = new ConcurrentHashMap<>();
    }

    // Método para os empacotadores
    public void adicionar_caixa(int id) throws InterruptedException {
        // Espera por um espaço disponível
        // Se o depósito estiver cheio, o empacotador dorme
        setStatusEmpacotador(id, "Dormindo (Depósito Cheio)");
        espacos_disponiveis_deposito.acquire(); // Pega 1 espaço

        mutex.acquire();
        
        setStatusEmpacotador(id, "Colocando no depósito");
        num_caixas_atual++;
        Thread.sleep(200); // Atraso para ver mudanças na tela
        
        mutex.release();

        // Sinaliza que mais uma caixa está pronta para o trem
        caixas_prontas.release();
    }

    // Método para o trem
    public void carregar_trem() throws InterruptedException {
        // Espera até que N caixas estejam prontas
        // Se N caixas não estiverem prontas, o trem fica parado em A.
        setStatusTrem("Parado em A (Aguardando " + N + " caixas)");
        caixas_prontas.acquire(N);

        mutex.acquire();
        
        // Remove N caixas do depósito
        setStatusTrem("Carregando caixas...");
        num_caixas_atual -= N;
        Thread.sleep(200); // Atraso para ver mudanças na tela
        
        mutex.release();

        espacos_disponiveis_deposito.release(N);
    }
    
    // Métodos de Status para a GUI
    public int getNumCaixas() {
        return num_caixas_atual;
    }

    public void setStatusTrem(String status) {
        this.status_trem = status;
    }
    
    public String getStatusTrem() {
        return status_trem;
    }

    public void setStatusEmpacotador(int id, String status) {
        status_empacotadores.put(id, status);
    }

    public Map<Integer, String> getStatusEmpacotadores() {
        return status_empacotadores;
    }
}