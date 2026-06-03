package com.example.practica.controller;

import com.example.practica.model.Cliente;
import com.example.practica.model.Pedido;
import com.example.practica.service.ClienteService;
import com.example.practica.service.PedidoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;



@Controller
@RequestMapping("/pedido")
public class PedidoController {

    private final PedidoService pedidoService;
    private final ClienteService clienteService;

    public PedidoController(PedidoService pedidoService, ClienteService clienteService) {
        this.clienteService = clienteService;
        this.pedidoService = pedidoService;
    }

    @GetMapping
    public String index(Model model){
        model.addAttribute("pedidos", pedidoService.findAll());
        model.addAttribute("clientes", clienteService.findAll());
        model.addAttribute("pedido", new Pedido());

        return "pedido/index";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute("pedido") Pedido pedido, @RequestParam("clienteId") Long clienteId){
        Cliente cliente = clienteService.read(clienteId).orElseThrow(()-> new RuntimeException("No se encontro el cliente"));

        pedido.setCliente(cliente);
        pedidoService.save(pedido);
        return "redirect:/pedido";
    }

    @PostMapping("/actualizar/{id}")
    public String editar(@PathVariable Long id, @ModelAttribute("pedido") Pedido pedido, @RequestParam("clienteId") Long clienteId){
        Cliente c = clienteService.read(clienteId).orElseThrow(()-> new RuntimeException("No se encontro el cliente"));

        pedido.setId_pedido(id);
        pedido.setCliente(c);

        pedidoService.update(pedido);
        return "redirect:/pedido";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id){
        pedidoService.delete(id);
        return "redirect:/pedido";
    }

}
