package lab_padroes_projeto_spring.service;

import lab_padroes_projeto_spring.model.Cliente;

import java.util.Optional;

public interface ClienteService {

        Iterable<Cliente> buscarTodos();

        Optional<Cliente> buscarPorId(Long id);

        void insert(Cliente cliente);

        void atualizar(Long id, Cliente cliente);

        void deletar(Long id);
}