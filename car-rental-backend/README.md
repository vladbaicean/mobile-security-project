# Car Rental Backend
Flask REST API backed by an SQLite database, developed for the Car Rental Android application as part of the Mobile Security course at Howest.

## Technologies
- Python
- Flask
- SQLite
- REST API

## Hosting
The backend was originally deployed using PythonAnywhere's free hosting service. Since the hosting requires periodic renewal, the API may become unavailable in the future. Changes to the TLS public keys may also cause the certificate pinning implemented in the Android application to fail.
The backend source code is included to allow independent local deployment and testing.

## Local Setup
Create and activate a Python virtual environment:
```powershell
python -m venv venv
.\venv\Scripts\Activate.ps1
```
Install the required dependencies:
```bash
pip install -r requirements.txt
```
If the SQLite database is not already present, initialize it using the provided database initialization script.
Start the Flask backend:
```bash
python app.py
```
The default Flask development server address is `http://127.0.0.1:5000`, unless otherwise specified in the backend configuration.

## Android Application Configuration
If the original PythonAnywhere deployment is unavailable, the Android application must be configured to communicate with the locally deployed backend.
- Update the Retrofit base URL to point to the new backend.
- Configure HTTPS for the local backend using newly generated certificates.
- Update the application's trusted certificates and certificate pins accordingly.
- Rebuild the Android application with the new development configuration.

The certificates and private keys previously used for local development are not included in this repository. Developers should generate their own certificates for their respective environments.

## Security Notice
This backend contains intentional security weaknesses introduced for educational purposes.