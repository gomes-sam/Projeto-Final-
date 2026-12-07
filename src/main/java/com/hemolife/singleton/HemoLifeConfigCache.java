package com.hemolife.singleton;

public final class HemoLifeConfigCache {
    private static HemoLifeConfigCache instancia;

    private final String ambiente;
    private final String remetente;

    private HemoLifeConfigCache() {
        this.ambiente = "PRODUCAO";
        this.remetente = "HemoLife";
    }

    public static synchronized HemoLifeConfigCache getInstancia() {
        if (instancia == null) {
            instancia = new HemoLifeConfigCache();
        }
        return instancia;
    }

    public String getAmbiente() {
        return ambiente;
    }

    public String getRemetente() {
        return remetente;
    }
}
