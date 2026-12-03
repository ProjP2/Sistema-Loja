package modelo;

public class ProdutoEletronico extends Produto {
    private int mesesGarantia;

    public ProdutoEletronico(int id, String nome, double precoBase, int quantidadeEstoque, boolean ativo, int mesesGarantia) {
        super(id, nome, precoBase, quantidadeEstoque, ativo);
        this.mesesGarantia = mesesGarantia;
    }

    @Override
    public double calcularPreco(int quantidade) {
        if (quantidade >= 3){
            return quantidade * getPrecoBase() * 0.95;
        }else{
            return (quantidade * getPrecoBase());
        }
    }

    @Override
    public String getTipo() {
        return "Eletrônico";
    }

    public int getMesesGarantia(){
        return mesesGarantia;
    }
}