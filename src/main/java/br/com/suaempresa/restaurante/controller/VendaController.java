package br.com.suaempresa.restaurante.controller;

import br.com.suaempresa.restaurante.dto.VendaDTO;
import br.com.suaempresa.restaurante.dto.VendaProdutoDTO;
import br.com.suaempresa.restaurante.model.Status;
import br.com.suaempresa.restaurante.model.Venda;
import br.com.suaempresa.restaurante.service.ProdutoService;
import br.com.suaempresa.restaurante.service.VendaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/vendas")
public class VendaController {

    @Autowired
    private VendaService vendaService;

    @Autowired
    private ProdutoService produtoService;

    @GetMapping
    public String listarVendas(
            @RequestParam(required = false) Status status,
            Model model) {

        List<Venda> vendas = (status != null)
                ? vendaService.listarPorStatus(status)
                : vendaService.listarTodas();

        model.addAttribute("vendas", vendas);
        return "venda/lista";
    }

    @GetMapping("/nova")
    public String exibirFormularioVenda(Model model) {
        VendaDTO venda = new VendaDTO();
        venda.setItens(new ArrayList<>(List.of(new VendaProdutoDTO())));
        model.addAttribute("venda", venda);
        model.addAttribute("produtos", produtoService.listarTodos());
        return "venda/formCadastro";
    }

    @PostMapping("/nova")
    public String registrarVendaFormulario(
            @Valid @ModelAttribute("venda") VendaDTO dto,
            BindingResult result,
            Model model) {

        if (result.hasErrors()) {
            model.addAttribute("produtos", produtoService.listarTodos());
            return "venda/formCadastro";
        }

        try {
            VendaDTO venda = vendaService.registrar(dto);
            return "redirect:/vendas/" + venda.getId();
        } catch (IllegalArgumentException ex) {
            model.addAttribute("erro", ex.getMessage());
            model.addAttribute("produtos", produtoService.listarTodos());
            return "venda/formCadastro";
        }
    }

    @GetMapping("/{id}")
    public String detalharVenda(@PathVariable Long id, Model model) {
        model.addAttribute("venda", vendaService.buscarPorId(id));
        return "venda/detalhes";
    }

    @PostMapping
    @ResponseBody
    public VendaDTO registrarVenda(@Valid @RequestBody VendaDTO dto) {
        return vendaService.registrar(dto);
    }

    @PostMapping("/{id}/status")
    public String atualizarStatus(
            @PathVariable Long id,
            @RequestParam Status status,
            RedirectAttributes redirectAttributes) {
        try {
            vendaService.atualizarStatus(id, status);
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("erro", ex.getMessage());
            return "redirect:/vendas/" + id;
        }
        return "redirect:/vendas/" + id;
    }
}
