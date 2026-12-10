package poo;

public class Produto {
    private int codigo;
    private String nome;
    private String categoria;
    private String marca;
    private String fornecedor;
    private double preco;
    private int quantidade;
    private int estoqueMinimo;
    private String dataCadastro;

    public Produto() {
    }

    public Produto(String nome, String categoria, String marca, String fornecedor, double preco, int quantidade, int estoqueMinimo) {
        this.nome = nome;
        this.categoria = categoria;
        this.marca = marca;
        this.fornecedor = fornecedor;
        this.preco = preco;
        this.quantidade = quantidade;
        this.estoqueMinimo = estoqueMinimo;
    }

    public Produto(int codigo, String nome, String categoria, String marca, String fornecedor, double preco, int quantidade, int estoqueMinimo, String dataCadastro) {
        this.codigo = codigo;
        this.nome = nome;
        this.categoria = categoria;
        this.marca = marca;
        this.fornecedor = fornecedor;
        this.preco = preco;
        this.quantidade = quantidade;
        this.estoqueMinimo = estoqueMinimo;
        this.dataCadastro = dataCadastro;
    }

    public double valorTotal() {
        return this.preco * this.quantidade;
    }

    public boolean isBaixoEstoque() {
        return this.quantidade <= this.estoqueMinimo;
    }

    public int getCodigo() {
        return codigo;
    }

    public void setCodigo(int codigo) {
        this.codigo = codigo;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getFornecedor() {
        return fornecedor;
    }

    public void setFornecedor(String fornecedor) {
        this.fornecedor = fornecedor;
    }

    public double getPreco() {
        return preco;
    }

    public void setPreco(double preco) {
        this.preco = preco;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    public int getEstoqueMinimo() {
        return estoqueMinimo;
    }

    public void setEstoqueMinimo(int estoqueMinimo) {
        this.estoqueMinimo = estoqueMinimo;
    }

    public String getDataCadastro() {
        return dataCadastro;
    }

    public void setDataCadastro(String dataCadastro) {
        this.dataCadastro = dataCadastro;
    }
}
