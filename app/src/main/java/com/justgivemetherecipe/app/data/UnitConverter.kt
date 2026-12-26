package com.justgivemetherecipe.app.data

import com.justgivemetherecipe.app.model.RecipeData
import com.justgivemetherecipe.app.model.UnitMode
import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor

/**
 * Port of Chrome extension unit-conversions.js (v1.3.0), expanded to 95 ingredients:
 * - Original 30 ingredients with exact densities
 * - 10 requested additions (black pepper, yeast, butter variations)
 * - 30 researched top missing recipe ingredients (King Arthur Baking & USDA FoodData Central)
 */
object UnitConverter {

    const val CUP_ML: Double = 236.5882365

    private val VOLUME_TO_ML: Map<String, Double> = linkedMapOf(
        "tsp" to 4.92892159375,
        "tbsp" to 14.78676478125,
        "cup" to CUP_ML,
        "floz" to 29.5735295625,
        "pint" to 473.176473,
        "quart" to 946.352946,
        "gallon" to 3785.411784,
        "ml" to 1.0,
        "liter" to 1000.0
    )

    private val WEIGHT_TO_G: Map<String, Double> = linkedMapOf(
        "g" to 1.0,
        "kg" to 1000.0,
        "oz" to 28.349523125,
        "lb" to 453.59237
    )

    private val UNIT_ALIASES: Map<String, String> = mapOf(
        "tsp" to "tsp", "teaspoon" to "tsp", "teaspoons" to "tsp",
        "tbsp" to "tbsp", "tablespoon" to "tbsp", "tablespoons" to "tbsp",
        "cup" to "cup", "cups" to "cup", "c" to "cup",
        "floz" to "floz", "fl oz" to "floz", "fluid ounce" to "floz", "fluid ounces" to "floz",
        "pint" to "pint", "pints" to "pint", "pt" to "pint",
        "quart" to "quart", "quarts" to "quart", "qt" to "quart",
        "gallon" to "gallon", "gallons" to "gallon", "gal" to "gallon",
        "ml" to "ml", "milliliter" to "ml", "milliliters" to "ml",
        "liter" to "liter", "liters" to "liter", "l" to "liter",
        "g" to "g", "gram" to "g", "grams" to "g",
        "kg" to "kg", "kilogram" to "kg", "kilograms" to "kg",
        "oz" to "oz", "ounce" to "oz", "ounces" to "oz",
        "lb" to "lb", "lbs" to "lb", "pound" to "lb", "pounds" to "lb"
    )

    data class UnitMeta(
        val key: String,
        val label: String,
        val displayLabel: String,
        val isVolume: Boolean
    )

    val CONVERTER_UNITS: List<UnitMeta> = listOf(
        UnitMeta("tsp", "tsp", "Teaspoon (tsp)", isVolume = true),
        UnitMeta("tbsp", "tbsp", "Tablespoon (tbsp)", isVolume = true),
        UnitMeta("floz", "fl oz", "Fluid ounce (fl oz)", isVolume = true),
        UnitMeta("cup", "cup", "US cup", isVolume = true),
        UnitMeta("pint", "pint", "Pint (pt)", isVolume = true),
        UnitMeta("quart", "quart", "Quart (qt)", isVolume = true),
        UnitMeta("gallon", "gallon", "Gallon (gal)", isVolume = true),
        UnitMeta("ml", "mL", "Milliliter (mL)", isVolume = true),
        UnitMeta("liter", "L", "Liter (L)", isVolume = true),
        UnitMeta("g", "g", "Gram (g)", isVolume = false),
        UnitMeta("kg", "kg", "Kilogram (kg)", isVolume = false),
        UnitMeta("oz", "oz", "Ounce (oz)", isVolume = false),
        UnitMeta("lb", "lb", "Pound (lb)", isVolume = false)
    )

    private val UNIT_LABELS: Map<String, String> = CONVERTER_UNITS.associate { it.key to it.label }

    data class DensityEntry(
        val key: String,
        val label: String,
        val gPerCup: Double,
        val regex: Regex
    )

