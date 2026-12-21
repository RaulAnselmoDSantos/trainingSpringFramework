package lab_padroes_projeto_spring.service.impl;

import lab_padroes_projeto_spring.model.Cliente;
import lab_padroes_projeto_spring.repository.ClienteRepository;
import lab_padroes_projeto_spring.model.Endereco;
import lab_padroes_projeto_spring.repository.EnderecoRepository;
import lab_padroes_projeto_spring.service.ClienteService;
import lab_padroes_projeto_spring.service.ViaCepService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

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
        cliente.setId(null); // POST Sempre criando um registro novo
        saveEnderecoClienteByCEP(cliente);
    }


    @Override
    public void atualizar(Long id, Cliente cliente) {
        // Buscar Cliente por ID, caso exista
        if (!clienteRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente não encontrado");
        }
        // Id da URL prevalece
        cliente.setId(id);
        saveEnderecoClienteByCEP(cliente);
    }

    @Override
    public void deletar(Long id) {
        clienteRepository.deleteById(id);
    }
    private void saveEnderecoClienteByCEP(Cliente cliente) {
        // Verifica se o endereço é null ou {} no json
        if (cliente.getEndereco() == null || cliente.getEndereco().getCep() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe o CEP do endereço");
        }
        // Verificar se o Endereço do cliente já existe (pelo CEP)
        String cep = formaterCep(cliente.getEndereco().getCep());
        // Formato errado: nem consulta o banco ou o ViaCEP
        if (!cep.matches("\\d{5}-\\d{3}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CEP deve ter 8 dígitos");
        }
        Endereco endereco = enderecoRepository.findById(cep).orElseGet(() -> {
            // Caso não exista, integrar com o ViaCEP e persistir o retorno
            Endereco novoEndereco = ViaCepService.consultarCep(cep.replace("-", ""));
            // CEP inexistente: o ViaCEP responde sem o campo "cep"
            if (novoEndereco.getCep() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CEP não encontrado");
            }
            return enderecoRepository.save(novoEndereco);
        });
        cliente.setEndereco(endereco);
        // Insetir/Alterar Cliente, vinculando o Endereco (novo ou Existente).
        clienteRepository.save(cliente);
    }

    private String formaterCep(String cep){
        return cep.replaceAll("\\D", "")
                .replaceFirst("(\\d{5})(\\d{3})", "$1-$2");
    }
}