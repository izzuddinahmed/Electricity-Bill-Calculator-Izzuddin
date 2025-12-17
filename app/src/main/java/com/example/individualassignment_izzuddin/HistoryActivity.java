package com.example.individualassignment_izzuddin;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class HistoryActivity extends AppCompatActivity {

    ListView listViewHistory;
    DatabaseHelper myDb;
    ArrayList<String> displayList;
    ArrayList<String> idList; // We need this to track which item is clicked

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        listViewHistory = findViewById(R.id.listViewHistory);
        myDb = new DatabaseHelper(this);
        displayList = new ArrayList<>();
        idList = new ArrayList<>();

        loadData();
    }

    private void loadData() {
        Cursor cursor = myDb.getAllData();

        if (cursor.getCount() == 0) {
            Toast.makeText(this, "No data found", Toast.LENGTH_SHORT).show();
            return;
        }

        // Loop through the database results
        while (cursor.moveToNext()) {
            // Get data from columns (0=id, 1=month, 5=final_cost)
            // Note: Check your DatabaseHelper for column order if this behaves oddly
            String id = cursor.getString(0);
            String month = cursor.getString(1);
            String finalCost = cursor.getString(5);

            // Format: "January - RM 30.50"
            String displayText = month + " - RM " + String.format("%.2f", Double.parseDouble(finalCost));

            displayList.add(displayText);
            idList.add(id);
        }

        // Display in the List
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, displayList);
        listViewHistory.setAdapter(adapter);

        // Handle clicks: Open Detail Page and pass the ID
        listViewHistory.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                String selectedId = idList.get(position);

                // Create Intent to go to DetailActivity
                Intent intent = new Intent(HistoryActivity.this, DetailActivity.class);

                // Pass the ID to the next screen so we know which row to fetch
                intent.putExtra("ID", selectedId);

                // Retrieve the raw data from DB again to pass it (or just pass ID and fetch there)
                // To keep it simple, let's just pass the ID and let DetailActivity handle the logic.
                startActivity(intent);
            }
        });
    }
}