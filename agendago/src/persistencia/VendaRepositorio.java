package persistencia;
import excecao.RegraNegocioException;
import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import modelo.*;

public class VendaRepositorio implements VendaPersistencia{
    private static final String ARQUIVO = "dados/vendas.csv";
    public void salvar(List<Venda> vendas) throws IOException 
    {
        new File("dados").mkdirs();
        try(BufferedWriter bw = new BufferedWriter(new FileWriter(ARQUIVO))) 
        {
            for(Venda v : vendas) 
            {
                StringBuilder sb = new StringBuilder();
                sb.append(v.getCodigo()).append(";")
                  .append(v.getDataVenda()).append(";")
                  .append(v.getParticipante().getCpf()).append(";")
                  .append(v.getEvento().getCodigo()).append(";");
                List<String> itensSerializados = new ArrayList<>();
                for(ItemVenda iv : v.getItens()) 
                {
                    itensSerializados.add(serializarItem(iv));
                }
                sb.append(String.join("|", itensSerializados));
                bw.write(sb.toString());
                bw.newLine();
            }
        }
    }
    private String serializarItem(ItemVenda iv) 
    {
        Tarifavel t = iv.getItem();
        String base;
        if(t instanceof Inteira i) 
        {
            base = "INTEIRA:" + i.getCodigo() + ":" + i.getValorBase();
        } 
        else if(t instanceof MeiaEntrada m) 
        {
            base = "MEIA:" + m.getCodigo() + ":" + m.getValorBase();
        } 
        else if(t instanceof Vip v) 
        {
            base = "VIP:" + v.getCodigo() + ":" + v.getValorBase() + ":" + v.getAdicional();
        } 
        else if(t instanceof Estacionamento e) 
        {
            base = "ESTACIONAMENTO:" + e.getPlaca() + ":" + e.getValorHora() + ":" + e.getHoras();
        } 
        else 
        {
            throw new IllegalStateException("Tipo de item não suportado: " + t.getClass());
        }
        return base + ":" + iv.getQuantidade();
    }

    public List<Venda> carregar(List<Evento> eventos, List<Participante> participantes) 
    {
        List<Venda> lista = new ArrayList<>();
        File f = new File(ARQUIVO);
        if(!f.exists()) return lista;
        try(BufferedReader br = new BufferedReader(new FileReader(ARQUIVO))) 
        {
            String linha;
            while((linha = br.readLine()) != null) 
            {
                if(linha.isBlank()) continue;
                try 
                {
                    lista.add(parseLinha(linha, eventos, participantes));
                } catch(RegraNegocioException | RuntimeException ex) {
                    System.err.println("Venda inválida ignorada: " + linha + " → " + ex.getMessage());
                }
            }
        } catch(IOException e) 
        {
            System.err.println("Erro ao ler " + ARQUIVO + ": " + e.getMessage());
        }
        return lista;
    }

    private Venda parseLinha(String linha, List<Evento> eventos, List<Participante> participantes)
            throws RegraNegocioException {
        String[] p = linha.split(";");
        int codigo = Integer.parseInt(p[0]);
        LocalDate data = LocalDate.parse(p[1]);
        String cpf = p[2];
        int codEvento = Integer.parseInt(p[3]);
        Participante part = participantes.stream()
                .filter(x -> x.getCpf().equals(cpf)).findFirst().orElse(null);
        Evento ev = eventos.stream()
                .filter(x -> x.getCodigo() == codEvento).findFirst().orElse(null);
        if(part == null || ev == null)
            throw new RegraNegocioException("Venda refere evento/participante inexistente");
        List<ItemVenda> itens = new ArrayList<>();
        String blocoItens = p.length > 4 ? p[4] : "";
        if(!blocoItens.isBlank()) {
            for (String s : blocoItens.split("\\|")) {
                itens.add(parseItem(s));
            }
        }
        return new Venda(codigo, data, ev, part, itens);
    }
    private ItemVenda parseItem(String s) throws RegraNegocioException 
    {
        String[] c = s.split(":");
        String tipo = c[0];
        Tarifavel t = switch (tipo) {
            case "INTEIRA" -> new Inteira(Integer.parseInt(c[1]), Double.parseDouble(c[2]));
            case "MEIA" -> new MeiaEntrada(Integer.parseInt(c[1]), Double.parseDouble(c[2]));
            case "VIP" -> new Vip(Integer.parseInt(c[1]), Double.parseDouble(c[2]),
                                  Double.parseDouble(c[3]));
            case "ESTACIONAMENTO" -> new Estacionamento(c[1], Double.parseDouble(c[2]),
                                                         Integer.parseInt(c[3]));
            default -> throw new RegraNegocioException("Tipo de item desconhecido: " + tipo);
        };
        int qtd = Integer.parseInt(c[c.length - 1]);
        return new ItemVenda(t, qtd);
    }
}