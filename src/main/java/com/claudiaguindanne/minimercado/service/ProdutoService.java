package com.claudiaguindanne.minimercado.service;

import com.claudiaguindanne.minimercado.exception.EstoqueInsuficienteException;
import com.claudiaguindanne.minimercado.exception.RecursoNaoEncontradoException;
import com.claudiaguindanne.minimercado.model.Produto;
import com.claudiaguindanne.minimercado.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ProdutoService {

    private static final BigDecimal ZERO_MOEDA = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

    private final ProdutoRepository produtoRepository;

    public ProdutoService(ProdutoRepository produtoRepository) {
        this.produtoRepository = produtoRepository;
    }

    @Transactional(readOnly = true)
    public List<Produto> listarTodos() {
        return produtoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Produto buscarPorId(Long id) {
        return produtoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Produto com id " + id + " nao encontrado."
                ));
    }

    @Transactional(readOnly = true)
    public List<Produto> buscarPorCategoria(String categoria) {
        return produtoRepository.findByCategoriaIgnoreCase(categoria);
    }

    @Transactional(readOnly = true)
    public List<Produto> listarEstoqueBaixo(int limite) {
        return produtoRepository.findByQuantidadeEstoqueLessThanEqual(limite);
    }

    @Transactional(readOnly = true)
    public List<Produto> listarOrdenadosPorMargem() {
        return produtoRepository.findAll().stream()
                .sorted(Comparator.comparing(Produto::getMargemLucroPercentual).reversed())
                .toList();
    }

    @Transactional(readOnly = true)
    public Map<String, BigDecimal> calcularValorPorCategoria() {
        return produtoRepository.findAll().stream()
                .collect(Collectors.groupingBy(
                        // Normaliza espaços antes de agrupar por categoria
                        p -> p.getCategoria() != null ? p.getCategoria().trim() : "Sem Categoria",
                        LinkedHashMap::new,
                        Collectors.mapping(
                                p -> p.getValorTotalEstoque() != null ? p.getValorTotalEstoque() : ZERO_MOEDA,
                                Collectors.reducing(ZERO_MOEDA, BigDecimal::add)
                        )
                ));
    }

    @Transactional(readOnly = true)
    public BigDecimal calcularValorTotalEstoque() {
        return produtoRepository.findAll().stream()
                .map(p -> p.getValorTotalEstoque() != null ? p.getValorTotalEstoque() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    @Transactional(readOnly = true)
    public Map<String, BigDecimal> obterResumoFinanceiro() {
        List<Produto> produtos = produtoRepository.findAll();

        BigDecimal custoAcumulado = BigDecimal.ZERO;
        BigDecimal vendaAcumulada = BigDecimal.ZERO;

        // Calcula custo e venda em uma única passagem sobre os produtos
        for (Produto p : produtos) {
            BigDecimal custo = p.getPrecoCusto() != null ? p.getPrecoCusto() : BigDecimal.ZERO;
            int qtd = p.getQuantidadeEstoque() != null ? p.getQuantidadeEstoque() : 0;
            custoAcumulado = custoAcumulado.add(custo.multiply(BigDecimal.valueOf(qtd)));

            BigDecimal venda = p.getValorTotalEstoque() != null ? p.getValorTotalEstoque() : BigDecimal.ZERO;
            vendaAcumulada = vendaAcumulada.add(venda);
        }

        BigDecimal custoTotal = custoAcumulado.setScale(2, RoundingMode.HALF_UP);
        BigDecimal vendaTotal = vendaAcumulada.setScale(2, RoundingMode.HALF_UP);
        BigDecimal lucroPotencial = vendaTotal.subtract(custoTotal).setScale(2, RoundingMode.HALF_UP);

        Map<String, BigDecimal> resumo = new LinkedHashMap<>();
        resumo.put("custoTotalEstoque", custoTotal);
        resumo.put("vendaTotalEstoque", vendaTotal);
        resumo.put("lucroPotencialEstoque", lucroPotencial);
        return resumo;
    }

    @Transactional
    public Produto salvar(Produto produto) {
        if (produto == null) {
            throw new IllegalArgumentException("Produto nao pode ser nulo."); // Protege contra entrada nula
        }
        return produtoRepository.save(produto);
    }

    @Transactional
    public Produto atualizar(Long id, Produto produtoDetalhes) {
        if (produtoDetalhes == null) {
            throw new IllegalArgumentException("Dados do produto para atualizacao nao podem ser nulos."); // Evita NPE na atualização
        }
        Produto existente = buscarPorId(id);
        existente.setNome(produtoDetalhes.getNome());
        existente.setCategoria(produtoDetalhes.getCategoria());
        existente.setPrecoCusto(produtoDetalhes.getPrecoCusto());
        existente.setPrecoVenda(produtoDetalhes.getPrecoVenda());
        existente.setQuantidadeEstoque(produtoDetalhes.getQuantidadeEstoque());
        return produtoRepository.save(existente);
    }

    @Transactional
    public Produto darBaixaEstoque(Long id, int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("Quantidade para baixa deve ser maior que zero.");
        }
        Produto existente = buscarPorId(id);
        int atual = existente.getQuantidadeEstoque() != null ? existente.getQuantidadeEstoque() : 0;
        if (atual < quantidade) {
            throw new EstoqueInsuficienteException(
                    "Estoque insuficiente para '" + existente.getNome() + "'. Disponivel: " + atual
            );
        }
        existente.setQuantidadeEstoque(atual - quantidade);
        return produtoRepository.save(existente);
    }

    @Transactional
    public void deletar(Long id) {
        Produto existente = buscarPorId(id);
        produtoRepository.delete(existente);
    }
}