package com.hragent.agent;

import java.time.LocalDate;

/**
 * HRFunctions adalah kontrak (interface) untuk semua fungsi HR
 * yang bisa dijalankan oleh agen cerdas.
 */
public interface HRFunctions {

    /**
     * Mengajukan cuti untuk karyawan.
     *
     * @param employeeName nama karyawan
     * @param leaveType tipe cuti (Tahunan, Sakit, Melahirkan, dll)
     * @param startDate tanggal mulai cuti
     * @param endDate tanggal selesai cuti
     * @return pesan status pengajuan cuti
     */
    String applyForLeave(String employeeName, String leaveType, LocalDate startDate, LocalDate endDate);

    /**
     * Menjadwalkan review performa karyawan.
     *
     * @param employeeName nama karyawan
     * @param reviewerName nama reviewer (manajer)
     * @param reviewDate tanggal review
     * @return pesan status penjadwalan
     */
    String schedulePerformanceReview(String employeeName, String reviewerName, LocalDate reviewDate);

    /**
     * Mengecek status pengajuan cuti terakhir dari karyawan.
     *
     * @param employeeName nama karyawan
     * @return status cuti terakhir
     */
    String checkLeaveRequestStatus(String employeeName);

    /**
     * Mengajukan laporan pengeluaran (expense report).
     *
     * @param employeeName nama karyawan
     * @param category kategori pengeluaran (Transportasi, Makan, dll)
     * @param amount jumlah pengeluaran
     * @return pesan konfirmasi
     */
    String submitExpenseReport(String employeeName, String category, double amount);

    /**
     * Melihat informasi rekan kerja (non-sensitif).
     *
     * @param colleagueName nama rekan kerja
     * @return info kontak atau jabatan
     */
    String lookupColleagueInfo(String colleagueName);
}