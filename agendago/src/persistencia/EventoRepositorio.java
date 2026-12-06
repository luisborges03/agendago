package persistencia;
import excecao.RegraNegocioException;
import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import modelo.Evento;

public class EventoRepositorio implements EventoPersistencia
{
    private static final String ARQUIVO = "dados/eventos.csv";
    public void salvar(List<Evento> eventos) throws IOException 
    {
        new File("dados").mkdirs();
        try(BufferedWriter bw = new BufferedWriter(new FileWriter(ARQUIVO))) 
        {
            for(Evento e : eventos) 
            {
                bw.write(e.getCodigo() + ";" + e.getNome() + ";" + e.getData()
                        + ";" + e.getLotacao() + ";" + e.getIngressosVendidos());
                bw.newLine();
            }
        }
    }

    public List<Evento> carregar() {
        List<Evento> lista = new ArrayList<>();
        File f = new File(ARQUIVO);
        if(!f.exists()) 
        {
            System.out.println("Arquivo " + ARQUIVO + " não encontrado. Iniciando vazio.");
            return lista;
        }
        try(BufferedReader br = new BufferedReader(new FileReader(ARQUIVO))) 
        {
            String linha;
            while((linha = br.readLine()) != null) 
            {
                if(linha.isBlank()) continue;
                String[] p = linha.split(";");
                try
                {
                    Evento e = new Evento(Integer.parseInt(p[0]), p[1], LocalDate.parse(p[2]),
                            Integer.parseInt(p[3]));
                    e.restaurarVendidos(Integer.parseInt(p[4]));
                    lista.add(e);
                } catch(RegraNegocioException | RuntimeException ex) {
                    System.err.println("Linha inválida ignorada: " + linha + " → " + ex.getMessage());
                }
            }
        } catch(IOException e) 
        {
            System.err.println("Erro ao ler " + ARQUIVO + ": " + e.getMessage());
        }
        return lista;
    }
}