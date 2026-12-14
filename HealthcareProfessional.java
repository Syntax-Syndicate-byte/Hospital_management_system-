import java.util.List;
import java.util.ArrayList;

public abstract class HealthcareProfessional extends Person{
    private final List<Patient> assignedPatients = new ArrayList<>();
    protected HealthcareProfessional(String id, String name) { 
        super(id, name);
    }

    public void addPatient(Patient p) { 
        assignedPatients.add(p); 
    }

    public List<Patient> getAssignedPatients() { 
        return assignedPatients; 
    }

public String getPatientSummary() {
    if (assignedPatients.isEmpty()) return "None assigned";
    StringBuilder sb = new StringBuilder();
    for (Patient p : assignedPatients) {
        if (sb.length() > 0) sb.append(", ");
        sb.append(p.getName()).append(" (").append(p.getId()).append(")");
    }
    return sb.toString();
}

    public abstract String getRole();
    public abstract String displayInfo();
}
