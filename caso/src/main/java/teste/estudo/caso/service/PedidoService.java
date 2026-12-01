package teste.estudo.caso.service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import teste.estudo.caso.entity.ClienteEntity;
import teste.estudo.caso.entity.MovelEntity;
import teste.estudo.caso.entity.PedidoEntity;
import teste.estudo.caso.repository.ClienteRepository;
import teste.estudo.caso.repository.MovelRepository;
import teste.estudo.caso.repository.PedidoRepository;

@Service
@RequiredArgsConstructor
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;
    private final MovelRepository movelRepository;

    @Transactional(readOnly = true)
    public List<PedidoEntity> listarTodos() {
        return pedidoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<PedidoEntity> buscarPorId(Long id) {
        return pedidoRepository.findById(id);
    }

    @Transactional
    public PedidoEntity salvar(PedidoEntity pedido) {
        validarDadosObrigatorios(pedido);

        ClienteEntity cliente = clienteRepository.findById(pedido.getCliente().getIdCliente())
                .orElseThrow(() -> new IllegalArgumentException("Cliente não encontrado."));

        // Ajuste o nome do getter (getIdMovel) caso seja diferente na sua MovelEntity
        MovelEntity movel = movelRepository.findById(pedido.getMovel().getIdMovel())
                .orElseThrow(() -> new IllegalArgumentException("Móvel não encontrado."));

        if (pedido.getDataPedido() == null) {
            pedido.setDataPedido(new Date());
        }

        pedido.setCliente(cliente);
        pedido.setMovel(movel);

        return pedidoRepository.save(pedido);
    }

    @Transactional
    public void deletar(Long id) {
        if (!pedidoRepository.existsById(id)) {
            throw new IllegalArgumentException("Pedido não encontrado para o ID informado.");
        }
        pedidoRepository.deleteById(id);
    }

    private void validarDadosObrigatorios(PedidoEntity pedido) {
        if (pedido.getCliente() == null || pedido.getCliente().getIdCliente() == null) {
            throw new IllegalArgumentException("O cliente do pedido é obrigatório.");
        }
        if (pedido.getMovel() == null || pedido.getMovel().getIdMovel() == null) {
            throw new IllegalArgumentException("O móvel do pedido é obrigatório.");
        }
        if (pedido.getValorTotal() <= 0) {
            throw new IllegalArgumentException("O valor total do pedido deve ser maior que zero.");
        }
    }
}
