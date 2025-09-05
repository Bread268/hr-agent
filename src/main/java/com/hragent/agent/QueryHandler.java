package com.hragent.agent;

import com.hragent.utils.CSVUtils;
import java.util.*;


/**
 * QueryHandler versi map-based.
 * Menggunakan CSVUtils.readCSVAsMap agar tiap kolom dapat diakses lewat nama header.
 */
public class QueryHandler {
    private final List<Map<String, String>> employees;
    private final List<Map<String, String>> leaveBalances;
    private final List<Map<String, String>> leaveRequests;
    private final List<Map<String, String>> performanceReviews;

    public QueryHandler() {
        this.employees = CSVUtils.readCSVAsMap("./data/employees.csv");
        this.leaveBalances = CSVUtils.readCSVAsMap("./data/leave_balances.csv");
        this.leaveRequests = CSVUtils.readCSVAsMap("./data/leave_requests.csv");
        this.performanceReviews = CSVUtils.readCSVAsMap("./data/performance_reviews.csv");
    }

    // ===== Helpers =====

    private String findEmployeeIdByName(String name) {
        if (name == null) return null;
        String q = name.toLowerCase();
        // prefer exact full name match, then contains, then first name match
        Optional<Map<String, String>> exact = employees.stream()
                .filter(e -> (e.getOrDefault("nama","")).equalsIgnoreCase(name))
                .findFirst();
        if (exact.isPresent()) return exact.get().get("id");

        Optional<Map<String, String>> contains = employees.stream()
                .filter(e -> (e.getOrDefault("nama","")).toLowerCase().contains(q))
                .findFirst();
        if (contains.isPresent()) return contains.get().get("id");

        // first name match
        Optional<Map<String, String>> first = employees.stream()
                .filter(e -> {
                    String full = e.getOrDefault("nama","").toLowerCase();
                    String firstName = full.split(" ")[0];
                    return firstName.equals(q);
                }).findFirst();
        return first.map(m -> m.get("id")).orElse(null);
    }

    private String findEmployeeNameById(String id) {
        if (id == null) return null;
        return employees.stream()
                .filter(e -> id.equals(e.get("id")))
                .map(e -> e.get("nama"))
                .findFirst().orElse(null);
    }

    private String findManagerByName(String name) {
        String empId = findEmployeeIdByName(name);
        if (empId == null) return null;
        Optional<Map<String,String>> emp = employees.stream().filter(e -> empId.equals(e.get("id"))).findFirst();
        if (emp.isEmpty()) return null;
        String managerId = emp.get().getOrDefault("id_manajer", "").trim();
        if (managerId.isEmpty()) return null;
        return findEmployeeNameById(managerId);
    }

    private String findLeaveBalance(String employeeId, String leaveType) {
        if (employeeId == null) return null;
        for (Map<String,String> row : leaveBalances) {
            if (employeeId.equals(row.get("id_karyawan")) &&
                row.getOrDefault("tipe_cuti","").equalsIgnoreCase(leaveType)) {
                return row.get("sisa_hari");
            }
        }
        return null;
    }

    private Map<String,String> findLastLeaveRequestRow(String employeeId) {
        if (employeeId == null) return null;
        for (int i = leaveRequests.size() - 1; i >= 0; i--) {
            Map<String,String> r = leaveRequests.get(i);
            if (employeeId.equals(r.get("id_karyawan"))) return r;
        }
        return null;
    }

    private Map<String,String> findLastPerformanceReviewRow(String employeeId) {
        if (employeeId == null) return null;
        for (int i = performanceReviews.size() - 1; i >= 0; i--) {
            Map<String,String> r = performanceReviews.get(i);
            if (employeeId.equals(r.get("id_karyawan"))) return r;
        }
        return null;
    }

