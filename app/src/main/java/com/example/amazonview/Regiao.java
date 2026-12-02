package com.example.amazonview;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "regioes")
public class Regiao {
    @PrimaryKey(autoGenerate = true)
    private long id;
    @NonNull
    private String nome;
    @NonNull
    private String estado;
    private int scoreRisco;
    private int sensoresAtivos;
    private String descricao;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    @NonNull
    public String getNome() {
        return nome;
    }

    public void setNome(@NonNull String nome) {
        this.nome = nome;
    }

    @NonNull
    public String getEstado() {
        return estado;
    }

    public void setEstado(@NonNull String estado) {
        this.estado = estado;
    }

    public int getScoreRisco() {
        return scoreRisco;
    }

    public void setScoreRisco(int scoreRisco) {
        this.scoreRisco = scoreRisco;
    }

    public int getSensoresAtivos() {
        return sensoresAtivos;
    }

    public void setSensoresAtivos(int sensoresAtivos) {
        this.sensoresAtivos = sensoresAtivos;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }
}
