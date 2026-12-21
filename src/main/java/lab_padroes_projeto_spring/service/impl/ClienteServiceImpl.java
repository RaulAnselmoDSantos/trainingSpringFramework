package lab_padroes_projeto_spring.service.impl;

import lab_padroes_projeto_spring.model.Cliente;
import lab_padroes_projeto_spring.model.ClienteRepository;
import lab_padroes_projeto_spring.model.Endereco;
import lab_padroes_projeto_spring.model.EnderecoRepository;
import lab_padroes_projeto_spring.service.ClienteService;
import lab_padroes_projeto_spring.service.ViaCepService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Implementação da <b>Strategy</b> {@link ClienteService}, a qual pode ser
 * injetada pelo Spring (via {@link Autowired}). Com isso, essa classe é um {@link Service}, ela será
 * tratada como um <b>Singleton</b>
 *
 * @author Raul
 */

@Service
public class ClienteServiceImpl implements ClienteService {

    // Singleton: Injetar os componentes dos Spring com @Autowired
    @Autowired
    private ClienteRepository clienteRepository;
    @Autowired
    private EnderecoRepository enderecoRepository;
    @Autowired
    private ViaCepService ViaCepService;

    // Strategy: Implementar os métodos definidos na interface
    // Facede: Abstrair integrações com subsistemas, provendo uma interface simples.

    @Override
    public Iterable<Cliente> buscarTodos() {
        return clienteRepository.findAll();
    }

    @Override
    public Optional<Cliente> buscarPorId(Long id) {
        return clienteRepository.findById(id);
    }

    @Override
    public void insert(Cliente cliente) {
        saveEnderecoClienteByCEP(cliente);
    }


    @Override
    public void atualizar(Long id, Cliente cliente) {
        // Buscar Cliente por ID, caso exista
        Optional<Cliente> CbyId = clienteRepository.findById(id);
        if (CbyId.isPresent()) {
            saveEnderecoClienteByCEP(cliente);
        }
    }

    @Override
    public void deletar(Long id) {
        clienteRepository.deleteById(id);
    }
    private void saveEnderecoClienteByCEP(Cliente cliente) {
        // Verificar se o Endereço do cliente já existe (pelo CEP)
        String cep = cliente.getEndereco().getCep();
        Endereco endereco = enderecoRepository.findById(cep).orElseGet(() -> {
            // Caso não exista, integrar com o ViaCEP e persistir o retorno
            Endereco novoEndereco = ViaCepService.consultarCep(cep);
            enderecoRepository.save(novoEndereco);
            return novoEndereco;
        });
        cliente.setEndereco(endereco);
        // Insetir/Alterar Cliente, vinculando o Endereco (novo ou Existente).
        clienteRepository.save(cliente);
    }
}