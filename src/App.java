
import javax.swing.*;
import java.awt.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.border.TitledBorder;

public class App 
{
    private CardLayout cardLayout = new CardLayout();
    private JPanel mainContentPanel = new JPanel(cardLayout);

    public static void main(String[] args)
    {
        SwingUtilities.invokeLater(() -> new App().createAndShowGUI());
    }

    private void createAndShowGUI()
    {
        JFrame frame = new JFrame("Enterprise Inventory Engine v2.0");
        frame.setSize(1000, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        
        JPanel rootPanel = new JPanel(new BorderLayout());
        rootPanel.setBackground(Color.decode("#121212"));
        
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Color.decode("#1E1E1E"));
        sidebar.setPreferredSize(new Dimension(200, 600));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        JLabel navTitle = new JLabel("ENGINE NAV");
        navTitle.setForeground(Color.GRAY);
        navTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        navTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(navTitle);
        sidebar.add(Box.createRigidArea(new Dimension(0, 20)));

        JButton btnDashboard = createNavButton("Dashboard");
        JButton btnInventory = createNavButton("Inventory Search");
        JButton btnAnalytics = createNavButton("Analytics Engine");
        
        sidebar.add(btnDashboard);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(btnInventory);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(btnAnalytics);

        mainContentPanel.setBackground(Color.decode("#121212"));

        mainContentPanel.add(createViewPlaceholder("Dashboard View Active - Overview Metrics Here"), "Dashboard");
        mainContentPanel.add(createViewPlaceholder("Inventory View Active - Live Table and Search Engine Here"), "Inventory");
        mainContentPanel.add(createViewPlaceholder("Analytics Dashboard"), "Analytics");

        btnDashboard.addActionListener(e -> cardLayout.show(mainContentPanel, "Dashboard"));
        btnInventory.addActionListener(e -> cardLayout.show(mainContentPanel, "Inventory"));
        btnAnalytics.addActionListener(e -> cardLayout.show(mainContentPanel, "Analytics"));

        rootPanel.add(sidebar, BorderLayout.WEST);
        rootPanel.add(mainContentPanel, BorderLayout.CENTER);

        frame.add(rootPanel);
        frame.setVisible(true);
    }

    private JButton createNavButton(String text)
    {
        JButton button = new JButton(text);
        button.setMaximumSize(new Dimension(180, 40));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setFocusPainted(false);
        button.setBackground(Color.decode("#2D2D2D"));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        return button;
    }

    private JPanel createViewPlaceholder(String labelText)
    {
        if (labelText.contains("Analytics"))
        {
            JPanel analyticsPanel = new JPanel(new BorderLayout(10, 10));
            analyticsPanel.setBackground(Color.decode("#121212"));
            analyticsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            
            JLabel lblHeader = new JLabel("Engine Analytics Dashboard");
            lblHeader.setForeground(Color.WHITE);
            lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 22));
            analyticsPanel.add(lblHeader, BorderLayout.NORTH);

            JPanel gridPanel = new JPanel(new GridLayout(2, 2, 15, 15));
            gridPanel.setBackground(Color.decode("#121212"));

            JPanel cardTotalItems = createKPICard("Total Unique SKUs", "0");
            JPanel cardTotalStock = createKPICard("Aggregate Stock Capactiy", "0");
            JPanel cardLowStock = createKPICard("Critical Low-Stock Alerts", "0");
            
