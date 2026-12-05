package execucao;

import javax.swing.SwingUtilities;

public class Principal {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            gui.TelaPrincipal tela = new gui.TelaPrincipal();
            tela.setVisible(true);
        });
    }
}