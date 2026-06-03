package com.example.practica.serviceImpl;

import com.example.practica.model.Pedido;
import com.example.practica.repository.PedidoRepository;
import com.example.practica.service.PedidoService;
import org.springframework.stereotype.Service;

import java.util.Optional;


@Service
public class PedidoServiceImpl implements PedidoService {

    final private PedidoRepository pedidoRepository;

    public PedidoServiceImpl(PedidoRepository pedidoRepository) {
        this.pedidoRepository = pedidoRepository;
    }

    @Override
    public Pedido save(Pedido pedido) {
        return pedidoRepository.save(pedido);
    }

    @Override
    public Pedido update(Pedido pedido) {
        return pedidoRepository.save(pedido);
    }

    @Override
    public void delete(Long aLong) {
        pedidoRepository.deleteById(aLong);
    }

    @Override
    public Optional<Pedido> read(Long aLong) {
        return pedidoRepository.findById(aLong);
    }

    @Override
    public Iterable<Pedido> findAll() {
        return pedidoRepository.findAll();
    }
}
