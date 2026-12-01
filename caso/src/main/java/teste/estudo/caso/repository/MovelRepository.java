package teste.estudo.caso.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import teste.estudo.caso.entity.MovelEntity;

public interface MovelRepository extends JpaRepository<MovelEntity, Long>{

}
