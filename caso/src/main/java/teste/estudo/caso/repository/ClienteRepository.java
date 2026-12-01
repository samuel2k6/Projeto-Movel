package teste.estudo.caso.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import teste.estudo.caso.entity.ClienteEntity;

public interface ClienteRepository extends JpaRepository<ClienteEntity, Long> {
    
}
