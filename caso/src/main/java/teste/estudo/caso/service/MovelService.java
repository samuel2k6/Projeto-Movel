package teste.estudo.caso.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import teste.estudo.caso.entity.MovelEntity;
import teste.estudo.caso.repository.MovelRepository;

@Service
@RequiredArgsConstructor
public class MovelService {

    private final MovelRepository movelRepository;

    @Transactional(readOnly = true)
    public List<MovelEntity> listarTodos() {
        return movelRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<MovelEntity> buscarPorId(Long id) {
        return movelRepository.findById(id);
    }

    @Transactional
    public MovelEntity salvar(MovelEntity movel) {
        if (movel == null) {
            throw new IllegalArgumentException("Os dados do móvel não podem ser nulos.");
        }

        if (movel.getQuantidadeEstoque() < 0) {
            throw new IllegalArgumentException("A quantidade em estoque deve ser zero ou maior.");
        }

        return movelRepository.save(movel);
    }

    @Transactional
    public void deletar(Long id) {
        if (!movelRepository.existsById(id)) {
            throw new IllegalArgumentException("Móvel não encontrado para o ID informado.");
        }
        movelRepository.deleteById(id);
    }
}
