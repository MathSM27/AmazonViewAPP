package com.example.amazonview;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface RegiaoDao {
    @Insert
    long inserir(Regiao regiao);

    @Query("SELECT * FROM regioes ORDER BY nome COLLATE NOCASE ASC")
    List<Regiao> listarTodas();

    @Query("SELECT * FROM regioes WHERE id = :id LIMIT 1")
    Regiao buscarPorId(long id);

    @Update
    int atualizar(Regiao regiao);

    @Delete
    int excluir(Regiao regiao);
}
