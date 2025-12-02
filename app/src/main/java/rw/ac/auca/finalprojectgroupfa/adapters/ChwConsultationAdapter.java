package rw.ac.auca.finalprojectgroupfa.adapters;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import rw.ac.auca.finalprojectgroupfa.R;
import rw.ac.auca.finalprojectgroupfa.models.ConsultationRequest;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class ChwConsultationAdapter extends RecyclerView.Adapter<ChwConsultationAdapter.ViewHolder> {
    private List<ConsultationRequest> consultations;
    private final OnChwConsultationListener listener;
    private final SimpleDateFormat dateFormat;

    public interface OnChwConsultationListener {
        void onStartChat(ConsultationRequest request);
        void onViewDetails(ConsultationRequest request);
    }

    public ChwConsultationAdapter(List<ConsultationRequest> consultations, OnChwConsultationListener listener) {
        this.consultations = consultations;
        this.listener = listener;
        this.dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
    }

    public void setConsultations(List<ConsultationRequest> consultations) {
        this.consultations = consultations;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_consultation_request_chw, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ConsultationRequest request = consultations.get(position);
        holder.bind(request, listener);
    }

    @Override
    public int getItemCount() {
        return consultations != null ? consultations.size() : 0;
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView patientName, requestReason, requestDate, requestStatus;
        private final Button startChatButton;
        private final Context context;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            context = itemView.getContext();
            patientName = itemView.findViewById(R.id.patientName);
            requestReason = itemView.findViewById(R.id.requestReason);
            requestDate = itemView.findViewById(R.id.requestDate);
            requestStatus = itemView.findViewById(R.id.requestStatus);
            startChatButton = itemView.findViewById(R.id.startChatButton);
        }

        public void bind(final ConsultationRequest request, final OnChwConsultationListener listener) {
            patientName.setText("For: " + request.getPatientName());
            requestReason.setText(request.getReason());
            if (request.getRequestedAt() != null) {
                requestDate.setText("Requested: " + dateFormat.format(request.getRequestedAt()));
            }

            // Set status text and color, including sync indicator
            updateStatus(request.getStatus(), request.isSynced());

            // Allow CHW to start chat once the doctor has accepted (or while in-progress)
            String status = request.getStatus() != null ? request.getStatus().toLowerCase() : "pending";
            if ("accepted".equals(status) || "in-progress".equals(status)) {
                startChatButton.setVisibility(View.VISIBLE);
                startChatButton.setOnClickListener(v -> listener.onStartChat(request));
            } else {
                startChatButton.setVisibility(View.GONE);
            }

            itemView.setOnClickListener(v -> listener.onViewDetails(request));
        }

        private void updateStatus(String status, boolean isSynced) {
            if (status == null) status = "pending";
            // Append a tiny sync hint, e.g. "PENDING • OFFLINE" vs "APPROVED • SYNCED"
            String syncLabel = isSynced ? "SYNCED" : "OFFLINE";
            requestStatus.setText(status.toUpperCase() + " • " + syncLabel);

            int colorResId;
            switch (status.toLowerCase()) {
                case "approved":
                    colorResId = isSynced ? R.color.green : R.color.orange;
                    break;
                case "declined":
                    colorResId = R.color.red;
                    break;
                case "completed":
                    colorResId = isSynced ? R.color.dark_gray : R.color.orange;
                    break;
                case "pending":
                default:
                    colorResId = R.color.orange;
                    break;
            }
            requestStatus.setBackgroundColor(ContextCompat.getColor(context, colorResId));
        }
    }
}
