package teste.estudo.caso.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import teste.estudo.caso.entity.ClienteEntity;
import teste.estudo.caso.entity.MovelEntity;
import teste.estudo.caso.entity.PedidoEntity;
import teste.estudo.caso.service.ClienteService;
import teste.estudo.caso.service.MovelService;
import teste.estudo.caso.service.PedidoService;

@Controller
@RequestMapping("/sistema")
public class SistemaWebController {

    private final ClienteService clienteService;
    private final MovelService movelService;
    private final PedidoService pedidoService;

    public SistemaWebController(ClienteService clienteService, MovelService movelService, PedidoService pedidoService) {
        this.clienteService = clienteService;
        this.movelService = movelService;
        this.pedidoService = pedidoService;
    }

    // Tela Principal (Listagens)
    @GetMapping
    public String index(Model model, @RequestParam(defaultValue = "clientes") String aba) {
        model.addAttribute("abaAtiva", aba);
        model.addAttribute("clientes", clienteService.listarTodos());
        model.addAttribute("moveis", movelService.listarTodos());
        model.addAttribute("pedidos", pedidoService.listarTodos());
        return "sistema";
    }

    // Tela de Formulário para Novo Cadastro
    @GetMapping("/form")
    public String abrirFormularioNovo(@RequestParam String tipo, Model model) {
        prepararObjetosFormulario(model, tipo);
        return "sistema-form";
    }

    // ==================== CLIENTES ====================
    @PostMapping("/clientes/salvar")
    public String salvarCliente(@ModelAttribute("clienteForm") ClienteEntity cliente, Model model, RedirectAttributes redirect) {
        try {
            clienteService.salvar(cliente);
            redirect.addFlashAttribute("mensagem", "Cliente salvo com sucesso!");
            return "redirect:/sistema?aba=clientes";
        } catch (IllegalArgumentException e) {
            model.addAttribute("erro", e.getMessage());
            model.addAttribute("tipo", "clientes");
            return "sistema-form";
        } catch (Exception e) {
            model.addAttribute("erro", "Erro inesperado ao salvar cliente.");
            model.addAttribute("tipo", "clientes");
            return "sistema-form";
        }
    }

    @GetMapping("/clientes/editar/{id}")
    public String editarCliente(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        return clienteService.buscarPorId(id)
                .map(cliente -> {
                    prepararObjetosFormulario(model, "clientes");
                    model.addAttribute("clienteForm", cliente);
                    return "sistema-form";
                })
                .orElseGet(() -> {
                    redirect.addFlashAttribute("erro", "Cliente não encontrado.");
                    return "redirect:/sistema?aba=clientes";
                });
    }

    @PostMapping("/clientes/excluir/{id}")
    public String excluirCliente(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            clienteService.deletar(id);
            redirect.addFlashAttribute("mensagem", "Cliente excluído com sucesso!");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        } catch (Exception e) {
            redirect.addFlashAttribute("erro", "Não foi possível excluir o cliente (verifique se possui pedidos).");
        }
        return "redirect:/sistema?aba=clientes";
    }

    // ==================== MÓVEIS ====================
    @PostMapping("/moveis/salvar")
    public String salvarMovel(@ModelAttribute("movelForm") MovelEntity movel, Model model, RedirectAttributes redirect) {
        try {
            movelService.salvar(movel);
            redirect.addFlashAttribute("mensagem", "Móvel salvo com sucesso!");
            return "redirect:/sistema?aba=moveis";
        } catch (IllegalArgumentException e) {
            model.addAttribute("erro", e.getMessage());
            model.addAttribute("tipo", "moveis");
            return "sistema-form";
        } catch (Exception e) {
            model.addAttribute("erro", "Erro inesperado ao salvar móvel.");
            model.addAttribute("tipo", "moveis");
            return "sistema-form";
        }
    }

    @GetMapping("/moveis/editar/{id}")
    public String editarMovel(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        return movelService.buscarPorId(id)
                .map(movel -> {
                    prepararObjetosFormulario(model, "moveis");
                    model.addAttribute("movelForm", movel);
                    return "sistema-form";
                })
                .orElseGet(() -> {
                    redirect.addFlashAttribute("erro", "Móvel não encontrado.");
                    return "redirect:/sistema?aba=moveis";
                });
    }

    @PostMapping("/moveis/excluir/{id}")
    public String excluirMovel(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            movelService.deletar(id);
            redirect.addFlashAttribute("mensagem", "Móvel excluído com sucesso!");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        } catch (Exception e) {
            redirect.addFlashAttribute("erro", "Não foi possível excluir o móvel (verifique se está em algum pedido).");
        }
        return "redirect:/sistema?aba=moveis";
    }

    // ==================== PEDIDOS ====================
    @PostMapping("/pedidos/salvar")
    public String salvarPedido(@ModelAttribute("pedidoForm") PedidoEntity pedido, Model model, RedirectAttributes redirect) {
        try {
            pedidoService.salvar(pedido);
            redirect.addFlashAttribute("mensagem", "Pedido registrado com sucesso!");
            return "redirect:/sistema?aba=pedidos";
        } catch (IllegalArgumentException e) {
            prepararObjetosFormulario(model, "pedidos");
            model.addAttribute("erro", e.getMessage());
            return "sistema-form";
        } catch (Exception e) {
            prepararObjetosFormulario(model, "pedidos");
            model.addAttribute("erro", "Erro inesperado ao registrar pedido.");
            return "sistema-form";
        }
    }

    @GetMapping("/pedidos/editar/{id}")
    public String editarPedido(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        return pedidoService.buscarPorId(id)
                .map(pedido -> {
                    prepararObjetosFormulario(model, "pedidos");
                    model.addAttribute("pedidoForm", pedido);
                    return "sistema-form";
                })
                .orElseGet(() -> {
                    redirect.addFlashAttribute("erro", "Pedido não encontrado.");
                    return "redirect:/sistema?aba=pedidos";
                });
    }

    @PostMapping("/pedidos/excluir/{id}")
    public String excluirPedido(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            pedidoService.deletar(id);
            redirect.addFlashAttribute("mensagem", "Pedido excluído com sucesso!");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        } catch (Exception e) {
            redirect.addFlashAttribute("erro", "Erro ao excluir pedido.");
        }
        return "redirect:/sistema?aba=pedidos";
    }

    private void prepararObjetosFormulario(Model model, String tipo) {
        model.addAttribute("tipo", tipo);
        model.addAttribute("clienteForm", new ClienteEntity());
        model.addAttribute("movelForm", new MovelEntity());
        model.addAttribute("pedidoForm", new PedidoEntity());

        if ("pedidos".equals(tipo)) {
            model.addAttribute("clientes", clienteService.listarTodos());
            model.addAttribute("moveis", movelService.listarTodos());
        }
    }
}
