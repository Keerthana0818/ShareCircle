# Deploying ShareCircle to Render (Docker + External MySQL)

This guide walks through pushing **ShareCircle** to GitHub and deploying it as a **free Docker Web Service on Render** connected to an external MySQL database.

> **Security Reminder:** Never commit your Render API key or database password to GitHub. Rotate your Render API key in **Account Settings > API Keys** if it was ever shared in plain text.

---

## Step 1: Set Up an External MySQL Database

Render does not include a free managed MySQL add-on, so create a free MySQL database on an external provider such as:
- **Aiven for MySQL** (free tier)
- **TiDB Cloud Serverless** (MySQL-compatible free tier)
- **Filess.io** or **Railway**

Once provisioned, initialize the database by running these two scripts in order against your hosted MySQL instance:
1. `database/01_schema.sql`
2. `database/02_seed_data.sql`

Copy your external MySQL connection details (`host`, `port`, `database`, `username`, `password`).

---

## Step 2: Push ShareCircle to GitHub

Open PowerShell inside `D:\Java Project\ShareCircle` and initialize a Git repository:

```powershell
cd "D:\Java Project\ShareCircle"
git init
git branch -M main
git add .
git commit -m "Initial ShareCircle Java Web Application"
```

Create a new empty repository on GitHub (e.g. `sharecircle`), then link and push:

```powershell
git remote add origin https://github.com/<YOUR_USERNAME>/sharecircle.git
git push -u origin main
```

---

## Step 3: Deploy on Render (Blueprint or Web Service)

### Option A: Using `render.yaml` Blueprint (Recommended)
1. Sign in to [Render Dashboard](https://dashboard.render.com/).
2. Click **New + > Blueprint** and connect your `sharecircle` GitHub repository.
3. Render automatically detects `render.yaml` (`runtime: docker`, `plan: free`, `healthCheckPath: /home`).
4. When prompted for environment variables, enter your external MySQL values:
   - `SHARECIRCLE_DB_URL`  
     Example (with SSL):  
     `jdbc:mysql://<HOST>:<PORT>/<DB_NAME>?useSSL=true&requireSSL=true&serverTimezone=UTC&useUnicode=true&characterEncoding=UTF-8`
   - `SHARECIRCLE_DB_USER`
   - `SHARECIRCLE_DB_PASSWORD`
5. Click **Apply** to build and launch.

### Option B: Manual Web Service
1. Click **New + > Web Service** and select your `sharecircle` repository.
2. Choose **Language: Docker** and **Instance Type: Free**.
3. Under **Environment Variables**, add `SHARECIRCLE_DB_URL`, `SHARECIRCLE_DB_USER`, and `SHARECIRCLE_DB_PASSWORD`.
4. Set **Health Check Path** to `/home` and click **Deploy Web Service**.

---

## Step 4: Verify Live Deployment

Once Render reports **Live**, open your service URL (`https://<your-service>.onrender.com/`):
- **Admin Login:** `admin@sharecircle.org` / `Admin@123` (change password after first login!)
- **Member Login:** `ananya@sharecircle.org` / `Share@123`
