package com.gestion.commande.controller;

import com.gestion.commande.dto.PaiementResponse;
import com.gestion.commande.entity.Commande;
import com.gestion.commande.service.CommandeService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/commandes")
public class CommandeController {

    private final CommandeService service;

    public CommandeController(CommandeService service) {
        this.service = service;
    }

    @GetMapping
    public List<Commande> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public Commande findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Commande create(@RequestBody Commande commande) {
        return service.create(commande);
    }

    @PutMapping("/{id}")
    public Commande update(@PathVariable Long id, @RequestBody Commande commande) {
        return service.update(id, commande);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    // Exemple : POST /api/commandes/1/payer?mode=WAVE
    @PostMapping("/{id}/payer")
    public PaiementResponse payer(@PathVariable Long id, @RequestParam(defaultValue = "ESPECES") String mode) {
        return service.payer(id, mode);
    }
}
