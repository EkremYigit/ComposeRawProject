package com.example.composerawproject.data.mock

import com.example.composerawproject.data.model.Category
import com.example.composerawproject.data.model.Product
import com.example.composerawproject.data.model.Review
import com.example.composerawproject.data.model.Spec
import kotlin.random.Random
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Builds a rich, deterministic in-memory catalog once and exposes it to the repositories.
 * Product/review attributes are seeded for reproducibility; only the flash-sale end times are
 * anchored to the real clock so the countdown is live.
 */
@Singleton
class MockProductData @Inject constructor() {

    val categories: List<Category>
    val products: List<Product>
    private val reviewsByProduct: Map<Int, List<Review>>

    init {
        val random = Random(42)
        val nowMillis = System.currentTimeMillis()

        categories = CATEGORY_NAMES.mapIndexed { index, name ->
            Category(
                id = index,
                name = name,
                imageUrl = "https://picsum.photos/seed/cat_$index/400/300",
            )
        }

        val builtProducts = mutableListOf<Product>()
        var productId = 1
        CATEGORY_NAMES.forEach { category ->
            val nouns = NOUNS_BY_CATEGORY.getValue(category)
            nouns.forEachIndexed { nounIndex, noun ->
                val id = productId++
                val adjective = ADJECTIVES[(id + nounIndex) % ADJECTIVES.size]
                val basePrice = 5.0 + random.nextInt(0, 47600) / 100.0 // 5.00 .. 481.00
                val discountPercent = if (random.nextInt(100) < 45) {
                    listOf(10, 15, 20, 25, 30, 40, 50, 60)[random.nextInt(8)]
                } else {
                    0
                }
                val imageCount = 3 + random.nextInt(2) // 3..4 images
                val isFlashSale = id % 6 == 0
                val flashEnd = if (isFlashSale) {
                    nowMillis + (20 * 60_000L) + random.nextLong(0, 6 * 60 * 60_000L)
                } else {
                    null
                }

                builtProducts += Product(
                    id = id,
                    name = "$adjective $noun",
                    description = buildDescription(adjective, noun, category),
                    category = category,
                    price = basePrice,
                    discountPercent = discountPercent,
                    rating = 3.0 + random.nextInt(0, 21) / 10.0, // 3.0 .. 5.0
                    popularity = random.nextInt(50, 10_000),
                    imageUrls = (0 until imageCount).map {
                        "https://picsum.photos/seed/p${id}_$it/600/600"
                    },
                    specs = buildSpecs(noun, category, random),
                    flashSaleEndEpochMillis = flashEnd,
                )
            }
        }
        products = builtProducts

        reviewsByProduct = builtProducts.associate { product ->
            val count = 5 + random.nextInt(11) // 5..15 reviews
            val reviews = (0 until count).map { i ->
                Review(
                    id = product.id * 100 + i,
                    productId = product.id,
                    author = REVIEWER_NAMES[random.nextInt(REVIEWER_NAMES.size)],
                    rating = 3 + random.nextInt(3), // 3..5
                    comment = REVIEW_COMMENTS[random.nextInt(REVIEW_COMMENTS.size)],
                    daysAgo = 1 + random.nextInt(365),
                )
            }
            product.id to reviews
        }
    }

    fun reviewsFor(productId: Int): List<Review> = reviewsByProduct[productId].orEmpty()

    private fun buildDescription(adjective: String, noun: String, category: String): String =
        "The $adjective $noun is a standout choice in our $category collection. " +
            "Crafted for everyday use, it balances quality, comfort, and value so you get " +
            "dependable performance without overpaying. Backed by thousands of happy customers."

    private fun buildSpecs(noun: String, category: String, random: Random): List<Spec> = listOf(
        Spec("Brand", BRANDS[random.nextInt(BRANDS.size)]),
        Spec("Category", category),
        Spec("Material", MATERIALS[random.nextInt(MATERIALS.size)]),
        Spec("Color", COLORS[random.nextInt(COLORS.size)]),
        Spec("Weight", "${200 + random.nextInt(2800)} g"),
        Spec("Warranty", "${1 + random.nextInt(3)} years"),
    )

