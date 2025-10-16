# 📱 PT Solusi Tiga Bersama - Device Monitoring App

[![Kotlin](https://img.shields.io/badge/Kotlin-1.9.0-blue.svg)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-1.5.1-green.svg)](https://developer.android.com/jetpack/compose)
[![Room Database](https://img.shields.io/badge/Room-2.6.0-orange.svg)](https://developer.android.com/training/data-storage/room)
[![Retrofit](https://img.shields.io/badge/Retrofit-2.9.0-red.svg)](https://square.github.io/retrofit/)

---

## 🎯 Overview

Aplikasi ini adalah sistem monitoring perangkat lapangan yang dapat:
- ✅ Menampilkan daftar perangkat (Camera, Drone, Repeater)
- ✅ Menampilkan detail lengkap setiap perangkat
- ✅ Menandai perangkat favorit (persist ke database)
- ✅ Bekerja offline (data tersimpan di local database)
- ✅ Sinkronisasi dengan API secara otomatis
- ✅ Menampilkan lokasi pada Google Maps

### Screenshots


<img width="122" alt="19" src="https://github.com/user-attachments/assets/7d9c3f39-bb3b-4541-b92f-2860f4f447fc" />
<img width="122" alt="23" src="https://github.com/user-attachments/assets/a8ac74ab-25d7-4abd-8f2d-f786fb76c139" />
<img width="122" alt="20" src="https://github.com/user-attachments/assets/4c1401ff-41c4-4c05-902d-b629e9a07e76" />
<img width="122" alt="21" src="https://github.com/user-attachments/assets/c26065f7-3865-4854-938d-a13886349f28" />
<img width="122" alt="22" src="https://github.com/user-attachments/assets/83b3557c-4ce0-4ad9-bdfc-0e874a3a2ef7" />

---

### 🔄 Flow 

```
┌──────────┐
│   User   │
└────┬─────┘
     │ 1. Open App
     ▼
┌─────────────┐
│ ViewModel   │ 2. loadDevices()
└─────┬───────┘
      │
      ▼
┌──────────────┐
│ Repository   │ 3. refreshDevices()
└─────┬────────┘
      │
      ├─────────────────┐
      │                 │
      ▼                 ▼
┌──────────┐      ┌──────────┐
│   API    │      │   Room   │
│ (Remote) │      │ (Local)  │
└────┬─────┘      └─────┬────┘
     │ 4. Fetch        │
     │ Data            │ 5. Get existing
     ▼                 │    favorites
  Success?             ▼
     │              ┌──────────┐
     └─────────────►│  Merge   │
        Yes         │  Logic   │
                    └────┬─────┘
                         │ 6. Save merged data
                         ▼
                    ┌──────────┐
                    │   Room   │ 7. Emit Flow
                    └────┬─────┘
                         │
                         ▼
                    ┌──────────┐
                    │ViewModel │ 8. Update StateFlow
                    └────┬─────┘
                         │
                         ▼
                    ┌──────────┐
                    │    UI    │ 9. Recompose
                    └──────────┘
```

---

## 🛠️ Tech Stack

### **Core Technologies**
- **Language**: Kotlin 
- **UI Framework**: Jetpack Compose 

### **Architecture Components**
- **ViewModel**: Lifecycle-aware UI state management
- **StateFlow**: Reactive state holder
- **Coroutines**: Asynchronous programming
- **Room Database**: Local data persistence
- **Navigation Compose**: Screen navigation

### **Networking**
- **Retrofit**: REST API client
- **Gson Converter**: JSON serialization
- **Kotlin Serialization**: Data class serialization

### **UI Libraries**
- **Material 3**: Modern Material Design
- **Google Maps Compose**: Map integration
- **Compose Icons**: Material icons

### **Development Tools**
- **Mockoon**: Mock API server
- **Android Studio**: IDE
- **Gradle KTS**: Build system

---

## 🚀 Setup & Installation

### **Prerequisites**

- ✅ Android Studio
- ✅ JDK
- ✅ Android SDK 
- ✅ Mockoon installed
- ✅ Device/Emulator with Google Play Services

### **1. Clone Repository**

```bash
git clone https://github.com/yourusername/device-app.git
cd device-app
```

### **2. Setup Mockoon API**

#### **Install Mockoon**
```bash
# macOS
brew install mockoon

# Or download from https://mockoon.com
```

#### **Import Mock Data**
1. Open Mockoon
2. Create new environment: "Devices API"
3. Add route:
   - Method: `GET`
   - Path: `/devices`
   - Status: `200`
4. In Response body, paste content from `mockoon-data/devices_seed.json`
5. Settings:
   - Port: `3001`
6. Start server ▶️

### **3. Setup Google Maps API Key**

#### **Get API Key**
1. Go to [Google Cloud Console](https://console.cloud.google.com/)
2. Create project
3. Enable "Maps SDK for Android"
4. Create API Key

#### **Add to Project**
Create `local.properties` in project root:

```properties
sdk.dir=/Users/yourname/Library/Android/sdk

# Google Maps API Key
MAPS_API_KEY=YOUR_API_KEY_HERE
```

⚠️ **IMPORTANT**: Never commit `local.properties` to Git!

### **4. Update Base URL**

If testing on real device, update IP in `RetrofitInstance.kt`:

```kotlin
object RetrofitInstance {
    // Change to your IP
    private const val BASE_URL_EMULATOR = "http://10.0.2.2:3001/"
    private const val BASE_URL_DEVICE = "http://192.168.1.11:3001/"
    
    val api: DeviceApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL_DEVICE)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(DeviceApiService::class.java)
    }
}
```

Find your IP:
```bash
ifconfig | grep "inet " | grep -v 127.0.0.1
```

### **5. Build & Run**

```bash
# Run on emulator/device
# Run → Run 'app'
```

---

## 🧩 Tantangan yang Dihadapi Selama Pengembangan

Selama proses pengembangan aplikasi ini, terdapat beberapa tantangan teknis yang cukup kompleks, terutama dalam hal integrasi **API** dan **Room Database**. Berikut penjelasannya:

### 1. Integrasi Data API ke Room Database
Awalnya, saya berencana untuk **menyimpan hanya `id` perangkat** di database lokal (Room).  
Namun, pendekatan ini menyulitkan proses tampilan data karena setiap kali aplikasi dijalankan, saya perlu melakukan **permintaan API tambahan (`GET by ID`)** untuk mendapatkan detail lengkap perangkat.

🔹 **Solusi yang diambil:**  
Saya akhirnya memutuskan untuk **menyimpan seluruh data perangkat** dari API ke dalam Room Database.  
Dengan cara ini, aplikasi tetap dapat menampilkan data meskipun **tidak ada koneksi internet (offline mode)**.

---

### 2. Sinkronisasi API dan Database Lokal
Tantangan berikutnya adalah bagaimana **mengatur sinkronisasi data** antara API dan Room agar tidak terjadi duplikasi data serta agar data di local database tetap up-to-date.

🔹 **Solusi yang diambil:**  
Saya membuat mekanisme sederhana di mana:
- Saat aplikasi dijalankan, sistem akan mencoba memuat data dari API terlebih dahulu.
- Jika API tidak memberikan data baru, maka aplikasi akan otomatis menggunakan data lokal dari Room Database.
- Setiap kali API berhasil diakses, data akan diperbarui dan disimpan kembali ke Room untuk memastikan ketersediaan data saat offline.
- Seluruh tampilan aplikasi (seperti daftar perangkat dan statusnya) selalu membaca dari Room Database sehingga tetap konsisten, baik online maupun offline.

---

### 3. Menjaga Konsistensi Data Favorit
Salah satu tantangan tersulit adalah **menyatukan data dari API dan Room Database** sambil tetap mempertahankan data **favorit** yang sudah disimpan oleh pengguna.

🔹 **Solusi yang diambil:**  
Saya memastikan bahwa data favorit disimpan secara terpisah di Room, dan saat data baru dari API dimuat, data favorit tidak terhapus.  
Hal ini dilakukan dengan menambahkan **pengecekan kondisi** agar status favorit tetap sama meskipun data diperbarui dari API.

---

### 4. Pembelajaran dan Eksperimen
Selama menyelesaikan tantangan-tantangan tersebut, saya banyak **belajar dari berbagai sumber**, termasuk bantuan dari **AI tools** untuk memahami arsitektur data dan alur sinkronisasi.  
Saya kemudian **memodifikasi dan menyesuaikan kode secara mandiri** agar sesuai dengan kebutuhan proyek dan skenario penggunaannya.

---

> 💡 **Kesimpulan:**  
Pendekatan ini membuat aplikasi menjadi lebih **responsif, dapat berjalan offline,** dan **menjaga integritas data pengguna** (seperti favorit) meskipun terjadi sinkronisasi data baru dari API.


---
## 📚 Resources

### **Official Documentation**
- [Jetpack Compose](https://developer.android.com/jetpack/compose)
- [Room Database](https://developer.android.com/training/data-storage/room)
- [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html)
- [Retrofit](https://square.github.io/retrofit/)

### **Architecture Guides**
- [Guide to app architecture](https://developer.android.com/topic/architecture)
- [MVVM Pattern](https://developer.android.com/topic/architecture#recommended-app-arch)
- [StateFlow](https://developer.android.com/kotlin/flow/stateflow-and-sharedflow)

### **Tools**
- [Mockoon](https://mockoon.com/)
- [Android Studio](https://developer.android.com/studio)
- [Postman](https://www.postman.com/) - untuk test API
