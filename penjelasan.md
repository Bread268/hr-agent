# Analisis Sistem HR Agent

## Overview
Sistem HR Agent adalah aplikasi Java yang menggunakan AI untuk membantu karyawan dalam mengelola berbagai tugas HR seperti pengajuan cuti, penjadwalan review performa, dan pencarian informasi karyawan. Sistem ini menggunakan Large Language Model (LLM) melalui OpenRouter API untuk memahami input natural language dan mengkonversinya menjadi aksi yang dapat dieksekusi.

## Arsitektur Sistem

### 1. Main Class (`com.hragent.Main`)
**Fungsi Utama:**
- Entry point aplikasi
- Menangani loop interaksi dengan user
- Menginisialisasi HRChatAgent

**Method Signature:**
```java
public static void main(String[] args)
```
- **Parameter:** `args` - command line arguments
- **Return:** void
- **Fungsi:** Menjalankan aplikasi dengan loop interaktif untuk menerima input user dan menampilkan response

### 2. HR Chat Agent (`com.hragent.agent.HRChatAgent`)
**Fungsi Utama:**
- Koordinator utama sistem
- Mengklasifikasi input user (query vs action)
- Mendelegasikan ke handler yang sesuai

**Method Signatures:**
```java
public HRChatAgent()
```
- **Parameter:** tidak ada
- **Return:** void
- **Fungsi:** Constructor yang menginisialisasi IntentClassifier, QueryHandler, dan ActionHandler

```java
public String handleInput(String userInput)
```
- **Parameter:** `userInput` - input text dari user
- **Return:** String - response yang akan ditampilkan ke user
- **Fungsi:** Memproses input user, mengklasifikasi sebagai query atau action, dan mengembalikan response yang sesuai

### 3. Intent Classifier (`com.hragent.agent.IntentClassifier`)
**Fungsi Utama:**
- Mengklasifikasi input user sebagai query (pertanyaan) atau action (perintah)

**Method Signature:**
```java
public boolean isQuery(String input)
```
- **Parameter:** `input` - text input dari user
- **Return:** boolean - true jika input adalah query, false jika action
- **Fungsi:** Menganalisis input untuk menentukan apakah user bertanya atau memberikan perintah berdasarkan kata kunci seperti "siapa", "berapa", "status", "jabatan"

### 4. Query Handler (`com.hragent.agent.QueryHandler`)
**Fungsi Utama:**
- Menangani pertanyaan user tentang data HR
- Mengakses data dari CSV files
- Memberikan informasi tentang karyawan, cuti, dan performa

**Method Signatures:**
```java
public QueryHandler()
```
- **Parameter:** tidak ada
- **Return:** void
- **Fungsi:** Constructor yang memuat data dari semua file CSV (employees, leave_balances, leave_requests, performance_reviews)

```java
public String answer(String input)
```
- **Parameter:** `input` - pertanyaan dari user
- **Return:** String - jawaban berdasarkan data yang tersedia
- **Fungsi:** Menganalisis pertanyaan dan memberikan jawaban berdasarkan data HR yang tersimpan

**Helper Methods:**
```java
private String findEmployeeIdByName(String name)
private String findEmployeeNameById(String id)
private String findManagerByName(String name)
private String findLeaveBalance(String employeeId, String leaveType)
private Map<String,String> findLastLeaveRequestRow(String employeeId)
private Map<String,String> findLastPerformanceReviewRow(String employeeId)
private String detectNameInInput(String input)
```

### 5. Action Handler (`com.hragent.agent.ActionHandler`)
**Fungsi Utama:**
- Menangani perintah aksi dari user
- Menggunakan LLM untuk parsing natural language
- Mengeksekusi aksi HR yang sesuai

**Method Signatures:**
```java
public ActionHandler(HRFunctions hrFunctions)
```
- **Parameter:** `hrFunctions` - implementasi interface HRFunctions
- **Return:** void
- **Fungsi:** Constructor yang menerima dependency injection untuk HRFunctions

```java
public String execute(String userInput)
```
- **Parameter:** `userInput` - perintah dari user
- **Return:** String - konfirmasi atau hasil eksekusi aksi
- **Fungsi:** Mengirim input ke LLM, parsing response JSON, dan mengeksekusi aksi yang sesuai

```java
private String callLLM(String userInput) throws IOException
```
- **Parameter:** `userInput` - input user
- **Return:** String - response JSON dari LLM
- **Fungsi:** Mengirim request ke OpenRouter API dan mengembalikan response yang sudah di-parse

### 6. HR Functions Interface (`com.hragent.agent.HRFunctions`)
**Fungsi Utama:**
- Kontrak untuk semua fungsi HR yang dapat dieksekusi
- Mendefinisikan method signatures untuk operasi HR

