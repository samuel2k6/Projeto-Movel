package teste.estudo.caso.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import teste.estudo.caso.entity.ClienteEntity;
import teste.estudo.caso.repository.ClienteRepository;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepository;

    @Transactional(readOnly = true)
    public List<ClienteEntity> listarTodos() {
        return clienteRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<ClienteEntity> buscarPorId(Long id) {
        return clienteRepository.findById(id);
    }

    @Transactional
    public ClienteEntity salvar(ClienteEntity cliente) {
        if (cliente.getNomeCliente() == null || cliente.getNomeCliente().isBlank()) {
            throw new IllegalArgumentException("O nome do cliente é obrigatório.");
        }
        return clienteRepository.save(cliente);
    }

    @Transactional
    public void deletar(Long id) {
        if (!clienteRepository.existsById(id)) {
            throw new IllegalArgumentException("Cliente não encontrado para o ID informado.");
        }
        clienteRepository.deleteById(id);
    }
}
