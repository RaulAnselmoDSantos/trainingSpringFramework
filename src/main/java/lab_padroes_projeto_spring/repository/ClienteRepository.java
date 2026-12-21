package lab_padroes_projeto_spring.repository;

import lab_padroes_projeto_spring.model.Cliente;
import org.springframework.stereotype.Repository;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

@Repository
public interface ClienteRepository extends CrudRepository<Cliente, Long> {
    List<Cliente> id(Long id);
}
