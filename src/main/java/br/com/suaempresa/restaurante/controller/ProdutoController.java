package br.com.suaempresa.restaurante.controller;

import br.com.suaempresa.restaurante.dto.ProdutoDTO;
import br.com.suaempresa.restaurante.model.Produto;
import br.com.suaempresa.restaurante.service.ProdutoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/produtos")
public class ProdutoController {

    @Autowired
    private ProdutoService produtoService;

    @GetMapping
    public String listarProdutos(Model model) {
        model.addAttribute("produtos", produtoService.listarTodos());
        return "produto/lista";
    }

    @GetMapping("/novo")
    public String exibirFormularioCadastro(Model model) {
        model.addAttribute("produto", new ProdutoDTO());
        return "produto/formCadastro";
    }

    @PostMapping
    public String salvarProduto(
            @Valid @ModelAttribute("produto") ProdutoDTO dto,
            BindingResult result,
            Model model) {

        if (result.hasErrors()) {
            return "produto/formCadastro";
        }

        Produto produto = converterParaEntidade(dto);
        if (dto.getId() != null) {
            produtoService.atualizar(dto.getId(), produto);
        } else {
            produtoService.cadastrar(produto);
        }
        return "redirect:/produtos";
    }

    @GetMapping("/editar/{id}")
    public String exibirFormularioEdicao(@PathVariable Long id, Model model) {
        Produto produto = produtoService.buscarPorId(id);
        model.addAttribute("produto", converterParaDTO(produto));
        return "produto/formCadastro";
    }

    @GetMapping("/excluir/{id}")
    public String deletarProduto(@PathVariable Long id) {
        produtoService.remover(id);
        return "redirect:/produtos";
    }

    private Produto converterParaEntidade(ProdutoDTO dto) {
        return new Produto(dto.getId(), dto.getNome(), dto.getPreco());
    }

    private ProdutoDTO converterParaDTO(Produto produto) {
        return new ProdutoDTO(produto.getId(), produto.getNome(), produto.getPreco());
    }
}
