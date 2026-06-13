package com.example.recipefinder

import android.R
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.AdapterView.OnItemClickListener
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : AppCompatActivity() {
    var searchInput: EditText? = null
    var searchBtn: Button? = null
    var listView: ListView? = null

    var titles: ArrayList<String?> = ArrayList<String?>()
    var images: ArrayList<String?> = ArrayList<String?>()

    var adapter: ArrayAdapter<String?>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        searchInput = findViewById<EditText?>(R.id.searchInput)
        searchBtn = findViewById<Button?>(R.id.searchBtn)
        listView = findViewById<ListView?>(R.id.listView)

        adapter = ArrayAdapter<String?>(
            this,
            R.layout.simple_list_item_1,
            titles
        )

        listView!!.setAdapter(adapter)

        searchBtn!!.setOnClickListener(View.OnClickListener { v: View? ->
            val query = searchInput!!.getText().toString()
            if (!query.isEmpty()) {
                fetchRecipes(query)
            }
        })

        listView!!.setOnItemClickListener(OnItemClickListener { parent: AdapterView<*>?, view: View?, position: Int, id: Long ->
            val intent: Intent = Intent(this@MainActivity, DetailActivity::class.java)
            intent.putExtra("title", titles.get(position))
            intent.putExtra("image", images.get(position))
            startActivity(intent)
        })
    }

    private fun fetchRecipes(query: String) {
        Thread(Runnable {
            try {
                val urlString =
                    "https://www.themealdb.com/api/json/v1/1/search.php?s=" + query

                val url = URL(urlString)
                val conn = url.openConnection() as HttpURLConnection
                conn.setRequestMethod("GET")

                val reader = BufferedReader(
                    InputStreamReader(conn.getInputStream())
                )

                val response = StringBuilder()
                var line: String?

                while ((reader.readLine().also { line = it }) != null) {
                    response.append(line)
                }

                val jsonObject = JSONObject(response.toString())
                val meals = jsonObject.getJSONArray("meals")

                titles.clear()
                images.clear()

                for (i in 0..<meals.length()) {
                    val meal = meals.getJSONObject(i)

                    titles.add(meal.getString("strMeal"))
                    images.add(meal.getString("strMealThumb"))
                }

                runOnUiThread(Runnable { adapter!!.notifyDataSetChanged() })
            } catch (e: Exception) {
                runOnUiThread(Runnable {
                    Toast.makeText(
                        this,
                        "No recipes found",
                        Toast.LENGTH_SHORT
                    ).show()
                })
            }
        }).start()
    }
}