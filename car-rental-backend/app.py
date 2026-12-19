from flask import Flask, jsonify, url_for
from database import get_public_cars, get_car_by_id

app = Flask(__name__)


def car_to_dict(car):
    """Convert a SQLite row into a JSON-compatible dictionary."""

    image_url = None

    if car["image_key"] is not None:
        image_url = url_for(
            "static",
            filename=f"cars/{car['image_key']}.webp",
            _external=True
        )

    return {
        "id": car["id"],
        "brand": car["brand"],
        "model": car["model"],
        "year": car["year"],
        "pricePerDayCents": car["price_per_day_cents"],
        "available": bool(car["available"]),
        "transmission": car["transmission"],
        "seats": car["seats"],
        "description": car["description"],
        "imageUrl": image_url
    }


@app.get("/api/cars")
def get_cars():
    """Return all publicly listed cars."""

    cars = get_public_cars()

    return jsonify([car_to_dict(car) for car in cars]), 200


@app.get("/api/cars/<int:car_id>")
def get_car(car_id):
    """Return details of a car. Also doesn't enforce a check for the is_public attribute to be 1, so allows IDOR."""

    car = get_car_by_id(car_id)

    if car is None:
        return jsonify({"error": "Car not found"}), 404

    return jsonify(car_to_dict(car)), 200


if __name__ == "__main__":
    app.run(host="127.0.0.1", port=5000, debug=False)