    private companion object {
        val CATEGORY_NAMES = listOf("Electronics", "Fashion", "Home", "Beauty", "Sports", "Toys")

        val ADJECTIVES = listOf(
            "Premium", "Classic", "Modern", "Eco", "Pro", "Ultra",
            "Smart", "Deluxe", "Essential", "Vintage", "Compact", "Luxe",
        )

        val BRANDS = listOf("Aurora", "Nordic", "Vertex", "Lumen", "Pulse", "Cobalt", "Atlas", "Sable")
        val MATERIALS = listOf("Aluminum", "Cotton", "Recycled Plastic", "Stainless Steel", "Leather", "Bamboo")
        val COLORS = listOf("Black", "White", "Graphite", "Navy", "Sand", "Forest", "Crimson")

        val NOUNS_BY_CATEGORY = mapOf(
            "Electronics" to listOf(
                "Wireless Headphones", "Smartphone", "Laptop Stand", "Bluetooth Speaker", "Smartwatch",
                "USB-C Hub", "Mechanical Keyboard", "Gaming Mouse", "Power Bank", "Webcam",
                "Noise-Cancelling Earbuds", "Tablet", "Action Camera", "Drone", "Monitor",
                "Wi-Fi Router", "Portable SSD", "Studio Microphone", "E-Reader", "VR Headset",
            ),
            "Fashion" to listOf(
                "Denim Jacket", "Running Sneakers", "Leather Wallet", "Wool Scarf", "Cotton T-Shirt",
                "Sunglasses", "Backpack", "Hoodie", "Chino Pants", "Wristwatch",
                "Beanie", "Leather Belt", "Rain Coat", "Ankle Boots", "Silk Tie",
                "Crossbody Bag", "Flannel Shirt", "Cargo Shorts", "Knit Sweater", "Bucket Hat",
            ),
            "Home" to listOf(
                "Ceramic Mug Set", "Throw Blanket", "Table Lamp", "Scented Candle", "Wall Clock",
                "Cutlery Set", "Storage Basket", "Picture Frame", "Area Rug", "Plant Pot",
                "Bath Towel Set", "Cushion Cover", "Knife Block", "Coffee Maker", "Air Purifier",
                "Desk Organizer", "Floor Lamp", "Duvet Cover", "Vacuum Flask", "Wall Shelf",
            ),
            "Beauty" to listOf(
                "Facial Cleanser", "Moisturizer", "Lip Balm Set", "Hair Dryer", "Eau de Parfum",
                "Makeup Brush Set", "Sunscreen", "Nail Polish", "Beard Trimmer", "Face Mask Pack",
                "Shampoo Bar", "Eyeshadow Palette", "Body Lotion", "Hair Straightener", "Cologne",
                "Lipstick", "Vitamin C Serum", "Bath Bomb Set", "Electric Razor", "Hand Cream",
            ),
            "Sports" to listOf(
                "Yoga Mat", "Dumbbell Set", "Water Bottle", "Running Shorts", "Resistance Bands",
                "Jump Rope", "Tennis Racket", "Cycling Helmet", "Football", "Foam Roller",
                "Gym Gloves", "Hiking Poles", "Swim Goggles", "Basketball", "Kettlebell",
                "Fitness Tracker", "Camping Tent", "Sports Towel", "Boxing Gloves", "Skateboard",
            ),
            "Toys" to listOf(
                "Building Blocks", "Plush Bear", "Remote Car", "Puzzle Set", "Board Game",
                "Action Figure", "Toy Train", "Doll House", "Art Kit", "Robot Toy",
                "Wooden Blocks", "Toy Drone", "Card Game", "Stacking Rings", "Play Tent",
                "Marble Run", "Science Kit", "Toy Kitchen", "Dinosaur Set", "Spinning Top",
            ),
        )

        val REVIEWER_NAMES = listOf(
            "Alex M.", "Jordan P.", "Sam T.", "Taylor R.", "Chris L.", "Morgan K.",
            "Jamie S.", "Riley D.", "Casey W.", "Drew H.", "Avery B.", "Quinn F.",
        )

        val REVIEW_COMMENTS = listOf(
            "Exactly as described, very happy with the purchase.",
            "Good quality for the price, would buy again.",
            "Shipping was fast and packaging was solid.",
            "Works great, exceeded my expectations.",
            "Decent product but the color is slightly different in person.",
            "Excellent value, highly recommend to everyone.",
            "Sturdy build and feels premium in hand.",
            "Does the job well, no complaints so far.",
            "A little smaller than I expected but still useful.",
            "Five stars, will definitely order more.",
            "Comfortable and well made, my favorite so far.",
            "Reliable and easy to use right out of the box.",
        )
    }
}
