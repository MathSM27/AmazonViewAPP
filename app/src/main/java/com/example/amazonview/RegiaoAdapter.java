package com.example.amazonview;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class RegiaoAdapter extends RecyclerView.Adapter<RegiaoAdapter.RegiaoHolder> {
    public interface OnItemListener {
        void aoAbrir(Regiao regiao);
        void aoEditar(Regiao regiao);
        void aoExcluir(Regiao regiao);
    }
    private final List<Regiao> itens = new ArrayList<>();
    private final OnItemListener listener;
    public RegiaoAdapter(OnItemListener listener) { this.listener = listener; }
    public void atualizarDados(List<Regiao> novos) {
        itens.clear(); itens.addAll(novos); notifyDataSetChanged();
    }
    @NonNull @Override public RegiaoHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new RegiaoHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_regiao, parent, false));
    }
    @Override public void onBindViewHolder(@NonNull RegiaoHolder holder, int position) {
        Regiao regiao = itens.get(position);
        holder.nome.setText(regiao.getNome());
        holder.detalhes.setText(regiao.getEstado() + "  •  Risco: " + regiao.getScoreRisco() + "/100  •  Sensores: " + regiao.getSensoresAtivos());
        holder.itemView.setOnClickListener(v -> listener.aoAbrir(regiao));
        holder.ver.setOnClickListener(v -> listener.aoAbrir(regiao));
        holder.editar.setOnClickListener(v -> listener.aoEditar(regiao));
        holder.excluir.setOnClickListener(v -> listener.aoExcluir(regiao));
    }
    @Override public int getItemCount() { return itens.size(); }
    static class RegiaoHolder extends RecyclerView.ViewHolder {
        TextView nome, detalhes; Button ver, editar, excluir;
        RegiaoHolder(@NonNull View item) {
            super(item);
            nome = item.findViewById(R.id.txtItemNome);
            detalhes = item.findViewById(R.id.txtItemDetalhes);
            ver = item.findViewById(R.id.btnVer);
            editar = item.findViewById(R.id.btnEditar);
            excluir = item.findViewById(R.id.btnExcluir);
        }
    }
}
