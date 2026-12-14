import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

class AdmissionRecord {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");

    private final LocalDateTime admittedAt;
    private final String ailment;

    public AdmissionRecord(LocalDateTime admittedAt, String ailment) {
        if (admittedAt == null) {
            throw new IllegalArgumentException("ADMISSION DATE IS REQUIRED!!");
        }
        if (admittedAt.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("ADMISSION DATE CANNOT BE IN THE FUTURE!!");
        }
        if (ailment == null || ailment.isBlank()) {
            throw new IllegalArgumentException("AILMENT IS REQUIRED!!");
        }
        this.admittedAt = admittedAt;
        this.ailment = ailment.trim();
    }

    public LocalDateTime getAdmittedAt() { return admittedAt; }
    public String getAilment() { return ailment; }

    @Override public String toString() {
        return "ADMITTED: " + admittedAt.format(FORMAT) + ", AILMENT: " + ailment;
    }
}

class Doctor extends HealthcareProfessional {
    private final String specialty;

    public Doctor(String id, String name, String specialty) {
        super(id, name);
        this.specialty = specialty;
    }
    public String getSpecialty() { 
        return specialty; 
    }
    @Override public String getRole() { 
        return "Doctor"; 
    }
    @Override public String displayInfo(){
        return getRole() + " : Dr. " + getName() + " ( " + getId() + " ) , SPECIALTY : " + getSpecialty() + " , ASSIGNED PATIENTS : " + getAssignedPatients().size();
    }
}

class Nurse extends HealthcareProfessional {
    private final String ward;

    public Nurse(String id, String name, String ward) {
        super(id, name);
        this.ward = ward;
    }

    public String getWard() { return ward; }

    @Override public String getRole() { return "Nurse"; }

    @Override public String displayInfo() {
        return getRole() + ": " + getName() + " (" + getId() + "), ward: "
             + ward + ", patients: " + getAssignedPatients().size();
    }
}



class Inpatient extends Patient {
    private final int daysAdmitted;
    private final boolean transferredFromEmergency;

    public Inpatient(String id, String name, int daysAdmitted, float treatmentCost, LocalDateTime admittedAt, String ailment) {
        this(id, name, daysAdmitted, treatmentCost, admittedAt, ailment, false);
    }
    private Inpatient(String id, String name, int daysAdmitted, float treatmentCost, LocalDateTime admittedAt, String ailment, boolean transferred) {
        super(id, name, treatmentCost ,admittedAt,ailment);
        this.daysAdmitted = daysAdmitted;
        this.transferredFromEmergency = transferred;
    }
    public static Inpatient transferFromEmergency(String id, String name, int hoursStayed , float treatmentCost , LocalDateTime admittedAt, String ailment){
        int days = (int) Math.ceil(hoursStayed / 24.0);
        return new Inpatient(id, name , days, treatmentCost, admittedAt , ailment ,true);
    }
    private float dailyRateCharge() {
        float rate = DAILY_RATE;
        if (transferredFromEmergency) {
            rate *= (1 - TRANSFER_DISCOUNT);
        }
        return daysAdmitted * rate;
    }

    @Override public float calculateBill() {
        return (dailyRateCharge() + getTreatmentCost()) * (1 - applyDiscount());
    }
    @Override public String getCategory() { return "Inpatient"; }
    @Override public String displayInfo() {
        String note = transferredFromEmergency ? "(TRANSFERRED FROM EMERGENCY)" : "";
        return getCategory() + ": " + getName() + ", " + daysAdmitted + " DAYS, LEVEL : " + getLevel() + ", BILL: " + calculateBill() + note;
    }
} 
class Outpatient extends Patient{
    public Outpatient(String id, String name, float treatmentCost, LocalDateTime admittedAt, String ailment) {
        super(id, name, treatmentCost, admittedAt, ailment);
    }

    @Override public float calculateBill() {
        return (CONSULTATION_FEE + getTreatmentCost()) * (1 - applyDiscount());
    }

    @Override public String getCategory() { return "Outpatient"; }

    @Override public String displayInfo() {
        return getCategory() + ": " + getName() + ", LEVEL : " + getLevel() + ", BILL:  " + calculateBill();
    }
}
class EmergencyPatient extends Patient{
    private final int hoursAdmitted;
    private float e_surcharge;

