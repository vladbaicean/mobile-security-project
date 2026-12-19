import re
import sqlite3
from contextlib import closing
from pathlib import Path

# Always locate the database relative to this file.
# Works locally and on PythonAnywhere.
DB_PATH = Path(__file__).resolve().parent / "cars.db"


def get_connection():
    """Open a configured SQLite connection."""
    conn = sqlite3.connect(DB_PATH, timeout=10)
    conn.row_factory = sqlite3.Row
    conn.execute("PRAGMA foreign_keys = ON")
    return conn


def create_tables():
    """Create database tables if they do not exist."""
    with closing(get_connection()) as conn:
        with conn:
            conn.execute("""
                CREATE TABLE IF NOT EXISTS cars (
                    id INTEGER PRIMARY KEY,

                    brand TEXT NOT NULL,
                    model TEXT NOT NULL,

                    year INTEGER NOT NULL
                        CHECK (year BETWEEN 1990 AND 2100),

                    price_per_day_cents INTEGER NOT NULL
                        CHECK (price_per_day_cents >= 0),

                    available INTEGER NOT NULL DEFAULT 1
                        CHECK (available IN (0, 1)),

                    transmission TEXT NOT NULL
                        CHECK (transmission IN ('Automatic', 'Manual')),

                    seats INTEGER NOT NULL
                        CHECK (seats BETWEEN 1 AND 9),

                    description TEXT NOT NULL,

                    image_key TEXT DEFAULT NULL,

                    is_public INTEGER NOT NULL DEFAULT 1
                        CHECK (is_public IN (0, 1))
                )
            """)


def get_public_cars():
    """Get all public cars, including unavailable ones."""
    with closing(get_connection()) as conn:
        return conn.execute("""
            SELECT *
            FROM cars
            WHERE is_public = 1
            ORDER BY id
        """).fetchall()


def get_car_by_id(car_id: int):
    """Get one car by ID. This allows for the IDOR because it doesn't check the is_public to be 1."""
    with closing(get_connection()) as conn:
        return conn.execute("""
            SELECT *
            FROM cars
            WHERE id = ?
        """, (car_id,)).fetchone()


def update_image_key(car_id: int, image_key: str):
    """Update a car's photo identifier."""
    if not re.fullmatch(r"[a-z0-9_]{1,100}", image_key):
        raise ValueError(
            "Image key must contain only lowercase letters, "
            "numbers and underscores."
        )

    with closing(get_connection()) as conn:
        with conn:
            result = conn.execute("""
                UPDATE cars
                SET image_key = ?
                WHERE id = ?
            """, (image_key, car_id))

            return result.rowcount > 0


def update_availability(car_id: int, available: bool):
    """Update availability from trusted backend code only."""
    if not isinstance(available, bool):
        raise ValueError("available must be a boolean")

    with closing(get_connection()) as conn:
        with conn:
            result = conn.execute("""
                UPDATE cars
                SET available = ?
                WHERE id = ?
            """, (int(available), car_id))

            return result.rowcount > 0
