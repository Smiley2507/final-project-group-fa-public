package rw.ac.auca.finalprojectgroupfa.dialogs;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import java.text.SimpleDateFormat;
import java.util.Locale;

import rw.ac.auca.finalprojectgroupfa.R;
import rw.ac.auca.finalprojectgroupfa.models.ConsultationRequest;

public class ConsultationDetailDialogFragment extends DialogFragment {

    private static final String ARG_CONSULTATION = "consultation";
    private ConsultationRequest consultation;

    public ConsultationDetailDialogFragment() {
        // Empty constructor
    }

    public static ConsultationDetailDialogFragment newInstance(ConsultationRequest request) {
        ConsultationDetailDialogFragment fragment = new ConsultationDetailDialogFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_CONSULTATION, request);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            consultation = (ConsultationRequest) getArguments().getSerializable(ARG_CONSULTATION);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.dialog_consultation_details, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView patientName = view.findViewById(R.id.patientName);
        TextView reason = view.findViewById(R.id.reason);
        TextView status = view.findViewById(R.id.status);
        TextView date = view.findViewById(R.id.date);
        Button closeButton = view.findViewById(R.id.closeButton);

        if (consultation != null) {
            patientName.setText(consultation.getPatientName());
            reason.setText("Reason: " + consultation.getReason());
            status.setText("Status: " + consultation.getStatus());

            // Format date if available
            if (consultation.getRequestedAt() != null) {
                SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
                date.setText("Date: " + sdf.format(consultation.getRequestedAt()));
            } else {
                date.setText("Date: N/A");
            }
        }

        closeButton.setOnClickListener(v -> dismiss());
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null) {
            int width = ViewGroup.LayoutParams.MATCH_PARENT;
            int height = ViewGroup.LayoutParams.WRAP_CONTENT;
            dialog.getWindow().setLayout(width, height);
        }
    }
}
