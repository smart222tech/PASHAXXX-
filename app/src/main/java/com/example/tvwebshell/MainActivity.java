package com.example.tvwebshell;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;

public class MainActivity extends Activity {

    // Пункты главного меню. Порядок важен: 0 - сайт, 1 - каталог, 2 - выход.
    private static final String[] ITEMS = {"Открыть сайт", "Каталог видео", "Выход"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);

        ListView list = findViewById(R.id.list);
        list.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, ITEMS));
        list.setOnItemClickListener((parent, view, pos, id) -> {
            if (pos == 0) {
                Intent i = new Intent(MainActivity.this, WebActivity.class);
                i.putExtra("url", Config.startUrl(MainActivity.this));
                startActivity(i);
            } else if (pos == 1) {
                startActivity(new Intent(MainActivity.this, CatalogActivity.class));
            } else {
                finish();
            }
        });
        list.requestFocus();
    }
}
