import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ResearchPaperRepositoryUI extends JFrame {

    JTextField tfTitle, tfAuthor, tfDomain, tfYear, tfSearch;
    JTable table;
    DefaultTableModel model;

    public ResearchPaperRepositoryUI() {
        setTitle("Research Paper Repository");
        setSize(700, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));

        // ---- TOP PANEL ----
        JPanel topPanel = new JPanel(new GridLayout(2, 1));

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row1.add(new JLabel("Title:"));
        tfTitle = new JTextField(10);
        row1.add(tfTitle);
        row1.add(new JLabel("Author:"));
        tfAuthor = new JTextField(10);
        row1.add(tfAuthor);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row2.add(new JLabel("Domain:"));
        tfDomain = new JTextField(10);
        row2.add(tfDomain);
        row2.add(new JLabel("Year:"));
        tfYear = new JTextField(6);
        row2.add(tfYear);
        JButton btnAdd = new JButton("Add Paper");
        JButton btnView = new JButton("View Papers");
        row2.add(btnAdd);
        row2.add(btnView);

        topPanel.add(row1);
        topPanel.add(row2);
        add(topPanel, BorderLayout.NORTH);

        // ---- TABLE ----
        model = new DefaultTableModel(new String[]{"ID", "Title", "Author", "Domain", "Year"}, 0);
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // ---- SEARCH PANEL ----
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search by title:"));
        tfSearch = new JTextField(15);
        searchPanel.add(tfSearch);
        JButton btnSearch = new JButton("Search");
        searchPanel.add(btnSearch);
        add(searchPanel, BorderLayout.SOUTH);

        // ---- BUTTON ACTIONS ----
        btnAdd.addActionListener(e -> addPaper());
        btnView.addActionListener(e -> loadPapers());
        btnSearch.addActionListener(e -> searchPaper());

        setVisible(true);
    }

    // ---- DATABASE CONNECTION ----
    private Connection connect() {
        try {
            return DriverManager.getConnection("jdbc:mysql://localhost:3306/research_repo", "root", "Saicharan@06");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "DB Connection Failed!");
            return null;
        }
    }

    // ---- ADD PAPER TO DB ----
    private void addPaper() {
        try (Connection con = connect()) {
            String sql = "INSERT INTO papers(title,author,domain,year) VALUES (?,?,?,?)";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, tfTitle.getText());
            pst.setString(2, tfAuthor.getText());
            pst.setString(3, tfDomain.getText());
            pst.setInt(4, Integer.parseInt(tfYear.getText()));
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Paper Added Successfully!");
            loadPapers();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error Adding Paper");
        }
    }

    // ---- LOAD ALL PAPERS ----
    private void loadPapers() {
        try (Connection con = connect()) {
            model.setRowCount(0);
            ResultSet rs = con.createStatement().executeQuery("SELECT * FROM papers");
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getInt(5)
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error Loading Data");
        }
    }

    // ---- SEARCH PAPER ----
    private void searchPaper() {
        try (Connection con = connect()) {
            model.setRowCount(0);
            PreparedStatement pst = con.prepareStatement("SELECT * FROM papers WHERE title LIKE ?");
            pst.setString(1, "%" + tfSearch.getText() + "%");
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getInt(5)
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Search Error");
        }
    }

    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println("MySQL Driver Not Found!");
        }
        new ResearchPaperRepositoryUI();
    }
}

