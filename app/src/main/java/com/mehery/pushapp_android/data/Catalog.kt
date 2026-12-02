package com.mehery.pushapp_android.data

import androidx.annotation.DrawableRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.mehery.pushapp_android.R

data class Product(
    val id: String,
    val brand: String,
    val name: String,
    val price: Int,
    val mrp: Int,
    val rating: Float,
    val reviews: Int,
    @DrawableRes val imageRes: Int,
    val category: String,
    val shade: String,
) {
    val discountPercent: Int
        get() = if (mrp <= price) 0 else ((mrp - price) * 100) / mrp
}

data class Banner(
    val title: String,
    val subtitle: String,
    @DrawableRes val imageRes: Int,
)

class StoreState(initialUser: String?) {
    var username by mutableStateOf(initialUser)
    val bag = mutableStateListOf<BagLine>()

    val bagCount: Int
        get() = bag.sumOf { it.qty }

    val bagTotal: Int
        get() = bag.sumOf { it.qty * it.product.price }

    fun add(product: Product) {
        val existing = bag.indexOfFirst { it.product.id == product.id }
        if (existing >= 0) {
            val line = bag[existing]
            bag[existing] = line.copy(qty = line.qty + 1)
        } else {
            bag.add(BagLine(product, 1))
        }
    }

    fun changeQty(productId: String, delta: Int) {
        val index = bag.indexOfFirst { it.product.id == productId }
        if (index < 0) return
        val next = bag[index].qty + delta
        if (next <= 0) bag.removeAt(index) else bag[index] = bag[index].copy(qty = next)
    }
}

data class BagLine(val product: Product, val qty: Int)

object Catalog {
    val banners = listOf(
        Banner("Pink Sale", "Up to 40% off makeup", R.drawable.banner_sale),
        Banner("Skin, simplified", "Serums and SPF, freshly in", R.drawable.banner_skin),
    )

    val products = listOf(
        Product("lipstick", "LuxeHue", "Rose Velvet Matte Lipstick", 499, 799, 4.6f, 2104, R.drawable.lipstick_rose, "Makeup", "Rose"),
        Product("foundation", "GlowTheory", "Soft Skin Tint Foundation", 899, 1299, 4.4f, 986, R.drawable.foundation_bottle, "Makeup", "Beige"),
        Product("serum", "DewLab", "10% Niacinamide Serum", 649, 999, 4.7f, 3421, R.drawable.serum_dropper, "Skin", "Clear"),
        Product("kajal", "LineCraft", "Intense Kohl Kajal", 249, 349, 4.5f, 5602, R.drawable.kajal_pencil, "Makeup", "Black"),
        Product("shampoo", "Strand", "Silk Repair Shampoo", 549, 799, 4.3f, 812, R.drawable.shampoo_bottle, "Hair", "250 ml"),
        Product("perfume", "Atelier 19", "Amber Musk Eau de Parfum", 1899, 2499, 4.8f, 640, R.drawable.perfume_bottle, "Fragrance", "50 ml"),
        Product("blush", "Petal", "Coral Cream Blush", 699, 999, 4.4f, 1208, R.drawable.blush_compact, "Makeup", "Coral"),
        Product("sunscreen", "Sunfold", "Daily Shield SPF 50", 399, 599, 4.6f, 2788, R.drawable.sunscreen_tube, "Skin", "50 ml"),
    )

    val categories = products.map { it.category }.distinct()

    fun byId(id: String): Product? = products.find { it.id == id }

    fun search(query: String): List<Product> {
        val q = query.trim()
        if (q.isEmpty()) return products
        return products.filter {
            it.name.contains(q, true) || it.brand.contains(q, true) || it.category.contains(q, true)
        }
    }
}
