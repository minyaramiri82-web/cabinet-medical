import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class Main extends JFrame {
    private final Color BLUE = new Color(31, 78, 121);
    private final Color BG = new Color(248, 250, 253);

    private final ArrayList<Patient> patients = new ArrayList<>();
    private final ArrayList<Medecin> medecins = new ArrayList<>();
    private final ArrayList<RendezVous> rendezVous = new ArrayList<>();

    private final JPanel content = new JPanel(new BorderLayout());
    private JLabel stats;

    public Main() {
        setTitle("Cabinet Médical - Gestion");
        setSize(1050, 680);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);

        root.add(header(), BorderLayout.NORTH);
        root.add(menu(), BorderLayout.WEST);

        content.setBackground(BG);
        root.add(content, BorderLayout.CENTER);

        setContentPane(root);
        showAccueil();
    }

    private JPanel header() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BLUE);
        p.setBorder(BorderFactory.createEmptyBorder(18, 25, 18, 25));

        JLabel title = new JLabel("🏥 CABINET MÉDICAL");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 28));

        JLabel sub = new JLabel("Application de gestion");
        sub.setForeground(new Color(220, 235, 250));
        sub.setFont(new Font("SansSerif", Font.PLAIN, 14));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(title);
        text.add(sub);

        p.add(text, BorderLayout.WEST);
        return p;
    }

    private JPanel menu() {
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        p.setPreferredSize(new Dimension(220, 0));
        p.setBorder(BorderFactory.createEmptyBorder(25, 15, 25, 15));
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        p.add(button("🏠  Accueil", e -> showAccueil()));
        p.add(Box.createVerticalStrut(12));
        p.add(button("👤  Patients", e -> showPatients()));
        p.add(Box.createVerticalStrut(12));
        p.add(button("👨‍⚕  Médecins", e -> showMedecins()));
        p.add(Box.createVerticalStrut(12));
        p.add(button("📅  Rendez-vous", e -> showRendezVous()));
        p.add(Box.createVerticalGlue());
        p.add(button("❌  Quitter", e -> System.exit(0)));

        return p;
    }

    private JButton button(String text, java.awt.event.ActionListener action) {
        JButton b = new JButton(text);
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        b.setMaximumSize(new Dimension(190, 48));
        b.setPreferredSize(new Dimension(190, 48));
        b.setFont(new Font("SansSerif", Font.BOLD, 15));
        b.setForeground(Color.WHITE);
        b.setBackground(BLUE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.addActionListener(action);
        return b;
    }

    private void clear(String title) {
        content.removeAll();

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.setBorder(BorderFactory.createEmptyBorder(20, 25, 10, 25));

        JLabel t = new JLabel(title);
        t.setFont(new Font("SansSerif", Font.BOLD, 24));
        t.setForeground(BLUE);
        top.add(t, BorderLayout.WEST);

        content.add(top, BorderLayout.NORTH);
    }

    private void showAccueil() {
        clear("Bienvenue au Cabinet Médical");

        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);

        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 220, 230)),
                BorderFactory.createEmptyBorder(30, 35, 30, 35)
        ));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel welcome = new JLabel("Gestion simple et organisée");
        welcome.setAlignmentX(Component.CENTER_ALIGNMENT);
        welcome.setFont(new Font("SansSerif", Font.BOLD, 24));
        welcome.setForeground(BLUE);

        JLabel info = new JLabel("<html><center>Gérez les patients, les médecins et les rendez-vous<br>" +
                "depuis une seule application Java.</center></html>");
        info.setAlignmentX(Component.CENTER_ALIGNMENT);
        info.setFont(new Font("SansSerif", Font.PLAIN, 16));
        info.setBorder(BorderFactory.createEmptyBorder(15, 0, 20, 0));

        stats = new JLabel();
        stats.setAlignmentX(Component.CENTER_ALIGNMENT);
        stats.setFont(new Font("SansSerif", Font.BOLD, 16));

        card.add(welcome);
        card.add(info);
        card.add(stats);
        updateStats();

        center.add(card);
        content.add(center, BorderLayout.CENTER);
        refresh();
    }

    private void updateStats() {
        if (stats != null)
            stats.setText("Patients : " + patients.size() +
                    "     |     Médecins : " + medecins.size() +
                    "     |     Rendez-vous : " + rendezVous.size());
    }

    private void showPatients() {
        clear("👤 Gestion des Patients");

        String[] cols = {"ID", "Nom", "Prénom", "Téléphone", "Date naissance", "Adresse"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        for (Patient p : patients)
            model.addRow(new Object[]{p.id, p.nom, p.prenom, p.telephone, p.dateNaissance, p.adresse});

        JTable table = table(model);
        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.setOpaque(false);
        center.setBorder(BorderFactory.createEmptyBorder(10, 25, 25, 25));
        center.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.setOpaque(false);
        actions.add(buttonSmall("➕ Ajouter", e -> addPatient()));
        actions.add(buttonSmall("🗑 Supprimer", e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                patients.remove(row);
                showPatients();
            } else alert("Sélectionnez un patient.");
        }));
        center.add(actions, BorderLayout.SOUTH);

        content.add(center, BorderLayout.CENTER);
        refresh();
    }

    private void addPatient() {
        JTextField id = new JTextField();
        JTextField nom = new JTextField();
        JTextField prenom = new JTextField();
        JTextField tel = new JTextField();
        JTextField naissance = new JTextField();
        JTextField adresse = new JTextField();

        JPanel form = form(
                "ID :", id, "Nom :", nom, "Prénom :", prenom,
                "Téléphone :", tel, "Date de naissance :", naissance, "Adresse :", adresse
        );

        if (JOptionPane.showConfirmDialog(this, form, "Ajouter un patient",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            try {
                if (nom.getText().trim().isEmpty() || prenom.getText().trim().isEmpty())
                    throw new Exception();
                patients.add(new Patient(Integer.parseInt(id.getText().trim()),
                        nom.getText().trim(), prenom.getText().trim(), tel.getText().trim(),
                        naissance.getText().trim(), adresse.getText().trim()));
                showPatients();
            } catch (Exception ex) {
                alert("Vérifiez les informations saisies.");
            }
        }
    }

    private void showMedecins() {
        clear("👨‍⚕ Gestion des Médecins");

        String[] cols = {"ID", "Nom", "Spécialité", "Téléphone"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        for (Medecin m : medecins)
            model.addRow(new Object[]{m.id, m.nom, m.specialite, m.telephone});

        JTable table = table(model);
        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.setOpaque(false);
        center.setBorder(BorderFactory.createEmptyBorder(10, 25, 25, 25));
        center.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.setOpaque(false);
        actions.add(buttonSmall("➕ Ajouter", e -> addMedecin()));
        actions.add(buttonSmall("🗑 Supprimer", e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                medecins.remove(row);
                showMedecins();
            } else alert("Sélectionnez un médecin.");
        }));
        center.add(actions, BorderLayout.SOUTH);

        content.add(center, BorderLayout.CENTER);
        refresh();
    }

    private void addMedecin() {
        JTextField id = new JTextField();
        JTextField nom = new JTextField();
        JTextField specialite = new JTextField();
        JTextField tel = new JTextField();

        JPanel form = form("ID :", id, "Nom :", nom, "Spécialité :", specialite, "Téléphone :", tel);

        if (JOptionPane.showConfirmDialog(this, form, "Ajouter un médecin",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            try {
                if (nom.getText().trim().isEmpty() || specialite.getText().trim().isEmpty())
                    throw new Exception();
                medecins.add(new Medecin(Integer.parseInt(id.getText().trim()),
                        nom.getText().trim(), specialite.getText().trim(), tel.getText().trim()));
                showMedecins();
            } catch (Exception ex) {
                alert("Vérifiez les informations saisies.");
            }
        }
    }

    private void showRendezVous() {
        clear("📅 Gestion des Rendez-vous");

        String[] cols = {"Patient", "Médecin", "Date", "Heure", "Motif", "Statut"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        for (RendezVous r : rendezVous)
            model.addRow(new Object[]{r.patient.nom + " " + r.patient.prenom,
                    r.medecin.nom, r.date, r.heure, r.motif, r.statut});

        JTable table = table(model);
        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.setOpaque(false);
        center.setBorder(BorderFactory.createEmptyBorder(10, 25, 25, 25));
        center.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.setOpaque(false);
        actions.add(buttonSmall("➕ Ajouter", e -> addRendezVous()));
        actions.add(buttonSmall("🗑 Supprimer", e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                rendezVous.remove(row);
                showRendezVous();
            } else alert("Sélectionnez un rendez-vous.");
        }));
        center.add(actions, BorderLayout.SOUTH);

        content.add(center, BorderLayout.CENTER);
        refresh();
    }

    private void addRendezVous() {
        if (patients.isEmpty() || medecins.isEmpty()) {
            alert("Ajoutez d'abord au moins un patient et un médecin.");
            return;
        }

        JComboBox<String> patientBox = new JComboBox<>();
        for (Patient p : patients) patientBox.addItem(p.id + " - " + p.nom + " " + p.prenom);

        JComboBox<String> medecinBox = new JComboBox<>();
        for (Medecin m : medecins) medecinBox.addItem(m.id + " - Dr. " + m.nom);

        JTextField date = new JTextField();
        JTextField heure = new JTextField();
        JTextField motif = new JTextField();
        JComboBox<String> statut = new JComboBox<>(new String[]{"Planifié", "Confirmé", "Terminé", "Annulé"});

        JPanel form = new JPanel(new GridLayout(6, 2, 8, 8));
        form.add(new JLabel("Patient :")); form.add(patientBox);
        form.add(new JLabel("Médecin :")); form.add(medecinBox);
        form.add(new JLabel("Date :")); form.add(date);
        form.add(new JLabel("Heure :")); form.add(heure);
        form.add(new JLabel("Motif :")); form.add(motif);
        form.add(new JLabel("Statut :")); form.add(statut);

        if (JOptionPane.showConfirmDialog(this, form, "Nouveau rendez-vous",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            int pi = patientBox.getSelectedIndex();
            int mi = medecinBox.getSelectedIndex();
            rendezVous.add(new RendezVous(patients.get(pi), medecins.get(mi),
                    date.getText().trim(), heure.getText().trim(),
                    motif.getText().trim(), statut.getSelectedItem().toString()));
            showRendezVous();
        }
    }

    private JPanel form(Object... values) {
        JPanel p = new JPanel(new GridLayout(values.length / 2, 2, 8, 8));
        for (int i = 0; i < values.length; i++) {
            if (values[i] instanceof String) {
                JLabel label = new JLabel(values[i].toString());
                label.setFont(new Font("SansSerif", Font.BOLD, 13));
                p.add(label);
            } else p.add((Component) values[i]);
        }
        return p;
    }

    private JTable table(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setRowHeight(30);
        t.setFont(new Font("SansSerif", Font.PLAIN, 13));
        t.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        t.getTableHeader().setBackground(BLUE);
        t.getTableHeader().setForeground(Color.WHITE);
        return t;
    }

    private JButton buttonSmall(String text, java.awt.event.ActionListener action) {
        JButton b = new JButton(text);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setBackground(BLUE);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.addActionListener(action);
        return b;
    }

    private void alert(String message) {
        JOptionPane.showMessageDialog(this, message, "Information",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void refresh() {
        content.revalidate();
        content.repaint();
    }

    public static class Patient {
        public int id;
        public String nom, prenom, telephone, dateNaissance, adresse;

        public Patient(int id, String nom, String prenom, String telephone, String dateNaissance, String adresse) {
            this.id = id;
            this.nom = nom;
            this.prenom = prenom;
            this.telephone = telephone;
            this.dateNaissance = dateNaissance;
            this.adresse = adresse;
        }
    }

    public static class Medecin {
        public int id;
        public String nom, specialite, telephone;

        public Medecin(int id, String nom, String specialite, String telephone) {
            this.id = id;
            this.nom = nom;
            this.specialite = specialite;
            this.telephone = telephone;
        }
    }

    public static class RendezVous {
        public Patient patient;
        public Medecin medecin;
        public String date, heure, motif, statut;

        public RendezVous(Patient patient, Medecin medecin, String date, String heure, String motif, String statut) {
            this.patient = patient;
            this.medecin = medecin;
            this.date = date;
            this.heure = heure;
            this.motif = motif;
            this.statut = statut;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}

