package com.example.amazonview;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DetalheActivity extends AppCompatActivity {
    public static final String EXTRA_ID = "regiao_id";
    private long id;
    private AppDataBase banco;
    private ExecutorService executor;
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.sensores);
        id = getIntent().getLongExtra(EXTRA_ID, -1);
        banco = AppDataBase.getDatabase(this);
        executor = Executors.newSingleThreadExecutor();
        findViewById(R.id.btnVoltar).setOnClickListener(v -> finish());
        findViewById(R.id.btnEditar).setOnClickListener(v -> {
            Intent i = new Intent(this, CadastroActivity.class);
            i.putExtra(CadastroActivity.EXTRA_ID, id); startActivity(i);
        });
    }
    @Override protected void onResume() { super.onResume(); carregar(); }
    private void carregar() {
        executor.execute(() -> {
            Regiao r = banco.RegiaoDao().buscarPorId(id);
            runOnUiThread(() -> {
                if (r == null) { Toast.makeText(this, R.string.regiao_nao_encontrada, Toast.LENGTH_SHORT).show(); finish(); return; }
                ((TextView)findViewById(R.id.NomeRegiao)).setText(r.getNome());
                ((TextView)findViewById(R.id.txtEstado)).setText(r.getEstado());
                ((TextView)findViewById(R.id.txtRisco)).setText(r.getScoreRisco() + "/100");
                ((TextView)findViewById(R.id.txtSensores)).setText(String.valueOf(r.getSensoresAtivos()));
                ((TextView)findViewById(R.id.txtDescricao)).setText(r.getDescricao().isEmpty() ? "Sem descrição cadastrada" : r.getDescricao());
            });
        });
    }
    @Override protected void onDestroy() { super.onDestroy(); executor.shutdown(); }
}
