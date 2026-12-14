"""Puts the demo product of help_demo.py into the app's product database and draws its picture,
for the screenshot of the product dialog. Nothing is asked from Open Food Facts.

Usage: python help_product.py <database file> <image dir> <language> <entity id> <item name>
  <database file>  product_history.db pulled from the emulator (with its -wal file beside it, if any);
                   changed in place and left without a -wal file
  <image dir>      gets <barcode>.jpg and <barcode>_photo.jpg for files/product_images on the device
"""
import os
import sqlite3
import sys
import time

from PIL import Image, ImageDraw, ImageFont

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import help_demo  # noqa: E402

DEVICE_IMAGE_DIR = "/data/data/de.robnice.homeshoplist/files/product_images"


def draw_carton(size: int) -> Image.Image:
    """A milk carton: white with a blue band, a gable top and a drop; no text, so it fits every language."""
    image = Image.new("RGB", (size, size), "white")
    d = ImageDraw.Draw(image)
    s = size / 400
    left, right, top, roof, bottom = 120 * s, 280 * s, 90 * s, 40 * s, 370 * s
    blue, dark, grey = (33, 118, 210), (20, 78, 150), (215, 222, 230)
    d.polygon([(left, top), (200 * s, roof), (right, top)], fill=grey, outline=dark, width=round(3 * s))
    d.rectangle((185 * s, roof - 22 * s, 215 * s, roof + 6 * s), fill=grey, outline=dark, width=round(3 * s))
    d.rectangle((left, top, right, bottom), fill=(248, 250, 252), outline=dark, width=round(3 * s))
    d.rectangle((left, 215 * s, right, 315 * s), fill=blue)
    # A drop of milk on the band
    d.ellipse((172 * s, 240 * s, 228 * s, 296 * s), fill="white")
    d.polygon([(176 * s, 260 * s), (200 * s, 220 * s), (224 * s, 260 * s)], fill="white")
    # Green meadow on top of the band
    d.pieslice((left, 170 * s, right, 260 * s), 180, 360, fill=(102, 187, 106))
    return image


def main():
    db_file, image_dir, language, entity, item_name = sys.argv[1:6]
    barcode = help_demo.PRODUCT_BARCODE
    os.makedirs(image_dir, exist_ok=True)
    draw_carton(400).save(os.path.join(image_dir, f"{barcode}.jpg"), "JPEG", quality=90)
    draw_carton(800).save(os.path.join(image_dir, f"{barcode}_photo.jpg"), "JPEG", quality=90)

    now = int(time.time() * 1000)
    name = help_demo.PRODUCT_NAMES.get(language, help_demo.PRODUCT_NAMES["en"])
    db = sqlite3.connect(db_file)
    db.execute(
        "INSERT OR REPLACE INTO scanned_product (barcode, offName, offBrand, offQuantity, categoryTags, imageUrl,"
        " imagePath, fetchedAt, notFound, userAreaKey, photoUrl, lastScannedAt, productType)"
        " VALUES (?, ?, ?, ?, ?, ?, ?, ?, 0, NULL, ?, ?, NULL)",
        (barcode, name, help_demo.PRODUCT_BRAND, help_demo.PRODUCT_QUANTITY, help_demo.PRODUCT_CATEGORIES,
         f"https://images.openfoodfacts.org/images/products/demo/front.400.jpg",
         f"{DEVICE_IMAGE_DIR}/{barcode}.jpg", now,
         f"https://images.openfoodfacts.org/images/products/demo/1.400.jpg", now))
    for age, text in enumerate(help_demo.product_aliases(item_name)):
        normalized = " ".join(text.lower().split())
        db.execute("INSERT OR REPLACE INTO product_alias (barcode, normalized, text, useCount, lastUsedAt)"
                   " VALUES (?, ?, ?, ?, ?)", (barcode, normalized, text, 3 - age, now - age * 60_000))
    db.execute("INSERT OR REPLACE INTO item_product_link (itemUid, listEntityId, barcode, createdAt)"
               " VALUES (?, ?, ?, ?)", (str(help_demo.PRODUCT_ITEM_INDEX + 1), entity, barcode, now))
    db.commit()
    db.execute("PRAGMA wal_checkpoint(TRUNCATE)")
    db.close()


main()
