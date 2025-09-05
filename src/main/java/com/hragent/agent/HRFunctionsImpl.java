package com.hragent.agent;

import com.hragent.utils.CSVUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;


public class HRFunctionsImpl implements HRFunctions {
    private final String employeesPath = "data/employees.csv";
    private final String leaveRequestsPath = "data/leave_request.csv";

    @Override
    public String applyForLeave(String employeeName, String leaveType, LocalDate startDate, LocalDate endDate) {
        return String.format(
                "KONFIRMASI: Pengajuan cuti %s untuk %s dari %s sampai %s telah diajukan.",
                leaveType, employeeName, startDate, endDate
        );
    }

    @Override
    public String schedulePerformanceReview(String employeeName, String reviewerName, LocalDate reviewDate) {
        return String.format(
                "KONFIRMASI: Review performa %s dengan %s berhasil dijadwalkan pada %s.",
                employeeName, reviewerName, reviewDate
        );
    }

    @Override
    public String checkLeaveRequestStatus(String employeeName) {
        String empId = findEmployeeIdByName(employeeName);
        if (empId == null) {
            return "Karyawan " + employeeName + " tidak ditemukan.";
        }

        List<String[]> rows = CSVUtils.readCSV(leaveRequestsPath);
        for (int i = rows.size() - 1; i >= 0; i--) {
            String[] r = rows.get(i);
            if (r.length < 6) continue;
            if (empId.equals(r[1])) {
                String status = r[5];
                return String.format(
                        "INFO: Status pengajuan cuti terakhir %s adalah: %s.",
                        employeeName, status
                );
            }
        }
        return "Tidak ada data cuti terbaru untuk " + employeeName + ".";
    }

    @Override
    public String submitExpenseReport(String employeeName, String category, double amount) {
        return String.format(
                "KONFIRMASI: Laporan pengeluaran %s sebesar Rp%,.2f (kategori: %s) telah diajukan.",
                employeeName, amount, category
        );
    }

    @Override
    public String lookupColleagueInfo(String colleagueName) {
        List<String[]> employees = CSVUtils.readCSV(employeesPath);
        for (String[] row : employees) {
            if (row.length < 8) continue;
            String full = row[1].toLowerCase(Locale.ROOT);
            if (full.contains(colleagueName.toLowerCase(Locale.ROOT))) {
                return String.format(
                        "INFO: %s - Jabatan: %s, Departemen: %s, Email: %s",
                        row[1], row[3], row[4], row[2]
                );
            }
        }
        return "Data rekan kerja " + colleagueName + " tidak ditemukan.";
    }

    private String findEmployeeIdByName(String nameQuery) {
        List<String[]> employees = CSVUtils.readCSV(employeesPath);
        String q = nameQuery.toLowerCase(Locale.ROOT);
        for (String[] row : employees) {
            if (row.length < 8) continue;
            String full = row[1].toLowerCase(Locale.ROOT);
            String first = row[1].split(" ")[0].toLowerCase(Locale.ROOT);
            if (q.contains(full) || q.contains(first)) return row[0];
        }
        return null;
    }
}