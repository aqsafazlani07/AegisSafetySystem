/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.aegissafetysystem;
import javax.swing.JTable;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

public class DashboardFrame extends JFrame {
    private final User currentUser;
    private final RouteManager routeManager = new RouteManager();
    private final SOSManager sosManager = new SOSManager();
    private final HelplineManager helplineManager = new HelplineManager();


    private final DefaultListModel<SafeRoute> routeModel = new DefaultListModel<>();
    private final JList<SafeRoute> routeList = new JList<>(routeModel);
    private final JTextField txtOrigin = new JTextField(12);
    private final JTextField txtDestination = new JTextField(12);

    private final JCheckBox chkSms = new JCheckBox("SMS", true);
    private final JCheckBox chkEmail = new JCheckBox("Email", true);
    private final JCheckBox chkSiren = new JCheckBox("Siren", true);
    private final JTextField txtCustomMessage = new JTextField("Need immediate assistance!", 28);

    private final JTextArea txtLogs = new JTextArea(14, 50);

    public DashboardFrame(User currentUser) {
        this.currentUser = currentUser;
        setTitle(currentUser.getDashboardTitle());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(720, 460);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Routes & SOS", buildRoutesAndSosPanel());
        tabs.addTab("SOS Logs", buildLogsPanel());
        tabs.addTab("Helplines", createHelplinesPanel());


        add(tabs, BorderLayout.CENTER);
        loadRoutes();
        loadLogs();
    }

    private JPanel buildRoutesAndSosPanel() {
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchBar.add(new JLabel("Origin:"));
        searchBar.add(txtOrigin);
        searchBar.add(new JLabel("Destination:"));
        searchBar.add(txtDestination);
        JButton btnSearch = new JButton("Search Routes");
        JButton btnReset = new JButton("Show All");
        searchBar.add(btnSearch);
        searchBar.add(btnReset);
        JButton btnAddRoute = new JButton("Add Route");
        searchBar.add(btnAddRoute);
        btnAddRoute.addActionListener(e -> openAddRouteDialog());


        btnSearch.addActionListener(e -> searchRoutes());
        btnReset.addActionListener(e -> {
            txtOrigin.setText("");
            txtDestination.setText("");
            loadRoutes();
        });

        root.add(searchBar, BorderLayout.NORTH);
        root.add(new JScrollPane(routeList), BorderLayout.CENTER);

        JPanel sosPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        sosPanel.setBorder(BorderFactory.createTitledBorder("Emergency SOS Dispatch"));
        sosPanel.add(chkSms);
        sosPanel.add(chkEmail);
        sosPanel.add(chkSiren);
        sosPanel.add(txtCustomMessage);
        JButton btnSos = new JButton("TRIGGER SOS");
        btnSos.addActionListener(e -> triggerSos());
        sosPanel.add(btnSos);

        root.add(sosPanel, BorderLayout.SOUTH);
        return root;
    }

