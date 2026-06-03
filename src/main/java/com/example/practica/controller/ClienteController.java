package com.example.practica.controller;

import com.example.practica.model.Cliente;
import com.example.practica.model.Pedido;
import com.example.practica.service.ClienteService;
import com.example.practica.service.PedidoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/cliente")
public class ClienteController {

    private final ClienteService clienteService;


    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @GetMapping
    public String index(Model model){
        model.addAttribute("clientes", clienteService.findAll());
        model.addAttribute("cliente", new Pedido());

        return "cliente/index";
    }
}
