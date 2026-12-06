package gui;
import excecao.RegraNegocioException;
import java.awt.*;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import modelo.Evento;
import servico.Bilheteria;

import persistencia.EventoRepositorio;
import persistencia.ParticipanteRepositorio;
import persistencia.VendaRepositorio;

public class TelaPrincipal extends JFrame {
    private final Bilheteria bilheteria;
    private DefaultTableModel modeloTabela;
    private JTable tabela;
    public TelaPrincipal() {
        bilheteria = new Bilheteria(new EventoRepositorio(),
                                new ParticipanteRepositorio(),
                                new VendaRepositorio());
        bilheteria.carregarDados(); //carrega do CSV ao abrir a tela
        configurarJanela();
        criarAbas();
    }

    private void configurarJanela() {
        setTitle("AgendaGo - Sistema de Eventos");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);        
        //garante que os dados sejam salvos na hora de fechar a janela
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                try {
                    bilheteria.salvarDados();
                    System.out.println("Dados salvos automaticamente ao fechar");
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(null, "Erro ao salvar dados: " + ex.getMessage());
                }
            }
        });
    }

    private void criarAbas() {
        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Cadastrar Evento", criarPainelCadastroEvento());
        abas.addTab("Cadastrar Participante", criarPainelCadastroParticipante());
        abas.addTab("Listar Eventos", criarPainelListagem());
        add(abas);
    }
    //ABA 1: CADASTRO DE EVENTO
    private JPanel criarPainelCadastroEvento() {
        JPanel painel = new JPanel(new GridLayout(4, 2, 10, 10));
        painel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JTextField campoNome = new JTextField();
        JTextField campoData = new JTextField(); //formato AAAA-MM-DD
        JTextField campoLotacao = new JTextField();
        JButton btnSalvar = new JButton("Cadastrar");
        painel.add(new JLabel("Nome do Evento:"));
        painel.add(campoNome);
        painel.add(new JLabel("Data (AAAA-MM-DD):"));
        painel.add(campoData);
        painel.add(new JLabel("Lotação Máxima:"));
        painel.add(campoLotacao);
        painel.add(new JLabel()); //espaço vazio
        painel.add(btnSalvar);
        btnSalvar.addActionListener(e -> {
            try {
                String nome = campoNome.getText();
                LocalDate data = LocalDate.parse(campoData.getText().trim());
                int lotacao = Integer.parseInt(campoLotacao.getText().trim());
                bilheteria.cadastrarEvento(nome, data, lotacao);
                atualizarTabela();     
                JOptionPane.showMessageDialog(this, "Evento cadastrado");
                campoNome.setText(""); campoData.setText(""); campoLotacao.setText("");
            } catch (RegraNegocioException ex) {
                JOptionPane.showMessageDialog(this, "Erro de Negócio: " + ex.getMessage(), "Aviso", JOptionPane.WARNING_MESSAGE);
            } catch (DateTimeParseException | NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Formato de data ou numero invalido", "Erro", JOptionPane.ERROR_MESSAGE);
            }
        });
        return painel;
    }

//ABA 2: CADASTRO DE PARTICIPANTE
    private JPanel criarPainelCadastroParticipante() {
        JPanel painel = new JPanel(new GridLayout(4, 2, 10, 10));
        painel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JTextField campoCpf = new JTextField();
        JTextField campoNome = new JTextField();
        JTextField campoEmail = new JTextField();
        JButton btnSalvar = new JButton("Cadastrar");
        painel.add(new JLabel("CPF (11 dígitos):"));
        painel.add(campoCpf);
        painel.add(new JLabel("Nome:"));
        painel.add(campoNome);
        painel.add(new JLabel("E-mail:"));
        painel.add(campoEmail);
        painel.add(new JLabel());
        painel.add(btnSalvar);
        btnSalvar.addActionListener(e -> {
            try {
                bilheteria.cadastrarParticipante(campoCpf.getText(), campoNome.getText(), campoEmail.getText());
                JOptionPane.showMessageDialog(this, "Participante cadastrado");
                campoCpf.setText(""); campoNome.setText(""); campoEmail.setText("");
            } catch (RegraNegocioException ex) {
                JOptionPane.showMessageDialog(this, "Erro: " + ex.getMessage(), "Aviso", JOptionPane.WARNING_MESSAGE);
            }
        });
        return painel;
    }

//ABA 3: LISTAGEM 
    private JPanel criarPainelListagem() {
        JPanel painel = new JPanel(new BorderLayout());
        String[] colunas = {"Código", "Nome", "Data", "Lotação", "Vendidos", "Vagas Restantes"};
        modeloTabela = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tabela = new JTable(modeloTabela);
        JScrollPane scroll = new JScrollPane(tabela);
        JButton btnAtualizar = new JButton("Atualizar Lista");
        btnAtualizar.addActionListener(e -> atualizarTabela());
        painel.add(scroll, BorderLayout.CENTER);
        painel.add(btnAtualizar, BorderLayout.SOUTH);
        atualizarTabela();
        return painel;
    }

    private void atualizarTabela() {
        if(modeloTabela == null) return;
        modeloTabela.setRowCount(0);
        List<Evento> eventos = bilheteria.listarEventos();
        for(Evento ev : eventos) {
            Object[] linha = {
                ev.getCodigo(),
                ev.getNome(),
                ev.getData(),
                ev.getLotacao(),
                ev.getIngressosVendidos(),
                ev.vagasRestantes()
            };
            modeloTabela.addRow(linha);
        }
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new TelaPrincipal().setVisible(true);
        });
    }
}