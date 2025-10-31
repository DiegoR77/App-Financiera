package com.example.miappfinanciera;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class TarjetaAdapter extends RecyclerView.Adapter<TarjetaAdapter.ViewHolder> {

    private List<ListElement> lista;
    private List<ListElement> listaOriginal;
    private OnItemClickListener listener;
    private List<ListElement> tarjetasSeleccionadas = new ArrayList<>();
    public interface OnItemClickListener {
        void onItemClick(ListElement tarjeta);
    }

    public TarjetaAdapter(List<ListElement> lista, OnItemClickListener listener) {
        this.lista = lista;
        this.listaOriginal = new ArrayList<>(lista);
        this.listener = listener;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView numero, nombre, fecha;
        ImageView logo;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            numero = itemView.findViewById(R.id.numero);
            nombre = itemView.findViewById(R.id.nombre);
            fecha = itemView.findViewById(R.id.fecha);
            logo = itemView.findViewById(R.id.logo);
        }

        public void bind(ListElement tarjeta, OnItemClickListener listener) {
            numero.setText(tarjeta.getNumero());
            nombre.setText(tarjeta.getTitular());
            fecha.setText(tarjeta.getVencimiento());
            logo.setImageResource(R.mipmap.visa2);

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onItemClick(tarjeta);
            });
        }
    }

    @NonNull
    @Override
    public TarjetaAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.activity_tarjeta, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull TarjetaAdapter.ViewHolder holder, int position) {
        ListElement tarjeta = lista.get(position);

        if (tarjetasSeleccionadas.contains(tarjeta)){
            holder.itemView.setAlpha(0.5f);
        }else{
            holder.itemView.setAlpha(1.0f);
        }
        holder.bind(lista.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    public void mostrarSolo(ListElement tarjeta) {
        lista.clear();
        lista.add(tarjeta);
        notifyDataSetChanged();
    }

    public void restaurarLista() {
        lista.clear();
        lista.addAll(listaOriginal);
        notifyDataSetChanged();
    }
    public void actualizarDatosCompletos(List<ListElement> nuevosDatos) {
        listaOriginal.clear();
        listaOriginal.addAll(nuevosDatos);
        restaurarLista();
    }

    public void seleccionarTarjeta(ListElement tarjeta){
        if (tarjetasSeleccionadas.size() < 2){
            tarjetasSeleccionadas.add(tarjeta);
            notifyDataSetChanged();
        }
    }

    public void deseleccionarTarjeta(ListElement tarjeta){
        tarjetasSeleccionadas.remove(tarjeta);
        notifyDataSetChanged();
    }

    public List<ListElement> getTarjetasSeleccionadas() {
        return tarjetasSeleccionadas;
    }

    public void limpiarSeleccion() {
        tarjetasSeleccionadas.clear();
        notifyDataSetChanged();
    }

}



