package gui;
import java.awt.Component;
import javax.swing.JOptionPane;
public final class Mensagens {
    private Mensagens() {
    }
    public static void erro(Component pai, String texto) {
        JOptionPane.showMessageDialog(pai, texto, "Erro", JOptionPane.ERROR_MESSAGE);
    }
    public static void aviso(Component pai, String texto) {
        JOptionPane.showMessageDialog(pai, texto, "Atenção", JOptionPane.WARNING_MESSAGE);
    }
    public static void info(Component pai, String texto) {
        JOptionPane.showMessageDialog(pai, texto, "Pronto", JOptionPane.INFORMATION_MESSAGE);
    }
    public static boolean confirmar(Component pai, String pergunta) {
        int resposta = JOptionPane.showConfirmDialog(pai, pergunta, "Confirmar",
        JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        return resposta == JOptionPane.YES_OPTION;
    }
}
