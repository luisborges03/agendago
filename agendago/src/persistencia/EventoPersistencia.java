package persistencia;
import java.io.IOException;
import java.util.List;
import modelo.Evento;

public interface EventoPersistencia {
    void salvar(List<Evento> eventos) throws IOException;
    List<Evento> carregar();
}