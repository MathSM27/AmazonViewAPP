package com.example.amazonview;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CadastroActivity extends AppCompatActivity {
    public static final String EXTRA_ID = "regiao_id";
    private static final long SEM_ID = -1;
    private EditText edtNome, edtEstado, edtRisco, edtSensores, edtDescricao;
    private AppDataBase banco;
    private ExecutorService executor;
    private long id = SEM_ID;
    private Regiao regiaoAtual;
    private boolean carregando = false;

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_cadastro);
        edtNome = findViewById(R.id.edtNome);
        edtEstado = findViewById(R.id.edtEstado);
        edtRisco = findViewById(R.id.edtRisco);
        edtSensores = findViewById(R.id.edtSensores);
        edtDescricao = findViewById(R.id.edtDescricao);
        banco = AppDataBase.getDatabase(this);
        executor = Executors.newSingleThreadExecutor();
        id = getIntent().getLongExtra(EXTRA_ID, SEM_ID);
        if (id != SEM_ID) {
            ((TextView) findViewById(R.id.txtTituloFormulario)).setText(R.string.editar_regiao);
            carregarRegiao();
        }
        findViewById(R.id.btnSalvar).setOnClickListener(v -> salvar());
        findViewById(R.id.btnCancelar).setOnClickListener(v -> finish());
    }

    private void carregarRegiao() {
        carregando = true;
        findViewById(R.id.btnSalvar).setEnabled(false);
        executor.execute(() -> {
            Regiao encontrada = banco.RegiaoDao().buscarPorId(id);
            runOnUiThread(() -> {
                carregando = false;
                if (encontrada == null) {
                    Toast.makeText(this, R.string.regiao_nao_encontrada, Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }
                regiaoAtual = encontrada;
                edtNome.setText(encontrada.getNome());
                edtEstado.setText(encontrada.getEstado());
                edtRisco.setText(String.valueOf(encontrada.getScoreRisco()));
                edtSensores.setText(String.valueOf(encontrada.getSensoresAtivos()));
                edtDescricao.setText(encontrada.getDescricao());
                findViewById(R.id.btnSalvar).setEnabled(true);
            });
        });
    }

    private void salvar() {
        if (carregando) return;
        String nome = edtNome.getText().toString().trim();
        String estado = edtEstado.getText().toString().trim();
        String riscoTexto = edtRisco.getText().toString().trim();
        String sensoresTexto = edtSensores.getText().toString().trim();
        if (nome.isEmpty()) {
            edtNome.setError("Informe a região");
            edtNome.requestFocus();
            return;
        }
        if (estado.isEmpty()) {
            edtEstado.setError("Informe o estado");
            edtEstado.requestFocus();
            return;
        }
        if (riscoTexto.isEmpty()) {
            edtRisco.setError("Informe o risco (0 a 100)");
            edtRisco.requestFocus();
            return;
        }
        if (sensoresTexto.isEmpty()) {
            edtSensores.setError("Informe a quantidade de sensores");
            edtSensores.requestFocus();
            return;
        }
        int risco, sensores;
        try {
            risco = Integer.parseInt(riscoTexto);
            sensores = Integer.parseInt(sensoresTexto);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Preencha os campos numéricos corretamente", Toast.LENGTH_SHORT).show();
            return;
        }
        if (risco < 0 || risco > 100) {
            edtRisco.setError("O risco deve estar entre 0 e 100");
            edtRisco.requestFocus();
            return;
        }
        if (sensores < 0) {
            edtSensores.setError("Não pode ser negativo");
            edtSensores.requestFocus();
            return;
        }
        Regiao regiao = regiaoAtual == null ? new Regiao() : regiaoAtual;
        regiao.setNome(nome);
        regiao.setEstado(estado);
        regiao.setScoreRisco(risco);
        regiao.setSensoresAtivos(sensores);
        regiao.setDescricao(edtDescricao.getText().toString().trim());
        boolean editando = id != SEM_ID;
        findViewById(R.id.btnSalvar).setEnabled(false);
        executor.execute(() -> {
            if (editando) banco.RegiaoDao().atualizar(regiao);
            else banco.RegiaoDao().inserir(regiao);
            runOnUiThread(() -> {
                Toast.makeText(this, editando ? R.string.regiao_atualizada : R.string.regiao_cadastrada, Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
