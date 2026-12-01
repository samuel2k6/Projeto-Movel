package teste.estudo.caso.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import teste.estudo.caso.entity.PedidoEntity;

public interface PedidoRepository extends JpaRepository<PedidoEntity, Long>{

}
