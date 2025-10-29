package com.mnb.comilona
import android.content.ContentValues.TAG
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.google.firebase.firestore.toObject


class MainActivity : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var myAdapter: MyAdapter // Use your adapter name
    private lateinit var dataList: ArrayList<Local> // Your data source

    val db = Firebase.firestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.recycleView)

        // 1. Prepare your data source
        dataList = ArrayList()


        // 2. Create and set the LayoutManager
        // LinearLayoutManager displays items in a vertical or horizontal scrolling list.
        recyclerView.layoutManager = LinearLayoutManager(this)
        // Other LayoutManagers:
        // recyclerView.layoutManager = GridLayoutManager(this, 2) // For a 2-column grid
        // recyclerView.layoutManager = StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)

        // 2.5 Load the data from Firestore
        loadLocalsFromFirestore()

        // 3. Create and set the Adapter
        myAdapter = MyAdapter(dataList) // Pass your data to the adapter
        recyclerView.adapter = myAdapter

        // Optional: ItemAnimator for animations (default is provided)
        recyclerView.itemAnimator = DefaultItemAnimator()

        // Optional: ItemDecoration for dividers
        // recyclerView.addItemDecoration(DividerItemDecoration(this, LinearLayoutManager.VERTICAL))
    }

    @RequiresApi(Build.VERSION_CODES.O) // Needed for LocalTime logic in MyAdapter
    override fun onResume() {
        super.onResume()
        // Check if the adapter has been initialized and has items
        if (::myAdapter.isInitialized && myAdapter.itemCount > 0) {
            Log.d(TAG, "onResume: Refreshing RecyclerView data.")
            // You don't need to re-fetch from Firestore unless the underlying data might have changed on the server.
            // Just notifying the adapter is enough to re-bind views and re-evaluate open/closed status.
            myAdapter.notifyDataSetChanged()
        } else {
            loadLocalsFromFirestore()
        }
    }

    private fun loadLocalsFromFirestore() {
        db.collection("locals") // Replace "locals" with your actual collection name
            .get() // Get documents once
            .addOnSuccessListener { result ->
                Log.d(TAG, "Successfully fetched ${result.size()} documents.") // How many docs were fetched?
                dataList.clear()
                if (result.isEmpty) {
                    Log.d(TAG, "No documents found in 'locals' collection.")
                }
                for (document in result) {
                    Log.d(TAG, "Document ID: ${document.id}, Data: ${document.data}") // Log raw data
                    try {
                        val local = document.toObject<Local>()
                        dataList.add(local)
                        Log.d(TAG, "Successfully converted to Local: $local")
                    } catch (e: Exception) {
                        Log.e(TAG, "Error converting document ${document.id} to Local object", e) // Log the specific error
                    }
                }
                Log.d(TAG, "DataList count after loading: ${dataList.size}")
                myAdapter.notifyDataSetChanged()

                // Order the arraylist by name
                dataList.sortBy { it.name }
            }
            .addOnFailureListener { exception ->
                Log.e(TAG, "Error getting documents from Firestore.", exception) // Log the failure exception
            }
    }
}