**Method Signatures:**
```java
String applyForLeave(String employeeName, String leaveType, LocalDate startDate, LocalDate endDate)
```
- **Parameter:** 
  - `employeeName` - nama karyawan
  - `leaveType` - tipe cuti (Tahunan, Sakit, Melahirkan, dll)
  - `startDate` - tanggal mulai cuti
  - `endDate` - tanggal selesai cuti
- **Return:** String - pesan konfirmasi pengajuan cuti
- **Fungsi:** Mengajukan cuti untuk karyawan

```java
String schedulePerformanceReview(String employeeName, String reviewerName, LocalDate reviewDate)
```
- **Parameter:**
  - `employeeName` - nama karyawan
  - `reviewerName` - nama reviewer (manajer)
  - `reviewDate` - tanggal review
- **Return:** String - pesan konfirmasi penjadwalan
- **Fungsi:** Menjadwalkan review performa karyawan

```java
String checkLeaveRequestStatus(String employeeName)
```
- **Parameter:** `employeeName` - nama karyawan
- **Return:** String - status pengajuan cuti terakhir
- **Fungsi:** Mengecek status pengajuan cuti terakhir dari karyawan

```java
String submitExpenseReport(String employeeName, String category, double amount)
```
- **Parameter:**
  - `employeeName` - nama karyawan
  - `category` - kategori pengeluaran
  - `amount` - jumlah pengeluaran
- **Return:** String - pesan konfirmasi
- **Fungsi:** Mengajukan laporan pengeluaran

```java
String lookupColleagueInfo(String colleagueName)
```
- **Parameter:** `colleagueName` - nama rekan kerja
- **Return:** String - informasi kontak atau jabatan
- **Fungsi:** Melihat informasi rekan kerja (non-sensitif)

### 7. HR Functions Implementation (`com.hragent.agent.HRFunctionsImpl`)
**Fungsi Utama:**
- Implementasi konkret dari interface HRFunctions
- Mengakses data CSV untuk operasi HR
- Memberikan response yang sesuai untuk setiap aksi

**Method Signatures:** (Implementasi dari interface HRFunctions)

**Helper Method:**
```java
private String findEmployeeIdByName(String nameQuery)
```
- **Parameter:** `nameQuery` - nama atau bagian nama karyawan
- **Return:** String - ID karyawan atau null jika tidak ditemukan
- **Fungsi:** Mencari ID karyawan berdasarkan nama dengan fuzzy matching

### 8. CSV Utils (`com.hragent.utils.CSVUtils`)
**Fungsi Utama:**
- Utility class untuk membaca file CSV
- Mendukung format array dan map
- Auto-detection delimiter

**Method Signatures:**
```java
public static List<String[]> readCSV(String path)
```
- **Parameter:** `path` - path ke file CSV
- **Return:** List<String[]> - data CSV sebagai array of strings
- **Fungsi:** Membaca file CSV dan mengembalikan data sebagai list of string arrays

```java
public static List<Map<String, String>> readCSVAsMap(String path)
```
- **Parameter:** `path` - path ke file CSV
- **Return:** List<Map<String, String>> - data CSV sebagai list of maps
- **Fungsi:** Membaca file CSV dan mengembalikan data sebagai list of maps dengan header sebagai key

```java
private static String detectDelimiter(String line)
```
- **Parameter:** `line` - baris dari file CSV
- **Return:** String - delimiter yang terdeteksi
- **Fungsi:** Mendeteksi delimiter CSV (tab, comma, atau semicolon)

### 9. Date Parser (`com.hragent.utils.DateParser`)
**Fungsi Utama:**
- Utility untuk parsing tanggal dari natural language
- Mendukung format Indonesia dan relatif

**Method Signature:**
```java
public static LocalDate parseDate(String input)
```
- **Parameter:** `input` - string tanggal dalam berbagai format
- **Return:** LocalDate - objek tanggal atau null jika parsing gagal
- **Fungsi:** Mengkonversi string tanggal menjadi LocalDate, mendukung format seperti "besok", "hari ini", "dd/MM/yyyy", "dd MMM yyyy"


## Fitur Utama

### 1. Query Processing
- **Informasi Karyawan:** Jabatan, status, manajer
- **Data Cuti:** Sisa cuti, status pengajuan terakhir
- **Review Performa:** Status review terakhir

### 2. Action Processing (Menggunakan LLM)
- **Pengajuan Cuti:** Mengajukan cuti dengan tipe dan tanggal
- **Penjadwalan Review:** Menjadwalkan review performa
- **Laporan Pengeluaran:** Mengajukan expense report
- **Pencarian Kolega:** Mencari informasi rekan kerja

