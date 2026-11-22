package modelo;
//valor e descricao, implementei por hierarquias diferentes
public interface Tarifavel {
    String getDescricao();
    double calcularValor();
    default int vagasOcupadas() { return 0; }
}
