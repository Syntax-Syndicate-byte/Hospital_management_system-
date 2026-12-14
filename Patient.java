import java.util.List;
import java.util.ArrayList;
import java.time.LocalDateTime;

public abstract class Patient extends Person implements Billable {
    protected static final  float CONSULTATION_FEE=2500;
    protected static final  float DAILY_RATE=5500;
    protected static final  float EMERGENCY_FEE=7000;
    protected static final float TRANSFER_DISCOUNT= 0.35f;

    private final float treatmentCost;
    private final String level;
    private final List<HealthcareProfessional> assignedStaff = new ArrayList<>();
    private final AdmissionRecord admission;

    protected Patient(String id, String name, float treatmentCost, LocalDateTime admittedAt , String ailment) { 
        super(id, name);
        this.treatmentCost = treatmentCost;
        this.admission = new AdmissionRecord(admittedAt, ailment);
        if(treatmentCost<2000){
            level="Low"; 
        }else if(treatmentCost >=2000 && treatmentCost <= 5000){
            level="Mid";
        }else{
            level="High";
        }
    }

    public AdmissionRecord getAdmission(){
        return admission;
    }

    public String displayAdmissionInfo(){
        return getId() + " | " + getName() + " | " + getCategory() + " | " + admission;
    }

    public void assign(HealthcareProfessional p) {
        if(!assignedStaff.contains(p)){ 
            assignedStaff.add(p);
            p.addPatient(this);
        } 
    }
    public List<HealthcareProfessional> getAssignedStaff() { 
        return assignedStaff; 
    }
    public float getTreatmentCost() { 
        return treatmentCost; 
    }
    public String getLevel() { 
        return level; 
    }
    public float applyDiscount() {
        float discount=0;
        if(level.equals("Low")){
            discount=0;
        }else if(level.equals("Mid")){
            discount=0.1f;
        }else{
            discount=0.2f;
        }
        return discount;
    }

    public String getStaffSummary() {
        if (assignedStaff.isEmpty()) return "None assigned";
        StringBuilder sb = new StringBuilder();
        for (HealthcareProfessional h : assignedStaff) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(h.getRole()).append(" ").append(h.getName())
                .append(" (").append(h.getId()).append(")");
        }
    return sb.toString();
    }

    public abstract String getCategory();
    public abstract String displayInfo();
}
