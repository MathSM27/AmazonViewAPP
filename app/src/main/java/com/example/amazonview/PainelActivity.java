package com.example.amazonview;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PainelActivity extends AppCompatActivity {
    private AppDataBase banco;
    private ExecutorService executor;
    private RegiaoAdapter adapter;
    private TextView txtVazio, txtSensores, txtAlertas;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.tabela);
        banco = AppDataBase.getDatabase(this);
        executor = Executors.newSingleThreadExecutor();
        txtVazio = findViewById(R.id.txtVazio);
        txtSensores = findViewById(R.id.txtTotalSensores);
        txtAlertas = findViewById(R.id.txtTotalAlertas);
        RecyclerView lista = findViewById(R.id.recyclerRegioes);
        lista.setLayoutManager(new LinearLayoutManager(this));
        lista.setNestedScrollingEnabled(false);
        adapter = new RegiaoAdapter(new RegiaoAdapter.OnItemListener() {
            @Override public void aoAbrir(Regiao r) {
                Intent i = new Intent(PainelActivity.this, DetalheActivity.class);
                i.putExtra(DetalheActivity.EXTRA_ID, r.getId()); startActivity(i);
            }
            @Override public void aoEditar(Regiao r) {
                Intent i = new Intent(PainelActivity.this, CadastroActivity.class);
                i.putExtra(CadastroActivity.EXTRA_ID, r.getId()); startActivity(i);
            }
            @Override public void aoExcluir(Regiao r) { confirmarExclusao(r); }
        });
        lista.setAdapter(adapter);
        findViewById(R.id.btnNovaRegiao).setOnClickListener(v ->
                startActivity(new Intent(this, CadastroActivity.class)));
    }
    @Override protected void onResume() { super.onResume(); carregarRegioes(); }
    private void carregarRegioes() {
        executor.execute(() -> {
            List<Regiao> regioes = banco.RegiaoDao().listarTodas();
            long sensores = 0, alertas = 0;
            for (Regiao r : regioes) { sensores += r.getSensoresAtivos(); if (r.getScoreRisco() >= 70) alertas++; }
            final long totalSensores = sensores, totalAlertas = alertas;
            runOnUiThread(() -> {
                adapter.atualizarDados(regioes);
                txtSensores.setText(String.valueOf(totalSensores));
                txtAlertas.setText(String.valueOf(totalAlertas));
                txtVazio.setVisibility(regioes.isEmpty() ? View.VISIBLE : View.GONE);
            });
        });
    }
    private void confirmarExclusao(Regiao r) {
        new AlertDialog.Builder(this).setTitle("Excluir região?")
                .setMessage("Deseja excluir " + r.getNome() + "?")
                .setPositiveButton("Excluir", (dialog, which) -> executor.execute(() -> {
                    banco.RegiaoDao().excluir(r);
                    runOnUiThread(() -> { Toast.makeText(this, "Região excluída", Toast.LENGTH_SHORT).show(); carregarRegioes(); });
                })).setNegativeButton("Cancelar", null).show();
    }
    @Override protected void onDestroy() { super.onDestroy(); executor.shutdown(); }
}
