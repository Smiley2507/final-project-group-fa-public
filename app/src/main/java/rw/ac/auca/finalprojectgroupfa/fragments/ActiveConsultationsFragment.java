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

public class ActiveConsultationsFragment extends Fragment {

    private DoctorDashboardViewModel doctorViewModel;
    private ConsultationRequestAdapter activeAdapter;
    private RecyclerView activeRecyclerView;
    private TextView emptyActiveText;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_active_consultations, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize views from the fragment's layout
        activeRecyclerView = view.findViewById(R.id.activeRecyclerView);
        emptyActiveText = view.findViewById(R.id.emptyActiveText);

        // Share the ViewModel with the Activity
        doctorViewModel = new ViewModelProvider(requireActivity()).get(DoctorDashboardViewModel.class);

        setupRecyclerView();
        observeViewModel();
    }

    private void setupRecyclerView() {
        // Use the activity as the listener for actions
        activeAdapter = new ConsultationRequestAdapter(null, (ConsultationRequestAdapter.OnConsultationActionListener) getActivity(), "doctor");
        activeRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        activeRecyclerView.setAdapter(activeAdapter);
    }

    private void observeViewModel() {
        // Observe active consultations
        doctorViewModel.getActiveConsultations().observe(getViewLifecycleOwner(), requests -> {
            if (requests != null && !requests.isEmpty()) {
                activeAdapter.setRequests(requests);
                emptyActiveText.setVisibility(View.GONE);
                activeRecyclerView.setVisibility(View.VISIBLE);
            } else {
                emptyActiveText.setVisibility(View.VISIBLE);
                activeRecyclerView.setVisibility(View.GONE);
            }
        });
    }
}
