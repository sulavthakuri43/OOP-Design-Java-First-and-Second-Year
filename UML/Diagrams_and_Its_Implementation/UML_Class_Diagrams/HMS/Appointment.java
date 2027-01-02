import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/** An appointment between one patient and one doctor. */
public class Appointment {
    private final String appointmentID;
    private final Patient patient;
    private final Doctor doctor;
    private final List<Treatment> treatments = new ArrayList<>();
    private LocalDate appointmentDate;
    private LocalTime appointmentTime;
    private boolean cancelled;

    /**
     * Creates an appointment.
     *
     * @param appointmentID unique appointment identifier
     * @param patient       patient attending
     * @param doctor        doctor attending
     * @param date          appointment date
     * @param time          appointment time
     */
    public Appointment(String appointmentID, Patient patient, Doctor doctor,
                       LocalDate date, LocalTime time) {
        this.appointmentID = appointmentID;
        this.patient = patient;
        this.doctor = doctor;
        this.appointmentDate = date;
        this.appointmentTime = time;
    }

    /**
     * Returns the doctor for this appointment.
     *
     * @return the doctor
     */
    public Doctor getDoctor() {
        return doctor;
    }

    /**
     * Moves the appointment to a new date and time.
     *
     * @param date new date
     * @param time new time
     * @throws IllegalStateException if the appointment is cancelled
     */
    public void rescheduleAppointment(LocalDate date, LocalTime time) {
        requireActive();
        appointmentDate = date;
        appointmentTime = time;
    }

    /** Cancels the appointment. */
    public void cancelAppointment() {
        cancelled = true;
    }

    /** Prints the appointment, patient, doctor and any treatments. */
    public void viewAppointmentDetails() {
        System.out.println("Appointment " + appointmentID + " on " + appointmentDate
                + " at " + appointmentTime + (cancelled ? " [CANCELLED]" : ""));
        System.out.println("Patient: " + patient.getName() + " (" + patient.getPatientID() + ")");
        System.out.println("Doctor: " + doctor.getSummary());
        treatments.forEach(Treatment::viewTreatmentDetails);
    }

    /**
     * Records a treatment. Called by {@link Doctor#prescribeTreatment}.
     *
     * @param treatment treatment to add
     * @throws IllegalStateException if the appointment is cancelled
     */
    void addTreatment(Treatment treatment) {
        requireActive();
        treatments.add(treatment);
    }

    private void requireActive() {
        if (cancelled) {
            throw new IllegalStateException("Appointment is cancelled");
        }
    }
}
