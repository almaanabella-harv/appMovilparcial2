package com.example.parcial2;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;

/**
 * ManageActivity - Pantalla de Gestión de Registros/Notas
 *
 * REQUISITO PRINCIPAL DEL FINAL:
 * Esta pantalla permite interactuar con los datos guardados:
 * - Editar registros existentes (modifica el texto en la DB)
 * - Eliminar registros (borra de la DB con confirmación)
 * - Marcar como favorito (cambia el estado en la DB)
 *
 * Todos los cambios persisten en la base de datos SQLite.
 */
public class ManageActivity extends AppCompatActivity {

    private RecyclerView rvRecords;
    private TextView tvRecordCount, tvEmptyMessage;
    private ImageButton btnBack;
    private Button btnShowFavorites;
    private DBHelper dbHelper;
    private RecordAdapter adapter;
    private List<Record> recordsList;
    private boolean showingOnlyFavorites = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage);

        // Inicializar DBHelper
        dbHelper = new DBHelper(this);

        // Conectar vistas
        rvRecords = findViewById(R.id.rvRecords);
        tvRecordCount = findViewById(R.id.tvRecordCount);
        tvEmptyMessage = findViewById(R.id.tvEmptyMessage);
        btnBack = findViewById(R.id.btnBack);
        btnShowFavorites = findViewById(R.id.btnShowFavorites);

        // Configurar RecyclerView
        recordsList = new ArrayList<>();
        adapter = new RecordAdapter(recordsList);
        rvRecords.setLayoutManager(new LinearLayoutManager(this));
        rvRecords.setAdapter(adapter);

        // Botón volver
        btnBack.setOnClickListener(v -> finish());

        // Botón filtrar favoritos
        btnShowFavorites.setOnClickListener(v -> toggleFavoritesFilter());

        // Cargar registros
        loadRecords();
    }

    /**
     * Carga todos los registros desde la base de datos y los muestra en la lista.
     */
    private void loadRecords() {
        recordsList.clear();

        Cursor cursor;
        if (showingOnlyFavorites) {
            cursor = dbHelper.getFavoriteRecords();
        } else {
            cursor = dbHelper.getAllRecordsWithFavorites();
        }

        if (cursor != null && cursor.moveToFirst()) {
            do {
                int idIndex = cursor.getColumnIndex("id");
                int textIndex = cursor.getColumnIndex("texto");
                int dateIndex = cursor.getColumnIndex("fecha");
                int favIndex = cursor.getColumnIndex("favorito");

                if (idIndex != -1 && textIndex != -1 && dateIndex != -1 && favIndex != -1) {
                    int id = cursor.getInt(idIndex);
                    String text = cursor.getString(textIndex);
                    String date = cursor.getString(dateIndex);
                    boolean isFavorite = cursor.getInt(favIndex) == 1;

                    recordsList.add(new Record(id, text, date, isFavorite));
                }
            } while (cursor.moveToNext());

            cursor.close();
        }

        // Actualizar UI
        adapter.notifyDataSetChanged();
        updateRecordCount();

        // Mostrar mensaje si no hay registros
        if (recordsList.isEmpty()) {
            tvEmptyMessage.setVisibility(View.VISIBLE);
            rvRecords.setVisibility(View.GONE);
        } else {
            tvEmptyMessage.setVisibility(View.GONE);
            rvRecords.setVisibility(View.VISIBLE);
        }
    }

    /**
     * Actualiza el contador de registros en la UI.
     */
    private void updateRecordCount() {
        String text = showingOnlyFavorites ?
                "Favoritos: " + recordsList.size() :
                "Total de notas: " + recordsList.size();
        tvRecordCount.setText(text);
    }

    /**
     * Alterna entre mostrar todos los registros o solo favoritos.
     */
    private void toggleFavoritesFilter() {
        showingOnlyFavorites = !showingOnlyFavorites;
        btnShowFavorites.setText(showingOnlyFavorites ? "Ver Todas" : "Ver Favoritos");
        loadRecords();
    }

    /**
     * Muestra un diálogo para editar un registro.
     */
    private void showEditDialog(Record record) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(R.string.edit_dialog_title);

        // Crear EditText para el diálogo
        final EditText input = new EditText(this);
        input.setText(record.getText());
        input.selectAll();
        builder.setView(input);

        builder.setPositiveButton(R.string.btn_update, (dialog, which) -> {
            String newText = input.getText().toString().trim();
            if (!newText.isEmpty()) {
                boolean success = dbHelper.updateRecord(record.getId(), newText);
                if (success) {
                    Toast.makeText(this, R.string.success_update, Toast.LENGTH_SHORT).show();
                    loadRecords();
                } else {
                    Toast.makeText(this, R.string.error_update, Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "El texto no puede estar vacío", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton(R.string.btn_cancel, (dialog, which) -> dialog.cancel());
        builder.show();
    }

    /**
     * Muestra un diálogo de confirmación antes de eliminar un registro.
     */
    private void showDeleteDialog(Record record) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_dialog_title)
                .setMessage(R.string.delete_dialog_message)
                .setPositiveButton(R.string.btn_confirm, (dialog, which) -> {
                    boolean success = dbHelper.deleteRecord(record.getId());
                    if (success) {
                        Toast.makeText(this, R.string.success_delete, Toast.LENGTH_SHORT).show();
                        loadRecords();
                    } else {
                        Toast.makeText(this, R.string.error_delete, Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    /**
     * Marca o desmarca un registro como favorito.
     */
    private void toggleFavorite(Record record) {
        boolean success = dbHelper.toggleFavorite(record.getId());
        if (success) {
            Toast.makeText(this, R.string.success_favorite, Toast.LENGTH_SHORT).show();
            loadRecords();
        } else {
            Toast.makeText(this, "Error al cambiar favorito", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRecords();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }

    // ========== CLASE INTERNA: Record ==========

    /**
     * Clase simple para representar un registro/nota.
     */
    private static class Record {
        private int id;
        private String text;
        private String date;
        private boolean isFavorite;

        public Record(int id, String text, String date, boolean isFavorite) {
            this.id = id;
            this.text = text;
            this.date = date;
            this.isFavorite = isFavorite;
        }

        public int getId() { return id; }
        public String getText() { return text; }
        public String getDate() { return date; }
        public boolean isFavorite() { return isFavorite; }
    }

    // ========== CLASE INTERNA: RecordAdapter ==========

    /**
     * Adapter para el RecyclerView que muestra la lista de registros.
     */
    private class RecordAdapter extends RecyclerView.Adapter<RecordAdapter.ViewHolder> {

        private List<Record> records;

        public RecordAdapter(List<Record> records) {
            this.records = records;
        }

        @Override
        public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_record, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            Record record = records.get(position);
            holder.bind(record);
        }

        @Override
        public int getItemCount() {
            return records.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvText, tvDate;
            ImageView ivFavorite;
            Button btnEdit, btnDelete, btnFavorite;

            public ViewHolder(View itemView) {
                super(itemView);
                tvText = itemView.findViewById(R.id.tvText);
                tvDate = itemView.findViewById(R.id.tvDate);
                ivFavorite = itemView.findViewById(R.id.ivFavorite);
                btnEdit = itemView.findViewById(R.id.btnEdit);
                btnDelete = itemView.findViewById(R.id.btnDelete);
                btnFavorite = itemView.findViewById(R.id.btnFavorite);
            }

            public void bind(Record record) {
                tvText.setText(record.getText());
                tvDate.setText(record.getDate());

                // Mostrar estrella si es favorito
                if (record.isFavorite()) {
                    ivFavorite.setVisibility(View.VISIBLE);
                } else {
                    ivFavorite.setVisibility(View.GONE);
                }

                // Botón editar
                btnEdit.setOnClickListener(v -> showEditDialog(record));

                // Botón eliminar
                btnDelete.setOnClickListener(v -> showDeleteDialog(record));

                // Botón favorito
                btnFavorite.setOnClickListener(v -> toggleFavorite(record));
            }
        }
    }
}