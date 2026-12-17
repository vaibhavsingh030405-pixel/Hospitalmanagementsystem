import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** Main desktop window and navigation controller. */
public final class MainFrame extends JFrame {
    private final CardLayout cards = new CardLayout();
    private final JPanel screens = new JPanel(cards);
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private final Map<String, String> descriptions = new LinkedHashMap<>();
    private final JPanel menu = new JPanel();
    private final JLabel pageTitle = Ui.title("Dashboard");
    private final JLabel pageDescription = Ui.caption("");
    private final DashboardPanel dashboard;
    private final PatientsPanel patients;
    private final DoctorsPanel doctors;
    private final AppointmentsPanel appointments;
    private final BillingPanel billing;

    public MainFrame(HospitalService service) {
        super("Hospital Management System");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(1200, 760);
        setMinimumSize(new Dimension(1020, 640));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Ui.BG);
        setContentPane(root);
        root.add(makeSidebar(), BorderLayout.WEST);

        JPanel workspace = new JPanel(new BorderLayout(0, 20));
        workspace.setBackground(Ui.BG);
        workspace.setBorder(new EmptyBorder(25, 26, 22, 26));
        JPanel header = Ui.transparent(new BorderLayout(10, 0));
        JPanel headings = Ui.transparent(new GridLayout(2, 1, 0, 5));
        headings.add(pageTitle);
        headings.add(pageDescription);
        header.add(headings, BorderLayout.CENTER);
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("EEE, dd MMM yyyy", Locale.ENGLISH));
        header.add(Ui.caption(date), BorderLayout.EAST);
        workspace.add(header, BorderLayout.NORTH);
        screens.setOpaque(false);
        workspace.add(screens, BorderLayout.CENTER);
        root.add(workspace, BorderLayout.CENTER);

        dashboard = new DashboardPanel(service, () -> showPage("Appointments"));
        patients = new PatientsPanel(service, this::refreshAll);
        doctors = new DoctorsPanel(service, this::refreshAll);
        appointments = new AppointmentsPanel(service, this::refreshAll);
        billing = new BillingPanel(service, this::refreshAll);

        register("Dashboard", "Hospital activity at a glance", dashboard);
        register("Patients", "Register and manage patient records", patients);
        register("Doctors", "Manage your medical team and consultation fees", doctors);
        register("Appointments", "Schedule visits and update appointment status", appointments);
        register("Billing", "Create bills, track payment status and view invoices", billing);
        showPage("Dashboard");
    }

    private JPanel makeSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout(0, 28));
        sidebar.setBackground(Ui.NAVY);
        sidebar.setPreferredSize(new Dimension(210, 0));
        sidebar.setBorder(new EmptyBorder(28, 15, 20, 15));

        JPanel brand = Ui.transparent(new BorderLayout(10, 0));
        JLabel mark = Ui.label("+", 27, Font.BOLD, Color.WHITE);
        mark.setHorizontalAlignment(SwingConstants.CENTER);
        mark.setOpaque(true);
        mark.setBackground(Ui.TEAL);
        mark.setPreferredSize(new Dimension(42, 44));
        brand.add(mark, BorderLayout.WEST);
        JPanel wordmark = Ui.transparent(new GridLayout(2, 1, 0, 1));
        wordmark.add(Ui.label("CareDesk", 21, Font.BOLD, Color.WHITE));
        wordmark.add(Ui.label("Hospital management", 11, Font.PLAIN, new Color(183, 205, 217)));
        brand.add(wordmark, BorderLayout.CENTER);
        sidebar.add(brand, BorderLayout.NORTH);

        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setOpaque(false);
        sidebar.add(menu, BorderLayout.CENTER);
        return sidebar;
    }

    private void register(String name, String description, JPanel panel) {
        screens.add(panel, name);
        descriptions.put(name, description);
        JButton button = Ui.button(name, Ui.NAVY, new Color(211, 227, 235));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.addActionListener(e -> showPage(name));
        navButtons.put(name, button);
        menu.add(button);
        menu.add(Box.createVerticalStrut(5));
    }

    private void showPage(String name) {
        cards.show(screens, name);
        pageTitle.setText(name);
        pageDescription.setText(descriptions.get(name));
        navButtons.forEach((key, button) -> {
            button.setBackground(key.equals(name) ? Ui.TEAL : Ui.NAVY);
            button.setForeground(key.equals(name) ? Color.WHITE : new Color(211, 227, 235));
        });
        refreshAll();
    }

    private void refreshAll() {
        dashboard.refresh(); patients.refresh(); doctors.refresh(); appointments.refresh(); billing.refresh();
    }
}
