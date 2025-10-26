package com.example.cambalacheapp.parcial2.LM22040;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;

import java.util.List;

public class CambalacheAdapter extends RecyclerView.Adapter<CambalacheAdapter.CambalacheViewHolder> {

    private List<Cambalache> cambalaches;
    private OnCambalacheClickListener clickListener;

    public interface OnCambalacheClickListener {
        void onCambalacheClick(Cambalache cambalache);
    }

    public CambalacheAdapter(List<Cambalache> cambalaches, OnCambalacheClickListener clickListener) {
        this.cambalaches = cambalaches;
        this.clickListener = clickListener;
    }

    @NonNull
    @Override
    public CambalacheViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cambalache, parent, false);
        return new CambalacheViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CambalacheViewHolder holder, int position) {
        Cambalache cambalache = cambalaches.get(position);
        holder.bind(cambalache);
    }

    @Override
    public int getItemCount() {
        return cambalaches.size();
    }

    public void updateCambalaches(List<Cambalache> newCambalaches) {
        this.cambalaches = newCambalaches;
        notifyDataSetChanged();
    }

    class CambalacheViewHolder extends RecyclerView.ViewHolder {
        private TextView textViewTitulo;
        private TextView textViewDescripcion;
        private TextView textViewUbicacion;
        private TextView textViewUsuario;
        private Chip chipCategoria;

        public CambalacheViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewTitulo = itemView.findViewById(R.id.textViewTitulo);
            textViewDescripcion = itemView.findViewById(R.id.textViewDescripcion);
            textViewUbicacion = itemView.findViewById(R.id.textViewUbicacion);
            textViewUsuario = itemView.findViewById(R.id.textViewUsuario);
            chipCategoria = itemView.findViewById(R.id.chipCategoria);

            itemView.setOnClickListener(v -> {
                if (clickListener != null) {
                    clickListener.onCambalacheClick(cambalaches.get(getAdapterPosition()));
                }
            });
        }

        public void bind(Cambalache cambalache) {
            textViewTitulo.setText(cambalache.getTitulo());
            textViewDescripcion.setText(cambalache.getDescripcion());
            textViewUbicacion.setText(cambalache.getUbicacion());
            textViewUsuario.setText(cambalache.getUsuarioNombre());
            chipCategoria.setText("Oferta");
        }
    }
}
