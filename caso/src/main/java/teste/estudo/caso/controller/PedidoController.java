package teste.estudo.caso.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import teste.estudo.caso.entity.PedidoEntity;
import teste.estudo.caso.service.PedidoService;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    @Autowired
    private PedidoService pedidoService;

    @GetMapping
    public ResponseEntity<List<PedidoEntity>> listarTodos() {
        List<PedidoEntity> pedidos = pedidoService.listarTodos();
        return ResponseEntity.ok(pedidos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PedidoEntity> buscarPorId(@PathVariable Long id) {
        return pedidoService.buscarPorId(id)
                .map(pedido -> ResponseEntity.ok(pedido))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<PedidoEntity> salvar(@RequestBody PedidoEntity pedido) {
        try {
            PedidoEntity novoPedido = pedidoService.salvar(pedido);
            return ResponseEntity.status(HttpStatus.CREATED).body(novoPedido);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<PedidoEntity> atualizar(@PathVariable Long id, @RequestBody PedidoEntity pedidoAtualizado) {
        return pedidoService.buscarPorId(id)
            .map(pedidoExistente -> {
                pedidoExistente.setDataPedido(pedidoAtualizado.getDataPedido());
                pedidoExistente.setStatusPedido(pedidoAtualizado.isStatusPedido());
                pedidoExistente.setCliente(pedidoAtualizado.getCliente());
                pedidoExistente.setMovel(pedidoAtualizado.getMovel());
                pedidoExistente.setValorTotal(pedidoAtualizado.getValorTotal());
                
                PedidoEntity pedidoSalvo = pedidoService.salvar(pedidoExistente);
                return ResponseEntity.ok(pedidoSalvo);
            })
            .orElse(ResponseEntity.notFound().build());
        }

        @DeleteMapping("/{id}")
        public ResponseEntity<Void> deletar(@PathVariable Long id) {
        if (pedidoService.buscarPorId(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        pedidoService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
