package com.example.fotometadatosapp;

import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.util.List;

public class FotoAdapter extends RecyclerView.Adapter<FotoAdapter.FotoViewHolder> {

    private List<File> fotos;
    private OnFotoBorradaListener listener;

    public interface OnFotoBorradaListener {
        void onFotoBorrada();
    }

    public FotoAdapter(List<File> fotos, OnFotoBorradaListener listener) {
        this.fotos = fotos;
        this.listener = listener;
    }

    public void setFotos(List<File> nuevasFotos) {
        this.fotos = nuevasFotos;
    }

    @NonNull
    @Override
    public FotoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_foto, parent, false);
        return new FotoViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull FotoViewHolder holder, int position) {
        File foto = fotos.get(position);
        holder.imageView.setImageBitmap(BitmapFactory.decodeFile(foto.getAbsolutePath()));

        holder.btnBorrar.setOnClickListener(v -> {
            if (foto.delete()) {
                fotos.remove(position);
                notifyItemRemoved(position);
                listener.onFotoBorrada();
            }
        });
    }

    @Override
    public int getItemCount() {
        return fotos.size();
    }

    static class FotoViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        Button btnBorrar;

        public FotoViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.itemImageView);
            btnBorrar = itemView.findViewById(R.id.btnBorrarFoto);
        }
    }
}