    // nama detection: coba full name first, lalu first name
    private String detectNameInInput(String input) {
        String low = input.toLowerCase();
        // full name
        for (Map<String,String> e : employees) {
            String full = e.getOrDefault("nama","").toLowerCase();
            if (!full.isEmpty() && low.contains(full)) return e.get("nama");
        }
        // first name
        for (Map<String,String> e : employees) {
            String full = e.getOrDefault("nama","").toLowerCase();
            if (full.isEmpty()) continue;
            String first = full.split(" ")[0];
            if (low.contains(first)) return e.get("nama");
        }
        // fallback: last token
        String[] toks = input.trim().split("\\s+");
        return toks.length > 0 ? toks[toks.length - 1] : null;
    }

    // ===== Main answer =====

    public String answer(String input) {
        if (input == null || input.trim().isEmpty()) return "Masukkan pertanyaan atau perintah.";

        String q = input.toLowerCase();

        // mana nama targetnya?
        String targetName = detectNameInInput(input);

        // 1) manajer
        if (q.contains("manajer")) {
            String mgr = findManagerByName(targetName);
            return (mgr != null) ? ("Manajer " + targetName + " adalah " + mgr + ".")
                                 : ("Saya tidak menemukan data manajer untuk " + targetName + ".");
        }

        // 2) jabatan
        if (q.contains("jabatan")) {
            Optional<Map<String,String>> row = employees.stream()
                    .filter(e -> e.getOrDefault("nama","").equalsIgnoreCase(targetName)
                              || e.getOrDefault("nama","").toLowerCase().contains(targetName.toLowerCase()))
                    .findFirst();
            return row.map(r -> r.get("nama") + " menjabat sebagai " + r.get("jabatan") + ".")
                      .orElse("Data jabatan untuk " + targetName + " tidak ditemukan.");
        }

        // 3) status karyawan
        if (q.contains("status")) {
            Optional<Map<String,String>> row = employees.stream()
                    .filter(e -> e.getOrDefault("nama","").toLowerCase().contains(targetName.toLowerCase()))
                    .findFirst();
            return row.map(r -> "Status " + r.get("nama") + " adalah " + r.get("status_karyawan") + ".")
                      .orElse("Status karyawan " + targetName + " tidak ditemukan.");
        }

        // 4) sisa cuti
        if (q.contains("sisa cuti") || q.contains("sisa hari cuti")) {
            String leaveType = q.contains("sakit") ? "Sakit" : (q.contains("melahirkan") ? "Cuti Melahirkan" : "Tahunan");
            String empId = findEmployeeIdByName(targetName);
            if (empId == null) return "Karyawan " + targetName + " tidak ditemukan.";
            String sisa = findLeaveBalance(empId, leaveType);
            return (sisa != null) ? ("Sisa cuti " + leaveType + " " + targetName + " adalah " + sisa + " hari.")
                                  : ("Tidak ada data cuti " + leaveType + " untuk " + targetName + ".");
        }

        // 5) status cuti terakhir
        if (q.contains("status cuti") || q.contains("pengajuan cuti") || q.contains("status pengajuan")) {
            String empId = findEmployeeIdByName(targetName);
            if (empId == null) return "Karyawan " + targetName + " tidak ditemukan.";
            Map<String,String> last = findLastLeaveRequestRow(empId);
            return (last != null) ? ("Status pengajuan cuti terakhir " + targetName + " adalah " + last.get("status_request") + ".")
                                  : ("Belum ada pengajuan cuti untuk " + targetName + ".");
        }

        // 6) review performa
        if (q.contains("review") || q.contains("performa")) {
            String empId = findEmployeeIdByName(targetName);
            if (empId == null) return "Karyawan " + targetName + " tidak ditemukan.";
            Map<String,String> last = findLastPerformanceReviewRow(empId);
            return (last != null) ? ("Review performa terakhir " + targetName + " dijadwalkan pada " +
                                     last.getOrDefault("tanggal_mulai","") + " (status: " + last.getOrDefault("status_request","") + ").")
                                  : ("Belum ada review performa untuk " + targetName + ".");
        }

        return "Saya belum bisa menjawab pertanyaan itu.";
    }
}
