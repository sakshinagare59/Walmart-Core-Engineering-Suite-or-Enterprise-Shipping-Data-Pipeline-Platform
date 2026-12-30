import csv
import sqlite3
from collections import defaultdict
from pathlib import Path

BASE_DIR = Path(__file__).resolve().parent
DATA_DIR = BASE_DIR / "data"
DB_PATH = BASE_DIR / "shipment_database.db"


def get_or_create_product(cursor: sqlite3.Cursor, product_name: str) -> int:
    """Return the product id for product_name, inserting it if it does not yet exist."""
    cursor.execute("SELECT id FROM product WHERE name = ?", (product_name,))
    row = cursor.fetchone()
    if row is not None:
        return row[0]

    cursor.execute("INSERT INTO product (name) VALUES (?)", (product_name,))
    return cursor.lastrowid


def insert_shipment(
    cursor: sqlite3.Cursor,
    product_id: int,
    quantity: int,
    origin: str,
    destination: str,
) -> None:
    """Insert a single shipment record into the shipment table."""
    cursor.execute(
        """
        INSERT INTO shipment (product_id, quantity, origin, destination)
        VALUES (?, ?, ?, ?)
        """,
        (product_id, quantity, origin, destination),
    )


def populate_from_spreadsheet_0(cursor: sqlite3.Cursor, csv_path: Path) -> None:
    """
    Spreadsheet 0 is self-contained:
    origin_warehouse, destination_store, product, on_time, product_quantity, driver_identifier
    """
    with csv_path.open(mode="r", encoding="utf-8", newline="") as file:
        reader = csv.DictReader(file)
        for row in reader:
            product_name = row["product"].strip()
            quantity = int(row["product_quantity"])
            origin = row["origin_warehouse"].strip()
            destination = row["destination_store"].strip()

            product_id = get_or_create_product(cursor, product_name)
            insert_shipment(cursor, product_id, quantity, origin, destination)


def populate_from_spreadsheets_1_and_2(
    cursor: sqlite3.Cursor,
    spreadsheet_1_path: Path,
    spreadsheet_2_path: Path,
) -> None:
    """
    Spreadsheet 2 maps shipment_identifier -> (origin_warehouse, destination_store).
    Spreadsheet 1 contains one product per row linked by shipment_identifier.
    Combine rows by (shipment_identifier, product) to compute total quantity per product.
    """
    # Step 1: Load origin and destination metadata from Spreadsheet 2
    shipment_locations = {}
    with spreadsheet_2_path.open(mode="r", encoding="utf-8", newline="") as file:
        reader = csv.DictReader(file)
        for row in reader:
            shipment_id = row["shipment_identifier"].strip()
            origin = row["origin_warehouse"].strip()
            destination = row["destination_store"].strip()
            shipment_locations[shipment_id] = (origin, destination)

    # Step 2: Aggregate product quantities per shipment_identifier from Spreadsheet 1
    shipment_products = defaultdict(lambda: defaultdict(int))
    with spreadsheet_1_path.open(mode="r", encoding="utf-8", newline="") as file:
        reader = csv.DictReader(file)
        for row in reader:
            shipment_id = row["shipment_identifier"].strip()
            product_name = row["product"].strip()
            shipment_products[shipment_id][product_name] += 1

    # Step 3: Insert aggregated records into the database
    for shipment_id, products in shipment_products.items():
        if shipment_id not in shipment_locations:
            raise KeyError(
                f"Shipment identifier '{shipment_id}' not found in spreadsheet 2."
            )
        origin, destination = shipment_locations[shipment_id]

        for product_name, quantity in products.items():
            product_id = get_or_create_product(cursor, product_name)
            insert_shipment(cursor, product_id, quantity, origin, destination)


def main() -> None:
    conn = sqlite3.connect(DB_PATH)
    try:
        cursor = conn.cursor()
        populate_from_spreadsheet_0(cursor, DATA_DIR / "shipping_data_0.csv")
        populate_from_spreadsheets_1_and_2(
            cursor,
            DATA_DIR / "shipping_data_1.csv",
            DATA_DIR / "shipping_data_2.csv",
        )
        conn.commit()
        print("Database populated successfully.")
    except Exception:
        conn.rollback()
        raise
    finally:
        conn.close()


if __name__ == "__main__":
    main()