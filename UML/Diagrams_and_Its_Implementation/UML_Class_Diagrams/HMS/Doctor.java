/** A doctor who sees patients and prescribes treatments. */
public class Doctor extends Person {
    private final String doctorID;
    private final String department;

    /**
     * Creates a doctor.
     *
     * @param personID       unique person identifier
     * @param name           full name
     * @param age            age in years
     * @param gender         gender
     * @param address        home address
     * @param contactDetails phone number or email
     * @param doctorID       unique doctor identifier
     * @param department     hospital department
     */
    public Doctor(String personID, String name, int age, String gender,
                  String address, String contactDetails, String doctorID, String department) {
        super(personID, name, age, gender, address, contactDetails);
        this.doctorID = doctorID;
        this.department = department;
    }

    /**
     * Returns a short description of the doctor.
     *
     * @return name, doctor ID and department
     */
    public String getSummary() {
        return getName() + " (" + doctorID + ", " + department + ")";
    }

    /**
     * Prints the details of a patient.
     *
     * @param patient patient to view
     */
    public void seePatientDetails(Patient patient) {
        System.out.println("Patient ID: " + patient.getPatientID());
        patient.viewPersonalDetails();
    }

    /**
     * Prescribes a treatment during one of this doctor's appointments.
     *
     * @param appointment the appointment
     * @param treatment   the treatment or medication
     * @throws IllegalArgumentException if the appointment belongs to another doctor
     * @throws IllegalStateException    if the appointment is cancelled
     */
    public void prescribeTreatment(Appointment appointment, Treatment treatment) {
        if (appointment.getDoctor() != this) {
            throw new IllegalArgumentException("Appointment belongs to another doctor");
        }
        appointment.addTreatment(treatment);
    }
}
