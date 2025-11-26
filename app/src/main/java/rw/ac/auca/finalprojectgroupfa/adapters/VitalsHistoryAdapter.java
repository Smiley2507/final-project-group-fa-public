package rw.ac.auca.finalprojectgroupfa.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import rw.ac.auca.finalprojectgroupfa.R;
import rw.ac.auca.finalprojectgroupfa.models.ObservationDraft;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class VitalsHistoryAdapter extends RecyclerView.Adapter<VitalsHistoryAdapter.VitalsViewHolder> {

    // --- FIX: Use only ONE list variable ---
    private List<ObservationDraft> observations;
    private final SimpleDateFormat dateFormat;
    private final OnVitalsClickListener listener;

    public interface OnVitalsClickListener {
        void onVitalsClick(ObservationDraft observation);
        void onVitalsLongClick(ObservationDraft observation);
    }

    public VitalsHistoryAdapter(List<ObservationDraft> observations, OnVitalsClickListener listener) {
        this.observations = observations;
        this.listener = listener;
        this.dateFormat = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
    }

    // --- FIX: This is the only setter method you need. Renamed from setObservations to setVitals for consistency. ---
    public void setVitals(List<ObservationDraft> newVitals) {
        this.observations = newVitals;
        notifyDataSetChanged(); // Tell the RecyclerView to refresh itself
    }

    @NonNull
    @Override
    public VitalsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_vitals_history, parent, false);
        return new VitalsViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VitalsViewHolder holder, int position) {
        ObservationDraft observation = observations.get(position);
        holder.bind(observation, listener);
    }

    @Override
    public int getItemCount() {
        return observations != null ? observations.size() : 0;
    }

    class VitalsViewHolder extends RecyclerView.ViewHolder {
        // ... all your ViewHolder code is correct and remains unchanged ...
        private TextView dateText;
        private TextView vitalsSummaryText;
        private TextView syncStatusText;
        private TextView symptomsText;

        public VitalsViewHolder(@NonNull View itemView) {
            super(itemView);
            dateText = itemView.findViewById(R.id.dateText);
            vitalsSummaryText = itemView.findViewById(R.id.vitalsSummaryText);
            syncStatusText = itemView.findViewById(R.id.syncStatusText);
            symptomsText = itemView.findViewById(R.id.symptomsText);
        }

        public void bind(ObservationDraft observation, OnVitalsClickListener listener) {
            // Your bind logic is correct.
            dateText.setText(dateFormat.format(observation.getRecordedAt()));

            String summary = String.format(Locale.getDefault(),
                    "Temp: %.1f°C | BP: %d/%d | HR: %d bpm | RR: %d",
                    observation.getTemperature(),
                    observation.getSystolicBP(),
                    observation.getDiastolicBP(),
                    observation.getHeartRate(),
                    observation.getRespiratoryRate());
            vitalsSummaryText.setText(summary);

            if (observation.isSynced()) {
                syncStatusText.setText("Synced");
                syncStatusText.setBackgroundColor(itemView.getContext().getColor(R.color.green));
            } else {
                syncStatusText.setText("Offline");
                syncStatusText.setBackgroundColor(itemView.getContext().getColor(R.color.orange));
            }

            if (observation.getSymptoms() != null && !observation.getSymptoms().isEmpty()) {
                symptomsText.setText("Symptoms: " + observation.getSymptoms());
                symptomsText.setVisibility(View.VISIBLE);
            } else {
                symptomsText.setVisibility(View.GONE);
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onVitalsClick(observation);
            });

            itemView.setOnLongClickListener(v -> {
                if (listener != null) listener.onVitalsLongClick(observation);
                return true;
            });
        }
    }
}
