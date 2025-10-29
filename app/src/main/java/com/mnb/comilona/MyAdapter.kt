package com.mnb.comilona

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.core.net.toUri
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class MyAdapter(private val dataSet: List<Local>) :
    RecyclerView.Adapter<MyAdapter.MyViewHolder>() {

    // ViewHolder: Describes an item view and metadata about its place within the RecyclerView.
    class MyViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.localName)
        val dir: TextView = view.findViewById(R.id.localDir)

        val contact: Button = view.findViewById(R.id.localContact)

        val localIsOpen: TextView = view.findViewById(R.id.localIsOpen)

        // You can add an init block here to set OnClickListeners for items if needed
        // init {
        //     itemView.setOnClickListener {
        //         // Handle item click
        //         val position = adapterPosition
        //         if (position != RecyclerView.NO_POSITION) {
        //             // Safe to use position
        //             val clickedItem = dataSet[position]
        //             // ... do something with clickedItem
        //         }
        //     }
        // }
    }

    // Called when RecyclerView needs a new ViewHolder of the given type to represent an item.
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        // Create a new view, which defines the UI of the list item
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_layout, parent, false) // Use your item_layout.xml
        return MyViewHolder(view)
    }

    // Called by RecyclerView to display the data at the specified position.
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        // Get element from your dataset at this position and replace the
        // contents of the view with that element
        val item = dataSet[position]
        holder.name.text = item.name
        holder.dir.text = item.dir

        val currentDate: LocalDate = LocalDate.now()
        val currentDayOfWeek: DayOfWeek = currentDate.dayOfWeek // Gets DayOfWeek enum
        val day: Int = currentDayOfWeek.value    // Monday=1, Tuesday=2, ..., Sunday=7


        // Get the time to check if the local is open
        val currentTime: LocalTime = LocalTime.now()
        val formatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HHmm")
        val formattedTimeString: String = currentTime.format(formatter) // e.g., "2230"

        // Convert the formatted string to an integer
        try {
            val time: Int = formattedTimeString.toInt()
            val context = holder.itemView.context

            if (day < item.firstDay || day > item.lastDay) {
                disableButton(context,holder,item)

            } else if (item.open > time || item.close < time) {
                disableButton(context,holder,item)

            } else {
                    enableButton(context,holder, item)
            }

        } catch (e: NumberFormatException) {
            Log.e("CurrentTime", "Error converting formatted time string to integer", e)
            // Handle the case where conversion might fail, though unlikely with "HHmm"
        }
    }

        // Return the size of your dataset (invoked by the layout manager)
        override fun getItemCount() = dataSet.size

    fun disableButton(context: Context, holder: MyViewHolder, item: Local){
        holder.localIsOpen.text = "Cerrado"
        holder.localIsOpen.setTextColor(context.getColor(R.color.red))
        holder.contact.setBackgroundColor(context.getColor(R.color.greyDark))
        holder.contact.isEnabled = false
        holder.contact.alpha = 0.5f
        // Explicitly remove or nullify the listener when closed
        holder.contact.setOnClickListener(null)
    }


    //fun to enable the button if the local is open
    fun enableButton(context: Context,holder: MyViewHolder, item: Local) {
        holder.localIsOpen.text = "Abierto"
        holder.localIsOpen.setTextColor(context.getColor(R.color.green))

        // Set the button color
        holder.contact.setBackgroundColor(context.getColor(R.color.primary)) // Example color (use your theme's accent or primary)
        holder.contact.isEnabled = true  // Ensure button is enabled
        holder.contact.alpha = 1.0f      // Make it fully opaque
        holder.contact.setTextColor(context.getColor(R.color.white))
        holder.contact.setOnClickListener {
            // Get the context from the itemView, which is required for actions like starting an Activity
            val context = holder.itemView.context

            // Example action: Show a Toast message with the contact information
            // You can replace this with any action you need, such as opening a dialer or sending an email.
            when (item.contactType) {
                "whatsapp" -> {
                    // Save contact in variable
                    val whatsappNumber = item.contact

                    try {
                        // Format the number for the WhatsApp URI
                        // The number should be in international format without '+' or '00'
                        val internationalFormatNumber =
                            whatsappNumber.replace("[^0-9]".toRegex(), "")

                        val intent = Intent(Intent.ACTION_VIEW)
                        intent.data =
                            "https://api.whatsapp.com/send?phone=$internationalFormatNumber&text=${
                                Uri.encode("Hola, para hacer un pedido?")
                            }".toUri()

                        // Check if WhatsApp is installed before trying to start the activity
                        if (intent.resolveActivity(context.packageManager) != null) {
                            context.startActivity(intent)
                        } else {
                            Toast.makeText(
                                context,
                                "WhatsApp is not installed.",
                                Toast.LENGTH_SHORT
                            ).show()
                            // Optionally, redirect to Play Store to install WhatsApp
                            val playStoreIntent = Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse("market://details?id=com.whatsapp")
                            )
                            context.startActivity(playStoreIntent)
                        }
                    } catch (e: Exception) {
                        // Log the exception or show a more generic error message
                        Toast.makeText(
                            context,
                            "Error opening WhatsApp.",
                            Toast.LENGTH_SHORT
                        ).show()
                        e.printStackTrace()
                    }

                }

                "call" -> {
                    // Handle the "llamada" (call) case here
                    // Example:
                    val phoneNumber = item.contact // Assuming 'phoneNumber' exists
                    if (phoneNumber.isNotBlank()) {
                        val callIntent = Intent(Intent.ACTION_DIAL).apply {
                            data = "tel:$phoneNumber".toUri()
                        }
                        if (callIntent.resolveActivity(context.packageManager) != null) {
                            context.startActivity(callIntent)
                        } else {
                            Toast.makeText(
                                context,
                                "No app can handle this call.",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    } else {
                        Toast.makeText(
                            context,
                            "Phone number not available.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    Toast.makeText(context, "Calling ${item.name}", Toast.LENGTH_SHORT)
                        .show() // Placeholder
                }

                "instagram" -> {
                    val instagramUsername = item.contact

                    if (instagramUsername.isBlank()) {
                        Toast.makeText(
                            context,
                            "Instagram username is not available.",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@setOnClickListener
                    }

                    // URI to open the Instagram app to the profile page
                    val uri = "http://instagram.com/_u/$instagramUsername".toUri()
                    // Alternative URI that might also work or be preferred by Instagram more recently
                    // val uri = Uri.parse("https://www.instagram.com/$instagramUsername/")


                    val instagramIntent = Intent(Intent.ACTION_VIEW, uri)

                    // Set the package to ensure it opens in the Instagram app if installed
                    instagramIntent.setPackage("com.instagram.android")

                    try {
                        // Check if the Instagram app can handle this intent
                        if (instagramIntent.resolveActivity(context.packageManager) != null) {
                            context.startActivity(instagramIntent)
                        } else {
                            val browserIntent = Intent(
                                Intent.ACTION_VIEW,
                                "http://instagram.com/$instagramUsername".toUri()
                            )
                            context.startActivity(browserIntent)
                        }
                    } catch (e: Exception) {
                        Toast.makeText(
                            context,
                            "Error opening Instagram.",
                            Toast.LENGTH_SHORT
                        ).show()
                        e.printStackTrace()
                        // As a last resort, always try opening in browser if the app-specific intent fails
                        // val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse("http://instagram.com/$instagramUsername"))
                        // context.startActivity(browserIntent)
                    }
                }

                else -> {
                    // Fallback or other contact types
                    Toast.makeText(
                        context,
                        "Contact button pressed for ${item.name}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
}
