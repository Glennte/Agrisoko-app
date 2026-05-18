package com.glenn.farasisokogarden

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import org.json.JSONArray
import org.json.JSONObject

// Data class remains the same
data class Product(
    val product_id: Int,
    val product_name: String,
    val product_description: String?,
    val product_cost: Int,
    val product_photo: String?
)

class ProductAdapter(private val productList: List<Product>) :
    RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    class ProductViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        // Ensure these IDs match EXACTLY with your single_item.xml
        val txtName: TextView = itemView.findViewById(R.id.product_name)
        val txtDesc: TextView = itemView.findViewById(R.id.product_description)
        val txtPrice: TextView = itemView.findViewById(R.id.product_cost)
        val imgProduct: ImageView = itemView.findViewById(R.id.product_photo)
        val btnPurchase: Button = itemView.findViewById(R.id.purchase)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.single_item, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = productList[position]

        holder.txtName.text = product.product_name
        holder.txtDesc.text = product.product_description ?: "No description available"
        holder.txtPrice.text = "Ksh ${product.product_cost}"

        // Image URL logic - Adjusted to use your AlwaysData static path
        val imageUrl = "https://glennw.alwaysdata.net/static/images/${product.product_photo}"

        Glide.with(holder.itemView.context)
            .load(imageUrl)
            .placeholder(R.drawable.img_1) // Use your existing img_1 as placeholder
            .error(R.drawable.img_1)       // Fallback if image link is broken
            .into(holder.imgProduct)

        holder.btnPurchase.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, Payments::class.java).apply {
                // Using strings for costs is often safer when passing between activities
                putExtra("product_id", product.product_id)
                putExtra("product_name", product.product_name)
                putExtra("product_description", product.product_description)
                putExtra("product_cost", product.product_cost.toString())
                putExtra("product_photo", imageUrl)
            }
            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = productList.size

    companion object {
        fun fromJsonArray(jsonArray: JSONArray): List<Product> {
            val list = mutableListOf<Product>()
            for (i in 0 until jsonArray.length()) {
                try {
                    val obj = jsonArray.getJSONObject(i)
                    list.add(
                        Product(
                            // .optInt and .optString prevent the app from crashing if a field is missing
                            product_id = obj.optInt("product_id", 0),
                            product_name = obj.optString("product_name", "Unknown Item"),
                            product_description = obj.optString("product_description", "No Description"),
                            // Handle cases where cost might come as a string from the DB
                            product_cost = obj.optInt("product_cost", obj.optString("product_cost", "0").toIntOrNull() ?: 0),
                            product_photo = obj.optString("product_photo", "")
                        )
                    )
                } catch (e: Exception) {
                    e.printStackTrace() // Log the error if one specific item is bad
                }
            }
            return list
        }
    }
}