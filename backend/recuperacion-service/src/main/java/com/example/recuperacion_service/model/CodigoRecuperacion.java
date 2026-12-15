package com.example.recuperacion_service.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// Un codigo de recuperacion enviado a un correo.
// - codigoHash: SHA-256 del codigo (si alguien lee la base, no ve los codigos)
// - expiraEn: milisegundos; despues de esa hora el codigo ya no sirve
// - intentos: cuantas veces se escribio mal; al llegar al maximo el codigo se bloquea
// - usado: un codigo sirve una sola vez
@Entity
@Table(name = "codigo_recuperacion")
public class CodigoRecuperacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String email;

    @Column(name = "codigo_hash", nullable = false, length = 64)
    private String codigoHash;

    @Column(name = "creado_en", nullable = false)
    private long creadoEn;

    @Column(name = "expira_en", nullable = false)
    private long expiraEn;

    @Column(nullable = false)
    private int intentos;

    @Column(nullable = false)
    private boolean usado;

    public CodigoRecuperacion() {
    }

    public CodigoRecuperacion(String email, String codigoHash, long creadoEn, long expiraEn) {
        this.email = email;
        this.codigoHash = codigoHash;
        this.creadoEn = creadoEn;
        this.expiraEn = expiraEn;
        this.intentos = 0;
        this.usado = false;
    }

    public boolean vencido(long ahora) {
        return ahora > expiraEn;
    }

    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getCodigoHash() { return codigoHash; }
    public long getCreadoEn() { return creadoEn; }
    public long getExpiraEn() { return expiraEn; }
    public int getIntentos() { return intentos; }
    public boolean isUsado() { return usado; }

    public void sumarIntento() { this.intentos++; }
    public void marcarUsado() { this.usado = true; }
}
