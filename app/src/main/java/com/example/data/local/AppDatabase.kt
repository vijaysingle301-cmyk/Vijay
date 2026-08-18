package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        ProductEntity::class,
        CartItemEntity::class,
        WishlistItemEntity::class,
        OrderEntity::class,
        SellerEntity::class,
        CouponEntity::class,
        ReviewEntity::class,
        UserAddressEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun marketplaceDao(): MarketplaceDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "kingmart_database"
                )
                    .addCallback(DatabaseCallback())
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateInitialData(database.marketplaceDao())
                    }
                }
            }
        }

        private suspend fun populateInitialData(dao: MarketplaceDao) {
            // Initial Pre-populated Sellers
            val sellers = listOf(
                SellerEntity(
                    sellerId = "seller_101",
                    storeName = "Elite Audio Tech",
                    ownerName = "Rajesh Sharma",
                    email = "rajesh@eliteaudio.in",
                    phone = "+91 98765 43210",
                    rating = 4.9f,
                    totalSales = 450000.0,
                    productsCount = 6,
                    isApproved = true
                ),
                SellerEntity(
                    sellerId = "seller_102",
                    storeName = "Royal Ethnic Couture",
                    ownerName = "Priya Sundaram",
                    email = "priya@royalethnic.in",
                    phone = "+91 98123 45678",
                    rating = 4.8f,
                    totalSales = 320000.0,
                    productsCount = 8,
                    isApproved = true
                ),
                SellerEntity(
                    sellerId = "seller_103",
                    storeName = "Kitchen King Appliances",
                    ownerName = "Amitabh Verma",
                    email = "amitabh@kitchenking.in",
                    phone = "+91 97654 32109",
                    rating = 4.7f,
                    totalSales = 280000.0,
                    productsCount = 5,
                    isApproved = true
                ),
                SellerEntity(
                    sellerId = "seller_104",
                    storeName = "Naturals & Glow",
                    ownerName = "Ananya Roy",
                    email = "ananya@naturalsglow.in",
                    phone = "+91 95432 10987",
                    rating = 4.8f,
                    totalSales = 195000.0,
                    productsCount = 4,
                    isApproved = true
                )
            )
            sellers.forEach { dao.insertSeller(it) }

            // Initial Pre-populated Coupons
            val coupons = listOf(
                CouponEntity(
                    code = "KING10",
                    discountDescription = "10% Instant Discount on orders above ₹499",
                    discountType = "PERCENTAGE",
                    discountValue = 10.0,
                    minOrderValue = 499.0,
                    maxDiscount = 300.0
                ),
                CouponEntity(
                    code = "FESTIVE20",
                    discountDescription = "20% Festive Discount up to ₹500",
                    discountType = "PERCENTAGE",
                    discountValue = 20.0,
                    minOrderValue = 999.0,
                    maxDiscount = 500.0
                ),
                CouponEntity(
                    code = "WELCOME100",
                    discountDescription = "Flat ₹100 OFF on your First Purchase",
                    discountType = "FLAT",
                    discountValue = 100.0,
                    minOrderValue = 399.0,
                    maxDiscount = 100.0
                )
            )
            coupons.forEach { dao.insertCoupon(it) }

            // Initial Pre-populated Default Address
            val address = UserAddressEntity(
                id = "addr_1",
                name = "Rahul Gupta",
                mobile = "+91 98765 12345",
                pincode = "110001",
                houseNo = "Flat 402, Royal Palms",
                streetArea = "Connaught Place",
                landmark = "Near Metro Gate 3",
                city = "New Delhi",
                state = "Delhi",
                addressType = "Home",
                isDefault = true
            )
            dao.insertAddress(address)

            // Initial Products dataset (20+ realistic products)
            val initialProducts = listOf(
                ProductEntity(
                    id = "p1",
                    title = "Elite Audio X1 Pro Wireless Noise Cancelling Headphones",
                    category = "Electronics",
                    sellingPrice = 1299.0,
                    originalPrice = 4499.0,
                    discountPercent = 70,
                    imageUrl = "https://images.unsplash.com/photo-1505740420928-5e560c06d30e",
                    rating = 4.7f,
                    reviewCount = 1240,
                    sellerId = "seller_101",
                    sellerName = "Elite Audio Tech",
                    deliveryTag = "Delivery by Tomorrow",
                    isFreeDelivery = true,
                    badge = "Flash Sale",
                    description = "Experience immersive sound with active noise cancellation, 40-hour battery life, and ultra-soft memory foam ear cushions.",
                    specifications = "Bluetooth: v5.3, Playtime: 40 hrs, Charging: Type-C Fast Charge, ANC: 32dB Depth, Weight: 210g",
                    isApproved = true,
                    isFlashSale = true,
                    isTrending = true,
                    isRecommended = true
                ),
                ProductEntity(
                    id = "p2",
                    title = "SonicPod Ultra Lightweight Bluetooth Earbuds",
                    category = "Electronics",
                    sellingPrice = 849.0,
                    originalPrice = 1599.0,
                    discountPercent = 45,
                    imageUrl = "https://images.unsplash.com/photo-1590658268037-6bf12165a8df",
                    rating = 4.5f,
                    reviewCount = 856,
                    sellerId = "seller_101",
                    sellerName = "Elite Audio Tech",
                    deliveryTag = "Delivery in 2 Days",
                    isFreeDelivery = true,
                    badge = "Bestseller",
                    description = "Crystal clear calls with quad-mic ENC technology, low-latency gaming mode, and 30-hour total playback with sleek charging case.",
                    specifications = "Drivers: 13mm Dynamic, Latency: 45ms, Water Resistance: IPX5, Bluetooth: 5.2",
                    isApproved = true,
                    isFlashSale = false,
                    isTrending = true,
                    isRecommended = true
                ),
                ProductEntity(
                    id = "p3",
                    title = "SmartSync Gen 4 Health & Fitness Smartwatch",
                    category = "Electronics",
                    sellingPrice = 3499.0,
                    originalPrice = 6999.0,
                    discountPercent = 50,
                    imageUrl = "https://images.unsplash.com/photo-1523275335684-37898b6baf30",
                    rating = 4.8f,
                    reviewCount = 2120,
                    sellerId = "seller_101",
                    sellerName = "Elite Audio Tech",
                    deliveryTag = "Delivery by Tomorrow",
                    isFreeDelivery = true,
                    badge = "Hot Deal",
                    description = "1.85'' HD AMOLED curved display, BT calling, continuous SpO2 and HR tracking, 100+ sports modes, and 7-day battery backup.",
                    specifications = "Screen: 1.85 AMOLED, Calling: Bluetooth 5.2, Sensors: HR, SpO2, Sleep, Battery: 300mAh",
                    isApproved = true,
                    isFlashSale = true,
                    isTrending = true,
                    isRecommended = true
                ),
                ProductEntity(
                    id = "p4",
                    title = "MiniGo Portable IPX7 Waterproof Speaker",
                    category = "Electronics",
                    sellingPrice = 699.0,
                    originalPrice = 1299.0,
                    discountPercent = 46,
                    imageUrl = "https://images.unsplash.com/photo-1608043152269-423dbba4e7e1",
                    rating = 4.4f,
                    reviewCount = 1800,
                    sellerId = "seller_101",
                    sellerName = "Elite Audio Tech",
                    deliveryTag = "Delivery in 3 Days",
                    isFreeDelivery = true,
                    badge = "Bestseller",
                    description = "Punchy bass in a compact body. Fully waterproof IPX7 rating makes it perfect for pool parties, treks, and outdoor showers.",
                    specifications = "Output: 10W RMS, Battery: 12 hrs, Bluetooth: 5.1, Weight: 180g",
                    isApproved = true,
                    isFlashSale = false,
                    isTrending = false,
                    isRecommended = true
                ),
                ProductEntity(
                    id = "p5",
                    title = "Royal Heritage Pure Banarasi Silk Saree with Zari Work",
                    category = "Fashion",
                    sellingPrice = 2499.0,
                    originalPrice = 5999.0,
                    discountPercent = 58,
                    imageUrl = "https://images.unsplash.com/photo-1610030469983-98e550d6193c",
                    rating = 4.9f,
                    reviewCount = 340,
                    sellerId = "seller_102",
                    sellerName = "Royal Ethnic Couture",
                    deliveryTag = "Delivery in 2 Days",
                    isFreeDelivery = true,
                    badge = "Trending",
                    description = "Handcrafted royal Banarasi silk saree woven with intricate golden zari motif work. Comes with matching unstitched blouse piece.",
                    specifications = "Fabric: Pure Art Silk, Saree Length: 5.5m, Blouse Piece: 0.8m, Wash Care: Dry Clean Only",
                    isApproved = true,
                    isFlashSale = false,
                    isTrending = true,
                    isRecommended = true
                ),
                ProductEntity(
                    id = "p6",
                    title = "Designer Embroidered Cotton Kurta Set with Dupatta",
                    category = "Fashion",
                    sellingPrice = 1199.0,
                    originalPrice = 2999.0,
                    discountPercent = 60,
                    imageUrl = "https://images.unsplash.com/photo-1583391733956-3750e0ff4e8b",
                    rating = 4.6f,
                    reviewCount = 920,
                    sellerId = "seller_102",
                    sellerName = "Royal Ethnic Couture",
                    deliveryTag = "Delivery by Tomorrow",
                    isFreeDelivery = true,
                    badge = "Bestseller",
                    description = "Breathable 100% pure cotton straight kurta featuring delicate mirror work and thread embroidery. Includes pants and chiffon dupatta.",
                    specifications = "Material: 100% Pure Cotton, Sleeve: 3/4th, Fit: Regular Fit, Pattern: Embroidered",
                    isApproved = true,
                    isFlashSale = true,
                    isTrending = true,
                    isRecommended = true
                ),
                ProductEntity(
                    id = "p7",
                    title = "Men's Urban Premium Leather Moto Jacket",
                    category = "Fashion",
                    sellingPrice = 3299.0,
                    originalPrice = 7499.0,
                    discountPercent = 56,
                    imageUrl = "https://images.unsplash.com/photo-1551028719-00167b16eac5",
                    rating = 4.7f,
                    reviewCount = 430,
                    sellerId = "seller_102",
                    sellerName = "Royal Ethnic Couture",
                    deliveryTag = "Delivery in 3 Days",
                    isFreeDelivery = true,
                    badge = "New Launch",
                    description = "Classic biker jacket crafted from supple faux leather with soft viscose lining, multiple zippered pockets, and stand collar.",
                    specifications = "Material: Premium PU Leather, Closure: Zipper, Lining: Polyester, Style: Biker/Moto",
                    isApproved = true,
                    isFlashSale = false,
                    isTrending = true,
                    isRecommended = true
                ),
                ProductEntity(
                    id = "p8",
                    title = "UltraFly Lightweight Air Cushion Running Shoes",
                    category = "Fashion",
                    sellingPrice = 1499.0,
                    originalPrice = 3299.0,
                    discountPercent = 54,
                    imageUrl = "https://images.unsplash.com/photo-1542291026-7eec264c27ff",
                    rating = 4.5f,
                    reviewCount = 1500,
                    sellerId = "seller_102",
                    sellerName = "Royal Ethnic Couture",
                    deliveryTag = "Delivery by Tomorrow",
                    isFreeDelivery = true,
                    badge = "Hot Deal",
                    description = "Engineered mesh upper for maximum ventilation with responsive air cushion sole for shock absorption during intense runs.",
                    specifications = "Sole: Phylon Air Cushion, Upper: Flyknit Mesh, Closure: Lace-up, Weight: 260g",
                    isApproved = true,
                    isFlashSale = true,
                    isTrending = true,
                    isRecommended = true
                ),
                ProductEntity(
                    id = "p9",
                    title = "ApexPro 5G Smartphone 8GB RAM + 128GB AMOLED Display",
                    category = "Mobiles",
                    sellingPrice = 14999.0,
                    originalPrice = 21999.0,
                    discountPercent = 31,
                    imageUrl = "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9",
                    rating = 4.8f,
                    reviewCount = 3800,
                    sellerId = "seller_101",
                    sellerName = "Elite Audio Tech",
                    deliveryTag = "Delivery by Tomorrow",
                    isFreeDelivery = true,
                    badge = "Bestseller",
                    description = "6.67'' 120Hz FHD+ AMOLED display, Dimensity 7050 5G processor, 64MP OIS main camera, 5000mAh battery with 67W Turbo Charge.",
                    specifications = "RAM/Storage: 8GB/128GB, Screen: 120Hz AMOLED, Camera: 64MP+8MP+2MP, Charging: 67W",
                    isApproved = true,
                    isFlashSale = true,
                    isTrending = true,
                    isRecommended = true
                ),
                ProductEntity(
                    id = "p10",
                    title = "Nova Ultra 5G Curved Screen 12GB RAM + 256GB Storage",
                    category = "Mobiles",
                    sellingPrice = 28999.0,
                    originalPrice = 36999.0,
                    discountPercent = 21,
                    imageUrl = "https://images.unsplash.com/photo-1598327105666-5b89351aff97",
                    rating = 4.9f,
                    reviewCount = 1420,
                    sellerId = "seller_101",
                    sellerName = "Elite Audio Tech",
                    deliveryTag = "Delivery by Tomorrow",
                    isFreeDelivery = true,
                    badge = "New Launch",
                    description = "Flagship grade 3D curved 1.5K AMOLED panel, Snapdragon 8s Gen 3 chipset, 108MP Sony IMX sensor with 4K 60fps recording.",
                    specifications = "RAM/Storage: 12GB/256GB, Chipset: Snapdragon 8s Gen 3, Camera: 108MP OIS, Charging: 100W",
                    isApproved = true,
                    isFlashSale = false,
                    isTrending = true,
                    isRecommended = true
                ),
                ProductEntity(
                    id = "p11",
                    title = "KingChef Digital Rapid Air Fryer 4.5L with 8 Presets",
                    category = "Home & Kitchen",
                    sellingPrice = 3899.0,
                    originalPrice = 8999.0,
                    discountPercent = 56,
                    imageUrl = "https://images.unsplash.com/photo-1585515320310-259814833e62",
                    rating = 4.8f,
                    reviewCount = 2900,
                    sellerId = "seller_103",
                    sellerName = "Kitchen King Appliances",
                    deliveryTag = "Delivery in 2 Days",
                    isFreeDelivery = true,
                    badge = "Flash Sale",
                    description = "Fry, bake, roast, and grill with 90% less oil. 360-degree rapid air circulation technology with easy touch screen controls.",
                    specifications = "Capacity: 4.5 Litres, Power: 1400W, Temp Range: 80-200°C, Timer: 60 Mins",
                    isApproved = true,
                    isFlashSale = true,
                    isTrending = true,
                    isRecommended = true
                ),
                ProductEntity(
                    id = "p12",
                    title = "RoyalShield Stainless Steel 5-Piece Heavy Bottom Cookware Set",
                    category = "Home & Kitchen",
                    sellingPrice = 2199.0,
                    originalPrice = 4999.0,
                    discountPercent = 56,
                    imageUrl = "https://images.unsplash.com/photo-1584992236310-6edddc08acff",
                    rating = 4.6f,
                    reviewCount = 1100,
                    sellerId = "seller_103",
                    sellerName = "Kitchen King Appliances",
                    deliveryTag = "Delivery by Tomorrow",
                    isFreeDelivery = true,
                    badge = "Bestseller",
                    description = "Tri-ply food grade stainless steel cookware set suitable for gas and induction stoves. Includes Kadhai, Fry Pan, Saucepan and lids.",
                    specifications = "Material: 18/10 Stainless Steel, Compatible: Gas & Induction, Dishwasher Safe: Yes",
                    isApproved = true,
                    isFlashSale = false,
                    isTrending = true,
                    isRecommended = true
                ),
                ProductEntity(
                    id = "p13",
                    title = "GlowBotanica 10% Vitamin C Face Serum for Radiance 30ml",
                    category = "Beauty",
                    sellingPrice = 449.0,
                    originalPrice = 899.0,
                    discountPercent = 50,
                    imageUrl = "https://images.unsplash.com/photo-1620916566398-39f1143ab7be",
                    rating = 4.7f,
                    reviewCount = 5400,
                    sellerId = "seller_104",
                    sellerName = "Naturals & Glow",
                    deliveryTag = "Delivery by Tomorrow",
                    isFreeDelivery = true,
                    badge = "Bestseller",
                    description = "Formulated with stable Vitamin C, Hyaluronic Acid, and Ferulic Acid to reduce dark spots, boost collagen, and enhance skin radiance.",
                    specifications = "Volume: 30ml, Key Ingredients: Vitamin C 10%, Hyaluronic Acid, Skin Type: All Skin Types",
                    isApproved = true,
                    isFlashSale = true,
                    isTrending = true,
                    isRecommended = true
                ),
                ProductEntity(
                    id = "p14",
                    title = "VelvetTouch Matte Liquid Lipstick Set of 4 Shades",
                    category = "Beauty",
                    sellingPrice = 599.0,
                    originalPrice = 1299.0,
                    discountPercent = 53,
                    imageUrl = "https://images.unsplash.com/photo-1586495777744-4413f21062fa",
                    rating = 4.5f,
                    reviewCount = 1890,
                    sellerId = "seller_104",
                    sellerName = "Naturals & Glow",
                    deliveryTag = "Delivery in 2 Days",
                    isFreeDelivery = true,
                    badge = "Trending",
                    description = "Transfer-proof, 16-hour long stay matte lipstick enriched with Vitamin E. Lightweight non-drying formula in 4 bestseller nude & red shades.",
                    specifications = "Finish: Transferproof Matte, Quantity: 4x 3ml, Features: Cruelty-Free, Waterproof",
                    isApproved = true,
                    isFlashSale = false,
                    isTrending = true,
                    isRecommended = true
                ),
                ProductEntity(
                    id = "p15",
                    title = "RoyalDry Premium Jumbo Dry Fruits Combo Pack 1kg",
                    category = "Grocery",
                    sellingPrice = 999.0,
                    originalPrice = 1899.0,
                    discountPercent = 47,
                    imageUrl = "https://images.unsplash.com/photo-1596040033229-a9821ebd058d",
                    rating = 4.9f,
                    reviewCount = 3100,
                    sellerId = "seller_103",
                    sellerName = "Kitchen King Appliances",
                    deliveryTag = "Delivery by Tomorrow",
                    isFreeDelivery = true,
                    badge = "Bestseller",
                    description = "Handpicked premium California Almonds (250g), Whole Cashews W240 (250g), Raisins (250g), and Walnut Kernels (250g). 100% natural.",
                    specifications = "Net Weight: 1kg (4x 250g), Packaging: Nitrogen Flush Vacuum Pouch, Grade: Premium W240/California",
                    isApproved = true,
                    isFlashSale = true,
                    isTrending = true,
                    isRecommended = true
                ),
                ProductEntity(
                    id = "p16",
                    title = "ProStrike Kashmir Willow Size 6 Cricket Bat with Grip",
                    category = "Sports",
                    sellingPrice = 1299.0,
                    originalPrice = 2599.0,
                    discountPercent = 50,
                    imageUrl = "https://images.unsplash.com/photo-1531415074968-036ba1b575da",
                    rating = 4.7f,
                    reviewCount = 780,
                    sellerId = "seller_102",
                    sellerName = "Royal Ethnic Couture",
                    deliveryTag = "Delivery in 2 Days",
                    isFreeDelivery = true,
                    badge = "Hot Deal",
                    description = "Selected Kashmir willow cricket bat with thick edges and deep sweet spot for effortless power hitting. Includes padded full length cover.",
                    specifications = "Willow: Grade 1 Kashmir Willow, Handle: Singapore Cane, Grain Count: 5-7 Straight Grains, Weight: 1180g",
                    isApproved = true,
                    isFlashSale = false,
                    isTrending = true,
                    isRecommended = true
                ),
                ProductEntity(
                    id = "p17",
                    title = "Titan Gamer X Pro Wireless RGB Mouse",
                    category = "Electronics",
                    sellingPrice = 1999.0,
                    originalPrice = 2499.0,
                    discountPercent = 20,
                    imageUrl = "https://images.unsplash.com/photo-1615663245857-ac93bb7c39e7",
                    rating = 4.6f,
                    reviewCount = 120,
                    sellerId = "seller_101",
                    sellerName = "Elite Audio Tech",
                    deliveryTag = "Standard Delivery",
                    isFreeDelivery = true,
                    badge = "New Launch",
                    description = "High precision optical sensor up to 16000 DPI, dynamic RGB lighting, ergonomic honeycomb shell, and ultra-fast 1ms wireless connection.",
                    specifications = "DPI: 100-16000, Connectivity: 2.4GHz + Bluetooth, Battery: 70 hrs RGB Off, Buttons: 7 Programmable",
                    isApproved = true,
                    isFlashSale = false,
                    isTrending = true,
                    isRecommended = true
                )
            )

            initialProducts.forEach { dao.insertProduct(it) }

            // Pre-populate Sample Reviews
            val initialReviews = listOf(
                ReviewEntity(productId = "p1", userName = "Vikram Malhotra", rating = 5f, comment = "Phenomenal noise cancellation for the price! Battery lasts easily for 3 days of heavy office use.", date = "02 Aug 2026"),
                ReviewEntity(productId = "p1", userName = "Neha Sharma", rating = 4.5f, comment = "Very comfortable cushions and deep punchy bass. KINGMART delivered in less than 24 hours!", date = "04 Aug 2026"),
                ReviewEntity(productId = "p2", userName = "Amit Patel", rating = 5f, comment = "Compact and amazing mic quality during office Zoom calls.", date = "01 Aug 2026"),
                ReviewEntity(productId = "p3", userName = "Siddharth Rao", rating = 5f, comment = "AMOLED screen is super bright outdoors. Bluetooth calling is crisp.", date = "03 Aug 2026"),
                ReviewEntity(productId = "p5", userName = "Meenakshi Iyer", rating = 5f, comment = "Gorgeous silk finish and authentic zari weaving. Looked magnificent at my cousin's wedding!", date = "28 Jul 2026")
            )
            initialReviews.forEach { dao.insertReview(it) }

            // Pre-populate Sample Order
            val initialOrder = OrderEntity(
                orderId = "KM-98214",
                customerName = "Rahul Gupta",
                customerPhone = "+91 98765 12345",
                deliveryAddress = "Flat 402, Royal Palms, Connaught Place, New Delhi - 110001",
                itemsSummary = "Elite Audio X1 Pro Headphones x 1, RoyalDry Dry Fruits 1kg x 1",
                totalAmount = 2298.0,
                paymentMethod = "UPI (Google Pay)",
                paymentStatus = "PAID",
                orderStatus = "Out for Delivery",
                trackingNumber = "KMTRK8839210",
                createdAt = System.currentTimeMillis() - 86400000L
            )
            dao.insertOrder(initialOrder)
        }
    }
}
