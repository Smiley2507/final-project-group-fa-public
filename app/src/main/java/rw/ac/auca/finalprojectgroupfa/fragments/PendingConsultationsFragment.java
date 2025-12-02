package rw.ac.auca.finalprojectgroupfa.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import rw.ac.auca.finalprojectgroupfa.R;
import rw.ac.auca.finalprojectgroupfa.adapters.ConsultationRequestAdapter;
import rw.ac.auca.finalprojectgroupfa.viewmodels.DoctorDashboardViewModel;

public class PendingConsultationsFragment extends Fragment {

    private DoctorDashboardViewModel doctorViewModel;
    private ConsultationRequestAdapter pendingAdapter;
    private RecyclerView pendingRecyclerView;
    private TextView emptyPendingText;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_pending_consultations, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize views from the fragment's layout
        pendingRecyclerView = view.findViewById(R.id.pendingRecyclerView);
        emptyPendingText = view.findViewById(R.id.emptyPendingText);

        // The ViewModel is shared with the Activity
        doctorViewModel = new ViewModelProvider(requireActivity()).get(DoctorDashboardViewModel.class);

        setupRecyclerView();
        observeViewModel();
    }

    private void setupRecyclerView() {
        // Use the activity as the listener for actions
        pendingAdapter = new ConsultationRequestAdapter(null, (ConsultationRequestAdapter.OnConsultationActionListener) getActivity(), "doctor");
        pendingRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        pendingRecyclerView.setAdapter(pendingAdapter);
    }

    private void observeViewModel() {
        // Observe pending requests
        doctorViewModel.getPendingRequests().observe(getViewLifecycleOwner(), requests -> {
            if (requests != null && !requests.isEmpty()) {
                pendingAdapter.setRequests(requests);
                emptyPendingText.setVisibility(View.GONE);
                pendingRecyclerView.setVisibility(View.VISIBLE);
            } else {
                emptyPendingText.setVisibility(View.VISIBLE);
                pendingRecyclerView.setVisibility(View.GONE);
            }
        });
    }
}
