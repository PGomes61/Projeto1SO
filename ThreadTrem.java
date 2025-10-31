public class ThreadTrem implements Runnable {

    private final int tv;
    private final Deposito deposito;

    public ThreadTrem(int tv, Deposito deposito) {
        this.tv = tv;
        this.deposito = deposito;
    }

    @Override
    public void run() {
        try {
            while (true) {
                // Espera e carrega o trem
                deposito.carregar_trem();

                // Viaja de A para B
                deposito.setStatusTrem("Viajando de A para B");
                Thread.sleep(tv);

                // Viaja de B para A
                deposito.setStatusTrem("Viajando de B para A");
                Thread.sleep(tv);
            }
        } catch (InterruptedException e) {
            deposito.setStatusTrem("Interrompido");
            Thread.currentThread().interrupt();
        }
    }
}