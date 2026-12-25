package com.example.shiftly.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import coil.size.Scale
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.theme.GoogleSansFontFamily
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

@Immutable
data class BankCardColorOption(
    val label: String,
    val startColor: Color,
    val endColor: Color = startColor,
    val styleMode: CardStyleMode = if (startColor == endColor) CardStyleMode.SOLID else CardStyleMode.GRADIENT
) {
    fun toCardStyle(
        themeKey: String = BankCardTheme.NAVY.key,
        cardFinish: CardFinish = CardFinish.MATTE
    ): BankCardStyleSpec = BankCardStyleSpec(
        themeKey = themeKey,
        styleMode = styleMode,
        primaryColorHex = startColor.toHexString(),
        secondaryColorHex = endColor.toHexString(),
        gradientDirection = CardGradientDirection.DIAGONAL,
        cardFinish = cardFinish,
        textColorMode = CardTextColorMode.AUTO
    )
}

@Immutable
data class BankBrandProfile(
    val id: String,
    val displayName: String,
    val aliases: List<String>,
    val appStoreId: Long,
    val fallbackLogoUrl: String,
    val primaryColor: Color,
    val secondaryColor: Color = primaryColor,
    val styleMode: CardStyleMode = if (primaryColor == secondaryColor) CardStyleMode.SOLID else CardStyleMode.GRADIENT,
    val cardFinish: CardFinish = CardFinish.MATTE,
    val colorVariants: List<BankCardColorOption> = emptyList()
) {
    /** True only when this bank issues multiple distinct card colors and should remain customizable. */
    val allowsColorCustomization: Boolean
        get() = colorVariants.size > 1

    fun defaultCardStyle(): BankCardStyleSpec = BankCardStyleSpec(
        themeKey = BankCardTheme.NAVY.key,
        styleMode = styleMode,
        primaryColorHex = primaryColor.toHexString(),
        secondaryColorHex = secondaryColor.toHexString(),
        gradientDirection = CardGradientDirection.DIAGONAL,
        cardFinish = cardFinish,
        textColorMode = CardTextColorMode.AUTO
    )
}

object BankBrandCatalog {

