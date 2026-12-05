package br.com.suaempresa.restaurante.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.ArrayList;
import java.util.List;

public class VendaDTO {

    private Long id;
    private String status;
    private Double valorTotal;

    @NotEmpty(message = "A venda precisa ter ao menos um item.")
    @Valid
    private List<VendaProdutoDTO> itens = new ArrayList<>();

    public VendaDTO() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Double getValorTotal() { return valorTotal; }
    public void setValorTotal(Double valorTotal) { this.valorTotal = valorTotal; }

    public List<VendaProdutoDTO> getItens() { return itens; }
    public void setItens(List<VendaProdutoDTO> itens) { this.itens = itens; }
}
