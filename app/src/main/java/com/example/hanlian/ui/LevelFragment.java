package com.example.hanlian.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.RadioGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.hanlian.R;
import com.example.hanlian.data.LevelStore;

// Both pages have the HSK levels at the top. The dictionary also has all words and saved words.
public abstract class LevelFragment extends Fragment
        implements RadioGroup.OnCheckedChangeListener {
    private static final int[] BUTTONS = {R.id.btn_all, R.id.btn_level1, R.id.btn_level2,
            R.id.btn_level3, R.id.btn_level4, R.id.btn_level5, R.id.btn_level6, R.id.btn_saved};

    protected int level;
    protected LevelStore store;
    private RadioGroup group;

    protected abstract String getPageName();

    // Called when the page opens and when another level is chosen
    protected abstract void loadLevel();

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        store = new LevelStore(requireContext());
        group = view.findViewById(R.id.level_group);
    }

    @Override
    public void onResume() {
        super.onResume();
        level = store.getLevel(getPageName());
        group.check(BUTTONS[level]);
        group.setOnCheckedChangeListener(this);
        loadLevel();
    }

    @Override
    public void onPause() {
        group.setOnCheckedChangeListener(null);
        super.onPause();
    }

    @Override
    public void onCheckedChanged(RadioGroup group, int checkedId) {
        for (int i = 0; i < BUTTONS.length; i++) {
            if (BUTTONS[i] == checkedId) {
                level = i;
            }
        }
        store.setLevel(getPageName(), level);
        loadLevel();
    }
}
