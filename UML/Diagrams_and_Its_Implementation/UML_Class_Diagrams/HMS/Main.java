import java.time.LocalDate;
import java.time.LocalTime;

/** Demonstrates the hospital management system. */
public class Main {
    /** Creates the demo class. */
    public Main() {}

    /**
     * Runs the demonstration.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        Patient patient = new Patient("P001", "Sita Sharma", 30, "Female",
                "Pokhara", "sita@example.com", "PT101");
        Doctor doctor = new Doctor("P002", "Dr. Hari Thapa", 45, "Male",
                "Pokhara", "hari@example.com", "D201", "General Medicine");

        Appointment appointment = patient.bookAppointment("A001", doctor,
                LocalDate.of(2027, 1, 5), LocalTime.of(10, 30));
        doctor.seePatientDetails(patient);

        Treatment treatment = new Treatment("T001", "Therapy", "Breathing exercises");
        doctor.prescribeTreatment(appointment, treatment);
        treatment.updateDescription("Breathing exercises, twice a week");
        appointment.rescheduleAppointment(LocalDate.of(2027, 1, 6), LocalTime.of(11, 0));
        appointment.viewAppointmentDetails();

        appointment.cancelAppointment();
        appointment.viewAppointmentDetails();
    }
}