    // 95 ingredient densities in strict specificity order so compound names precede generic terms.
    val densities: List<DensityEntry> = listOf(
        DensityEntry("water", "Water", 1.0 * CUP_ML, Regex("\\bwater\\b(?!\\s+chestnuts?)", RegexOption.IGNORE_CASE)),
        DensityEntry("chocolate-chips", "Chocolate chips", 170.0, Regex("\\b(?:semi[- ]?sweet\\s+|milk\\s+|dark\\s+|white\\s+|bittersweet\\s+|mini\\s+)?chocolate chips?\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("sweetened-condensed-milk", "Sweetened condensed milk", 312.0, Regex("\\b(?:sweetened\\s+)?condensed milk\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("coconut-milk", "Coconut milk", 240.0, Regex("\\bcoconut milk\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("buttermilk", "Buttermilk", 1.035 * CUP_ML, Regex("\\bbuttermilk\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("milk", "Milk", 1.03 * CUP_ML, Regex("\\bmilk\\b(?!\\s+(?:chocolate|powder))", RegexOption.IGNORE_CASE)),
        DensityEntry("half-and-half", "Half and half", 1.02 * CUP_ML, Regex("\\bhalf[- ]and[- ]half\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("cream-cheese", "Cream cheese", 227.0, Regex("\\bcream cheese\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("sour-cream", "Sour cream", 0.972 * CUP_ML, Regex("\\bsour cream\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("whipped-cream", "Whipped cream", 60.0, Regex("\\bwhipped\\s+(?:heavy\\s+)?cream\\b(?!\\s+cheese)", RegexOption.IGNORE_CASE)),
        DensityEntry("heavy-cream", "Heavy cream", 0.994 * CUP_ML, Regex("(?<!whipped )(?<!whipped heavy )\\b(?:heavy cream|whipping cream|(?<!ice )cream(?!\\s+of\\b|(?:[- ]style(?:d)?)?\\s+corn\\b|\\s+soda\\b))\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("yogurt", "Yogurt", 1.036 * CUP_ML, Regex("\\byogurt\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("parmesan-cheese", "Parmesan cheese (grated)", 100.0, Regex("\\b(?:grated\\s+|shredded\\s+|freshly\\s+grated\\s+)?parmesan(?:\\s+cheese)?\\b|\\bparmigiano[- ]reggiano\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("ricotta-cheese", "Ricotta cheese", 227.0, Regex("\\bricotta(?:\\s+cheese)?\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("shredded-cheese", "Shredded cheese (cheddar / mozzarella)", 113.0, Regex("\\b(?:shredded|grated)\\s+(?:cheddar|mozzarella|monterey jack|colby|swiss|gruyere|mexican|jack\\s+)?cheese\\b|\\b(?:cheddar|mozzarella)\\s+cheese\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("peanut-butter", "Peanut butter", 1.0905 * CUP_ML, Regex("\\bpeanut butter\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("whipped-butter", "Whipped butter", 151.0, Regex("\\bwhipped butter\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("clarified-butter", "Clarified butter / Ghee", 205.0, Regex("\\b(?:clarified butter|ghee)\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("browned-butter", "Browned butter", 205.0, Regex("\\b(?:browned|brown) butter\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("melted-butter", "Melted butter", 0.95947 * CUP_ML, Regex("\\bmelted(?: unsalted| salted)? butter\\b|\\bbutter,?\\s*melted\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("creamed-butter", "Creamed butter", 0.95947 * CUP_ML, Regex("\\bcreamed(?: unsalted| salted)? butter\\b|\\bbutter,?\\s*creamed\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("softened-butter", "Softened butter", 0.95947 * CUP_ML, Regex("\\b(?:softened|room[- ]temperature|cold|chilled|cubed)(?: unsalted| salted)? butter\\b|\\bbutter,?\\s*(?:softened|at room temperature|cold|cubed)\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("unsalted-butter", "Unsalted butter", 0.95947 * CUP_ML, Regex("\\bunsalted butter\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("salted-butter", "Salted butter", 0.95947 * CUP_ML, Regex("\\bsalted butter\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("butter", "Butter", 0.95947 * CUP_ML, Regex("\\bbutter\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("shortening", "Vegetable shortening", 184.0, Regex("\\b(?:vegetable\\s+)?shortening\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("broth", "Broth", 1.01 * CUP_ML, Regex("\\b(?:broth|stock)\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("coconut-oil", "Coconut oil", 226.0, Regex("\\bcoconut oil\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("olive-oil", "Olive oil", 0.916 * CUP_ML, Regex("\\bolive oil\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("vegetable-oil", "Vegetable oil", 0.92 * CUP_ML, Regex("\\b(?:vegetable|canola) oil\\b|\\boil\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("almond-flour", "Almond flour", 96.0, Regex("\\balmond (?:flour|meal)\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("sifted-cake-flour", "Sifted cake flour", 100.0, Regex("\\bsifted\\s+cake\\s+flour\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("sifted-flour", "Sifted all-purpose flour", 115.0, Regex("\\bsifted\\s+(?:(?:all[- ]purpose|ap|plain)\\s+)?flour\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("bread-flour", "Bread flour", 0.5368 * CUP_ML, Regex("\\bbread flour\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("cake-flour", "Cake flour", 0.48185 * CUP_ML, Regex("\\bcake flour\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("whole-wheat-flour", "Whole wheat flour", 0.50721 * CUP_ML, Regex("\\bwhole[- ]wheat flour\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("all-purpose-flour", "All-purpose flour", 0.50721 * CUP_ML, Regex("\\b(?:all[- ]purpose|ap|plain) flour\\b|(?<!rice )(?<!coconut )\\bflour\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("cornstarch", "Cornstarch", 112.0, Regex("\\bcorn\\s*starch\\b|\\bcornflour\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("cornmeal", "Cornmeal", 156.0, Regex("\\b(?:yellow\\s+|white\\s+)?corn\\s*meal\\b|\\bpolenta\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("panko-breadcrumbs", "Panko breadcrumbs", 60.0, Regex("\\bpanko(?:\\s+bread\\s*crumbs?)?\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("breadcrumbs", "Breadcrumbs (dried)", 112.0, Regex("\\b(?:dried\\s+|dry\\s+|seasoned\\s+|plain\\s+|italian\\s+)?bread\\s*crumbs?\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("loose-brown-sugar", "Loose brown sugar", 145.0, Regex("\\b(?:loose|unpacked|loosely[- ]packed)\\s+(?:(?:light|dark)\\s+)?brown sugar\\b|\\bbrown sugar,?\\s*\\(?(?:loosely[- ]packed|unpacked)\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("brown-sugar", "Brown sugar", 0.9003 * CUP_ML, Regex("\\bpacked brown sugar\\b|\\bbrown sugar\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("powdered-sugar", "Powdered sugar", 0.47762 * CUP_ML, Regex("\\b(?:powdered|confectioners'?|icing) sugar\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("granulated-sugar", "Granulated sugar", 0.84535 * CUP_ML, Regex("\\b(?:granulated|white) sugar\\b|\\bsugar\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("morton-kosher-salt", "Morton kosher salt", 0.97384 * CUP_ML, Regex("\\bmorton['\u2019]?s? kosher salt\\b|\\bkosher salt,?\\s*\\(?morton\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("diamond-kosher-salt", "Diamond Crystal kosher salt", 0.58836 * CUP_ML, Regex("\\b(?:diamond crystal|diamond) kosher salt\\b|\\bkosher salt\\b", RegexOption.IGNORE_CASE)),
        // Keep sea salt unconverted via negative lookbehind matching unit-conversions.js.
        DensityEntry("table-salt", "Table salt", 1.2173 * CUP_ML, Regex("\\btable salt\\b|(?<!sea )(?<!garlic )\\bsalt\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("red-pepper-flakes", "Red pepper flakes", 96.0, Regex("\\b(?:crushed\\s+red\\s+pepper(?:\\s+flakes)?|red\\s+(?:pepper|chil[ie])\\s+flakes)\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("cayenne", "Cayenne pepper", 86.4, Regex("\\bcayenne(?:\\s+pepper)?\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("white-pepper", "White pepper", 113.6, Regex("\\b(?:freshly\\s+ground\\s+|ground\\s+)?white\\s+pepper(?:corns?)?\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("green-bell-pepper", "Green bell pepper", 149.0, Regex("\\bgreen\\s+bell\\s+peppers?\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("red-bell-pepper", "Red bell pepper", 149.0, Regex("\\bred\\s+bell\\s+peppers?\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("bell-pepper", "Bell pepper", 149.0, Regex("\\bbell\\s+peppers?\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("black-pepper", "Black pepper (ground)", 110.4, Regex("\\b(?:freshly\\s+(?:ground|cracked)\\s+|ground\\s+|cracked\\s+|coarse\\s+)?black pepper\\b|\\bpeppercorns?\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("yeast", "Yeast (active dry / instant)", 149.0, Regex("(?<!nutritional )\\b(?:active\\s+dry\\s+|instant\\s+|rapid[- ]rise\\s+|quick[- ]rise\\s+|bread\\s+machine\\s+|dry\\s+)?yeast\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("baking-powder", "Baking powder", 0.97384 * CUP_ML, Regex("\\bbaking powder\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("baking-soda", "Baking soda", 0.93327 * CUP_ML, Regex("\\bbaking soda\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("cinnamon", "Ground cinnamon", 125.0, Regex("\\b(?:ground\\s+)?cinnamon\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("garlic-powder", "Garlic powder", 155.0, Regex("\\bgarlic powder\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("paprika", "Paprika", 109.0, Regex("\\b(?:smoked\\s+|sweet\\s+|hot\\s+|hungarian\\s+)?paprika\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("vanilla-extract", "Vanilla extract", 208.0, Regex("\\b(?:pure\\s+)?vanilla(?:\\s+extract)?\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("honey", "Honey", 1.4371 * CUP_ML, Regex("\\bhoney\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("maple-syrup", "Maple syrup", 1.32 * CUP_ML, Regex("\\bmaple syrup\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("molasses", "Molasses", 340.0, Regex("\\b(?:dark\\s+|light\\s+|blackstrap\\s+|unsulphured\\s+)?molasses\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("corn-syrup", "Corn syrup", 312.0, Regex("\\b(?:light\\s+|dark\\s+)?corn syrup\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("vinegar", "Vinegar", 239.0, Regex("\\b(?:apple cider\\s+|white wine\\s+|red wine\\s+|balsamic\\s+|rice\\s+|distilled\\s+|white\\s+)?vinegar\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("soy-sauce", "Soy sauce", 255.0, Regex("\\b(?:low[- ]sodium\\s+|dark\\s+|light\\s+)?soy sauce\\b|\\btamari\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("lemon-juice", "Lemon / lime juice", 244.0, Regex("\\b(?:fresh(?:ly)?\\s+(?:squeezed\\s+)?)?(?:lemon|lime) juice\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("mayonnaise", "Mayonnaise", 226.0, Regex("\\b(?:mayonnaise|mayo)\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("ketchup", "Ketchup", 240.0, Regex("\\bketchup\\b|\\bcatsup\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("dijon-mustard", "Mustard (Dijon / yellow)", 249.0, Regex("\\b(?:dijon\\s+|yellow\\s+|whole[- ]grain\\s+|spicy\\s+brown\\s+|prepared\\s+)?mustard\\b(?!\\s+(?:seed|powder|greens))", RegexOption.IGNORE_CASE)),
        DensityEntry("cocoa-powder", "Cocoa powder", 0.35505 * CUP_ML, Regex("\\bcocoa powder\\b|\\bcocoa\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("rolled-oats", "Rolled oats", 0.38041 * CUP_ML, Regex("\\brolled oats\\b|\\boats\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("white-rice", "White rice", 0.78195 * CUP_ML, Regex("\\b(?:uncooked|dry|white)?\\s*rice\\b(?!\\s+flour)", RegexOption.IGNORE_CASE)),
        DensityEntry("tomato-paste", "Tomato paste", 1.1074 * CUP_ML, Regex("\\btomato paste\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("tomato-sauce", "Tomato sauce / Marinara", 245.0, Regex("\\b(?:tomato sauce|marinara(?:\\s+sauce)?|crushed tomatoes|diced tomatoes)\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("walnuts", "Walnuts / Pecans (chopped)", 113.0, Regex("\\b(?:chopped\\s+|toasted\\s+)?(?:walnuts?|pecans?)\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("raisins", "Raisins / Dried cranberries", 149.0, Regex("\\b(?:golden\\s+)?raisins?\\b|\\bdried cranberries\\b|\\bcraisins?\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("chopped-onion", "Chopped onion", 160.0, Regex("\\b(?:chopped\\s+|diced\\s+|minced\\s+)?(?:yellow\\s+|white\\s+|red\\s+|sweet\\s+)?onions?\\b(?!\\s+powder)", RegexOption.IGNORE_CASE)),
        DensityEntry("margarine", "Margarine", 227.0, Regex("\\bmargarine\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("garlic", "Garlic (minced)", 136.0, Regex("\\bgarlic\\b(?!\\s+(?:powder|salt|bread))", RegexOption.IGNORE_CASE)),
        DensityEntry("nutmeg", "Nutmeg", 105.6, Regex("\\bnutmeg\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("worcestershire", "Worcestershire sauce", 272.0, Regex("\\bworcestershire\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("dried-parsley", "Dried parsley", 24.0, Regex("\\bdried\\s+parsley\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("parsley", "Parsley (fresh, chopped)", 60.0, Regex("\\bparsley\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("dried-basil", "Dried basil", 33.6, Regex("\\bdried\\s+basil\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("basil", "Basil (fresh, chopped)", 24.0, Regex("\\bbasil\\b(?!\\s+pesto)", RegexOption.IGNORE_CASE)),
        DensityEntry("oregano", "Dried oregano", 48.0, Regex("(?<!fresh )\\boregano\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("celery", "Celery (chopped)", 101.0, Regex("\\bcelery\\b(?!\\s+(?:salt|seed|soup))", RegexOption.IGNORE_CASE)),
        DensityEntry("carrot", "Carrots (chopped)", 128.0, Regex("\\bcarrots?\\b", RegexOption.IGNORE_CASE)),
        DensityEntry("mushroom", "Mushrooms (sliced)", 70.0, Regex("\\bmushrooms?\\b(?!\\s+(?:soup|broth))", RegexOption.IGNORE_CASE)),
        DensityEntry("potato", "Potatoes (diced)", 150.0, Regex("(?<!sweet )\\bpotato(?:es)?\\b(?!\\s+(?:starch|flakes|chips|flour))", RegexOption.IGNORE_CASE)),
        DensityEntry("tomato", "Tomatoes (chopped)", 180.0, Regex("(?<!dried )\\btomato(?:es)?\\b(?!\\s+(?:soup|juice|puree|paste|sauce))", RegexOption.IGNORE_CASE)),
        DensityEntry("pepper", "Pepper", 110.4, Regex("^\\s*(?:of\\s+)?(?:(?:freshly\\s+)?(?:ground|cracked)\\s+)?pepper\\b(?!\\s*(?:flakes|jack|sauce|jelly))", RegexOption.IGNORE_CASE))
    )

    private val UNICODE_FRACS: Map<String, Double> = mapOf(
        "¼" to 1.0 / 4.0,
        "½" to 1.0 / 2.0,
        "¾" to 3.0 / 4.0,
        "⅓" to 1.0 / 3.0,
        "⅔" to 2.0 / 3.0,
        "⅛" to 1.0 / 8.0,
        "⅜" to 3.0 / 8.0,
        "⅝" to 5.0 / 8.0,
        "⅞" to 7.0 / 8.0
    )

    private val FRACTION_LABELS: Map<String, String> = mapOf(
        "1/8" to "⅛",
        "1/4" to "¼",
        "3/8" to "⅜",
        "1/2" to "½",
        "5/8" to "⅝",
        "3/4" to "¾",
        "7/8" to "⅞"
    )

    private val QUANTITY_PATTERN =
        """(?:\d+\s+\d+/\d+|\d+/\d+|\d+(?:\.\d+)?(?:\s*[¼½¾⅓⅔⅛⅜⅝⅞])?|[¼½¾⅓⅔⅛⅜⅝⅞])"""
    private val UNIT_PATTERN =
        """(?:fluid\s+ounces?|fl\.?\s*oz|tablespoons?|tbsp\.?|teaspoons?|tsp\.?|cups?|c|pints?|pt\.?|quarts?|qt\.?|gallons?|gal\.?|milliliters?|ml|liters?|l|kilograms?|kg|grams?|g|ounces?|oz|pounds?|lbs?|lb)"""

    private val AMOUNT_UNIT_RE = Regex(
        """(?<![\w./-])($QUANTITY_PATTERN)\s+($UNIT_PATTERN)(?![a-zA-Z])""",
        RegexOption.IGNORE_CASE
    )

    private val MIXED_RE = Regex("""^(\d+)\s+(\d+)/(\d+)$""")
    private val FRAC_RE = Regex("""^(\d+)/(\d+)$""")
    private val COMPACT_MIXED_RE = Regex("""^(\d+(?:\.\d+)?)\s*([¼½¾⅓⅔⅛⅜⅝⅞])$""")

    data class ConvertResult(
        val ok: Boolean,
        val text: String? = null,
        val value: Double? = null,
        val approximate: Boolean = false,
        val ingredient: String? = null,
        val error: String? = null
    )

    fun volumeToMilliliters(amount: Double, unit: String): Double? {
        val norm = normalizeUnit(unit) ?: return null
        val factor = VOLUME_TO_ML[norm] ?: return null
        return amount * factor
    }

    fun weightToGrams(amount: Double, unit: String): Double? {
        val norm = normalizeUnit(unit) ?: return null
        val factor = WEIGHT_TO_G[norm] ?: return null
        return amount * factor
    }

    fun densityFor(text: String): Double? {
        val lower = text.lowercase(Locale.US)
        val entry = densities.firstOrNull { it.regex.containsMatchIn(lower) }
        return entry?.let { it.gPerCup / CUP_ML }
    }

    fun normalizeUnit(raw: String): String? {
        val key = raw.lowercase(Locale.US)
            .replace(".", "")
            .replace(Regex("""\s+"""), " ")
            .trim()
        return UNIT_ALIASES[key]
    }

    fun parseQuantity(text: String): Double? {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return null

        MIXED_RE.matchEntire(trimmed)?.let { m ->
            val whole = m.groupValues[1].toDoubleOrNull() ?: return null
            val num = m.groupValues[2].toDoubleOrNull() ?: return null
            val den = m.groupValues[3].toDoubleOrNull() ?: return null
            if (den == 0.0) return null
            return whole + num / den
        }
        FRAC_RE.matchEntire(trimmed)?.let { m ->
            val num = m.groupValues[1].toDoubleOrNull() ?: return null
            val den = m.groupValues[2].toDoubleOrNull() ?: return null
            if (den == 0.0) return null
            return num / den
        }
        COMPACT_MIXED_RE.matchEntire(trimmed)?.let { m ->
            val whole = m.groupValues[1].toDoubleOrNull() ?: return null
            val frac = UNICODE_FRACS[m.groupValues[2]] ?: return null
            return whole + frac
        }
        UNICODE_FRACS[trimmed]?.let { return it }
        return trimmed.toDoubleOrNull()?.takeIf { it.isFinite() }
    }

    fun formatNumber(value: Double): String {
        if (!value.isFinite()) return ""
        return if (abs(value - floor(value)) < 1e-9) {
            floor(value).toLong().toString()
        } else {
            value.toString().trimEnd('0').trimEnd('.')
        }
    }

    private fun jsRound(value: Double): Double = floor(value + 0.5)

    private fun gcd(a: Int, b: Int): Int = if (b != 0) gcd(b, a % b) else a

    private fun roundFraction(value: Double, denominator: Int): String {
        val rounded = jsRound(value * denominator) / denominator
        val whole = floor(rounded + 1e-9).toInt()
        val numerator = jsRound((rounded - whole) * denominator).toInt()
        if (numerator == 0) return whole.toString()
        val divisor = gcd(numerator, denominator)
        val fractionKey = "${numerator / divisor}/${denominator / divisor}"
        val label = FRACTION_LABELS[fractionKey]
            ?: return String.format(Locale.US, "%.2f", rounded).replace(Regex("""\.?0+$"""), "")
        return if (whole != 0) "$whole $label" else label
    }

    fun formatUsQuantity(value: Double): String = roundFraction(value, 8)

    private fun formatUSVolume(ml: Double): Pair<String, String> {
        val cups = ml / CUP_ML
        if (cups >= 0.25) {
            val amount = roundFraction(cups, 8)
            val unit = if (jsRound(cups * 8) / 8 <= 1.0) "cup" else "cups"
            return amount to unit
        }
        val tablespoons = ml / (VOLUME_TO_ML.getValue("tbsp"))
        if (tablespoons >= 1.0) {
            return roundFraction(tablespoons, 4) to "tbsp"
        }
        val teaspoons = ml / (VOLUME_TO_ML.getValue("tsp"))
        return roundFraction(teaspoons, 4) to "tsp"
    }

    // In recipes, "ounces" of a pourable liquid means fluid ounces.
    private val LIQUID_START = Regex("""^\s*(?:of\s+)?(?:(?:whole|skim|2%|low[- ]fat|low[- ]sodium|warm|cold|hot|fresh|chicken|beef|vegetable|olive|canola|coconut|heavy|light|whipping|apple cider|white|lemon|lime)\s+)*(?:water|milk|buttermilk|half[- ]and[- ]half|cream|broth|stock|oil|vinegar|juice)\b(?!\s+(?:cheese|chocolate|chestnuts?|powder))""", RegexOption.IGNORE_CASE)
    // Package sizes such as "14 oz can" are left alone in volume mode.
    private val PACKAGE_START = Regex("""^\s*\)?\s*(?:cans?|jars?|packages?|pkg|bags?|box(?:es)?|bottles?|containers?)\b""", RegexOption.IGNORE_CASE)

    private fun convertMeasurement(
        quantityRaw: String,
        unitRaw: String,
        context: String,
        mode: UnitMode
    ): String? {
        var unit = normalizeUnit(unitRaw) ?: return null
        val amount = parseQuantity(quantityRaw) ?: return null
        if (mode == UnitMode.US && (unit == "oz" || unit == "lb") && PACKAGE_START.containsMatchIn(context)) return null
        if (unit == "oz" && LIQUID_START.containsMatchIn(context)) unit = "floz"
        if (!amount.isFinite() || amount <= 0.0) return null

        val isVolume = VOLUME_TO_ML.containsKey(unit)
        val isWeight = WEIGHT_TO_G.containsKey(unit)
        if (!isVolume && !isWeight) return null

        return when (mode) {
            UnitMode.ORIGINAL -> null
            UnitMode.METRIC -> {
                val grams = if (isWeight) {
                    amount * WEIGHT_TO_G.getValue(unit)
                } else {
                    val density = densityFor(context) ?: return null
                    amount * VOLUME_TO_ML.getValue(unit) * density
                }
                val rounded = if (grams < 10.0) {
                    jsRound(grams * 10.0) / 10.0
                } else {
                    jsRound(grams)
                }
                "≈ ${formatNumber(rounded)} g"
            }
            UnitMode.US -> {
                val ml = if (isVolume) {
                    amount * VOLUME_TO_ML.getValue(unit)
                } else {
                    val density = densityFor(context) ?: return null
                    amount * WEIGHT_TO_G.getValue(unit) / density
                }
                val (amt, unitLabel) = formatUSVolume(ml)
                "≈ $amt $unitLabel"
            }
        }
    }

    fun convertLine(line: String, mode: UnitMode): String {
        if (mode == UnitMode.ORIGINAL || line.isEmpty()) return line
        val matches = AMOUNT_UNIT_RE.findAll(line).toList()
        if (matches.isEmpty()) return line

        val out = StringBuilder(line.length + 16)
        var cursor = 0
        for (i in matches.indices) {
            val match = matches[i]
            val contextStart = match.range.last + 1
            val contextEnd = if (i + 1 < matches.size) matches[i + 1].range.first else line.length
            val context = line.substring(contextStart, contextEnd)
            val replacement = convertMeasurement(
                quantityRaw = match.groupValues[1],
                unitRaw = match.groupValues[2],
                context = context,
                mode = mode
            )
            out.append(line, cursor, match.range.first)
            if (replacement != null) {
                out.append(replacement)
            } else {
                out.append(match.value)
            }
            cursor = contextStart
        }
        out.append(line, cursor, line.length)
        return out.toString()
    }

    fun convertAmount(
        amountStr: String,
        fromUnit: String,
        toUnit: String,
        ingredientKey: String?,
        decimalPlaces: Int = 1
    ): ConvertResult {
        val amount = parseQuantity(amountStr)
            ?: return ConvertResult(ok = false, error = "Enter a valid positive amount.")
        if (!amount.isFinite() || amount <= 0.0) {
            return ConvertResult(ok = false, error = "Enter a valid positive amount.")
        }

        val from = normalizeUnit(fromUnit)
            ?: return ConvertResult(ok = false, error = "Choose a valid source unit.")
        val to = normalizeUnit(toUnit)
            ?: return ConvertResult(ok = false, error = "Choose a valid target unit.")

        val fromIsVolume = VOLUME_TO_ML.containsKey(from)
        val toIsVolume = VOLUME_TO_ML.containsKey(to)
        val fromIsWeight = WEIGHT_TO_G.containsKey(from)
        val toIsWeight = WEIGHT_TO_G.containsKey(to)
        if ((!fromIsVolume && !fromIsWeight) || (!toIsVolume && !toIsWeight)) {
            return ConvertResult(ok = false, error = "Unsupported unit conversion.")
        }

        val approximate = fromIsVolume != toIsVolume
        var matchedIngredient: String? = null

        val rawResult = if (fromIsVolume && toIsVolume) {
            amount * VOLUME_TO_ML.getValue(from) / VOLUME_TO_ML.getValue(to)
        } else if (fromIsWeight && toIsWeight) {
            amount * WEIGHT_TO_G.getValue(from) / WEIGHT_TO_G.getValue(to)
        } else {
            val entry = if (!ingredientKey.isNullOrBlank()) {
                densities.firstOrNull {
                    it.key.equals(ingredientKey, ignoreCase = true) ||
                        it.label.equals(ingredientKey, ignoreCase = true)
                }
            } else null
            if (entry == null) {
                return ConvertResult(
                    ok = false,
                    error = "Select an ingredient for weight ↔ volume conversions."
                )
            }
            matchedIngredient = entry.label
            if (fromIsVolume) {
                val grams = amount * VOLUME_TO_ML.getValue(from) * entry.gPerCup / CUP_ML
                grams / WEIGHT_TO_G.getValue(to)
            } else {
                val grams = amount * WEIGHT_TO_G.getValue(from)
                val ml = grams * CUP_ML / entry.gPerCup
                ml / VOLUME_TO_ML.getValue(to)
            }
        }

        val places = decimalPlaces.coerceIn(1, 4)
        val roundedValue = String.format(Locale.US, "%.${places}f", rawResult).toDouble()
        val unitLabel = UNIT_LABELS[to] ?: to
        val formattedVal = formatNumber(roundedValue)
        val prefix = if (approximate) "≈ " else ""
        return ConvertResult(
            ok = true,
            text = "$prefix$formattedVal $unitLabel",
            value = roundedValue,
            approximate = approximate,
            ingredient = matchedIngredient
        )
    }

    /**
     * Non-destructively converts ingredient lines and non-subhead instruction lines.
     */
    fun applyUnitMode(recipe: RecipeData, mode: UnitMode): RecipeData {
        if (mode == UnitMode.ORIGINAL) return recipe

        val convertedIngredients = recipe.ingredientsText
            .lines()
            .joinToString("\n") { raw ->
                if (raw.isBlank()) raw else convertLine(raw, mode)
            }

        val convertedSteps = recipe.stepsText
            .lines()
            .joinToString("\n") { raw ->
                val trimmed = raw.trim()
                val isSubhead = trimmed.startsWith("**") && trimmed.endsWith("**") && trimmed.length > 4
                if (trimmed.isEmpty() || isSubhead) raw else convertLine(raw, mode)
            }

        return recipe.copy(
            ingredientsText = convertedIngredients,
            stepsText = convertedSteps
        )
    }
}