    val brands: List<BankBrandProfile> = listOf(
        // =========================================================================
        // E-Wallets & Digital Banks (Dedicated single-color brands)
        // =========================================================================
        BankBrandProfile(
            id = "gcash",
            displayName = "GCash",
            aliases = listOf("gcash", "g cash", "gcash card", "gcash visa", "gcash mastercard"),
            appStoreId = 520020791L,
            fallbackLogoUrl = "https://is1-ssl.mzstatic.com/image/thumb/Purple221/v4/df/58/24/df582414-b544-fcd7-2653-b91c7f48fdb5/AppIcon-0-0-1x_U007emarketing-0-6-0-sRGB-85-220.png/256x256bb.jpg",
            primaryColor = Color(0xFF007DFE),
            secondaryColor = Color(0xFF0052CC)
        ),
        BankBrandProfile(
            id = "maribank",
            displayName = "MariBank",
            aliases = listOf("maribank", "mari bank", "seabank", "sea bank"),
            appStoreId = 1592249158L,
            fallbackLogoUrl = "https://is1-ssl.mzstatic.com/image/thumb/Purple221/v4/0f/44/b6/0f44b609-bfbc-8728-5339-65db92e6dd5a/AppIcon-PH-0-0-1x_U007emarketing-0-8-0-85-220.png/256x256bb.jpg",
            primaryColor = Color(0xFFEA5F00),
            secondaryColor = Color(0xFFFF8533)
        ),
        BankBrandProfile(
            id = "landbank",
            displayName = "LandBank",
            aliases = listOf("landbank", "land bank", "lbp"),
            appStoreId = 950232162L,
            fallbackLogoUrl = "https://is1-ssl.mzstatic.com/image/thumb/Purple211/v4/fe/45/be/fe45bea8-c770-0915-53f4-f9f2669a202f/AppIcon-0-0-1x_U007ephone-0-1-0-85-220.png/256x256bb.jpg",
            primaryColor = Color(0xFF007A33),
            secondaryColor = Color(0xFF005724)
        ),
        BankBrandProfile(
            id = "cimb",
            displayName = "CIMB Bank",
            aliases = listOf("cimb", "cimb bank", "gsave", "upsave", "fast plus"),
            appStoreId = 1603056657L,
            fallbackLogoUrl = "https://is1-ssl.mzstatic.com/image/thumb/Purple221/v4/43/6b/8d/436b8d26-a415-625d-085a-8f084477227c/AppIcon-0-0-1x_U007emarketing-0-6-0-P3-85-220.png/256x256bb.jpg",
            primaryColor = Color(0xFFCC000A),
            secondaryColor = Color(0xFF8F0008)
        ),
        BankBrandProfile(
            id = "tonik",
            displayName = "Tonik",
            aliases = listOf("tonik", "tonik bank"),
            appStoreId = 1541576007L,
            fallbackLogoUrl = "https://is1-ssl.mzstatic.com/image/thumb/Purple211/v4/65/9d/62/659d623b-668c-987d-aedf-207a4fdc82ed/AppIcon-0-0-1x_U007emarketing-0-6-0-85-220.png/256x256bb.jpg",
            primaryColor = Color(0xFF5E17EB),
            secondaryColor = Color(0xFF8338EC)
        ),
        BankBrandProfile(
            id = "uno",
            displayName = "UNO Bank",
            aliases = listOf("uno bank", "uno digital", "unobank"),
            appStoreId = 1622000247L,
            fallbackLogoUrl = "https://is1-ssl.mzstatic.com/image/thumb/Purple221/v4/0b/c2/7e/0bc27ebb-6cc2-c2e9-aa69-c998f2f4203b/AppIcon-0-0-1x_U007emarketing-0-10-0-85-220.png/256x256bb.jpg",
            primaryColor = Color(0xFF0956BF),
            secondaryColor = Color(0xFF063B85)
        ),
        BankBrandProfile(
            id = "ownbank",
            displayName = "OwnBank",
            aliases = listOf("ownbank", "own bank"),
            appStoreId = 1623288463L,
            fallbackLogoUrl = "https://is1-ssl.mzstatic.com/image/thumb/Purple211/v4/39/32/3d/39323d7e-888b-629d-7125-732a1b73f623/AppIcon-1x_U007emarketing-0-11-0-85-220-0.png/256x256bb.jpg",
            primaryColor = Color(0xFF0B2256),
            secondaryColor = Color(0xFF183E8F)
        ),
        BankBrandProfile(
            id = "komo",
            displayName = "Komo",
            aliases = listOf("komo", "komo eastwest"),
            appStoreId = 1450590168L,
            fallbackLogoUrl = "https://is1-ssl.mzstatic.com/image/thumb/Purple221/v4/29/6a/d6/296ad6f9-d54b-d1c6-0c06-17ecba3eace8/AppIcon-1x_U007emarketing-0-8-0-85-220-0.png/256x256bb.jpg",
            primaryColor = Color(0xFF00A99D),
            secondaryColor = Color(0xFF007A72)
        ),
        BankBrandProfile(
            id = "psbank",
            displayName = "PSBank",
            aliases = listOf("psbank", "ps bank", "philippine savings bank"),
            appStoreId = 807365364L,
            fallbackLogoUrl = "https://is1-ssl.mzstatic.com/image/thumb/Purple221/v4/63/d4/6f/63d46fc4-9621-1c53-6349-338ab80da442/AppIcon-0-0-1x_U007emarketing-0-8-0-0-GLES2_U002c0-85-220.jpeg/256x256bb.jpg",
            primaryColor = Color(0xFF004B93),
            secondaryColor = Color(0xFF003366)
        ),
        BankBrandProfile(
            id = "bdopay",
            displayName = "BDO Pay",
            aliases = listOf("bdo pay", "bdopay"),
            appStoreId = 6450918577L,
            fallbackLogoUrl = "https://is1-ssl.mzstatic.com/image/thumb/Purple211/v4/79/8a/7d/798a7d8d-5d0e-618a-e0ad-cd4cdfbca097/AppIcon-0-0-1x_U007ephone-0-1-0-85-220.png/256x256bb.jpg",
            primaryColor = Color(0xFF0038A8),
            secondaryColor = Color(0xFF0057E7)
        ),
        BankBrandProfile(
            id = "vybe",
            displayName = "VYBE",
            aliases = listOf("vybe", "vybe bpi", "vybe by bpi"),
            appStoreId = 1621461906L,
            fallbackLogoUrl = "https://is1-ssl.mzstatic.com/image/thumb/Purple211/v4/de/a6/19/dea61954-d8db-9315-3ca2-cbe8aab0d0cc/AppIcon-0-0-1x_U007emarketing-0-8-0-0-85-220.png/256x256bb.jpg",
            primaryColor = Color(0xFFB11116),
            secondaryColor = Color(0xFF7E0A0E)
        ),
        BankBrandProfile(
            id = "banko",
            displayName = "BanKo",
            aliases = listOf("banko", "bpi banko"),
            appStoreId = 1401097498L,
            fallbackLogoUrl = "https://is1-ssl.mzstatic.com/image/thumb/Purple211/v4/2c/ac/60/2cac60c5-a202-cfc3-0c20-6b300c6888e9/AppIcon-0-0-1x_U007emarketing-0-11-0-85-220.png/256x256bb.jpg",
            primaryColor = Color(0xFF00897B),
            secondaryColor = Color(0xFF005E54)
        ),
        BankBrandProfile(
            id = "diskartech",
            displayName = "DiskarTech",
            aliases = listOf("diskartech", "rcbc diskartech"),
            appStoreId = 1510913146L,
            fallbackLogoUrl = "https://is1-ssl.mzstatic.com/image/thumb/Purple221/v4/fb/18/f2/fb18f245-5ad1-b980-6fb8-4c78a041a8c0/AppIcon-1x_U007emarketing-0-6-0-85-220-0.png/256x256bb.jpg",
            primaryColor = Color(0xFF0284C7),
            secondaryColor = Color(0xFF0369A1)
        ),
        BankBrandProfile(
            id = "uniondigital",
            displayName = "UnionDigital",
            aliases = listOf("uniondigital", "union digital", "ud bank"),
            appStoreId = 1631487699L,
            fallbackLogoUrl = "https://is1-ssl.mzstatic.com/image/thumb/Purple221/v4/91/cf/c0/91cfc059-4ad4-02ea-d739-22515bb997d8/AppIcon-production-0-0-1x_U007emarketing-0-8-0-85-220.png/256x256bb.jpg",
            primaryColor = Color(0xFFF97316),
            secondaryColor = Color(0xFFC2410C)
        ),
        BankBrandProfile(
            id = "hellomoney",
            displayName = "HelloMoney",
            aliases = listOf("hellomoney", "hello money"),
            appStoreId = 1459989013L,
            fallbackLogoUrl = "https://is1-ssl.mzstatic.com/image/thumb/Purple221/v4/d5/2e/5c/d52e5c81-5c84-846a-7579-76960e1c7c36/HelloMoneyAppIcon-0-0-1x_U007emarketing-0-11-0-85-220.png/256x256bb.jpg",
            primaryColor = Color(0xFFE11D48),
            secondaryColor = Color(0xFFBE123C)
        ),
        BankBrandProfile(
            id = "aub",
            displayName = "AUB",
            aliases = listOf("aub", "asia united bank"),
            appStoreId = 569043312L,
            fallbackLogoUrl = "https://is1-ssl.mzstatic.com/image/thumb/Purple211/v4/4c/7e/60/4c7e60a8-5cef-cbc9-e6fb-a193030531ea/AppIcon-0-0-1x_U007emarketing-0-7-0-85-220.png/256x256bb.jpg",
            primaryColor = Color(0xFFB91C1C),
            secondaryColor = Color(0xFF7F1D1D)
        ),
        BankBrandProfile(
            id = "maybank",
            displayName = "Maybank",
            aliases = listOf("maybank", "maybank2u"),
            appStoreId = 6504782173L,
            fallbackLogoUrl = "https://is1-ssl.mzstatic.com/image/thumb/Purple211/v4/b3/82/c7/b382c73c-3aff-adc5-b8ad-7656a38e946a/AppIcon-0-0-1x_U007emarketing-0-6-0-85-220.png/256x256bb.jpg",
            primaryColor = Color(0xFFFFC600),
            secondaryColor = Color(0xFFE6AE00)
        ),
        BankBrandProfile(
            id = "pbcom",
            displayName = "PBCOM",
            aliases = listOf("pbcom", "pbcomobile", "philippine bank of communications"),
            appStoreId = 1481294310L,
            fallbackLogoUrl = "https://is1-ssl.mzstatic.com/image/thumb/Purple221/v4/46/7e/31/467e31c7-a262-e38b-2483-12e67ed60384/AppIcon-0-0-1x_U007emarketing-0-0-0-8-0-0-85-220.png/256x256bb.jpg",
            primaryColor = Color(0xFFA81820),
            secondaryColor = Color(0xFF780F15)
        ),
        BankBrandProfile(
            id = "bankcom",
            displayName = "BankCom",
            aliases = listOf("bankcom", "bank of commerce"),
            appStoreId = 1458685913L,
            fallbackLogoUrl = "https://is1-ssl.mzstatic.com/image/thumb/Purple221/v4/35/1e/36/351e360c-963b-1f12-6a4e-71ad5fd828ed/AppIcon-2-0-0-1x_U007emarketing-0-0-0-6-0-0-85-220.png/256x256bb.jpg",
            primaryColor = Color(0xFFB71C1C),
            secondaryColor = Color(0xFF880E1F)
        ),
        BankBrandProfile(
            id = "ofbank",
            displayName = "OFBank",
            aliases = listOf("ofbank", "overseas filipino bank"),
            appStoreId = 1396335444L,
            fallbackLogoUrl = "https://is1-ssl.mzstatic.com/image/thumb/Purple221/v4/59/29/97/59299757-b12c-1e8b-f39f-46d78b6e40f7/AppIcon-0-0-1x_U007emarketing-0-9-0-85-220.jpeg/256x256bb.jpg",
            primaryColor = Color(0xFF047857),
            secondaryColor = Color(0xFF065F46)
        ),
        BankBrandProfile(
            id = "netbank",
            displayName = "Netbank",
            aliases = listOf("netbank", "net bank"),
            appStoreId = 1627656688L,
            fallbackLogoUrl = "https://is1-ssl.mzstatic.com/image/thumb/Purple221/v4/05/81/88/05818801-1973-f6c1-2dfa-37b895f4ce43/AppIcon-1x_U007emarketing-0-11-0-85-220-0.png/256x256bb.jpg",
            primaryColor = Color(0xFF1E3A8A),
            secondaryColor = Color(0xFF172554)
        ),
        BankBrandProfile(
            id = "shopeepay",
            displayName = "ShopeePay",
            aliases = listOf("shopeepay", "shopee pay", "shopee"),
            appStoreId = 959841854L,
            fallbackLogoUrl = "https://is1-ssl.mzstatic.com/image/thumb/Purple221/v4/41/96/02/4196020b-8859-6d47-7d58-5ed3418bad06/AppIcon-0-0-1x_U007emarketing-0-6-0-0-85-220.png/256x256bb.jpg",
            primaryColor = Color(0xFFEE4D2D),
            secondaryColor = Color(0xFFD73211)
        ),
        BankBrandProfile(
            id = "grabpay",
            displayName = "GrabPay",
            aliases = listOf("grabpay", "grab pay", "grab"),
            appStoreId = 647268330L,
            fallbackLogoUrl = "https://is1-ssl.mzstatic.com/image/thumb/Purple211/v4/f7/10/09/f710097a-fc29-6e9e-c264-0db19fd3ffc5/GrabIcon-0-0-1x_U007emarketing-0-6-0-85-220.png/256x256bb.jpg",
            primaryColor = Color(0xFF00B14F),
            secondaryColor = Color(0xFF008A3D)
        ),
        BankBrandProfile(
            id = "coins",
            displayName = "Coins.ph",
            aliases = listOf("coins.ph", "coinsph", "coins"),
            appStoreId = 972324049L,
            fallbackLogoUrl = "https://is1-ssl.mzstatic.com/image/thumb/Purple211/v4/5a/7a/54/5a7a54c7-4981-cdb5-6fc6-36e8cb57012e/CoinsIcon-0-0-1x_U007emarketing-0-6-0-85-220.png/256x256bb.jpg",
            primaryColor = Color(0xFF0052FF),
            secondaryColor = Color(0xFF003BB5)
        ),
        BankBrandProfile(
            id = "palawanpay",
            displayName = "PalawanPay",
            aliases = listOf("palawanpay", "palawan pay", "palawan"),
            appStoreId = 1612022476L,
            fallbackLogoUrl = "https://is1-ssl.mzstatic.com/image/thumb/Purple221/v4/63/f3/11/63f31161-e4a4-97fb-97d1-af3d0ab063fb/AppIcon-1x_U007emarketing-0-11-0-85-220-0.png/256x256bb.jpg",
            primaryColor = Color(0xFF008C45),
            secondaryColor = Color(0xFF006330)
        ),
        BankBrandProfile(
            id = "paypal",
            displayName = "PayPal",
            aliases = listOf("paypal", "pay pal"),
            appStoreId = 283646709L,
            fallbackLogoUrl = "https://is1-ssl.mzstatic.com/image/thumb/Purple221/v4/66/95/68/66956867-8531-3abf-5f47-f69c07b70289/AppIcon-0-0-1x_U007ephone-0-1-0-0-85-220.png/256x256bb.jpg",
            primaryColor = Color(0xFF003087),
            secondaryColor = Color(0xFF0070BA)
        ),
        BankBrandProfile(
            id = "wise",
            displayName = "Wise",
            aliases = listOf("wise", "transferwise"),
            appStoreId = 612261027L,
            fallbackLogoUrl = "https://is1-ssl.mzstatic.com/image/thumb/Purple221/v4/e7/d5/6f/e7d56f3a-9e7d-ffe6-05e4-5734a51817d4/AppIcon-0-0-1x_U007epad-0-1-0-85-220.png/256x256bb.jpg",
            primaryColor = Color(0xFF9FE870),
            secondaryColor = Color(0xFF7ED348)
        ),
        BankBrandProfile(
            id = "payoneer",
            displayName = "Payoneer",
            aliases = listOf("payoneer"),
            appStoreId = 663338402L,
            fallbackLogoUrl = "https://is1-ssl.mzstatic.com/image/thumb/Purple221/v4/21/14/b3/2114b31c-9035-6a3f-4197-e2b4a8de85f0/AppIcon-0-0-1x_U007emarketing-0-11-0-85-220.png/256x256bb.jpg",
            primaryColor = Color(0xFF1E242B),
            secondaryColor = Color(0xFF11151A)
        ),
        BankBrandProfile(
            id = "revolut",
            displayName = "Revolut",
            aliases = listOf("revolut"),
            appStoreId = 932493382L,
            fallbackLogoUrl = "https://is1-ssl.mzstatic.com/image/thumb/Purple221/v4/18/71/84/1871845e-d20e-c233-e419-90f814ebe459/AppIcon-Production-0-0-1x_U007epad-0-1-85-220.png/256x256bb.jpg",
            primaryColor = Color(0xFF191C1F),
            secondaryColor = Color(0xFF0D0F12)
        ),
        BankBrandProfile(
            id = "hsbc",
            displayName = "HSBC",
            aliases = listOf("hsbc"),
            appStoreId = 6743421331L,
            fallbackLogoUrl = "https://is1-ssl.mzstatic.com/image/thumb/Purple211/v4/c2/a3/59/c2a359d8-6db3-18f3-88f2-533f5b5ecf07/IconPH-0-0-1x_U007emarketing-0-8-0-85-220.png/256x256bb.jpg",
            primaryColor = Color(0xFFDB0011),
            secondaryColor = Color(0xFF9E000C)
        ),
        BankBrandProfile(
            id = "citi",
            displayName = "Citibank",
            aliases = listOf("citibank", "citi"),
            appStoreId = 1306057136L,
            fallbackLogoUrl = "https://is1-ssl.mzstatic.com/image/thumb/Purple221/v4/9c/f6/a4/9cf6a4c5-4aec-ccbb-ad12-d9f780cc17a4/AppIcon-0-0-1x_U007emarketing-0-11-0-85-220.png/256x256bb.jpg",
            primaryColor = Color(0xFF003B70),
            secondaryColor = Color(0xFF0066B2)
        ),
        BankBrandProfile(
            id = "chase",
            displayName = "Chase",
            aliases = listOf("chase"),
            appStoreId = 298867247L,
            fallbackLogoUrl = "https://is1-ssl.mzstatic.com/image/thumb/Purple211/v4/4f/b8/7d/4fb87d42-71b2-2646-c3bf-59028445bcf8/ChaseLiquidGlass-0-0-1x_U007epad-0-1-0-0-85-220.png/256x256bb.jpg",
            primaryColor = Color(0xFF117ACA),
            secondaryColor = Color(0xFF0A4F8A)
        ),

        // =========================================================================
        // Multi-Color Banks (Banks with multiple official card colors/tiers -> customizable)
        // =========================================================================
        BankBrandProfile(
            id = "maya",
            displayName = "Maya",
            aliases = listOf("maya", "paymaya", "maya bank", "maya card", "maya savings"),
            appStoreId = 991673877L,
            fallbackLogoUrl = "https://is1-ssl.mzstatic.com/image/thumb/Purple221/v4/1e/42/af/1e42afb1-6288-5a96-c979-7d265b1f217c/AppIcon-glitter-0-0-1x_U007emarketing-0-8-0-0-85-220.png/256x256bb.jpg",
            primaryColor = Color(0xFF141619),
            secondaryColor = Color(0xFF23272D),
            colorVariants = listOf(
                BankCardColorOption("Maya Black", Color(0xFF141619), Color(0xFF23272D)),
                BankCardColorOption("Maya Green", Color(0xFF00B86B), Color(0xFF008E52)),
                BankCardColorOption("Maya Pink", Color(0xFFEC4899), Color(0xFFBE185D))
            )
        ),
        BankBrandProfile(
            id = "gotyme",
            displayName = "GoTyme Bank",
            aliases = listOf("gotyme", "go tyme", "gotyme bank"),
            appStoreId = 1637067963L,
            fallbackLogoUrl = "https://is1-ssl.mzstatic.com/image/thumb/Purple211/v4/d6/bd/37/d6bd3768-99b9-62e8-2f99-ead88478f909/AppIcon-0-0-1x_U007ephone-0-1-85-220.png/256x256bb.jpg",
            primaryColor = Color(0xFF00CFD8),
            secondaryColor = Color(0xFF009AB0),
            colorVariants = listOf(
                BankCardColorOption("Cyan", Color(0xFF00CFD8), Color(0xFF009AB0)),
                BankCardColorOption("Pitch Black", Color(0xFF161A22), Color(0xFF252C38)),
                BankCardColorOption("Gold", Color(0xFFC89B1E), Color(0xFF9A740E))
            )
        ),
        BankBrandProfile(
            id = "bdo",
            displayName = "BDO",
            aliases = listOf("bdo", "bdo unibank", "banco de oro", "bdo kabayan", "bdo network"),
            appStoreId = 1551584630L,
            fallbackLogoUrl = "https://is1-ssl.mzstatic.com/image/thumb/Purple211/v4/c4/bd/d3/c4bdd3aa-09b1-711f-d1aa-9470e40ced0e/AppIcon-0-0-1x_U007ephone-0-1-0-85-220.png/256x256bb.jpg",
            primaryColor = Color(0xFF043673),
            secondaryColor = Color(0xFF0A58B8),
            colorVariants = listOf(
                BankCardColorOption("Blue", Color(0xFF043673), Color(0xFF0A58B8)),
                BankCardColorOption("Gold", Color(0xFFC69516), Color(0xFF946E0A)),
                BankCardColorOption("Platinum Black", Color(0xFF181A20), Color(0xFF2B2E38)),
                BankCardColorOption("Silver", Color(0xFF525E70), Color(0xFF384152))
            )
        ),
        BankBrandProfile(
            id = "bpi",
            displayName = "BPI",
            aliases = listOf("bpi", "bank of the philippine islands", "bpi family"),
            appStoreId = 6443950982L,
            fallbackLogoUrl = "https://is1-ssl.mzstatic.com/image/thumb/Purple211/v4/3c/0b/13/3c0b1362-e4c7-4420-8f78-8d1e100c87ab/AppIcon-0-0-1x_U007emarketing-0-8-0-0-GLES2_U002c0-85-220.png/256x256bb.jpg",
            primaryColor = Color(0xFFB11116),
            secondaryColor = Color(0xFF7E0A0E),
            colorVariants = listOf(
                BankCardColorOption("Crimson Red", Color(0xFFB11116), Color(0xFF7E0A0E)),
                BankCardColorOption("Gold", Color(0xFFC69214), Color(0xFF946B0A)),
                BankCardColorOption("Signature Black", Color(0xFF16181D), Color(0xFF292D36)),
                BankCardColorOption("Blue", Color(0xFF0C4A8A), Color(0xFF07315E))
            )
        ),
        BankBrandProfile(
            id = "unionbank",
            displayName = "UnionBank",
            aliases = listOf("unionbank", "union bank", "ubp"),
            appStoreId = 1242291412L,
            fallbackLogoUrl = "https://is1-ssl.mzstatic.com/image/thumb/Purple221/v4/f1/94/03/f19403b3-f495-13cc-c238-bf05f49e7ea5/AppIcon-Christmas-0-0-1x_U007emarketing-0-8-0-85-220.png/256x256bb.jpg",
            primaryColor = Color(0xFFFF6B00),
            secondaryColor = Color(0xFFD95300),
            colorVariants = listOf(
                BankCardColorOption("Orange", Color(0xFFFF6B00), Color(0xFFD95300)),
                BankCardColorOption("Platinum Black", Color(0xFF15171C), Color(0xFF272B33)),
                BankCardColorOption("Navy", Color(0xFF0F2B5B), Color(0xFF1B4387)),
                BankCardColorOption("Purple", Color(0xFF6D28D9), Color(0xFF4C1D95)),
                BankCardColorOption("Teal", Color(0xFF0D9488), Color(0xFF0F766E))
            )
        ),
        BankBrandProfile(
            id = "metrobank",
            displayName = "Metrobank",
            aliases = listOf("metrobank", "metro bank", "mbtc"),
            appStoreId = 1536081176L,
            fallbackLogoUrl = "https://is1-ssl.mzstatic.com/image/thumb/Purple211/v4/b1/ac/9e/b1ac9ede-8ace-49d4-10af-e9a36c388c19/AppIcon-1x_U007emarketing-0-8-0-85-220-0.png/256x256bb.jpg",
            primaryColor = Color(0xFF003DA5),
            secondaryColor = Color(0xFF00266B),
            colorVariants = listOf(
                BankCardColorOption("Blue", Color(0xFF003DA5), Color(0xFF00266B)),
                BankCardColorOption("Silver", Color(0xFF475569), Color(0xFF334155)),
                BankCardColorOption("World Black", Color(0xFF16181D), Color(0xFF272A32)),
                BankCardColorOption("Femme Pink", Color(0xFFBE185D), Color(0xFF9D174D))
            )
        ),
        BankBrandProfile(
            id = "rcbc",
            displayName = "RCBC",
            aliases = listOf("rcbc", "rcbc pulz", "rcbc hexagon", "rizal commercial"),
            appStoreId = 1445403196L,
            fallbackLogoUrl = "https://is1-ssl.mzstatic.com/image/thumb/Purple211/v4/8a/9d/d3/8a9dd3cc-7746-d2c4-ea9c-f77b5db440ec/AppIcon-0-0-1x_U007emarketing-0-8-0-85-220.png/256x256bb.jpg",
            primaryColor = Color(0xFF005DAA),
            secondaryColor = Color(0xFF003D73),
            colorVariants = listOf(
                BankCardColorOption("Blue", Color(0xFF005DAA), Color(0xFF003D73)),
                BankCardColorOption("Hexagon Black", Color(0xFF17171B), Color(0xFF2A2417)),
                BankCardColorOption("Gold", Color(0xFFB78618), Color(0xFF8C630B)),
                BankCardColorOption("Red", Color(0xFFB91C1C), Color(0xFF7F1D1D))
            )
        ),
        BankBrandProfile(
            id = "securitybank",
            displayName = "Security Bank",
            aliases = listOf("security bank", "securitybank"),
            appStoreId = 6476122865L,
            fallbackLogoUrl = "https://is1-ssl.mzstatic.com/image/thumb/Purple211/v4/de/f5/44/def544e5-9ff3-f863-7330-af1f20ca8f5f/AppIcon-0-0-1x_U007emarketing-0-11-0-85-220.png/256x256bb.jpg",
            primaryColor = Color(0xFF0060A9),
            secondaryColor = Color(0xFF008C99),
            colorVariants = listOf(
                BankCardColorOption("Blue Teal", Color(0xFF0060A9), Color(0xFF008C99)),
                BankCardColorOption("Gold", Color(0xFFC29218), Color(0xFF8E670A)),
                BankCardColorOption("Platinum Black", Color(0xFF181A1F), Color(0xFF2B303A)),
                BankCardColorOption("Wave Slate", Color(0xFF475569), Color(0xFF1E293B))
            )
        ),
        BankBrandProfile(
            id = "chinabank",
            displayName = "Chinabank",
            aliases = listOf("chinabank", "china bank", "cbc", "my cbc"),
            appStoreId = 6465135914L,
            fallbackLogoUrl = "https://is1-ssl.mzstatic.com/image/thumb/Purple221/v4/7c/76/b8/7c76b8cc-ff7f-f792-7ee3-e4fb762cdde6/AppIcon-0-0-1x_U007emarketing-0-7-0-85-220.png/256x256bb.jpg",
            primaryColor = Color(0xFFC8102E),
            secondaryColor = Color(0xFF910A20),
            colorVariants = listOf(
                BankCardColorOption("Red", Color(0xFFC8102E), Color(0xFF910A20)),
                BankCardColorOption("Blue", Color(0xFF003B71), Color(0xFF00264D)),
                BankCardColorOption("Velvet Black", Color(0xFF18181D), Color(0xFF2D222A)),
                BankCardColorOption("Gold", Color(0xFFB8860B), Color(0xFF8A6204))
            )
        ),
        BankBrandProfile(
            id = "eastwest",
            displayName = "EastWest",
            aliases = listOf("eastwest", "east west", "ewb", "easyway"),
            appStoreId = 1638249551L,
            fallbackLogoUrl = "https://is1-ssl.mzstatic.com/image/thumb/Purple221/v4/8e/67/7e/8e677e6f-c472-6313-bfe8-22c5bd56a96c/AppIcon-0-0-1x_U007ephone-0-1-0-85-220.png/256x256bb.jpg",
            primaryColor = Color(0xFF4F1D7F),
            secondaryColor = Color(0xFF1E3A8A),
            colorVariants = listOf(
                BankCardColorOption("Purple Blue", Color(0xFF4F1D7F), Color(0xFF1E3A8A)),
                BankCardColorOption("Gold", Color(0xFFC49016), Color(0xFF91660A)),
                BankCardColorOption("Platinum Black", Color(0xFF17191E), Color(0xFF292C36)),
                BankCardColorOption("Teal", Color(0xFF0F766E), Color(0xFF115E59))
            )
        ),
        BankBrandProfile(
            id = "pnb",
            displayName = "PNB",
            aliases = listOf("pnb", "philippine national bank"),
            appStoreId = 1527029568L,
            fallbackLogoUrl = "https://is1-ssl.mzstatic.com/image/thumb/Purple221/v4/14/cf/64/14cf64fe-980c-e54d-5e35-b8470dc668ca/AppIcon-0-0-1x_U007emarketing-0-8-0-sRGB-85-220.png/256x256bb.jpg",
            primaryColor = Color(0xFF003876),
            secondaryColor = Color(0xFF0052A5),
            colorVariants = listOf(
                BankCardColorOption("Blue", Color(0xFF003876), Color(0xFF0052A5)),
                BankCardColorOption("Gold", Color(0xFFC49218), Color(0xFF8F660A)),
                BankCardColorOption("Platinum Black", Color(0xFF181A20), Color(0xFF2A2E38))
            )
        )
    )

