package br.com.suaempresa.restaurante.service;

import br.com.suaempresa.restaurante.dto.VendaDTO;
import br.com.suaempresa.restaurante.dto.VendaProdutoDTO;
import br.com.suaempresa.restaurante.model.*;
import br.com.suaempresa.restaurante.repository.ProdutoRepository;
import br.com.suaempresa.restaurante.repository.VendaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class VendaService {

    @Autowired
    private VendaRepository vendaRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    public List<Venda> listarTodas() {
        return vendaRepository.findAll(Sort.by(Sort.Direction.DESC, "dataHora"));
    }

    public List<Venda> listarPorStatus(Status status) {
        return vendaRepository.findByStatus(status);
    }

    public Venda buscarPorId(Long id) {
        return vendaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Venda não encontrada: " + id));
    }

    @Transactional
    public Venda atualizarStatus(Long id, Status novoStatus) {
        if (novoStatus == null) {
            throw new IllegalArgumentException("Status inválido.");
        }

        Venda venda = buscarPorId(id);
        Status atual = venda.getStatus();

        boolean transicaoValida =
                (atual == Status.PENDENTE
                        && (novoStatus == Status.EM_PREPARO || novoStatus == Status.CANCELADA))
                || (atual == Status.EM_PREPARO
                        && (novoStatus == Status.CONCLUIDA || novoStatus == Status.CANCELADA));

        if (!transicaoValida) {
            throw new IllegalArgumentException(
                    "A venda não pode mudar de " + atual + " para " + novoStatus + ".");
        }

        venda.setStatus(novoStatus);
        return vendaRepository.save(venda);
    }

    @Transactional
    public VendaDTO registrar(VendaDTO dto) {
        if (dto.getItens() == null || dto.getItens().isEmpty()) {
            throw new IllegalArgumentException("A venda precisa ter ao menos um item.");
        }

        Venda venda = new Venda();
        venda.setDataHora(LocalDateTime.now());
        venda.setStatus(Status.PENDENTE);

        List<VendaProduto> itensEntidade = new ArrayList<>();
        Map<Long, Integer> quantidadesPorProduto = new LinkedHashMap<>();

        for (VendaProdutoDTO itemDto : dto.getItens()) {
            if (itemDto == null || itemDto.getProdutoId() == null) {
                throw new IllegalArgumentException("Todos os itens precisam informar um produto.");
            }
            if (itemDto.getQuantidade() == null || itemDto.getQuantidade() < 1) {
                throw new IllegalArgumentException("A quantidade de cada produto deve ser no mínimo 1.");
            }
            quantidadesPorProduto.merge(
                    itemDto.getProdutoId(),
                    itemDto.getQuantidade(),
                    Integer::sum);
        }

        double total = 0.0;

        for (Map.Entry<Long, Integer> entrada : quantidadesPorProduto.entrySet()) {
            Produto produto = produtoRepository.findById(entrada.getKey())
                    .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado: " + entrada.getKey()));
            if (produto.getPreco() == null || produto.getPreco() < 0) {
                throw new IllegalArgumentException("O produto informado possui preço inválido.");
            }

            VendaProduto item = new VendaProduto();
            item.setVenda(venda);
            item.setProduto(produto);
            item.setQuantidade(entrada.getValue());
            item.setPrecoUnitario(produto.getPreco());

            total += item.getPrecoUnitario() * item.getQuantidade();
            itensEntidade.add(item);
        }

        venda.setItens(itensEntidade);
        venda.setValorTotal(total);

        Venda salva = vendaRepository.save(venda);

        VendaDTO resposta = new VendaDTO();
        resposta.setId(salva.getId());
        resposta.setStatus(salva.getStatus().name());
        resposta.setValorTotal(salva.getValorTotal());
        resposta.setItens(dto.getItens());
        return resposta;
    }
}
