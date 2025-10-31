package com.example.miappfinanciera;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class HistorialAdapter extends RecyclerView.Adapter<HistorialAdapter.TransaccionViewHolder> {
    private List<Transaccion> transacciones;
    private Context context;

    public HistorialAdapter(List<Transaccion> transacciones, Context context) {
        this.transacciones = transacciones;
        this.context = context;
    }

    @NonNull
    @Override
    public TransaccionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.activity_historial, parent, false);
        return new TransaccionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TransaccionViewHolder holder, int position) {
        Transaccion transaccion = transacciones.get(position);

        NumberFormat nf = NumberFormat.getInstance(Locale.getDefault());
        nf.setGroupingUsed(true);
        nf.setMaximumFractionDigits(2);
        String montoFormateado = nf.format(transaccion.getMonto());

        holder.tvOrigen.setText(transaccion.getPanOrigen());
        holder.tvDestino.setText(transaccion.getPanDestino());
        holder.tvMonto.setText("$" + montoFormateado);
        holder.tvFecha.setText(transaccion.getFecha());
        holder.tvEstado.setText(transaccion.getEstado());

        int color = transaccion.getEstado().equals("EXITOSA") ?
                ContextCompat.getColor(context, R.color.green) :
                ContextCompat.getColor(context, R.color.red);

        holder.tvEstado.setTextColor(color);
        holder.tvMonto.setTextColor(color);
    }

    @Override
    public int getItemCount() {
        return transacciones.size();
    }

    public void actualizarDatos(List<Transaccion> nuevasTransacciones) {
        transacciones.clear();
        transacciones.addAll(nuevasTransacciones);
        notifyDataSetChanged();
    }

    public static class TransaccionViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrigen, tvDestino, tvMonto, tvFecha, tvEstado;

        public TransaccionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrigen = itemView.findViewById(R.id.tv_origen);
            tvDestino = itemView.findViewById(R.id.tv_destino);
            tvMonto = itemView.findViewById(R.id.tv_monto);
            tvFecha = itemView.findViewById(R.id.tv_fecha);
            tvEstado = itemView.findViewById(R.id.tv_estado);
        }
    }
}