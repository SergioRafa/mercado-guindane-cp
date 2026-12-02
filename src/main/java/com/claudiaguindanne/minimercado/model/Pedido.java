package com.claudiaguindanne.minimercado.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "pedidos")
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cliente_nome", nullable = false)
    private String clienteNome;

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusPedido status;

    @Column(name = "valor_total", nullable = false, precision = 12, scale = 2)
    private BigDecimal valorTotal;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemPedido> itens = new ArrayList<>();

    public Pedido() {
        this.dataHora = LocalDateTime.now();
        this.valorTotal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    public Pedido(String clienteNome, StatusPedido statusInicial) {
        this();
        this.clienteNome = (clienteNome == null || clienteNome.isBlank())
                ? "Cliente Avulso"
                : clienteNome.trim();
        this.status = (statusInicial != null) ? statusInicial : StatusPedido.CONCLUIDA;
    }

    public void adicionarItem(ItemPedido item) {
        if (item == null) return;
        item.setPedido(this);
        this.itens.add(item);
        recalcularTotal();
    }

    public void removerItem(ItemPedido item) {
        if (item == null) return;
        this.itens.remove(item);
        item.setPedido(null);
        recalcularTotal(); // Atualiza o total ao remover item
    }

    public void recalcularTotal() {
        BigDecimal soma = BigDecimal.ZERO;
        for (ItemPedido item : this.itens) {
            if (item != null) {
                soma = soma.add(item.getSubtotal());
            }
        }
        this.valorTotal = soma.setScale(2, RoundingMode.HALF_UP);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getClienteNome() { return clienteNome; }
    public void setClienteNome(String clienteNome) { this.clienteNome = clienteNome; }

    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }

    public StatusPedido getStatus() { return status; }
    public void setStatus(StatusPedido status) { this.status = status; }

    public BigDecimal getValorTotal() { return valorTotal; }
    public void setValorTotal(BigDecimal valorTotal) {
        this.valorTotal = (valorTotal != null)
                ? valorTotal.setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    public List<ItemPedido> getItens() {
        // Expõe leitura para evitar mutações fora dos métodos de domínio
        return Collections.unmodifiableList(itens);
    }
}