    /** Popular quick-pick banks shown in Add Card for 1-tap logo & color setup. */
    val popularQuickPickIds: List<String> = listOf(
        "gcash", "maya", "maribank", "gotyme", "bdo", "bpi",
        "unionbank", "metrobank", "landbank", "rcbc", "securitybank",
        "chinabank", "pnb", "eastwest", "cimb", "tonik", "paypal", "wise"
    )

    val popularQuickPicks: List<BankBrandProfile> by lazy {
        val byId = brands.associateBy { it.id }
        popularQuickPickIds.mapNotNull { byId[it] }
    }

    // Sorted once by descending alias length so specific names ("BDO Pay", "BPI BanKo") always beat short ones ("BDO", "BPI").
    private val indexedAliases: List<Pair<String, BankBrandProfile>> by lazy {
        brands.flatMap { profile ->
            profile.aliases.map { alias -> normalizeName(alias) to profile }
        }.sortedByDescending { it.first.length }
    }

    private fun normalizeName(raw: String): String =
        raw.trim()
            .lowercase(Locale.ROOT)
            .replace(Regex("[^a-z0-9]+"), " ")
            .trim()

    fun match(bankName: String?): BankBrandProfile? {
        if (bankName.isNullOrBlank()) return null
        val normalized = normalizeName(bankName)
        if (normalized.isEmpty()) return null
        val padded = " $normalized "
        val compact = normalized.replace(" ", "")

        // 1. Exact full-name or word-boundary match first
        for ((alias, profile) in indexedAliases) {
            if (normalized == alias || padded.contains(" $alias ")) {
                return profile
            }
        }
        // 2. Compact substring match for longer aliases (e.g. "MyGCash", "UnionBankVisa")
        for ((alias, profile) in indexedAliases) {
            val compactAlias = alias.replace(" ", "")
            if (compactAlias.length >= 4 && compact.contains(compactAlias)) {
                return profile
            }
        }
        return null
    }
}

