import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.Comparator;

/** Read-only overview assembled from the current hospital records. */
public final class DashboardPanel extends JPanel {
    private final HospitalService service;
    private final JLabel patientCount, doctorCount, appointmentCount, unpaid, paid;
    private final DefaultTableModel model;
    private final JLabel appointmentCaption;

    public DashboardPanel(HospitalService service, Runnable showAppointments) {
        super(new BorderLayout(0, 16));
        this.service = service;
        setOpaque(false);

        JPanel top = Ui.transparent(new GridLayout(1, 4, 12, 0));
        patientCount = metric(top, "Patients", Ui.TEAL_DARK);
        doctorCount = metric(top, "Doctors", Ui.TEAL_DARK);
        appointmentCount = metric(top, "Today's appointments", Ui.TEAL_DARK);
        unpaid = metric(top, "Outstanding bills", Ui.DANGER);
        add(top, BorderLayout.NORTH);

        JPanel center = Ui.card(new BorderLayout(0, 14));
        JPanel head = Ui.transparent(new BorderLayout(10, 0));
        JPanel titles = Ui.transparent(new GridLayout(2, 1, 0, 4));
        titles.add(Ui.label("Upcoming appointments", 18, Font.BOLD, Ui.INK));
        appointmentCaption = Ui.caption("");
        titles.add(appointmentCaption);
        head.add(titles, BorderLayout.CENTER);
        JButton all = Ui.button("View appointments", Ui.TEAL, Ui.WHITE);
        all.addActionListener(e -> showAppointments.run());
        head.add(all, BorderLayout.EAST);
        center.add(head, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"ID", "Patient", "Doctor", "Date", "Time", "Status"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable table = new JTable(model);
        Ui.styleTable(table);
        int[] widths = {80, 145, 155, 110, 80, 110};
        for (int i = 0; i < widths.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        center.add(Ui.scroll(table), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        JPanel bottom = Ui.card(new BorderLayout(12, 0));
        JPanel labels = Ui.transparent(new GridLayout(2, 1, 0, 5));
        labels.add(Ui.label("Payments received", 16, Font.BOLD, Ui.INK));
        labels.add(Ui.caption("Total of all bills marked as paid"));
        bottom.add(labels, BorderLayout.WEST);
        paid = Ui.label("", 25, Font.BOLD, Ui.TEAL_DARK);
        bottom.add(paid, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);
        refresh();
    }

    private JLabel metric(JPanel parent, String name, Color valueColor) {
        JPanel card = Ui.card(new BorderLayout(0, 10));
        card.setPreferredSize(new Dimension(170, 112));
        card.add(Ui.caption(name), BorderLayout.NORTH);
        JLabel number = Ui.label("", 25, Font.BOLD, valueColor);
        card.add(number, BorderLayout.CENTER);
        parent.add(card);
        return number;
    }

    public void refresh() {
        patientCount.setText(String.valueOf(service.getPatients().size()));
        doctorCount.setText(String.valueOf(service.getDoctors().size()));
        long today = service.getAppointments().stream()
            .filter(a -> a.getDate().equals(LocalDate.now()) && a.getStatus() != Appointment.Status.CANCELLED).count();
        appointmentCount.setText(String.valueOf(today));
        unpaid.setText(Ui.money(service.totalOutstanding()));
        paid.setText(Ui.money(service.totalPaid()));
        model.setRowCount(0);
        service.getAppointments().stream()
            .filter(a -> a.getStatus() == Appointment.Status.SCHEDULED && !a.getDate().isBefore(LocalDate.now()))
            .sorted(Comparator.comparing(Appointment::getDate).thenComparing(Appointment::getTime))
            .forEach(a -> model.addRow(new Object[]{a.getId(), service.patientName(a.getPatientId()),
                service.doctorName(a.getDoctorId()), a.getDate(), a.getTimeText(), a.getStatus()}));
        appointmentCaption.setText(model.getRowCount() == 0 ? "No upcoming appointments." :
            model.getRowCount() + " scheduled appointment(s) from today onward");
    }
}
