public class ThreadEmpacotador implements Runnable {

    private final int id;
    private final int te;
    private final Deposito deposito;

    public ThreadEmpacotador(int id, int te, Deposito deposito) {
        this.id = id;
        this.te = te;
        this.deposito = deposito;
        this.deposito.setStatusEmpacotador(id, "Iniciando");
    }

    @Override
    public void run() {
        try {
            while (true) {
                deposito.setStatusEmpacotador(id, "Empacotando");
                Thread.sleep(te);
                
                deposito.adicionar_caixa(id);
            }
        } catch (InterruptedException e) {
            deposito.setStatusEmpacotador(id, "Interrompido");
            Thread.currentThread().interrupt();
        }
    }
}