    private JPanel buildLogsPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        txtLogs.setEditable(false);
        JButton btnRefresh = new JButton("Refresh Logs");
        btnRefresh.addActionListener(e -> loadLogs());
        panel.add(new JScrollPane(txtLogs), BorderLayout.CENTER);
        panel.add(btnRefresh, BorderLayout.SOUTH);
        return panel;
    }

    private void loadRoutes() {
        routeModel.clear();
        try {
            for (SafeRoute r : routeManager.getAllRoutes()) {
                routeModel.addElement(r);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to load routes: " + ex.getMessage());
        }
    }

    private void searchRoutes() {
        routeModel.clear();
        try {
            for (SafeRoute r : routeManager.searchRoutes(txtOrigin.getText(), txtDestination.getText())) {
                routeModel.addElement(r);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Search failed: " + ex.getMessage());
        }
    }

    private void triggerSos() {
        SafeRoute selected = routeList.getSelectedValue();
        String routeLabel = selected != null
                ? selected.getOrigin() + " -> " + selected.getDestination()
                : "Current Location";

        List<Alertable> channels = new ArrayList<>();
        String phone = currentUser.getContact();
        String email = "guardian@example.com";
        if (currentUser instanceof StandardUser su) {
            if (su.getGuardianPhone() != null && !su.getGuardianPhone().isBlank()) {
                phone = su.getGuardianPhone();
            }
            if (su.getGuardianEmail() != null && !su.getGuardianEmail().isBlank()) {
                email = su.getGuardianEmail();
            }
        }

        if (chkSms.isSelected()) {
            channels.add(new SmsAlert(phone));
        }
        if (chkEmail.isSelected()) {
            channels.add(new EmailAlert(email));
        }
        if (chkSiren.isSelected()) {
            channels.add(new SirenAlert());
        }

        try {
            String triggered = sosManager.dispatchSOS(
                    currentUser.getUserId(),
                    currentUser.getUsername(),
                    routeLabel,
                    channels,
                    txtCustomMessage.getText()
            );
            JOptionPane.showMessageDialog(this, "SOS dispatched via: " + triggered);
            loadLogs();
        } catch (SOSException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void loadLogs() {
        try {
            List<String> logs = routeManager.getAllSosLogs();
            txtLogs.setText(String.join("\n", logs));
        } catch (SQLException ex) {
            txtLogs.setText("Could not load logs: " + ex.getMessage());
        }
    }
    private void openAddRouteDialog() {
    JTextField newOrigin = new JTextField(15);
    JTextField newDest = new JTextField(15);
    JTextField newRating = new JTextField(5);
    JTextField newLighting = new JTextField(15);
    JTextField newCheckpoints = new JTextField(15);

    JPanel form = new JPanel(new java.awt.GridLayout(0, 2, 6, 6));
    form.add(new JLabel("Origin:"));
    form.add(newOrigin);
    form.add(new JLabel("Destination:"));
    form.add(newDest);
    form.add(new JLabel("Safety Rating (1-10):"));
    form.add(newRating);
    form.add(new JLabel("Lighting Status:"));
    form.add(newLighting);
    form.add(new JLabel("Checkpoints:"));
    form.add(newCheckpoints);

    int choice = JOptionPane.showConfirmDialog(
            this, form, "Add New Safe Route", JOptionPane.OK_CANCEL_OPTION);

    if (choice != JOptionPane.OK_OPTION) {
        return;
    }

    try {
        int rating = Integer.parseInt(newRating.getText().trim());
        if (rating < 1 || rating > 10) {
            JOptionPane.showMessageDialog(this, "Safety rating must be between 1 and 10.");
            return;
        }
        if (newOrigin.getText().isBlank() || newDest.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Origin and Destination are required.");
            return;
        }

        routeManager.addRoute(
                newOrigin.getText(),
                newDest.getText(),
                rating,
                newLighting.getText(),
                newCheckpoints.getText()
        );
        JOptionPane.showMessageDialog(this, "Route added to database!");
        loadRoutes();
    } catch (NumberFormatException ex) {
        JOptionPane.showMessageDialog(this, "Please enter a valid number (1-10) for rating.");
    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, "Could not add route: " + ex.getMessage());
    }
}
    private JPanel createHelplinesPanel() {
    JPanel panel = new JPanel(new BorderLayout(8, 8));
    panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

    JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
    JTextField txtFilter = new JTextField(22);
    JButton btnSearch = new JButton("Filter");
    JButton btnReset = new JButton("Show All");
    JButton btnCopy = new JButton("Copy Selected Number");
    topBar.add(new JLabel("Search:"));
    topBar.add(txtFilter);
    topBar.add(btnSearch);
    topBar.add(btnReset);
    topBar.add(btnCopy);
    
    String[] cols = {"Service", "Number", "Category", "Coverage"};
    javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel(cols, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };
    JTable table = new JTable(model);
    table.setRowHeight(24);

    Runnable reload = () -> {
        model.setRowCount(0);
        for (Helpline h : helplineManager.getHelplines(txtFilter.getText())) {
            model.addRow(new Object[]{h.getServiceName(), h.getNumber(), h.getCategory(), h.getCoverage()});
        }
    };

    btnSearch.addActionListener(e -> reload.run());
    btnReset.addActionListener(e -> { txtFilter.setText(""); reload.run(); });
    btnCopy.addActionListener(e -> {
        int row = table.getSelectedRow();
        if (row >= 0) {
            String num = String.valueOf(model.getValueAt(row, 1));
            java.awt.Toolkit.getDefaultToolkit().getSystemClipboard()
                    .setContents(new java.awt.datatransfer.StringSelection(num), null);
            JOptionPane.showMessageDialog(this, "Copied helpline number: " + num);
        }
    });

    reload.run();
    panel.add(topBar, BorderLayout.NORTH);
    panel.add(new JScrollPane(table), BorderLayout.CENTER);
    return panel;
}


}
