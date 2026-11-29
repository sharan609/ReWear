# ReWear Local REST Backend

Zero-dependency Node.js REST API for the ReWear Android app.

## Requirements
- Node.js 18+ (tested with Node 22)

## Start the Server
```powershell
cd D:\rewear\ReWear\backend
node server.js
```

The server listens on `http://0.0.0.0:3000`:
- **Android Emulator URL:** `http://10.0.2.2:3000/` (default in the app)
- **Physical Phone URL:** `http://<YOUR_PC_LAN_IP>:3000/` (can be changed inside **Profile → Settings** in the app)

## Seeded Demo Account
- **Email:** `demo@rewear.app`
- **Password:** `demo123`

## Run API Tests
```powershell
node test.js
```
