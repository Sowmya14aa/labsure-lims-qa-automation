package com.labsure.lims.config;

import com.labsure.lims.entity.*;
import com.labsure.lims.repository.*;
import com.labsure.lims.service.AuditService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final boolean seedEnabled;
    private final String adminPassword;
    private final String techPassword;
    private final String reviewerPassword;
    private final String viewerPassword;

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final LaboratoryRepository laboratoryRepository;
    private final TestCategoryRepository categoryRepository;
    private final TestParameterRepository parameterRepository;
    private final SampleRepository sampleRepository;
    private final SampleAssignmentRepository assignmentRepository;
    private final TestResultRepository resultRepository;
    private final ResultApprovalRepository approvalRepository;
    private final GeneratedReportRepository reportRepository;
    private final AppSettingRepository settingRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;

    public DataSeeder(
            @Value("${labsure.seed.enabled:true}") boolean seedEnabled,
            @Value("${labsure.seed.admin-password}") String adminPassword,
            @Value("${labsure.seed.tech-password}") String techPassword,
            @Value("${labsure.seed.reviewer-password}") String reviewerPassword,
            @Value("${labsure.seed.viewer-password}") String viewerPassword,
            RoleRepository roleRepository,
            UserRepository userRepository,
            LaboratoryRepository laboratoryRepository,
            TestCategoryRepository categoryRepository,
            TestParameterRepository parameterRepository,
            SampleRepository sampleRepository,
            SampleAssignmentRepository assignmentRepository,
            TestResultRepository resultRepository,
            ResultApprovalRepository approvalRepository,
            GeneratedReportRepository reportRepository,
            AppSettingRepository settingRepository,
            PasswordEncoder passwordEncoder,
            AuditService auditService) {
        this.seedEnabled = seedEnabled;
        this.adminPassword = adminPassword;
        this.techPassword = techPassword;
        this.reviewerPassword = reviewerPassword;
        this.viewerPassword = viewerPassword;
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.laboratoryRepository = laboratoryRepository;
        this.categoryRepository = categoryRepository;
        this.parameterRepository = parameterRepository;
        this.sampleRepository = sampleRepository;
        this.assignmentRepository = assignmentRepository;
        this.resultRepository = resultRepository;
        this.approvalRepository = approvalRepository;
        this.reportRepository = reportRepository;
        this.settingRepository = settingRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!seedEnabled) {
            log.info("LabSure demo seeding disabled (LABSURE_SEED_ENABLED=false)");
            return;
        }
        Map<RoleName, Role> roles = seedRoles();
        User admin = ensureUser("admin", "admin@labsure.demo", "Dr. Maya Patel", "Operations & Quality", adminPassword, roles.get(RoleName.ADMIN));
        User tech1 = ensureUser("technician", "tech@labsure.demo", "Arjun Nair", "Water Quality Analysis", techPassword, roles.get(RoleName.TECHNICIAN));
        User tech2 = ensureUser("technician2", "tech2@labsure.demo", "Elena Rostova", "Materials & Food Lab", techPassword, roles.get(RoleName.TECHNICIAN));
        User reviewer = ensureUser("reviewer", "reviewer@labsure.demo", "Dr. Marcus Chen", "QA Review Board", reviewerPassword, roles.get(RoleName.REVIEWER));
        ensureUser("viewer", "viewer@labsure.demo", "Priya Sharma", "Client Liaison", viewerPassword, roles.get(RoleName.VIEWER));

        seedSettings(admin);
        Map<String, Laboratory> labs = seedLaboratories();
        Map<String, TestCategory> cats = seedCategoriesAndParameters();

        if (sampleRepository.count() == 0) {
            seedLifecycleSamples(admin, tech1, tech2, reviewer, labs, cats);
            log.info("Seeded synthetic LabSure demonstration dataset.");
        }
    }

    private Map<RoleName, Role> seedRoles() {
        Map<RoleName, Role> map = new EnumMap<>(RoleName.class);
        Map<RoleName, String> descs = Map.of(
                RoleName.ADMIN, "Full administrative access across samples, users, audit logs, and settings",
                RoleName.TECHNICIAN, "Views assigned samples, executes tests, and submits results for review",
                RoleName.REVIEWER, "Reviews submitted results, approves or rejects with reason, generates reports",
                RoleName.VIEWER, "Read-only access to permitted samples and approved laboratory reports"
        );
        for (RoleName rn : RoleName.values()) {
            Role role = roleRepository.findByName(rn)
                    .orElseGet(() -> roleRepository.save(new Role(rn, descs.get(rn))));
            map.put(rn, role);
        }
        return map;
    }

    private User ensureUser(String username, String email, String fullName, String dept, String rawPassword, Role role) {
        return userRepository.findByUsernameIgnoreCase(username).orElseGet(() -> {
            User u = new User();
            u.setUsername(username);
            u.setEmail(email);
            u.setFullName(fullName);
            u.setDepartment(dept);
            u.setPasswordHash(passwordEncoder.encode(rawPassword));
            u.setActive(true);
            u.setRoles(Set.of(role));
            return userRepository.save(u);
        });
    }

    private void seedSettings(User admin) {
        Map<String, String[]> defaults = new LinkedHashMap<>();
        defaults.put("organization_name", new String[]{"LabSure Analytical Services (Demo)", "Display name printed on laboratory PDF reports"});
        defaults.put("sample_id_prefix", new String[]{"LS", "Prefix used when auto-generating unique sample IDs"});
        defaults.put("report_ref_prefix", new String[]{"RPT", "Prefix used for generated PDF report references"});
        defaults.put("default_turnaround_days", new String[]{"5", "Target SLA turnaround time in business days"});
        defaults.put("require_rejection_reason", new String[]{"true", "Require explanation when rejecting submitted test results"});
        defaults.put("allow_self_approval", new String[]{"false", "Segregation of duties: prohibit technician self-approval"});

        for (var e : defaults.entrySet()) {
            settingRepository.findBySettingKey(e.getKey()).orElseGet(() -> {
                AppSetting s = new AppSetting();
                s.setSettingKey(e.getKey());
                s.setSettingValue(e.getValue()[0]);
                s.setDescription(e.getValue()[1]);
                s.setUpdatedBy(admin);
                return settingRepository.save(s);
            });
        }
    }

    private Map<String, Laboratory> seedLaboratories() {
        Map<String, Laboratory> map = new HashMap<>();
        List<String[]> data = List.of(
                new String[]{"LAB-WQ", "Water Quality & Environmental Lab", "Building A, Floor 2", "Environmental Analysis"},
                new String[]{"LAB-MAT", "Materials & Metallurgy Lab", "Building B, Floor 1", "Material Characterization"},
                new String[]{"LAB-FS", "Food Safety & Chemistry Lab", "Building A, Floor 3", "Chemical Assay"},
                new String[]{"LAB-MIC", "General Microbiology Lab", "Building C, Floor 1", "Microbial Screening"}
        );
        for (String[] row : data) {
            Laboratory lab = laboratoryRepository.findByLabCode(row[0]).orElseGet(() -> {
                Laboratory l = new Laboratory();
                l.setLabCode(row[0]);
                l.setName(row[1]);
                l.setLocation(row[2]);
                l.setSpecialty(row[3]);
                l.setActive(true);
                return laboratoryRepository.save(l);
            });
            map.put(row[0], lab);
        }
        return map;
    }

    private Map<String, TestCategory> seedCategoriesAndParameters() {
        Map<String, TestCategory> map = new HashMap<>();
        TestCategory wq = ensureCategory("WQ-CHEM", "Water Chemistry Panel", "Synthetic physicochemical water quality indicators");
        ensureParam(wq, "WQ_PH", "pH Level", "pH", "6.50", "8.50", "6.5 - 8.5 pH");
        ensureParam(wq, "WQ_TDS", "Total Dissolved Solids", "mg/L", "0.00", "500.00", "< 500 mg/L");
        ensureParam(wq, "WQ_TURB", "Turbidity", "NTU", "0.00", "5.00", "< 5.0 NTU");
        ensureParam(wq, "WQ_HARD", "Total Hardness (CaCO3)", "mg/L", "50.00", "300.00", "50 - 300 mg/L");

        TestCategory fs = ensureCategory("FS-NUT", "Food Composition Analysis", "Synthetic moisture, ash, and protein checks");
        ensureParam(fs, "FS_MOIST", "Moisture Content", "%", "0.00", "14.00", "<= 14.0 %");
        ensureParam(fs, "FS_ASH", "Ash Content", "%", "0.10", "5.00", "0.1 - 5.0 %");
        ensureParam(fs, "FS_PROT", "Protein Content", "%", "5.00", "30.00", "5.0 - 30.0 %");

        TestCategory mat = ensureCategory("MAT-TEN", "Tensile & Hardness Profile", "Synthetic mechanical material testing metrics");
        ensureParam(mat, "MAT_TEN", "Tensile Strength", "MPa", "250.00", "650.00", "250 - 650 MPa");
        ensureParam(mat, "MAT_ELONG", "Elongation at Break", "%", "10.00", "40.00", "10 - 40 %");
        ensureParam(mat, "MAT_HARD", "Rockwell Hardness", "HRB", "60.00", "98.00", "60 - 98 HRB");

        TestCategory soil = ensureCategory("ENV-SOIL", "Soil Composition Screen", "Synthetic soil acidity, conductivity, and organic matter");
        ensureParam(soil, "SOIL_PH", "Soil pH", "pH", "5.50", "7.80", "5.5 - 7.8 pH");
        ensureParam(soil, "SOIL_EC", "Electrical Conductivity", "dS/m", "0.10", "2.00", "0.1 - 2.0 dS/m");
        ensureParam(soil, "SOIL_OM", "Organic Matter", "%", "1.50", "8.00", "1.5 - 8.0 %");

        map.put("WQ-CHEM", wq);
        map.put("FS-NUT", fs);
        map.put("MAT-TEN", mat);
        map.put("ENV-SOIL", soil);
        return map;
    }

    private TestCategory ensureCategory(String code, String name, String desc) {
        return categoryRepository.findByCode(code).orElseGet(() -> {
            TestCategory c = new TestCategory();
            c.setCode(code);
            c.setName(name);
            c.setDescription(desc);
            c.setActive(true);
            return categoryRepository.save(c);
        });
    }

    private void ensureParam(TestCategory cat, String code, String name, String unit, String min, String max, String text) {
        parameterRepository.findByParameterCode(code).orElseGet(() -> {
            TestParameter p = new TestParameter();
            p.setCategory(cat);
            p.setParameterCode(code);
            p.setName(name);
            p.setUnit(unit);
            p.setReferenceMin(new BigDecimal(min));
            p.setReferenceMax(new BigDecimal(max));
            p.setReferenceText(text);
            p.setDataType("NUMERIC");
            p.setMandatory(true);
            return parameterRepository.save(p);
        });
    }

    private void seedLifecycleSamples(User admin, User tech1, User tech2, User reviewer,
                                      Map<String, Laboratory> labs, Map<String, TestCategory> cats) {
        int year = LocalDate.now().getYear();
        LocalDate today = LocalDate.now();

        // 1. COMPLETED sample with APPROVED results + generated report
        Sample s1 = saveSample(admin, String.format("LS-%d-0001", year), "Municipal Supply Borewell A", "Water",
                "AquaGrid Utilities", today.minusMonths(2).withDayOfMonth(10), SamplePriority.HIGH,
                SampleStatus.COMPLETED, labs.get("LAB-WQ"), "Routine quarterly synthetic water quality panel");
        SampleAssignment a1 = saveAssignment(s1, tech1, admin, cats.get("WQ-CHEM"), today.minusMonths(2).withDayOfMonth(11),
                today.minusMonths(2).withDayOfMonth(16), AssignmentStatus.COMPLETED, "Full panel requested");
        saveResults(s1, a1, tech1, cats.get("WQ-CHEM"), Map.of("WQ_PH", "7.20", "WQ_TDS", "245.0", "WQ_TURB", "1.4", "WQ_HARD", "168.0"), ResultStatus.APPROVED);
        ResultApproval ap1 = saveApproval(s1, a1, reviewer, ApprovalDecision.APPROVED, null, "All parameters within synthetic reference limits.");
        GeneratedReport rpt1 = new GeneratedReport();
        rpt1.setReportReference(String.format("RPT-%d-0001", year));
        rpt1.setSample(s1);
        rpt1.setAssignment(a1);
        rpt1.setApproval(ap1);
        rpt1.setGeneratedBy(reviewer);
        rpt1.setReportStatus(ReportStatus.APPROVED);
        rpt1.setSummary("All measured parameters comply with synthetic demonstration limits.");
        reportRepository.save(rpt1);
        auditService.record(reviewer, "REPORT_GENERATED", "REPORT", String.valueOf(rpt1.getId()), null,
                Map.of("reportReference", rpt1.getReportReference(), "sampleCode", s1.getSampleCode()));

        // 2. APPROVED sample awaiting report generation
        Sample s2 = saveSample(admin, String.format("LS-%d-0002", year), "Organic Wheat Lot #402", "Food",
                "GreenHarvest Mills", today.minusMonths(1).withDayOfMonth(5), SamplePriority.MEDIUM,
                SampleStatus.APPROVED, labs.get("LAB-FS"), "Synthetic grain batch moisture & protein verification");
        SampleAssignment a2 = saveAssignment(s2, tech2, admin, cats.get("FS-NUT"), today.minusMonths(1).withDayOfMonth(6),
                today.minusMonths(1).withDayOfMonth(11), AssignmentStatus.COMPLETED, "Check protein threshold");
        saveResults(s2, a2, tech2, cats.get("FS-NUT"), Map.of("FS_MOIST", "11.8", "FS_ASH", "1.7", "FS_PROT", "13.4"), ResultStatus.APPROVED);
        saveApproval(s2, a2, reviewer, ApprovalDecision.APPROVED, null, "Verified and approved for certificate generation.");

        // 3. SUBMITTED_FOR_REVIEW (Ready for Reviewer demo!)
        Sample s3 = saveSample(admin, String.format("LS-%d-0003", year), "Alloy Batch ST-908", "Material",
                "Vertex Fabrication", today.minusDays(12), SamplePriority.URGENT,
                SampleStatus.SUBMITTED_FOR_REVIEW, labs.get("LAB-MAT"), "Tensile stress coupon evaluation");
        SampleAssignment a3 = saveAssignment(s3, tech2, admin, cats.get("MAT-TEN"), today.minusDays(11),
                today.minusDays(5), AssignmentStatus.SUBMITTED, "Priority structural check");
        saveResults(s3, a3, tech2, cats.get("MAT-TEN"), Map.of("MAT_TEN", "520.0", "MAT_ELONG", "22.5", "MAT_HARD", "86.0"), ResultStatus.SUBMITTED_FOR_REVIEW);

        // 4. SUBMITTED_FOR_REVIEW with one HIGH flag (great for reject demo!)
        Sample s4 = saveSample(admin, String.format("LS-%d-0004", year), "Industrial Cooling Basin B", "Water",
                "Helios Energy Corp", today.minusDays(9), SamplePriority.HIGH,
                SampleStatus.SUBMITTED_FOR_REVIEW, labs.get("LAB-WQ"), "Elevated TDS monitoring check");
        SampleAssignment a4 = saveAssignment(s4, tech1, admin, cats.get("WQ-CHEM"), today.minusDays(8),
                today.minusDays(3), AssignmentStatus.SUBMITTED, "Recheck turbidity if out of range");
        saveResults(s4, a4, tech1, cats.get("WQ-CHEM"), Map.of("WQ_PH", "8.90", "WQ_TDS", "615.0", "WQ_TURB", "6.2", "WQ_HARD", "280.0"), ResultStatus.SUBMITTED_FOR_REVIEW);

        // 5. REJECTED sample (awaiting technician revision)
        Sample s5 = saveSample(admin, String.format("LS-%d-0005", year), "Topsoil Plot North-12", "Soil",
                "TerraScape Agro", today.minusDays(18), SamplePriority.MEDIUM,
                SampleStatus.REJECTED, labs.get("LAB-WQ"), "Synthetic baseline soil chemistry assessment");
        SampleAssignment a5 = saveAssignment(s5, tech1, admin, cats.get("ENV-SOIL"), today.minusDays(17),
                today.minusDays(10), AssignmentStatus.IN_PROGRESS, "Calibration check required");
        saveResults(s5, a5, tech1, cats.get("ENV-SOIL"), Map.of("SOIL_PH", "4.80", "SOIL_EC", "2.60", "SOIL_OM", "1.10"), ResultStatus.REJECTED);
        saveApproval(s5, a5, reviewer, ApprovalDecision.REJECTED,
                "Conductivity probe calibration expired prior to measurement; please recalibrate and retest.",
                "Resubmit with updated instrument log.");

        // 6. IN_PROGRESS sample
        Sample s6 = saveSample(admin, String.format("LS-%d-0006", year), "River Intake Station R4", "Water",
                "Civic Environmental Trust", today.minusDays(4), SamplePriority.HIGH,
                SampleStatus.IN_PROGRESS, labs.get("LAB-WQ"), "Monthly synthetic surface water screening");
        saveAssignment(s6, tech1, admin, cats.get("WQ-CHEM"), today.minusDays(3), today.plusDays(2),
                AssignmentStatus.IN_PROGRESS, "Standard filtration complete");

        // 7. ASSIGNED sample
        Sample s7 = saveSample(admin, String.format("LS-%d-0007", year), "Wholegrain Oat Flakes #78", "Food",
                "Nordic Foods Demo", today.minusDays(2), SamplePriority.LOW,
                SampleStatus.ASSIGNED, labs.get("LAB-FS"), "Incoming raw material QC screening");
        saveAssignment(s7, tech2, admin, cats.get("FS-NUT"), today.minusDays(1), today.plusDays(4),
                AssignmentStatus.ASSIGNED, "Awaiting bench prep");

        // 8. REGISTERED sample (Unassigned - ready for Admin assignment demo!)
        saveSample(admin, String.format("LS-%d-0008", year), "Structural Beam Coupon B19", "Material",
                "Skyline Steel Ltd", today.minusDays(1), SamplePriority.URGENT,
                SampleStatus.REGISTERED, labs.get("LAB-MAT"), "Fresh intake waiting for technician assignment");
    }

    private Sample saveSample(User actor, String code, String name, String type, String client,
                              LocalDate received, SamplePriority priority, SampleStatus status,
                              Laboratory lab, String desc) {
        Sample s = new Sample();
        s.setSampleCode(code);
        s.setSampleName(name);
        s.setSampleType(type);
        s.setClientReference(client);
        s.setReceivedDate(received);
        s.setPriority(priority);
        s.setStatus(status);
        s.setLaboratory(lab);
        s.setRegisteredBy(actor);
        s.setDescription(desc);
        s.setArchived(false);
        Sample saved = sampleRepository.save(s);
        auditService.record(actor, "SAMPLE_CREATED", "SAMPLE", String.valueOf(saved.getId()),
                null, Map.of("sampleCode", saved.getSampleCode(), "sampleName", saved.getSampleName(), "status", status.name()));
        return saved;
    }

    private SampleAssignment saveAssignment(Sample s, User tech, User assignedBy, TestCategory cat,
                                            LocalDate assignedDate, LocalDate dueDate, AssignmentStatus st, String notes) {
        SampleAssignment a = new SampleAssignment();
        a.setSample(s);
        a.setTechnician(tech);
        a.setAssignedBy(assignedBy);
        a.setCategory(cat);
        a.setAssignedDate(assignedDate);
        a.setDueDate(dueDate);
        a.setStatus(st);
        a.setNotes(notes);
        SampleAssignment saved = assignmentRepository.save(a);
        auditService.record(assignedBy, "SAMPLE_ASSIGNED", "ASSIGNMENT", String.valueOf(saved.getId()),
                null, Map.of("sampleCode", s.getSampleCode(), "technician", tech.getUsername(), "category", cat.getCode()));
        return saved;
    }

    private void saveResults(Sample s, SampleAssignment a, User tech, TestCategory cat,
                             Map<String, String> values, ResultStatus status) {
        List<TestParameter> params = parameterRepository.findByCategoryIdOrderByIdAsc(cat.getId());
        Instant now = Instant.now();
        for (TestParameter p : params) {
            String raw = values.get(p.getParameterCode());
            if (raw == null) continue;
            BigDecimal num = new BigDecimal(raw);
            ResultFlag flag = ResultFlag.NORMAL;
            if (p.getReferenceMin() != null && num.compareTo(p.getReferenceMin()) < 0) flag = ResultFlag.LOW;
            else if (p.getReferenceMax() != null && num.compareTo(p.getReferenceMax()) > 0) flag = ResultFlag.HIGH;

            TestResult r = new TestResult();
            r.setSample(s);
            r.setAssignment(a);
            r.setCategory(cat);
            r.setParameter(p);
            r.setEnteredBy(tech);
            r.setMeasuredValue(raw);
            r.setNumericValue(num);
            r.setUnit(p.getUnit());
            r.setFlag(flag);
            r.setStatus(status);
            r.setSubmittedAt(status == ResultStatus.DRAFT ? null : now);
            resultRepository.save(r);
        }
        if (status != ResultStatus.DRAFT) {
            auditService.record(tech, "RESULTS_SUBMITTED", "ASSIGNMENT", String.valueOf(a.getId()),
                    null, Map.of("sampleCode", s.getSampleCode(), "status", status.name()));
        }
    }

    private ResultApproval saveApproval(Sample s, SampleAssignment a, User reviewer,
                                        ApprovalDecision decision, String reason, String comments) {
        ResultApproval ap = new ResultApproval();
        ap.setSample(s);
        ap.setAssignment(a);
        ap.setReviewer(reviewer);
        ap.setDecision(decision);
        ap.setRejectionReason(reason);
        ap.setComments(comments);
        ResultApproval saved = approvalRepository.save(ap);
        auditService.record(reviewer,
                decision == ApprovalDecision.APPROVED ? "RESULT_APPROVED" : "RESULT_REJECTED",
                "APPROVAL", String.valueOf(saved.getId()),
                Map.of("sampleStatus", "SUBMITTED_FOR_REVIEW"),
                Map.of("sampleCode", s.getSampleCode(), "decision", decision.name()));
        return saved;
    }
}
