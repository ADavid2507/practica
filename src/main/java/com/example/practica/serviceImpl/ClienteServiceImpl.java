package com.example.practica.serviceImpl;

import com.example.practica.model.Cliente;
import com.example.practica.repository.ClienteRepository;
import com.example.practica.service.ClienteService;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ClienteServiceImpl implements ClienteService {

    final private ClienteRepository clienteRepository;

    public ClienteServiceImpl(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }
    @Override
    public Cliente save(Cliente cliente) {
        return clienteRepository.save(cliente);
    }

    @Override
    public Cliente update(Cliente cliente) {
        return clienteRepository.save(cliente);
    }

    @Override
    public void delete(Long aLong) {
        clienteRepository.deleteById(aLong);
    }

    @Override
    public Optional<Cliente> read(Long aLong) {
        return clienteRepository.findById(aLong);
    }

    @Override
    public Iterable<Cliente> findAll() {
        return clienteRepository.findAll();
    }
}
