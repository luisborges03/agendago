package persistencia;
import java.io.IOException;
import java.util.List;
import modelo.Participante;

public interface ParticipantePersistencia {
    void salvar(List<Participante> participantes) throws IOException;
    List<Participante> carregar();
}