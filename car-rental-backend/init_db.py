from contextlib import closing
from database import get_connection, create_tables

# Fields:
# id, brand, model, year, price_per_day_cents,
# available, transmission, seats, description,
# image_key, is_public

CARS = [
    (
        1, "BMW", "320d", 2023, 6500, 1,
        "Automatic", 5, "Premium diesel sedan.",
        None, 1
    ),
    (
        2, "Audi", "A4", 2022, 5900, 1,
        "Automatic", 5, "Comfortable executive sedan.",
        None, 1
    ),
    (
        3, "Mercedes-Benz", "C200", 2023, 7500, 1,
        "Automatic", 5, "Luxury compact sedan.",
        None, 1
    ),
    (
        4, "Volkswagen", "Golf", 2022, 3900, 1,
        "Manual", 5, "Practical compact hatchback.",
        None, 1
    ),
    (
        5, "Toyota", "Corolla", 2024, 4200, 1,
        "Automatic", 5, "Fuel-efficient family sedan.",
        None, 1
    ),
    (
        6, "Tesla", "Model 3", 2024, 8900, 1,
        "Automatic", 5, "Modern electric sedan.",
        None, 1
    ),
    (
        7, "Volvo", "XC60", 2023, 8500, 1,
        "Automatic", 5, "Premium family SUV.",
        None, 1
    ),
    (
        8, "Skoda", "Octavia", 2022, 4400, 1,
        "Manual", 5, "Spacious and practical family car.",
        None, 1
    ),
    (
        9, "Ford", "Focus", 2022, 3800, 1,
        "Manual", 5, "Compact car with responsive handling.",
        None, 1
    ),
    (
        10, "Hyundai", "Tucson", 2024, 6900, 1,
        "Automatic", 5, "Modern family SUV.",
        None, 1
    ),
    (
        11, "Peugeot", "308", 2023, 4200, 1,
        "Automatic", 5, "Stylish compact hatchback.",
        None, 1
    ),
    (
        12, "Kia", "Sportage", 2023, 6700, 1,
        "Automatic", 5, "Comfortable crossover SUV.",
        None, 1
    ),
    (
        13, "Mazda", "CX-5", 2022, 6400, 1,
        "Automatic", 5, "Refined midsize SUV.",
        None, 1
    ),
    (
        14, "Renault", "Clio", 2023, 3200, 1,
        "Manual", 5, "Economical city car.",
        None, 1
    ),
    (
        15, "Porsche", "Macan", 2024, 14900, 0,
        "Automatic", 5,
        "Luxury performance SUV, currently unavailable.",
        None, 1
    ),

    # Fictional restricted record for IDOR Demo.
    # Excluded from public API responses.
    (
        99, "Government", "Military Tank", 2020, 0, 0,
        "Automatic", 3,
        "Fictional restricted government vehicle. "
        "Not available for public rental.",
        None, 0
    )
]


def initialize_database():
    # Creates the cars table if it does not exist.
    create_tables()

    # Opens a connection and guarantees cleanup.
    with closing(get_connection()) as conn:

        # Commits on success, rolls back on error.
        with conn:
            conn.executemany("""
                INSERT INTO cars (
                    id,
                    brand,
                    model,
                    year,
                    price_per_day_cents,
                    available,
                    transmission,
                    seats,
                    description,
                    image_key,
                    is_public
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT(id) DO NOTHING
            """, CARS)

        # Verify the number of inserted records.
        total = conn.execute(
            "SELECT COUNT(*) FROM cars"
        ).fetchone()[0]

        public = conn.execute(
            "SELECT COUNT(*) FROM cars WHERE is_public = 1"
        ).fetchone()[0]

        restricted = conn.execute(
            "SELECT COUNT(*) FROM cars WHERE is_public = 0"
        ).fetchone()[0]

    print("Database initialized successfully!")
    print(f"Total cars: {total}")
    print(f"Public cars: {public}")
    print(f"Restricted cars: {restricted}")


if __name__ == "__main__":
    initialize_database()