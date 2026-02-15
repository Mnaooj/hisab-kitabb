package com.hisabkitab.ui;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.hisabkitab.R;
import com.hisabkitab.data.DBHelper;

public class ReportsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);
        DBHelper db = new DBHelper(this);
        PieChartView chart = findViewById(R.id.pieChart);
        chart.setData(db.categorySumsForExpenses());
    }
}
