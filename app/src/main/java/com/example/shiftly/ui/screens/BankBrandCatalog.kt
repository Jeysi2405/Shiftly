package com.example.shiftly.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.shiftly.R
import com.example.shiftly.ui.components.icons.PhosphorIcons
import java.util.Locale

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
    @DrawableRes val logoResId: Int,
    val primaryColor: Color,
    val secondaryColor: Color = primaryColor,
    val styleMode: CardStyleMode = if (primaryColor == secondaryColor) CardStyleMode.SOLID else CardStyleMode.GRADIENT,
    val cardFinish: CardFinish = CardFinish.MATTE,
    val colorVariants: List<BankCardColorOption> = emptyList()
) {
    /** True when this bank issues multiple distinct card colors/tiers. */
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
        // E-Wallets & Digital Banks (Single-color official cards)
        // =========================================================================
        BankBrandProfile(
            id = "gcash",
            displayName = "GCash",
            aliases = listOf("gcash", "g cash", "gcash card", "gcash visa", "gcash mastercard"),
            logoResId = R.drawable.bank_gcash,
            primaryColor = Color(0xFF007DFE),
            secondaryColor = Color(0xFF0052CC)
        ),
        BankBrandProfile(
            id = "maribank",
            displayName = "MariBank",
            aliases = listOf("maribank", "mari bank", "seabank", "sea bank"),
            logoResId = R.drawable.bank_maribank,
            primaryColor = Color(0xFFF25C05),
            secondaryColor = Color(0xFFFF7A1A)
        ),
        BankBrandProfile(
            id = "landbank",
            displayName = "LandBank",
            aliases = listOf("landbank", "land bank", "lbp"),
            logoResId = R.drawable.bank_landbank,
            primaryColor = Color(0xFF00843D),
            secondaryColor = Color(0xFF005C2B)
        ),
        BankBrandProfile(
            id = "cimb",
            displayName = "CIMB Bank",
            aliases = listOf("cimb", "cimb bank", "gsave", "upsave", "fast plus"),
            logoResId = R.drawable.bank_cimb,
            primaryColor = Color(0xFFD6000D),
            secondaryColor = Color(0xFF960009)
        ),
        BankBrandProfile(
            id = "tonik",
            displayName = "Tonik",
            aliases = listOf("tonik", "tonik bank"),
            logoResId = R.drawable.bank_tonik,
            primaryColor = Color(0xFF6C2BD9),
            secondaryColor = Color(0xFF4C1D95)
        ),
        BankBrandProfile(
            id = "uno",
            displayName = "UNO Bank",
            aliases = listOf("uno bank", "uno digital", "unobank"),
            logoResId = R.drawable.bank_uno,
            primaryColor = Color(0xFF14161D),
            secondaryColor = Color(0xFF242838)
        ),
        BankBrandProfile(
            id = "ownbank",
            displayName = "OwnBank",
            aliases = listOf("ownbank", "own bank"),
            logoResId = R.drawable.bank_ownbank,
            primaryColor = Color(0xFF141618),
            secondaryColor = Color(0xFF232A1F)
        ),
        BankBrandProfile(
            id = "komo",
            displayName = "Komo",
            aliases = listOf("komo", "komo eastwest"),
            logoResId = R.drawable.bank_komo,
            primaryColor = Color(0xFF9A1B66),
            secondaryColor = Color(0xFF5E1248)
        ),
        BankBrandProfile(
            id = "psbank",
            displayName = "PSBank",
            aliases = listOf("psbank", "ps bank", "philippine savings bank"),
            logoResId = R.drawable.bank_psbank,
            primaryColor = Color(0xFFD61F26),
            secondaryColor = Color(0xFF9E1318)
        ),
        BankBrandProfile(
            id = "bdopay",
            displayName = "BDO Pay",
            aliases = listOf("bdo pay", "bdopay"),
            logoResId = R.drawable.bank_bdopay,
            primaryColor = Color(0xFF0038A8),
            secondaryColor = Color(0xFF0057E7)
        ),
        BankBrandProfile(
            id = "vybe",
            displayName = "VYBE",
            aliases = listOf("vybe", "vybe bpi", "vybe by bpi"),
            logoResId = R.drawable.bank_vybe,
            primaryColor = Color(0xFFB11116),
            secondaryColor = Color(0xFF7E0A0E)
        ),
        BankBrandProfile(
            id = "banko",
            displayName = "BanKo",
            aliases = listOf("banko", "bpi banko"),
            logoResId = R.drawable.bank_banko,
            primaryColor = Color(0xFFD98A00),
            secondaryColor = Color(0xFFB56A00)
        ),
        BankBrandProfile(
            id = "diskartech",
            displayName = "DiskarTech",
            aliases = listOf("diskartech", "rcbc diskartech"),
            logoResId = R.drawable.bank_diskartech,
            primaryColor = Color(0xFF0284C7),
            secondaryColor = Color(0xFF0369A1)
        ),
        BankBrandProfile(
            id = "uniondigital",
            displayName = "UnionDigital",
            aliases = listOf("uniondigital", "union digital", "ud bank"),
            logoResId = R.drawable.bank_uniondigital,
            primaryColor = Color(0xFF5B2D90),
            secondaryColor = Color(0xFF3B1B66)
        ),
        BankBrandProfile(
            id = "hellomoney",
            displayName = "HelloMoney",
            aliases = listOf("hellomoney", "hello money"),
            logoResId = R.drawable.bank_hellomoney,
            primaryColor = Color(0xFFE1262D),
            secondaryColor = Color(0xFFB81822)
        ),
        BankBrandProfile(
            id = "aub",
            displayName = "AUB",
            aliases = listOf("aub", "asia united bank"),
            logoResId = R.drawable.bank_aub,
            primaryColor = Color(0xFFB91C1C),
            secondaryColor = Color(0xFF7F1D1D)
        ),
        BankBrandProfile(
            id = "maybank",
            displayName = "Maybank",
            aliases = listOf("maybank", "maybank2u"),
            logoResId = R.drawable.bank_maybank,
            primaryColor = Color(0xFFFFC600),
            secondaryColor = Color(0xFFE6AE00)
        ),
        BankBrandProfile(
            id = "pbcom",
            displayName = "PBCOM",
            aliases = listOf("pbcom", "pbcomobile", "philippine bank of communications"),
            logoResId = R.drawable.bank_pbcom,
            primaryColor = Color(0xFFC8102E),
            secondaryColor = Color(0xFF8C0B1F)
        ),
        BankBrandProfile(
            id = "bankcom",
            displayName = "BankCom",
            aliases = listOf("bankcom", "bank of commerce"),
            logoResId = R.drawable.bank_bankcom,
            primaryColor = Color(0xFF10235B),
            secondaryColor = Color(0xFF0A163D)
        ),
        BankBrandProfile(
            id = "ofbank",
            displayName = "OFBank",
            aliases = listOf("ofbank", "overseas filipino bank"),
            logoResId = R.drawable.bank_ofbank,
            primaryColor = Color(0xFF1A459E),
            secondaryColor = Color(0xFF0F2C6B)
        ),
        BankBrandProfile(
            id = "netbank",
            displayName = "Netbank",
            aliases = listOf("netbank", "net bank"),
            logoResId = R.drawable.bank_netbank,
            primaryColor = Color(0xFF124191),
            secondaryColor = Color(0xFF0B2A61)
        ),
        BankBrandProfile(
            id = "shopeepay",
            displayName = "ShopeePay",
            aliases = listOf("shopeepay", "shopee pay", "shopee"),
            logoResId = R.drawable.bank_shopeepay,
            primaryColor = Color(0xFFEE4D2D),
            secondaryColor = Color(0xFFD73211)
        ),
        BankBrandProfile(
            id = "grabpay",
            displayName = "GrabPay",
            aliases = listOf("grabpay", "grab pay", "grab"),
            logoResId = R.drawable.bank_grabpay,
            primaryColor = Color(0xFF00B14F),
            secondaryColor = Color(0xFF008A3D)
        ),
        BankBrandProfile(
            id = "coins",
            displayName = "Coins.ph",
            aliases = listOf("coins.ph", "coinsph", "coins"),
            logoResId = R.drawable.bank_coins,
            primaryColor = Color(0xFF0052FF),
            secondaryColor = Color(0xFF003BB5)
        ),
        BankBrandProfile(
            id = "palawanpay",
            displayName = "PalawanPay",
            aliases = listOf("palawanpay", "palawan pay", "palawan"),
            logoResId = R.drawable.bank_palawanpay,
            primaryColor = Color(0xFF008C45),
            secondaryColor = Color(0xFF006330)
        ),
        BankBrandProfile(
            id = "cebuana",
            displayName = "eCebuana",
            aliases = listOf("ecebuana", "cebuana", "cebuana lhuillier"),
            logoResId = R.drawable.bank_cebuana,
            primaryColor = Color(0xFF0B3954),
            secondaryColor = Color(0xFF072638)
        ),
        BankBrandProfile(
            id = "salmon",
            displayName = "Salmon",
            aliases = listOf("salmon", "salmon bank"),
            logoResId = R.drawable.bank_salmon,
            primaryColor = Color(0xFFF05D5E),
            secondaryColor = Color(0xFFD13E40)
        ),
        BankBrandProfile(
            id = "ctbc",
            displayName = "CTBC Bank",
            aliases = listOf("ctbc", "ctbc bank"),
            logoResId = R.drawable.bank_ctbc,
            primaryColor = Color(0xFF007B66),
            secondaryColor = Color(0xFF005748)
        ),
        BankBrandProfile(
            id = "sterling",
            displayName = "Sterling Bank",
            aliases = listOf("sterling", "sterling bank", "sterling bank of asia"),
            logoResId = R.drawable.bank_sterling,
            primaryColor = Color(0xFF0D295B),
            secondaryColor = Color(0xFF081B3D)
        ),
        BankBrandProfile(
            id = "pbb",
            displayName = "PBB",
            aliases = listOf("pbb", "philippine business bank"),
            logoResId = R.drawable.bank_pbb,
            primaryColor = Color(0xFF006B7D),
            secondaryColor = Color(0xFF004956)
        ),
        BankBrandProfile(
            id = "veterans",
            displayName = "Veterans Bank",
            aliases = listOf("veterans bank", "philippine veterans bank", "pvb"),
            logoResId = R.drawable.bank_veterans,
            primaryColor = Color(0xFF0B4F3A),
            secondaryColor = Color(0xFF073627)
        ),
        BankBrandProfile(
            id = "starpay",
            displayName = "Starpay",
            aliases = listOf("starpay", "star pay"),
            logoResId = R.drawable.bank_starpay,
            primaryColor = Color(0xFF14429E),
            secondaryColor = Color(0xFF0D2C6E)
        ),
        BankBrandProfile(
            id = "paypal",
            displayName = "PayPal",
            aliases = listOf("paypal", "pay pal"),
            logoResId = R.drawable.bank_paypal,
            primaryColor = Color(0xFF003087),
            secondaryColor = Color(0xFF0070BA)
        ),
        BankBrandProfile(
            id = "wise",
            displayName = "Wise",
            aliases = listOf("wise", "transferwise"),
            logoResId = R.drawable.bank_wise,
            primaryColor = Color(0xFF9FE870),
            secondaryColor = Color(0xFF7ED348)
        ),
        BankBrandProfile(
            id = "payoneer",
            displayName = "Payoneer",
            aliases = listOf("payoneer"),
            logoResId = R.drawable.bank_payoneer,
            primaryColor = Color(0xFF1B2028),
            secondaryColor = Color(0xFF101318)
        ),
        BankBrandProfile(
            id = "citi",
            displayName = "Citibank",
            aliases = listOf("citibank", "citi"),
            logoResId = R.drawable.bank_citi,
            primaryColor = Color(0xFF003B70),
            secondaryColor = Color(0xFF0066B2)
        ),
        BankBrandProfile(
            id = "wellsfargo",
            displayName = "Wells Fargo",
            aliases = listOf("wells fargo", "wellsfargo"),
            logoResId = R.drawable.bank_wellsfargo,
            primaryColor = Color(0xFFD71E28),
            secondaryColor = Color(0xFF9E141B)
        ),
        BankBrandProfile(
            id = "stanchart",
            displayName = "Standard Chartered",
            aliases = listOf("standard chartered", "stanchart", "sc bank"),
            logoResId = R.drawable.bank_stanchart,
            primaryColor = Color(0xFF0473EA),
            secondaryColor = Color(0xFF00875A)
        ),
        BankBrandProfile(
            id = "dbs",
            displayName = "DBS",
            aliases = listOf("dbs", "dbs bank", "posb"),
            logoResId = R.drawable.bank_dbs,
            primaryColor = Color(0xFFE62229),
            secondaryColor = Color(0xFFB31217)
        ),
        BankBrandProfile(
            id = "ocbc",
            displayName = "OCBC",
            aliases = listOf("ocbc", "ocbc bank"),
            logoResId = R.drawable.bank_ocbc,
            primaryColor = Color(0xFFE21B22),
            secondaryColor = Color(0xFFA81217)
        ),
        BankBrandProfile(
            id = "uob",
            displayName = "UOB",
            aliases = listOf("uob", "uob bank", "united overseas bank"),
            logoResId = R.drawable.bank_uob,
            primaryColor = Color(0xFF00377B),
            secondaryColor = Color(0xFF002352)
        ),

        // =========================================================================
        // Multi-Color Banks (Banks with multiple official card colors/tiers)
        // =========================================================================
        BankBrandProfile(
            id = "maya",
            displayName = "Maya",
            aliases = listOf("maya", "paymaya", "maya bank", "maya card", "maya savings"),
            logoResId = R.drawable.bank_maya,
            primaryColor = Color(0xFF111316),
            secondaryColor = Color(0xFF1E2228),
            colorVariants = listOf(
                BankCardColorOption("Maya Black", Color(0xFF111316), Color(0xFF1E2228)),
                BankCardColorOption("Maya Green", Color(0xFF00D67D), Color(0xFF00A859)),
                BankCardColorOption("Maya White", Color(0xFFF3F5F8), Color(0xFFE2E7EE)),
                BankCardColorOption("Maya Pink", Color(0xFFEC4899), Color(0xFFBE185D))
            )
        ),
        BankBrandProfile(
            id = "gotyme",
            displayName = "GoTyme Bank",
            aliases = listOf("gotyme", "go tyme", "gotyme bank"),
            logoResId = R.drawable.bank_gotyme,
            primaryColor = Color(0xFF00E5EE),
            secondaryColor = Color(0xFF00B8C9),
            colorVariants = listOf(
                BankCardColorOption("Cyan", Color(0xFF00E5EE), Color(0xFF00B8C9)),
                BankCardColorOption("Midnight", Color(0xFF121821), Color(0xFF1E2736)),
                BankCardColorOption("Gold", Color(0xFFC89B1E), Color(0xFF9A740E))
            )
        ),
        BankBrandProfile(
            id = "atome",
            displayName = "Atome",
            aliases = listOf("atome", "atome card"),
            logoResId = R.drawable.bank_atome,
            primaryColor = Color(0xFF17191C),
            secondaryColor = Color(0xFF292D33),
            colorVariants = listOf(
                BankCardColorOption("Atome Black", Color(0xFF17191C), Color(0xFF292D33)),
                BankCardColorOption("Atome Lime", Color(0xFFEAF756), Color(0xFFD5E639))
            )
        ),
        BankBrandProfile(
            id = "bdo",
            displayName = "BDO",
            aliases = listOf("bdo", "bdo unibank", "banco de oro", "bdo kabayan", "bdo network"),
            logoResId = R.drawable.bank_bdo,
            primaryColor = Color(0xFF0038A8),
            secondaryColor = Color(0xFF0057B8),
            colorVariants = listOf(
                BankCardColorOption("BDO Blue", Color(0xFF0038A8), Color(0xFF0057B8)),
                BankCardColorOption("Gold", Color(0xFFC99A2E), Color(0xFF9A7214)),
                BankCardColorOption("Platinum Black", Color(0xFF16181D), Color(0xFF292D36)),
                BankCardColorOption("Titanium", Color(0xFF525D6E), Color(0xFF363F4D)),
                BankCardColorOption("Amex Blue", Color(0xFF006FCF), Color(0xFF004C97)),
                BankCardColorOption("Crimson", Color(0xFFB91C1C), Color(0xFF7F1D1D))
            )
        ),
        BankBrandProfile(
            id = "bpi",
            displayName = "BPI",
            aliases = listOf("bpi", "bank of the philippine islands", "bpi family"),
            logoResId = R.drawable.bank_bpi,
            primaryColor = Color(0xFFB11116),
            secondaryColor = Color(0xFF7E0A0E),
            colorVariants = listOf(
                BankCardColorOption("BPI Red", Color(0xFFB11116), Color(0xFF7E0A0E)),
                BankCardColorOption("Blue Rewards", Color(0xFF0B4C8C), Color(0xFF07315E)),
                BankCardColorOption("Gold Rewards", Color(0xFFC69214), Color(0xFF946B0A)),
                BankCardColorOption("Signature Black", Color(0xFF15171C), Color(0xFF272B34)),
                BankCardColorOption("Amore Green", Color(0xFF00896B), Color(0xFF00634D)),
                BankCardColorOption("Platinum Silver", Color(0xFF546072), Color(0xFF374151))
            )
        ),
        BankBrandProfile(
            id = "unionbank",
            displayName = "UnionBank",
            aliases = listOf("unionbank", "union bank", "ubp"),
            logoResId = R.drawable.bank_unionbank,
            primaryColor = Color(0xFFFF6B00),
            secondaryColor = Color(0xFFE05200),
            colorVariants = listOf(
                BankCardColorOption("Orange", Color(0xFFFF6B00), Color(0xFFE05200)),
                BankCardColorOption("Platinum Black", Color(0xFF14161B), Color(0xFF252A34)),
                BankCardColorOption("Gold", Color(0xFFC4931C), Color(0xFF946B0E)),
                BankCardColorOption("Miles+ Navy", Color(0xFF0F2B5B), Color(0xFF1B4387)),
                BankCardColorOption("Cash Back Teal", Color(0xFF0D9488), Color(0xFF0F766E)),
                BankCardColorOption("Reserve Purple", Color(0xFF5B21B6), Color(0xFF3B0764))
            )
        ),
        BankBrandProfile(
            id = "metrobank",
            displayName = "Metrobank",
            aliases = listOf("metrobank", "metro bank", "mbtc"),
            logoResId = R.drawable.bank_metrobank,
            primaryColor = Color(0xFF003DA5),
            secondaryColor = Color(0xFF00266B),
            colorVariants = listOf(
                BankCardColorOption("Metrobank Blue", Color(0xFF003DA5), Color(0xFF00266B)),
                BankCardColorOption("Rewards Violet", Color(0xFF4E31AA), Color(0xFF2B258A)),
                BankCardColorOption("Titanium", Color(0xFF475569), Color(0xFF2D3748)),
                BankCardColorOption("World Black", Color(0xFF15171C), Color(0xFF262A33)),
                BankCardColorOption("M Free Green", Color(0xFF0F8A5F), Color(0xFF0A6646)),
                BankCardColorOption("Femme Pink", Color(0xFFBE185D), Color(0xFF9D174D))
            )
        ),
        BankBrandProfile(
            id = "rcbc",
            displayName = "RCBC",
            aliases = listOf("rcbc", "rcbc pulz", "rcbc hexagon", "rizal commercial"),
            logoResId = R.drawable.bank_rcbc,
            primaryColor = Color(0xFF005DAA),
            secondaryColor = Color(0xFF003D73),
            colorVariants = listOf(
                BankCardColorOption("RCBC Blue", Color(0xFF005DAA), Color(0xFF003D73)),
                BankCardColorOption("Hexagon Black", Color(0xFF17171B), Color(0xFF2D2618)),
                BankCardColorOption("Gold", Color(0xFFBD8B18), Color(0xFF8C630B)),
                BankCardColorOption("Platinum Silver", Color(0xFF4B5563), Color(0xFF313842)),
                BankCardColorOption("Crimson Red", Color(0xFFB91C1C), Color(0xFF7F1D1D))
            )
        ),
        BankBrandProfile(
            id = "securitybank",
            displayName = "Security Bank",
            aliases = listOf("security bank", "securitybank"),
            logoResId = R.drawable.bank_securitybank,
            primaryColor = Color(0xFF0060A9),
            secondaryColor = Color(0xFF008C99),
            colorVariants = listOf(
                BankCardColorOption("Blue Teal", Color(0xFF0060A9), Color(0xFF008C99)),
                BankCardColorOption("Wave Titanium", Color(0xFF3B4B5E), Color(0xFF1E293B)),
                BankCardColorOption("Gold", Color(0xFFC29218), Color(0xFF8E670A)),
                BankCardColorOption("Platinum Black", Color(0xFF16191F), Color(0xFF2A2F3B)),
                BankCardColorOption("Cashback Green", Color(0xFF16803C), Color(0xFF0F5C2A))
            )
        ),
        BankBrandProfile(
            id = "chinabank",
            displayName = "Chinabank",
            aliases = listOf("chinabank", "china bank", "cbc", "my cbc"),
            logoResId = R.drawable.bank_chinabank,
            primaryColor = Color(0xFFC8102E),
            secondaryColor = Color(0xFF910A20),
            colorVariants = listOf(
                BankCardColorOption("Chinabank Red", Color(0xFFC8102E), Color(0xFF910A20)),
                BankCardColorOption("Destinations Blue", Color(0xFF003B71), Color(0xFF00264D)),
                BankCardColorOption("Velvet Black", Color(0xFF18181D), Color(0xFF2D222A)),
                BankCardColorOption("Cash Rewards Gold", Color(0xFFB8860B), Color(0xFF8A6204))
            )
        ),
        BankBrandProfile(
            id = "eastwest",
            displayName = "EastWest",
            aliases = listOf("eastwest", "east west", "ewb", "easyway"),
            logoResId = R.drawable.bank_eastwest,
            primaryColor = Color(0xFF581C87),
            secondaryColor = Color(0xFF2E1065),
            colorVariants = listOf(
                BankCardColorOption("EastWest Purple", Color(0xFF581C87), Color(0xFF2E1065)),
                BankCardColorOption("Platinum Black", Color(0xFF16181D), Color(0xFF282C35)),
                BankCardColorOption("Gold", Color(0xFFC49016), Color(0xFF91660A)),
                BankCardColorOption("JCB Teal", Color(0xFF0F766E), Color(0xFF115E59))
            )
        ),
        BankBrandProfile(
            id = "pnb",
            displayName = "PNB",
            aliases = listOf("pnb", "philippine national bank"),
            logoResId = R.drawable.bank_pnb,
            primaryColor = Color(0xFF003876),
            secondaryColor = Color(0xFF0052A5),
            colorVariants = listOf(
                BankCardColorOption("PNB Navy", Color(0xFF003876), Color(0xFF0052A5)),
                BankCardColorOption("Mabuhay Gold", Color(0xFFC49218), Color(0xFF8F660A)),
                BankCardColorOption("Platinum Black", Color(0xFF16181E), Color(0xFF282C36)),
                BankCardColorOption("Essentials Red", Color(0xFFB91C1C), Color(0xFF7F1D1D))
            )
        ),
        BankBrandProfile(
            id = "hsbc",
            displayName = "HSBC",
            aliases = listOf("hsbc"),
            logoResId = R.drawable.bank_hsbc,
            primaryColor = Color(0xFFDB0011),
            secondaryColor = Color(0xFF9E000C),
            colorVariants = listOf(
                BankCardColorOption("HSBC Red", Color(0xFFDB0011), Color(0xFF9E000C)),
                BankCardColorOption("Live+ Teal", Color(0xFF0D7C7B), Color(0xFF085454)),
                BankCardColorOption("Premier Black", Color(0xFF16181C), Color(0xFF282B33)),
                BankCardColorOption("Gold", Color(0xFFC49218), Color(0xFF8F660A))
            )
        ),
        BankBrandProfile(
            id = "revolut",
            displayName = "Revolut",
            aliases = listOf("revolut"),
            logoResId = R.drawable.bank_revolut,
            primaryColor = Color(0xFF171A1E),
            secondaryColor = Color(0xFF0C0E11),
            colorVariants = listOf(
                BankCardColorOption("Metal Black", Color(0xFF171A1E), Color(0xFF0C0E11)),
                BankCardColorOption("Standard Gradient", Color(0xFF2563EB), Color(0xFFEC4899)),
                BankCardColorOption("Ultra Platinum", Color(0xFFCBD5E1), Color(0xFF94A3B8))
            )
        ),
        BankBrandProfile(
            id = "chase",
            displayName = "Chase",
            aliases = listOf("chase"),
            logoResId = R.drawable.bank_chase,
            primaryColor = Color(0xFF117ACA),
            secondaryColor = Color(0xFF0A4F8A),
            colorVariants = listOf(
                BankCardColorOption("Sapphire Blue", Color(0xFF117ACA), Color(0xFF0A4F8A)),
                BankCardColorOption("Reserve Midnight", Color(0xFF0E1B2E), Color(0xFF1C3557)),
                BankCardColorOption("Freedom Slate", Color(0xFF475569), Color(0xFF1E293B))
            )
        ),
        BankBrandProfile(
            id = "bofa",
            displayName = "Bank of America",
            aliases = listOf("bank of america", "bofa", "boa"),
            logoResId = R.drawable.bank_bofa,
            primaryColor = Color(0xFFE31837),
            secondaryColor = Color(0xFFA60F26),
            colorVariants = listOf(
                BankCardColorOption("BofA Red", Color(0xFFE31837), Color(0xFFA60F26)),
                BankCardColorOption("Royal Blue", Color(0xFF012169), Color(0xFF004B93)),
                BankCardColorOption("Premium Black", Color(0xFF181A20), Color(0xFF2C303A))
            )
        ),
        BankBrandProfile(
            id = "amex",
            displayName = "American Express",
            aliases = listOf("american express", "amex"),
            logoResId = R.drawable.bank_amex,
            primaryColor = Color(0xFF006FCF),
            secondaryColor = Color(0xFF004C97),
            colorVariants = listOf(
                BankCardColorOption("Amex Blue", Color(0xFF006FCF), Color(0xFF004C97)),
                BankCardColorOption("Amex Gold", Color(0xFFD4AF37), Color(0xFF9F7E19)),
                BankCardColorOption("Platinum Silver", Color(0xFF94A3B8), Color(0xFF64748B)),
                BankCardColorOption("Centurion Black", Color(0xFF121417), Color(0xFF23262D))
            )
        ),
        BankBrandProfile(
            id = "capitalone",
            displayName = "Capital One",
            aliases = listOf("capital one", "capitalone"),
            logoResId = R.drawable.bank_capitalone,
            primaryColor = Color(0xFF004879),
            secondaryColor = Color(0xFF002F52),
            colorVariants = listOf(
                BankCardColorOption("Venture Navy", Color(0xFF004879), Color(0xFF002F52)),
                BankCardColorOption("Savor Copper", Color(0xFFB45309), Color(0xFF78350F)),
                BankCardColorOption("Quicksilver", Color(0xFF64748B), Color(0xFF475569))
            )
        )
    )

    /** Popular quick-pick banks shown in Add Card for 1-tap logo & color setup. */
    val popularQuickPickIds: List<String> = listOf(
        "gcash", "maya", "maribank", "gotyme", "bdo", "bpi",
        "unionbank", "metrobank", "landbank", "rcbc", "securitybank",
        "chinabank", "pnb", "eastwest", "cimb", "tonik", "shopeepay",
        "grabpay", "atome", "paypal", "wise"
    )

    val popularQuickPicks: List<BankBrandProfile> by lazy {
        val byId = brands.associateBy { it.id }
        popularQuickPickIds.mapNotNull { byId[it] }
    }

    /** Full catalog ordered with popular banks first, then remaining banks alphabetically. */
    val allOrderedForPicker: List<BankBrandProfile> by lazy {
        val popularSet = popularQuickPickIds.toSet()
        val remaining = brands.filterNot { it.id in popularSet }
            .sortedBy { it.displayName.lowercase(Locale.ROOT) }
        popularQuickPicks + remaining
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
 * Renders the clean bundled official logo for a matched bank or e-wallet, with crisp rounded corners
 * and an automatic vector icon fallback for custom/unmatched wallets.
 */
@Composable
fun BankBrandLogo(
    bankName: String,
    size: Dp,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = (size.value * 0.28f).dp,
    fallbackIcon: ImageVector = PhosphorIcons.AccountBalance,
    fallbackIconTint: Color = Color.White,
    fallbackContainerColor: Color? = null
) {
    val profile = remember(bankName) { BankBrandCatalog.match(bankName) }
    BankBrandLogo(
        profile = profile,
        contentDescription = profile?.displayName ?: bankName,
        size = size,
        modifier = modifier,
        cornerRadius = cornerRadius,
        fallbackIcon = fallbackIcon,
        fallbackIconTint = fallbackIconTint,
        fallbackContainerColor = fallbackContainerColor
    )
}

@Composable
fun BankBrandLogo(
    profile: BankBrandProfile?,
    size: Dp,
    modifier: Modifier = Modifier,
    contentDescription: String? = profile?.displayName,
    cornerRadius: Dp = (size.value * 0.28f).dp,
    fallbackIcon: ImageVector = PhosphorIcons.AccountBalance,
    fallbackIconTint: Color = Color.White,
    fallbackContainerColor: Color? = null
) {
    val shape = RoundedCornerShape(cornerRadius)
    val boxModifier = modifier
        .size(size)
        .clip(shape)

    if (profile == null) {
        val fallbackBg = fallbackContainerColor ?: Color(0xFF2A3142)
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

    Image(
        painter = painterResource(id = profile.logoResId),
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = boxModifier
    )
}
