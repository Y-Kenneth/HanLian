package com.example.hanlian.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.hanlian.R;

// The answer sheet, a tap goes to the question
public class SheetFragment extends Fragment implements SheetAdapter.OnItemClickListener {
    private static final int COLUMNS = 2;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_sheet, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        PaperActivity activity = (PaperActivity) requireActivity();
        SheetAdapter adapter = new SheetAdapter(activity.getPaper(), this);
        GridLayoutManager layoutManager = new GridLayoutManager(getContext(), COLUMNS);
        layoutManager.setSpanSizeLookup(adapter.getSpanSizes(COLUMNS));
        RecyclerView recyclerView = view.findViewById(R.id.recycler_sheet);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(adapter);
    }

    @Override
    public void onItemClick(int position) {
        ((PaperActivity) requireActivity()).showPage(position);
    }
}
