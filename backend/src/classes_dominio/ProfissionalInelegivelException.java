package classes_dominio;

public class ProfissionalInelegivelException extends RuntimeException {
    public  ProfissionalInelegivelException(String mensagem){
        super(mensagem);
    }
}
