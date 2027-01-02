/** A treatment or medication prescribed during an appointment. */
public class Treatment {
    private final String treatmentID;
    private final String type;
    private String description;

    /**
     * Creates a treatment.
     *
     * @param treatmentID unique treatment identifier
     * @param type        kind of treatment, such as "Medication"
     * @param description instructions for the patient
     */
    public Treatment(String treatmentID, String type, String description) {
        this.treatmentID = treatmentID;
        this.type = type;
        this.description = description;
    }

    /**
     * Replaces the description.
     *
     * @param description new description
     */
    public void updateDescription(String description) {
        this.description = description;
    }

    /** Prints the treatment details. */
    public void viewTreatmentDetails() {
        System.out.println("Treatment " + treatmentID + " [" + type + "]: " + description);
    }
}
