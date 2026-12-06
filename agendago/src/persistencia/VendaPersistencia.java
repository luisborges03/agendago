package persistencia;
import java.io.IOException;
import java.util.List;
import modelo.Evento;
import modelo.Participante;
import modelo.Venda;

public interface VendaPersistencia {
    void salvar(List<Venda> vendas) throws IOException;
    List<Venda> carregar(List<Evento> eventos, List<Participante> participantes);
}