    public EmergencyPatient(String id, String name, int hoursAdmitted, float treatmentCost, LocalDateTime admittedAt, String ailment) {
        super(id, name, treatmentCost, admittedAt, ailment);
        if(hoursAdmitted < 0 || hoursAdmitted >24){
            if(hoursAdmitted < 0) throw new IllegalArgumentException("ADMISSION HOURS CANNOT BE NEGATIVE!!");
            if(hoursAdmitted > 24) throw new IllegalArgumentException("ADMISSION HOURS EXCEEDS 24 HOURS!! SWITCH PATIENT TO INPATIENT!!");
        }
        this.hoursAdmitted = hoursAdmitted;
    }
    public float getE_surcharge(){
        e_surcharge = 500;
        return e_surcharge * hoursAdmitted;
    }

    @Override public float calculateBill() {
        return (EMERGENCY_FEE + getTreatmentCost() + getE_surcharge()) * (1 - applyDiscount());
    }
    @Override public String getCategory() { return "Emergency Patient"; }
    @Override public String displayInfo() {
        return getCategory() + ": " + getName() + ", " + hoursAdmitted + " HOURS, LEVEL : " + getLevel() + ", BILL:" + calculateBill();
    }
}

class HospitalService {
    private final Map<String, Patient> patients = new LinkedHashMap<>();
    private final Map<String, HealthcareProfessional> professionals = new LinkedHashMap<>();

    private int patientCounter = 0;
    private int doctorCounter = 0;
    private int nurseCounter = 0;

    private String nextPatientId() { return String.format("P%03d", ++patientCounter); }
    private String nextDoctorId()  { return String.format("D%03d", ++doctorCounter); }
    private String nextNurseId()   { return String.format("N%03d", ++nurseCounter); }

    public void displayAssignments() {
        System.out.println("===== STAFF ASSIGNED TO EACH PATIENT =====");
        for (Patient p : patients.values()) {
            System.out.println(p.getId() + " " + p.getName() + " (" + p.getCategory() + ") -> "
                    + p.getStaffSummary());
        }
    }

    public void displayStaffWorkload() {
        System.out.println("===== PATIENTS ASSIGNED TO EACH STAFF MEMBER =====");
        for (HealthcareProfessional h : professionals.values()) {
            System.out.println(h.getRole() + " " + h.getName() + " (" + h.getId() + ") -> "
                    + h.getPatientSummary());
        }
    }
    public Outpatient registerOutpatient(String name, float treatmentCost, LocalDateTime admittedAt, String ailment) {
        Outpatient p = new Outpatient(nextPatientId(), name, treatmentCost, admittedAt ,ailment);
        addPatient(p);
        return p;
    }

    public Inpatient registerInpatient(String name, int daysAdmitted, float treatmentCost, LocalDateTime admittedAt, String ailment) {
        Inpatient p = new Inpatient(nextPatientId(), name, daysAdmitted, treatmentCost, admittedAt, ailment);
        addPatient(p);
        return p;
    }
    public Patient registerEmergencyPatient(String name, int hoursAdmitted, float treatmentCost,
                                        LocalDateTime admittedAt, String ailment) {
        Patient p;
        if (hoursAdmitted > 24) {
            p = Inpatient.transferFromEmergency(nextPatientId(), name, hoursAdmitted,
                                            treatmentCost, admittedAt, ailment);
        } else {
            p = new EmergencyPatient(nextPatientId(), name, hoursAdmitted,
                                 treatmentCost, admittedAt, ailment);
        }
        addPatient(p);
        return p;
}

    private void addPatient(Patient p) {
        if (patients.containsKey(p.getId())) {
            throw new IllegalStateException("Duplicate patient ID: " + p.getId());
        }
        patients.put(p.getId(), p);
    }

        public Doctor registerDoctor(String name, String specialty) {
        Doctor d = new Doctor(nextDoctorId(), name, specialty);
        professionals.put(d.getId(), d);
        return d;
    }

    public Nurse registerNurse(String name, String ward) {
        Nurse n = new Nurse(nextNurseId(), name, ward);
        professionals.put(n.getId(), n);
        return n;
    }

    public Patient findPatient(String id) {
        Patient p = patients.get(id);
        if (p == null) throw new IllegalArgumentException("No patient with ID " + id);
        return p;
    }

    public HealthcareProfessional findProfessional(String id) {
        HealthcareProfessional h = professionals.get(id);
        if (h == null) throw new IllegalArgumentException("No professional with ID " + id);
        return h;
    }

    public List<Patient> getPatients() {
        return Collections.unmodifiableList(new ArrayList<>(patients.values()));
    }

    public List<HealthcareProfessional> getProfessionals() {
        return Collections.unmodifiableList(new ArrayList<>(professionals.values()));
    }

    public void assignProfessional(String patientId, String professionalId) {
        findPatient(patientId).assign(findProfessional(professionalId));
    }

