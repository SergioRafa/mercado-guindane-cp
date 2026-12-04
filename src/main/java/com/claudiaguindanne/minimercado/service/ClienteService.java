package com.claudiaguindanne.minimercado.service;

import com.claudiaguindanne.minimercado.exception.RecursoNaoEncontradoException;
import com.claudiaguindanne.minimercado.model.Cliente;
import com.claudiaguindanne.minimercado.repository.ClienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @Transactional(readOnly = true)
    public List<Cliente> listarTodos() {
        return clienteRepository.findAllByOrderByNomeAsc();
    }

    @Transactional(readOnly = true)
    public Cliente buscarPorId(Long id) {
        return buscarEntidadePorId(id);
    }

    public Cliente salvar(Cliente cliente) {
        if (cliente.getNome() != null) {
            cliente.setNome(cliente.getNome().trim());
        }
        return clienteRepository.save(cliente);
    }

    public Cliente atualizar(Long id, Cliente detalhes) {
        Cliente existente = buscarEntidadePorId(id);
        existente.setNome(detalhes.getNome() != null ? detalhes.getNome().trim() : existente.getNome());
        existente.setTelefone(detalhes.getTelefone());
        existente.setEndereco(detalhes.getEndereco());
        existente.setCep(detalhes.getCep());
        existente.setReferencia(detalhes.getReferencia());
        return clienteRepository.save(existente);
    }

    public void deletar(Long id) {
        Cliente existente = buscarEntidadePorId(id);
        clienteRepository.delete(existente);
    }

    private Cliente buscarEntidadePorId(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente nao encontrado com id: " + id));
    }
}