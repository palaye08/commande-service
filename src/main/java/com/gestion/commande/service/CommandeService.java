package com.gestion.commande.service;

import com.gestion.commande.dto.PaiementRequest;
import com.gestion.commande.dto.PaiementResponse;
import com.gestion.commande.entity.Commande;
import com.gestion.commande.entity.StatutCommande;
import com.gestion.commande.repository.CommandeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CommandeService {

    private final CommandeRepository repository;
    private final PaiementClient paiementClient;

    public CommandeService(CommandeRepository repository, PaiementClient paiementClient) {
        this.repository = repository;
        this.paiementClient = paiementClient;
    }

    public List<Commande> findAll() {
        return repository.findAll();
    }

    public Commande findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Commande introuvable : " + id));
    }

    public Commande create(Commande commande) {
        commande.setId(null);
        commande.setStatut(StatutCommande.EN_ATTENTE);
        commande.setDateCommande(LocalDateTime.now());
        return repository.save(commande);
    }

    public Commande update(Long id, Commande data) {
        Commande commande = findById(id);
        commande.setClient(data.getClient());
        commande.setProduit(data.getProduit());
        commande.setQuantite(data.getQuantite());
        commande.setPrixUnitaire(data.getPrixUnitaire());
        return repository.save(commande);
    }

    public void delete(Long id) {
        repository.delete(findById(id));
    }

    // Appelle le microservice Paiement puis met la commande a PAYEE
    public PaiementResponse payer(Long id, String modePaiement) {
        Commande commande = findById(id);
        if (commande.getStatut() == StatutCommande.PAYEE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Commande deja payee");
        }
        PaiementResponse paiement;
        try {
            paiement = paiementClient.payer(
                    new PaiementRequest(commande.getId(), commande.getMontantTotal(), modePaiement));
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Service Paiement indisponible : " + e.getMessage());
        }
        commande.setStatut(StatutCommande.PAYEE);
        repository.save(commande);
        return paiement;
    }
}