/**
 * Resolves live updated official bank app icons from the internet (Apple App Store Lookup API),
 * seeded immediately with verified 2026 official CDN URLs and cached in memory for the session.
 */
object BankLogoResolver {
    private val resolvedUrls = ConcurrentHashMap<Long, String>()

    fun cachedUrl(profile: BankBrandProfile): String =
        resolvedUrls[profile.appStoreId] ?: profile.fallbackLogoUrl

    suspend fun fetchFreshLogoUrl(profile: BankBrandProfile): String {
        resolvedUrls[profile.appStoreId]?.let { return it }
        return withContext(Dispatchers.IO) {
            val liveUrl = runCatching {
                val url = URL("https://itunes.apple.com/lookup?id=${profile.appStoreId}&country=ph&_ts=${System.currentTimeMillis()}")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    useCaches = false
                    defaultUseCaches = false
                    connectTimeout = 5_000
                    readTimeout = 5_000
                    setRequestProperty("Accept", "application/json")
                    setRequestProperty("Cache-Control", "no-cache")
                }
                try {
                    if (conn.responseCode in 200..299) {
                        val body = conn.inputStream.bufferedReader().use { it.readText() }
                        val results = JSONObject(body).optJSONArray("results")
                        val artwork = results?.optJSONObject(0)?.optString("artworkUrl100", "").orEmpty()
                        if (artwork.isNotBlank()) {
                            artwork.replace("100x100bb", "256x256bb")
                        } else {
                            null
                        }
                    } else {
                        null
                    }
                } finally {
                    conn.disconnect()
                }
            }.getOrNull()

            val finalUrl = liveUrl?.takeIf { it.isNotBlank() } ?: profile.fallbackLogoUrl
            resolvedUrls[profile.appStoreId] = finalUrl
            finalUrl
        }
    }
}

