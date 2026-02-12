package com.techlabs.apdcl.adapters.report;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.techlabs.apdcl.databinding.LoadsReportLayoutBinding;
import com.techlabs.apdcl.models.report.LoadReport;

import java.util.List;

public class LoadsAdapter extends RecyclerView.Adapter<LoadsAdapter.ViewHolder>{

    private Context mainContext;
    private List<LoadReport.Output.Datum> loadReportList;

    public LoadsAdapter(Context mainContext, List<LoadReport.Output.Datum> loadReportList) {
        this.mainContext = mainContext;
        this.loadReportList = loadReportList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        LoadsReportLayoutBinding binding = LoadsReportLayoutBinding.inflate(layoutInflater, parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        LoadReport.Output.Datum item = loadReportList.get(position);
        holder.bindView(item);
    }

    @Override
    public int getItemCount() {
        return loadReportList.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {

        private LoadsReportLayoutBinding binding;

        public ViewHolder(@NonNull LoadsReportLayoutBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bindView(LoadReport.Output.Datum item) {

            binding.foldingCell.setOnClickListener(view -> {
//                binding.foldingCell.initialize(100, Color.BLUE, 4);
//                binding.foldingCell.initialize(30, 100, Color.DKGRAY, 4);
                binding.foldingCell.toggle(false);
                Toast.makeText(mainContext, "He", Toast.LENGTH_SHORT).show();
            });

//            binding.foldingCell.setOnClickListener(view -> {
//                binding.foldingCell.initialize(100, Color.BLUE, 3);
//                binding.foldingCell.initialize(30, 100, Color.DKGRAY, 3);
//                binding.foldingCell.toggle(false);
//            });


        }
    }

}
