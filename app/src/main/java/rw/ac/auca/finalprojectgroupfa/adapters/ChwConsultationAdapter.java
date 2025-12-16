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
    private final String userRole;

    public interface OnChwConsultationListener {
        void onStartChat(ConsultationRequest request);

        void onViewDetails(ConsultationRequest request);
    }

    public ChwConsultationAdapter(List<ConsultationRequest> consultations, OnChwConsultationListener listener,
            String userRole) {
        this.consultations = consultations;
        this.listener = listener;
        this.userRole = userRole;
        this.dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
    }

    public void setConsultations(List<ConsultationRequest> consultations) {
        this.consultations = consultations;
        notifyDataSetChanged();
    }

    public List<ConsultationRequest> getConsultations() {
        return consultations;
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
        holder.bind(request, listener, userRole);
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

        public void bind(final ConsultationRequest request, final OnChwConsultationListener listener, String userRole) {
            patientName.setText("For: " + request.getPatientName());
            requestReason.setText(request.getReason());
            if (request.getRequestedAt() != null) {
                requestDate.setText("Requested: " + dateFormat.format(request.getRequestedAt()));
            }

            // Set status text and color
            updateStatus(request.getStatus());

            // Allow CHW to start chat once the doctor has accepted (or while in-progress)
            // But hide if user is Doctor (doctor doesn't start chat from here, usually)
            String status = request.getStatus() != null ? request.getStatus().toLowerCase() : "pending";
            boolean isChattable = "accepted".equals(status) || "in-progress".equals(status);

            if (isChattable && !"doctor".equalsIgnoreCase(userRole)) {
                startChatButton.setVisibility(View.VISIBLE);
                startChatButton.setOnClickListener(v -> listener.onStartChat(request));
            } else {
                startChatButton.setVisibility(View.GONE);
            }

            itemView.setOnClickListener(v -> listener.onViewDetails(request));
        }

        private void updateStatus(String status) {
            if (status == null)
                status = "pending";

            requestStatus.setText(status.toUpperCase());

            int colorResId;
            switch (status.toLowerCase()) {
                case "accepted":
                case "in-progress":
                    colorResId = R.color.green;
                    break;
                case "revoked":
                    colorResId = R.color.red;
                    break;
                case "completed":
                    colorResId = R.color.dark_gray;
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
