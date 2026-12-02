# ChargeFlow

ChargeFlow adalah REST API sederhana untuk mencatat sesi pengisian kendaraan listrik. Satu stasiun bisa punya beberapa charger. Setiap kali pengisian selesai, kita bisa mencatat charger yang dipakai, waktu mulai dan selesai, serta energi yang terpakai dalam kWh. Dari data itu, kita bisa melihat jumlah sesi dan total energi di tiap stasiun.

Project ini menggunakan Java 25, Spring Boot, Spring Data JPA, dan PostgreSQL. Flyway membuat tabel saat aplikasi pertama kali dijalankan.

## Endpoint

| Method | Endpoint | Fungsi |
| --- | --- | --- |
| GET | `/api/chargers/active` | Melihat charger aktif di setiap stasiun. |
| POST | `/api/charging-sessions` | Mencatat sesi pengisian untuk satu charger aktif. |
| GET | `/api/stations/usage` | Melihat jumlah sesi dan total kWh per stasiun. |

## Menjalankan project

Siapkan JDK 25 dan PostgreSQL, lalu buat database `chargeflow` sekali. Secara default, aplikasi terhubung ke `localhost:5432` memakai nama pengguna komputer. Kalau akun PostgreSQL kamu berbeda, atur `SPRING_DATASOURCE_USERNAME` dan `SPRING_DATASOURCE_PASSWORD` sesuai kebutuhan.

Dari folder project, jalankan aplikasi dengan Maven Wrapper.

```sh
./mvnw spring-boot:run
```

Di terminal lain, coba lihat laporan stasiun.

```sh
curl http://localhost:8080/api/stations/usage
```

Kalau database masih kosong, hasilnya `[]`. Untuk mencoba pencatatan sesi, tambahkan stasiun dan charger aktif di PostgreSQL, lalu gunakan ID dari daftar charger aktif. Untuk menjalankan tes, gunakan `./mvnw test` dengan PostgreSQL aktif.
