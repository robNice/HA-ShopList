package de.robnice.homeshoplist.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/**
 * "barcode_scanner" from Material Symbols (Apache License 2.0): a barcode in a viewfinder. The
 * Material icons of Compose only have a QR code scanner, but the app scans barcodes.
 */
val BarcodeScannerIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "BarcodeScanner",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 960f,
        viewportHeight = 960f
    ).addGroup(translationY = 960f)
        .addPath(
            pathData = PathParser().parsePathString(
                "M40-120v-200h80v120h120v80H40Zm680 0v-80h120v-120h80v200H720Z" +
                    "M160-240v-480h80v480h-80Zm120 0v-480h40v480h-40Zm120 0v-480h80v480h-80Z" +
                    "m120 0v-480h120v480H520Zm160 0v-480h40v480h-40Zm80 0v-480h40v480h-40Z" +
                    "M40-640v-200h200v80H120v120H40Zm800 0v-120H720v-80h200v200h-80Z"
            ).toNodes(),
            fill = SolidColor(Color.Black)
        )
        .clearGroup()
        .build()
}
