package com.example.databank;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.databank.databinding.ActivityManageCategoriesBinding;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;

public class ManageCategoriesActivity extends AppCompatActivity implements CategoryAdapter.OnCategoryDeleteListener {
    private DatabaseHelper db;
    private List<Category> categories;
    private CategoryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityManageCategoriesBinding binding = ActivityManageCategoriesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = new DatabaseHelper(this);
        categories = new ArrayList<>();

        loadCategories();

        RecyclerView recyclerView = binding.categoriesRecyclerView;
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CategoryAdapter(this, categories, this);
        recyclerView.setAdapter(adapter);

        TextInputLayout inputLayout = binding.textInputNewCategory;
        TextInputEditText inputEditText = binding.newCategoryInput;
        Button addButton = binding.addCategoryButton;

        addButton.setOnClickListener(v -> {
            if (inputEditText.getText() == null) return;
            String name = inputEditText.getText().toString().trim();

            if (name.isEmpty()) {
                inputLayout.setError(getString(R.string.enter_category_name));
                return;
            }

            inputLayout.setError(null);

            long id = db.addCategory(name);

            if (id != -1) {
                categories.add(new Category((int) id, name));
                adapter.notifyItemInserted(categories.size() - 1);
                inputEditText.setText("");
                Toast.makeText(this, getString(R.string.added_category, name), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadCategories() {
        categories.clear();
        categories.addAll(db.getAllCategories());
    }

    @Override
    public void onCategoryDelete(int position, int categoryId) {
        db.deleteCategory(categoryId);
        categories.remove(position);
        adapter.notifyItemRemoved(position);
        Toast.makeText(this, R.string.deleted_category, Toast.LENGTH_SHORT).show();
    }
}