@Composable
fun rememberResolvedBankLogoUrl(profile: BankBrandProfile?): String? {
    if (profile == null) return null
    var logoUrl by remember(profile.id) { mutableStateOf(BankLogoResolver.cachedUrl(profile)) }
    LaunchedEffect(profile.id) {
        logoUrl = BankLogoResolver.fetchFreshLogoUrl(profile)
    }
    return logoUrl
}

/**
 * Renders the live updated official logo for a matched bank or e-wallet, with clean rounded corners
 * and an automatic vector/monogram fallback while loading or offline.
 */
@Composable
fun BankBrandLogo(
    bankName: String,
    size: Dp,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = (size.value * 0.28f).dp,
    borderColor: Color = Color.Transparent,
    fallbackIcon: ImageVector = PhosphorIcons.AccountBalance,
    fallbackIconTint: Color = Color.White,
    fallbackContainerColor: Color? = null
) {
    val profile = remember(bankName) { BankBrandCatalog.match(bankName) }
    val logoUrl = rememberResolvedBankLogoUrl(profile)
    val shape = RoundedCornerShape(cornerRadius)
    val context = LocalContext.current

    val fallbackBg = fallbackContainerColor ?: profile?.primaryColor ?: Color(0xFF2A3142)
    val monogram = remember(bankName, profile) {
        (profile?.displayName ?: bankName)
            .trim()
            .take(2)
            .uppercase(Locale.ROOT)
    }

    val boxModifier = modifier
        .size(size)
        .clip(shape)
        .then(
            if (borderColor != Color.Transparent) {
                Modifier.border(width = 1.dp, color = borderColor, shape = shape)
            } else {
                Modifier
            }
        )

    if (logoUrl == null) {
        Box(
            modifier = boxModifier.background(fallbackBg, shape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = fallbackIcon,
                contentDescription = null,
                tint = fallbackIconTint,
                modifier = Modifier.size(size * 0.54f)
            )
        }
        return
    }

    val request = remember(logoUrl, context) {
        ImageRequest.Builder(context)
            .data(logoUrl)
            .crossfade(140)
            .size(192, 192)
            .scale(Scale.FILL)
            .build()
    }

    SubcomposeAsyncImage(
        model = request,
        contentDescription = profile?.displayName ?: bankName,
        contentScale = ContentScale.Crop,
        modifier = boxModifier,
        loading = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(fallbackBg, shape),
                contentAlignment = Alignment.Center
            ) {
                if (monogram.isNotBlank()) {
                    Text(
                        text = monogram,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = (size.value * 0.36f).coerceIn(9f, 14f).sp
                        ),
                        color = Color.White,
                        maxLines = 1
                    )
                }
            }
        },
        error = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(fallbackBg, shape),
                contentAlignment = Alignment.Center
            ) {
                if (monogram.isNotBlank()) {
                    Text(
                        text = monogram,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = (size.value * 0.36f).coerceIn(9f, 14f).sp
                        ),
                        color = Color.White,
                        maxLines = 1
                    )
                } else {
                    Icon(
                        imageVector = fallbackIcon,
                        contentDescription = null,
                        tint = fallbackIconTint,
                        modifier = Modifier.size(size * 0.54f)
                    )
                }
            }
        }
    )
}