    public void displayAdmissions(){
        System.out.println("===== PATIENT ADMISSION INFORMATION =====");
        for (Patient p : patients.values()) {
            System.out.println(p.displayAdmissionInfo());
        }
    }
    public void displayAdmission(String patientId){
        System.out.println(findPatient(patientId).displayAdmissionInfo());
    }

    public void displayAllPatients() {
        for (Patient p : patients.values()) {
            System.out.println(p.displayInfo());   
        }
    }

    public String generateSummary() {
        Map<String, Integer> patientCounts = new LinkedHashMap<>();
        Map<String, Float> revenueByCategory = new LinkedHashMap<>();
        Map<String, Integer> levelCounts = new LinkedHashMap<>();
        Map<String, Integer> staffCounts = new LinkedHashMap<>();
        float totalRevenue = 0;

        for (Patient p : patients.values()) {
            float bill = p.calculateBill();          
            patientCounts.merge(p.getCategory(), 1, Integer::sum);
            revenueByCategory.merge(p.getCategory(), bill, Float::sum);
            levelCounts.merge(p.getLevel(), 1, Integer::sum);
            totalRevenue += bill;
        }
        for (HealthcareProfessional h : professionals.values()) {
            staffCounts.merge(h.getRole(), 1, Integer::sum);
        }

        StringBuilder sb = new StringBuilder();
        sb.append("===== HOSPITAL SERVICES SUMMARY =====\n");
        sb.append("Total patients: ").append(patients.size()).append("\n");
        for (Map.Entry<String, Integer> e : patientCounts.entrySet()) {
            sb.append(String.format("  %-18s %d patient(s), billed %.2f%n",
                    e.getKey(), e.getValue(), revenueByCategory.get(e.getKey())));
        }
        sb.append("Patient levels: ").append(levelCounts).append("\n");
        sb.append("Staff: ").append(staffCounts).append("\n");
        sb.append(String.format("Total billed: %.2f%n", totalRevenue));
        return sb.toString();
    }
}

public class HospitalApplication{
    public static void main(String[] args) {
        HospitalService hospital = new HospitalService();

        Doctor d1 = hospital.registerDoctor("Billy Mutua" , "Cardiology");
        Doctor d2 = hospital.registerDoctor("Mercy Temple" , "Surgery");
        Nurse n1 = hospital.registerNurse("Christine Nyambura","Ward 2");
        Nurse n2 = hospital.registerNurse("Kevin Ongera", "Ward 1");


        Outpatient op1=hospital.registerOutpatient("Vincent Muthoni", 1000, LocalDateTime.of(2026,12, 10 , 10 ,40) , "Flu");
        Outpatient op2=hospital.registerOutpatient("Fatuma Ali", 7000, LocalDateTime.of(2026,12, 10 , 9 ,10) , "Fever");
        Inpatient ip1=hospital.registerInpatient("John Lincoln", 10 , 5000, LocalDateTime.of(2026,12, 10 , 14 ,55) , "Pneumonia");
        Inpatient ip2=hospital.registerInpatient("Robin Murithi", 18 , 10000, LocalDateTime.of(2026,12, 10 , 23 ,59) , "Fracture");
        Patient ep1=hospital.registerEmergencyPatient("Bettie Atieno", 3, 4000, LocalDateTime.of(2026,12, 10 , 00 ,00) , "Heart Attack");
        Patient ep2=hospital.registerEmergencyPatient("Sharon Wekesa", 10, 25000, LocalDateTime.of(2026,12, 10 , 3 ,50) , "Third Degree Burns");
        Patient ep3 = hospital.registerEmergencyPatient("Rosalia Wanini", 40 , 10000 , LocalDateTime.of(2026 ,12, 10 , 5 ,30) , "Severe Head Trauma");

        hospital.assignProfessional(op1.getId(), d1.getId());
        hospital.assignProfessional(op2.getId(), d1.getId());
        hospital.assignProfessional(ip1.getId(), n1.getId());
        hospital.assignProfessional(ip2.getId(), n1.getId());
        hospital.assignProfessional(ep1.getId(), d2.getId());
        hospital.assignProfessional(ep2.getId(), n2.getId());
        hospital.assignProfessional(ep2.getId(), d2.getId());
        hospital.assignProfessional(ep3.getId(), d2.getId());
        hospital.assignProfessional(ep3.getId(), n1.getId());
        hospital.assignProfessional(ep3.getId(), n2.getId());

        hospital.displayAllPatients();
        hospital.displayAssignments();
        hospital.displayStaffWorkload();
        hospital.displayAdmissions();
        hospital.displayAdmission("P003");
        System.out.println(hospital.generateSummary());
    }
}
