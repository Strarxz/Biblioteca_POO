package excecoes;

public class RegistroDuplicadoException extends ErroBancoException {

    public RegistroDuplicadoException(String mensagem) {
        super(mensagem);
    }

    public RegistroDuplicadoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
