package persistencia;
import excecao.RegraNegocioException;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import modelo.Participante;

public class ParticipanteRepositorio implements ParticipantePersistencia{
    private static final String ARQUIVO = "dados/participantes.csv";
    public void salvar(List<Participante> participantes) throws IOException 
    {
        new File("dados").mkdirs();
        try(BufferedWriter bw = new BufferedWriter(new FileWriter(ARQUIVO))) 
        {
            for(Participante p : participantes) 
            {
                bw.write(p.getCpf() + ";" + p.getNome() + ";" + p.getEmail());
                bw.newLine();
            }
        }
    }
    public List<Participante> carregar() {
        List<Participante> lista = new ArrayList<>();
        File f = new File(ARQUIVO);
        if(!f.exists()) return lista;
        try(BufferedReader br = new BufferedReader(new FileReader(ARQUIVO)))    
        {
            String linha;
            while((linha = br.readLine()) != null) 
            {
                if(linha.isBlank()) continue;
                String[] p = linha.split(";");
                try{
                    lista.add(new Participante(p[0], p[1], p[2]));
                } catch(RegraNegocioException | RuntimeException ex) {
                    System.err.println("Linha inválida ignorada: " + linha + " → " + ex.getMessage());
                }
            }
        } catch (IOException e) 
        {
            System.err.println("Erro ao ler " + ARQUIVO + ": " + e.getMessage());
        }
        return lista;
    }
}