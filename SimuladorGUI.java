import javax.swing.*;
import java.awt.*;
import java.util.Map;

public class SimuladorGUI {

    private JFrame frame;
    private JLabel lblCaixasNoDeposito;
    private JLabel lblStatusTrem;
    private JTextArea txtStatusEmpacotadores;
    
    private Deposito deposito;

    public SimuladorGUI(int M, int N, int numEmpacotadores, int tv, int te) {

        deposito = new Deposito(M, N); // Recurso compartilhado

        // Configura a GUI
        setupGUI(M, N);

        Thread trem = new Thread(new ThreadTrem(tv, deposito));
        trem.start();

        for (int i = 1; i <= numEmpacotadores; i++) {
            Thread empacotador = new Thread(new ThreadEmpacotador(i, te, deposito));
            empacotador.start();
        }

        // Inicia o Timer para atualizar a GUI (Atualiza a cada 100ms)
        Timer timer = new Timer(100, e -> atualizarStatus());
        timer.start();
    }

    
    // Método chamado pelo Timer para atualizar os JLabels e JTextArea.
    private void atualizarStatus() {
        // Atualiza a contagem de caixas 
        lblCaixasNoDeposito.setText("Caixas no Depósito: " + deposito.getNumCaixas());

        // Atualiza o status do trem 
        lblStatusTrem.setText("Trem: " + deposito.getStatusTrem());

        // Atualiza o status de todos os empacotadores 
        StringBuilder statusEmp = new StringBuilder("Status dos Empacotadores:\n");
        Map<Integer, String> statusMap = deposito.getStatusEmpacotadores();
        
        // Ordena por ID para exibição consistente
        statusMap.keySet().stream().sorted().forEach(id -> {
            statusEmp.append("Empacotador " + id + ": " + statusMap.get(id) + "\n");
        });
        txtStatusEmpacotadores.setText(statusEmp.toString());
    }

    
    // Configura os componentes da interface gráfica
    private void setupGUI(int M, int N) {
        frame = new JFrame("Simulador Trem de Carga");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(400, 500);
        frame.setLayout(new BorderLayout(10, 10));

        JPanel panelInfo = new JPanel();
        panelInfo.setLayout(new BoxLayout(panelInfo, BoxLayout.Y_AXIS));
        panelInfo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel lblConfig = new JLabel("Config: M=" + M + " (Depósito), N=" + N + " (Trem)");
        lblCaixasNoDeposito = new JLabel("Caixas no Depósito: 0");
        lblStatusTrem = new JLabel("Trem: Iniciando");
        
        lblConfig.setFont(new Font("Arial", Font.BOLD, 14));
        lblCaixasNoDeposito.setFont(new Font("Arial", Font.BOLD, 16));
        lblStatusTrem.setFont(new Font("Arial", Font.BOLD, 16));

        panelInfo.add(lblConfig);
        panelInfo.add(Box.createRigidArea(new Dimension(0, 10)));
        panelInfo.add(lblCaixasNoDeposito);
        panelInfo.add(lblStatusTrem);

        txtStatusEmpacotadores = new JTextArea("Status dos Empacotadores:\n");
        txtStatusEmpacotadores.setEditable(false);
        txtStatusEmpacotadores.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(txtStatusEmpacotadores);

        frame.add(panelInfo, BorderLayout.NORTH);
        frame.add(scrollPane, BorderLayout.CENTER);
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        
        int M, N, numEmpacotadores, tv, te;

        try {
            String strM = JOptionPane.showInputDialog(null, "Capacidade do Depósito (M):", "20");
            M = Integer.parseInt(strM);

            String strN = JOptionPane.showInputDialog(null, "Capacidade do Trem (N):", "10");
            N = Integer.parseInt(strN);

            String strNumEmp = JOptionPane.showInputDialog(null, "Nº de Empacotadores:", "5");
            numEmpacotadores = Integer.parseInt(strNumEmp);

            String strTv = JOptionPane.showInputDialog(null, "Tempo de Viagem do Trem (fv) em ms:", "5000");
            tv = Integer.parseInt(strTv);

            String strTe = JOptionPane.showInputDialog(null, "Tempo de Empacotamento (te) em ms:", "2000");
            te = Integer.parseInt(strTe);

            if (M < N) {
                JOptionPane.showMessageDialog(null, "Erro: M deve ser >= N.", "Erro", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Inicia a GUI e a simulação
            new SimuladorGUI(M, N, numEmpacotadores, tv, te);

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Entrada inválida. Use apenas números.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}