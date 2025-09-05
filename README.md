# 🤖 Agen HR Cerdas (Mini Project AI Engineer)

Proyek ini adalah **Proof-of-Concept (PoC)** untuk membangun **Agen HR Cerdas** dalam bahasa **Java**.  
Agen ini dapat menjawab pertanyaan tentang data karyawan serta mengeksekusi perintah HR (misalnya ajukan cuti, cek status cuti, atau jadwalkan review performa).

## ✨ Fitur Utama
- **Pertanyaan (Query Handler)**
  - Contoh: `siapa manajer rina?` → `Manajer Rina adalah Santi Putri.`
  - Contoh: `sisa cuti tahunan budi berapa?` → `Sisa cuti tahunan Budi adalah 12 hari.`
- **Perintah (Action Handler)**
  - Menggunakan **LLM via OpenRouter** untuk parsing perintah natural & fuzzy menjadi JSON terstruktur.
  - Contoh:  
    - `ajukan cuti sakit gw besok` → `Pengajuan cuti sakit untuk Budi berhasil diajukan.`
    - `jadwalkan review performa utk rina dengan bu santi jumat depan`

## ⚙️ Instalasi & Menjalankan

### 1. Clone repo
```bash
git clone https://github.com/Bread268/ai-hr-agent.git
cd ai-hr-agent
```
### 2. Tambahkan API Open Router
- Buat file .env
```bash
OPENROUTER_API_KEY="...."
```
### 3. Jalankan Aplikasi
- Buat file .env
```bash
mvn clean compile 
mvn exec:java
```
## 🚀 Alur Kerja

### Flowchart
![flowchart](hr-agent_flowchart.drawio.png)