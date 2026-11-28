package com.gestion.commande.dto;

import java.time.LocalDateTime;

// Ce que le service Paiement nous renvoie
public record PaiementResponse(Long id, Long commandeId, Double montant, String modePaiement,
                               String statut, LocalDateTime datePaiement) {}
