import java.time.LocalDate;
import java.time.LocalTime;

/** A patient who can book appointments with doctors. */
public class Patient extends Person {
    private final String patientID;

    /**
     * Creates a patient.
     *
     * @param personID       unique person identifier
     * @param name           full name
     * @param age            age in years
     * @param gender         gender
     * @param address        home address
     * @param contactDetails phone number or email
     * @param patientID      unique patient identifier
     */
    public Patient(String personID, String name, int age, String gender,
                   String address, String contactDetails, String patientID) {
        super(personID, name, age, gender, address, contactDetails);
        this.patientID = patientID;
    }

    /**
     * Returns the patient identifier.
     *
     * @return patient ID
     */
    public String getPatientID() {
        return patientID;
    }

    /**
     * Books an appointment with a doctor.
     *
     * @param appointmentID unique appointment identifier
     * @param doctor        doctor to see
     * @param date          appointment date
     * @param time          appointment time
     * @return the new appointment
     */
    public Appointment bookAppointment(String appointmentID, Doctor doctor,
                                       LocalDate date, LocalTime time) {
        return new Appointment(appointmentID, this, doctor, date, time);
    }
}
