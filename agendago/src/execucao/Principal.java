package execucao;
import excecao.LotacaoEsgotadaException;
import excecao.RegraNegocioException;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import modelo.*;
import servico.Bilheteria;

public class Principal {
    public static void main(String[] args) {
        Bilheteria b = new Bilheteria();
        //carrega os dados salvos no disco (alteracao E3)
        b.carregarDados();

        //se ja existem eventos no disco, nao repete cadastros nem a venda de demonstracao
        boolean primeiraExecucao = b.listarEventos().isEmpty();

        titulo("1. Cadastros");
        if (primeiraExecucao) {
            try {
                b.cadastrarEvento("Show de Rock", LocalDate.of(2026, 12, 10), 5);
                b.cadastrarEvento("Palestra Java", LocalDate.of(2026, 11, 30), 50);
                b.cadastrarEvento("Feira de Tecnologia", LocalDate.of(2027, 1, 15), 200);
                b.cadastrarParticipante("12345678901", "Julia Nicole", "julia@email.com");
                b.cadastrarParticipante("98765432100", "Luis Fernando", "luis@email.com");
            } catch (RegraNegocioException e) {
                System.out.println("Erro inesperado: " + e.getMessage());
            }
        } else {
            System.out.println("Dados carregados do disco: cadastros de demonstração não repetidos.");
        }
        b.listarEventos().forEach(System.out::println);
        b.listarParticipantes().forEach(System.out::println);

        titulo("2. Validações (cada linha deve mostrar um erro tratado)");
        tentar(() -> b.cadastrarParticipante("123", "Fulano", "f@x.com"));
        tentar(() -> b.cadastrarParticipante("11111111111", "", "f@x.com"));
        tentar(() -> b.cadastrarParticipante("12345678901", "Duplicado", "d@x.com"));
        tentar(() -> b.cadastrarEvento("Sem lotação", LocalDate.now(), 0));
        tentar(() -> b.alterarEvento(99, "Nada", LocalDate.now(), 10));

        titulo("3. Busca (sobrecarga e sem diferenciar maiúsculas)");
        System.out.println("buscar(2)               -> " + b.buscar(2));
        System.out.println("buscar(\"SHOW DE ROCK\")  -> " + b.buscar("SHOW DE ROCK"));
        System.out.println("buscar(\"inexistente\")   -> " + b.buscar("inexistente"));
        System.out.println("por nome 'ju'           -> " + b.buscarParticipantesPorNome("ju"));

        titulo("4. Polimorfismo: venda com ingressos e estacionamento");
        if (primeiraExecucao) {
            try {
                Evento rock = b.buscar("Show de Rock");
                Participante julia = b.buscarParticipante("12345678901");
                //lista do tipo da interface: o serviço não sabe qual é o tipo concreto
                List<ItemVenda> itens = List.of(
                        new ItemVenda(new Inteira(1, 100), 1),
                        new ItemVenda(new MeiaEntrada(2, 100), 1),
                        new ItemVenda(new Vip(3, 100, 80), 1),
                        new ItemVenda(new Estacionamento("abc1d23", 10, 3), 1));
                for (ItemVenda i : itens)
                    System.out.printf("  %-45s subtotal R$ %.2f%n", i.getItem(), i.calcularSubtotal());
                Venda v = b.vender(rock, julia, itens);
                System.out.println(v);
                System.out.println("Vagas restantes: " + rock.vagasRestantes() + " (estacionamento não ocupa vaga)");
            } catch (RegraNegocioException e) {
                System.out.println("Erro inesperado: " + e.getMessage());
            }
        } else {
            System.out.println("Venda de demonstração já feita em execução anterior. Vendas carregadas:");
            b.listarVendas().forEach(v -> System.out.println("  " + v));
        }

        titulo("5. Lotação esgotada (exceção personalizada)");
        try {
            Evento rock = b.buscar(1);
            Participante luis = b.buscarParticipante("98765432100");
            if (rock == null || luis == null) {
                System.out.println("Evento 1 ou participante não encontrado: seção ignorada.");
            } else {
                int pedidos = rock.vagasRestantes() + 1;   // sempre 1 a mais do que cabe
                b.vender(rock, luis, List.of(new ItemVenda(new Inteira(10, 100), pedidos)));
            }
        } catch (LotacaoEsgotadaException e) {
            System.out.println("LotacaoEsgotadaException tratada: " + e.getMessage());
        } catch (RegraNegocioException e) {
            System.out.println("RegraNegocioException: " + e.getMessage());
        } finally {
            System.out.println("(finally) tentativa de venda encerrada.");
        }

        titulo("6. Regras de remoção");
        tentar(() -> b.removerEvento(1));                      // tem vendas
        tentar(() -> b.removerParticipante("12345678901"));    // tem vendas
        if (b.buscar(3) != null) {
            tentar(() -> { b.removerEvento(3); System.out.println("Evento 3 removido com sucesso."); });
        } else {
            System.out.println("Evento 3 já foi removido em execução anterior.");
        }

        titulo("7. Relatorios ordenados");
        System.out.println("Eventos por data:");
        b.eventosPorData().forEach(e -> System.out.println("  " + e));
        System.out.println("Eventos por nome:");
        b.eventosPorNome().forEach(e -> System.out.println("  " + e));
        System.out.println("Vendas por data:");
        b.vendasPorData().forEach(v -> System.out.println("  " + v));

        titulo("8. Salvando dados no disco");
        try {
            b.salvarDados();
            System.out.println("Todos os dados foram salvos com sucesso!");
        } catch (IOException e) {
            System.out.println("Erro ao salvar os arquivos: " + e.getMessage());
        }
    }

    private interface Acao { void executar() throws RegraNegocioException; }

    private static void tentar(Acao a) {
        try { a.executar(); }
        catch (RegraNegocioException e) { System.out.println("  Erro tratado: " + e.getMessage()); }
    }

    private static void titulo(String t) { System.out.println("\n=== " + t + " ==="); }
}