package com.gestion.commande.dto;

// Ce qu'on envoie au service Paiement
public record PaiementRequest(Long commandeId, Double montant, String modePaiement) {}
