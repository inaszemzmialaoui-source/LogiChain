package com.logichain.dto;

import java.util.List;

public class ResultatRappelDto {
    private final List<ClientImpacteDto> clients;
    private final int nombreLots;
    private final long tempsRechercheMs;

    public ResultatRappelDto(List<ClientImpacteDto> clients, int nombreLots, long tempsRechercheMs) {
        this.clients = clients; this.nombreLots = nombreLots; this.tempsRechercheMs = tempsRechercheMs;
    }

    public List<ClientImpacteDto> getClients() { return clients; }
    public int getNombreClients() { return clients.size(); }
    public int getNombreLots() { return nombreLots; }
    public long getTempsRechercheMs() { return tempsRechercheMs; }
}