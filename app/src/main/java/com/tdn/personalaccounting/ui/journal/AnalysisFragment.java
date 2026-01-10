package com.tdn.personalaccounting.ui.journal;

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
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.persistance.CategorySummary;
import com.tdn.personalaccounting.viewmodel.JournalViewModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AnalysisFragment extends Fragment {

    private SummaryAdapter adapter;
    private JournalViewModel journalViewModel;

    public static AnalysisFragment newInstance() {
        return new AnalysisFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_analysis, container, false);
        RecyclerView recyclerView = view.findViewById(R.id.analysis_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new SummaryAdapter();
        recyclerView.setAdapter(adapter);
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        journalViewModel = new ViewModelProvider(requireActivity()).get(JournalViewModel.class);

        journalViewModel.getCategorySummaries().observe(getViewLifecycleOwner(), summaries -> {
            if (summaries != null) {
                adapter.setSummaries(summaries);
            }
        });
    }

    private static class SummaryAdapter extends RecyclerView.Adapter<SummaryAdapter.ViewHolder> {
        private List<CategorySummary> summaries = new ArrayList<>();

        void setSummaries(List<CategorySummary> summaries) {
            this.summaries = summaries;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_category_summary, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            CategorySummary summary = summaries.get(position);
            holder.nameText.setText(summary.getCategoryName());
            holder.totalText.setText(String.format(Locale.getDefault(), "$%.2f", summary.getTotalAmount()));
        }

        @Override
        public int getItemCount() {
            return summaries.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView nameText;
            TextView totalText;

            ViewHolder(View view) {
                super(view);
                nameText = view.findViewById(R.id.category_name_text);
                totalText = view.findViewById(R.id.category_total_text);
            }
        }
    }
}
