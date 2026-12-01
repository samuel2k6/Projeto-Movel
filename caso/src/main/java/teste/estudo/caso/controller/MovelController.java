package teste.estudo.caso.controller;

import java.util.List;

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

import teste.estudo.caso.entity.MovelEntity;
import teste.estudo.caso.service.MovelService;

@RestController
@RequestMapping("/api/moveis")
public class MovelController {

    private final MovelService movelService;

    public MovelController(MovelService movelService) {
        this.movelService = movelService;
    }

    @GetMapping
    public ResponseEntity<List<MovelEntity>> listarTodos() {
        return ResponseEntity.ok(movelService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MovelEntity> buscarPorId(@PathVariable Long id) {
        return movelService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> salvar(@RequestBody MovelEntity movel) {
        try {
            MovelEntity novoMovel = movelService.salvar(movel);
            return ResponseEntity.status(HttpStatus.CREATED).body(novoMovel);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<MovelEntity> atualizar(@PathVariable Long id, @RequestBody MovelEntity movelAtualizado) {
        return movelService.buscarPorId(id)
                .map(movelExistente -> {
                    movelExistente.setNomeMovel(movelAtualizado.getNomeMovel());
                    movelExistente.setMaterialMovel(movelAtualizado.getMaterialMovel());
                    movelExistente.setPrecoMovel(movelAtualizado.getPrecoMovel());
                    movelExistente.setQuantidadeEstoque(movelAtualizado.getQuantidadeEstoque());

                    MovelEntity movelSalvo = movelService.salvar(movelExistente);
                    return ResponseEntity.ok(movelSalvo);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        if (movelService.buscarPorId(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        movelService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