            cardLowStock.setCursor(new Cursor(Cursor.HAND_CURSOR));
            cardLowStock.setToolTipText("Click to view critical SKUs");
            java.awt.event.MouseAdapter criticalCarkListener = new java.awt.event.MouseAdapter()
            {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent e)
                {
                    JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(cardLowStock);
                    showLowStockDetailDialog(frame);
                }
            };
            cardLowStock.addMouseListener(criticalCarkListener);
            for (Component comp : cardLowStock.getComponents())
            {
                comp.addMouseListener(criticalCarkListener);
            }
            
        //};
            JPanel cardAvgStock = createKPICard("Average Volume Per SKU", "0.0");

            gridPanel.add(cardTotalItems);
            gridPanel.add(cardTotalStock);
            gridPanel.add(cardLowStock);
            gridPanel.add(cardAvgStock);

            analyticsPanel.add(gridPanel, BorderLayout.CENTER);

            updateAnalyticsMetric(cardTotalItems, cardTotalStock, cardLowStock, cardAvgStock);

            return analyticsPanel;
        }

        if(!labelText.contains("Inventory"))
        {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.decode("#121212"));
        JLabel label = new JLabel(labelText);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        panel.add(label);
        return panel;
        }

        JPanel inventoryPanel = new JPanel(new BorderLayout(10, 10));
        inventoryPanel.setBackground(Color.decode("#121212"));
        inventoryPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        searchPanel.setBackground(Color.decode("#1E1E1E"));
        searchPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.decode("#2D2D2D")), 
        " Search Engine Filters ", TitledBorder.LEFT, 
        TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 12), Color.GRAY));

        JLabel lblSearch = new JLabel("Master SKU / Part Name");
        lblSearch.setForeground(Color.WHITE);
        lblSearch.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JTextField txtSearch = new JTextField(25);
        txtSearch.setBackground(Color.decode("#2D2D2D"));
        txtSearch.setForeground(Color.WHITE);
        txtSearch.setCaretColor(Color.WHITE);
        txtSearch.setBorder(BorderFactory.createLineBorder(Color.decode("#3D3D3D"), 5));

        JButton btnSearch = new JButton("Query Records");
        btnSearch.setBackground(Color.decode("#007ACC"));
        btnSearch.setForeground(Color.WHITE);
        btnSearch.setFocusPainted(false);
        btnSearch.setFont(new Font("Segoe UI", Font.BOLD, 12));
        searchPanel.add(lblSearch);
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);

                String[] columnNames = {"ID", "Master SKU", "Manufacturer Part #", "Description", "Stock Level"};

        Object [][] mockData = 
        {
        {"1", "SKU-9923-X", "MN-884-A", "Micro-controller Array V2", "142"},
        {"2", "SKU-1042-X", "MN-1042-B", "MN-112-F", "Solid State Relay 10A", "68"},
        {"3", "SKU-4401-X", "MN-4401-Z", "High-Speed But Transceiver", "1005"}
        };

        DefaultTableModel tableModel = new DefaultTableModel(mockData, columnNames);
        JTable dataTable = new JTable(tableModel);

        btnSearch.addActionListener(e -> {
            String queryText = txtSearch.getText().trim();
            tableModel.setRowCount(0);

            try (java.sql.Connection conn = DatabaseManager.getConnection();
                 java.sql.PreparedStatement stmt = conn.prepareStatement(
                     "SELECT id, master_sku, manufacturer_part_num, description, stock_level " +
                     "FROM items WHERE master_sku LIKE ? OR description LIKE ?")) {

                String wildcardQuery = "%" + queryText + "%";
                stmt.setString(1, wildcardQuery);
                stmt.setString(2, wildcardQuery);

                try (java.sql.ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        tableModel.addRow(new Object[] {
                            rs.getString("id"),
                            rs.getString("master_sku"),
                            rs.getString("manufacturer_part_num"),
                            rs.getString("description"),
                            rs.getString("stock_level")
                        });
                    }
                }

            } catch (Exception ex) {
                Component source = (Component) e.getSource();
                JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(source);
                JOptionPane.showMessageDialog(parentFrame,
                        "Database Engine Error: " + ex.getMessage(),
                        "Connection Failure", JOptionPane.ERROR_MESSAGE);
            }
        });





        dataTable.setBackground(Color.decode("#1E1E1E"));
        dataTable.setForeground(Color.WHITE);
        dataTable.setGridColor(Color.decode("#2D2D2D"));
        dataTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        dataTable.setRowHeight(25);
        dataTable.getTableHeader().setBackground(Color.decode("#2D2D2D"));
        dataTable.getTableHeader().setForeground(Color.WHITE);
        dataTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));

        JScrollPane scrollPane = new JScrollPane(dataTable);
        scrollPane.getViewport().setBackground(Color.decode("#121212"));
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.decode("#2D2D2D")));

        inventoryPanel.add(searchPanel, BorderLayout.NORTH);
        inventoryPanel.add(scrollPane, BorderLayout.CENTER);

        return inventoryPanel;
    }

    //JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10.10));
    private JPanel createKPICard(String title, String initialValue)
    {
        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setBackground(Color.decode("#1E1E1E"));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.decode("#2D2D2D"), 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setForeground(Color.GRAY);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JLabel lblValue = new JLabel(initialValue);
        lblValue.setForeground(Color.decode("#007ACC"));
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 32));
        lblValue.setName("ValueLabel");

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(lblValue, BorderLayout.CENTER);
        return card;
    }

    private void updateAnalyticsMetric(JPanel c1, JPanel c2, JPanel c3, JPanel c4)
    {
        SwingWorker<Void, Void> worker = new SwingWorker<>()
        {
            private int skus, stock, low;
            private double avg;
            private boolean success = false;

            @Override
            protected Void doInBackground() throws Exception
            {
                        String sql = "SELECT " +
                " COUNT(id) as total_skus, " +
                " SUM(stock_level) as total_stock, " +
                " SUM(CASE WHEN stock_level < 100 THEN 1 ELSE 0 END) as low_stock, " +
                " AVG(stock_level) as avg_stock " +
                " FROM items";

                try (java.sql.Connection conn = DatabaseManager.getConnection();
             java.sql.PreparedStatement stmt =  conn.prepareStatement(sql);
             java.sql.ResultSet rs = stmt.executeQuery()) 
                {
            
                    if (rs.next())
                    {
                        skus = rs.getInt("total_skus");
                        stock = rs.getInt("total_stock");
                        low = rs.getInt("low_stock");
                        avg = rs.getDouble("avg_stock");
                        success = true;

                       
                    }
                }
                return null;
            }
        
            
            @Override
            protected void done()
            {
                if (success)
                {
                    for (Component comp : c1.getComponents()) if ("ValueLabel".equals(comp.getName())) ((JLabel)comp).setText(String.valueOf(skus));
                    for (Component comp : c2.getComponents()) if ("ValueLabel".equals(comp.getName())) ((JLabel)comp).setText(String.format("%, d", stock));
                    for (Component comp : c3.getComponents()) if ("ValueLabel".equals(comp.getName())) ((JLabel)comp).setText(String.valueOf(low));
                    for (Component comp : c4.getComponents()) if ("ValueLabel".equals(comp.getName())) ((JLabel)comp).setText(String.format("%.1f", avg));

                    c1.getParent().revalidate();
                    c1.getParent().repaint();
                } else {
                    JOptionPane.showMessageDialog(null, "Analytics engine failed to fetch data.", "Database Error", JOptionPane.WARNING_MESSAGE);
                }
            }
    };
   worker.execute();
    }

    private void showLowStockDetailDialog(JFrame parentFrame)
    {
        JDialog dialog = new JDialog(parentFrame, "Critical Low-Stock Items:", true);
        dialog.setSize(600, 400);
        dialog.setLocationRelativeTo(parentFrame);

        String[] columnNames = {"ID", "Master SKU", "Description", "Current Stock"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0);
        JTable table = new JTable(model);

        table.setBackground(Color.decode("#1E1E1E"));
        table.setForeground(Color.WHITE);
        table.setGridColor(Color.decode("#2D2D2D"));
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setRowHeight(25);
        table.getTableHeader().setBackground(Color.decode("#2D2D2D"));
        table.getTableHeader().setForeground(Color.WHITE);

        String sql = "SELECT id, master_sku, description, stock_level FROM items WHERE stock_level < 100 ORDER BY stock_level ASC";

        try (java.sql.Connection conn = DatabaseManager.getConnection();
                java.sql.PreparedStatement stmt = conn.prepareStatement(sql);
                java.sql.ResultSet rs = stmt.executeQuery())
                {
                    while (rs.next())
                    {
                        model.addRow(new Object[]
                            {
                                rs.getString("id"),
                                rs.getString("master_sku"),
                                rs.getString("description"),
                                rs.getInt("stock_level")
                            }
                        );
                    }
                } catch (Exception ex)
                {
                    JOptionPane.showMessageDialog(parentFrame, "Failed to load alerts: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
                }

                JScrollPane scrollPane = new JScrollPane(table);
                scrollPane.getViewport().setBackground(Color.decode("#121212"));
                scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

                dialog.add(scrollPane);
                dialog.revalidate();
                dialog.setAlwaysOnTop(true);
                dialog.setVisible(true);

    }
}