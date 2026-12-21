package com.example.tvwebshell;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.util.ArrayList;
import java.util.List;

/** Каталог: читает источники из config.json и выводит найденные ссылки списком. */
public class CatalogActivity extends Activity {

    private final List<String> titles = new ArrayList<>();
    private final List<String> links = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);

        ListView list = findViewById(R.id.list);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, titles);
        list.setAdapter(adapter);
        list.setOnItemClickListener((parent, view, pos, id) -> {
            if (pos < 0 || pos >= links.size() || links.get(pos).isEmpty()) {
                Toast.makeText(CatalogActivity.this, "Нет ссылки для этого пункта", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent i = new Intent(CatalogActivity.this, WebActivity.class);
            i.putExtra("url", links.get(pos));
            startActivity(i);
        });

        titles.add("Загрузка...");
        links.add("");
        adapter.notifyDataSetChanged();
        new Thread(this::loadAll).start();
    }

    private void loadAll() {
        final List<String> newTitles = new ArrayList<>();
        final List<String> newLinks = new ArrayList<>();

        JSONArray sources = Config.sources(this);
        if (sources == null) {
            newTitles.add("В config.json нет блока sources");
            newLinks.add("");
        } else {
            for (int i = 0; i < sources.length(); i++) {
                JSONObject src = sources.optJSONObject(i);
                if (src == null || !src.optBoolean("enabled", true)) continue;
                String name = src.optString("name", "Источник");
                try {
                    Document doc = Jsoup.connect(src.getString("start_url"))
                            .userAgent("Mozilla/5.0")
                            .timeout(15000)
                            .get();
                    Elements items = doc.select(src.optString("item_selector", "div"));
                    int added = 0;
                    for (Element item : items) {
                        Element t = item.selectFirst(src.optString("title_selector", "a"));
                        Element l = item.selectFirst(src.optString("link_selector", "a"));
                        if (t == null || l == null) continue;
                        String href = l.absUrl("href");
                        if (href.isEmpty()) continue;
                        newTitles.add(name + ": " + t.text());
                        newLinks.add(href);
                        added++;
                    }
                    Log.i("TVWebShell", "Catalog: " + name + " найдено=" + added);
                } catch (Exception e) {
                    Log.e("TVWebShell", "Catalog: " + name + " ошибка: " + e, e);
                    newTitles.add(name + ": ошибка загрузки (" + e.getClass().getSimpleName() + ")");
                    newLinks.add("");
                }
            }
        }

        runOnUiThread(() -> {
            titles.clear();
            links.clear();
            titles.addAll(newTitles);
            links.addAll(newLinks);
            if (titles.isEmpty()) {
                titles.add("Ничего не найдено: проверьте селекторы в config.json");
                links.add("");
            }
            adapter.notifyDataSetChanged();
        });
    }
}
