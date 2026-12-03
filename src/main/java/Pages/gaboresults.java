package Pages;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedList;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

public class gaboresults extends JFrame implements ActionListener {

    private final String DB_URL = "jdbc:mysql://localhost:3306/swing_demo";
    private final String DB_USER = "root";
    private final String DB_PASSWORD = "";

    
    private LinkedList<String[]> resultList;

    private JPanel sideUI, mainUI;
    private JLabel user;
    private JButton btnDashboard, btnCandidates, btnElection, btnLogout;

    private JLabel titleLabel, totalVotesLabel, winnerLabel;
    private JLabel graphTitleLabel;

    
    private DefaultListModel<String> resultsListModel;
    private JList<String> resultJList;
    private JScrollPane resultScrollPane;

    
    private DefaultListModel<String> graphListModel;
    private JList<String> graphJList;
    private JScrollPane graphScrollPane;

    private JButton refreshButton;

    public gaboresults() {

        setTitle("E-Vote Admin - Results");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 600);
        setResizable(false);
        setLayout(null);
        setLocationRelativeTo(null);

        sideUI = new JPanel();
        sideUI.setBackground(Color.BLACK);
        sideUI.setLayout(null);
        sideUI.setBounds(0, 0, 220, 600);

        user = new JLabel("Admin Panel", SwingConstants.CENTER);
        user.setFont(new Font("Arial", Font.BOLD, 20));
        user.setForeground(Color.WHITE);
        user.setBounds(0, 0, 220, 70);
        sideUI.add(user);

        btnDashboard = new JButton("Dashboard");
        btnDashboard.setFont(new Font("Arial", Font.BOLD, 16));
        btnDashboard.setBounds(15, 80, 190, 60);
        sideUI.add(btnDashboard);

        btnCandidates = new JButton("Candidates");
        btnCandidates.setFont(new Font("Arial", Font.BOLD, 16));
        btnCandidates.setBounds(15, 160, 190, 60);
        sideUI.add(btnCandidates);

        btnElection = new JButton("Election");
        btnElection.setFont(new Font("Arial", Font.BOLD, 16));
        btnElection.setBounds(15, 240, 190, 60);
        sideUI.add(btnElection);

        btnLogout = new JButton("Logout");
        btnLogout.setFont(new Font("Arial", Font.BOLD, 16));
        btnLogout.setBounds(15, 320, 190, 60);
        sideUI.add(btnLogout);

        add(sideUI);

        mainUI = new JPanel();
        mainUI.setLayout(null);
        mainUI.setBounds(220, 0, 780, 600);
        add(mainUI);

        titleLabel = new JLabel("Election Results");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setBounds(10, 10, 400, 30);
        mainUI.add(titleLabel);

        refreshButton = new JButton("Refresh");
        refreshButton.setBounds(640, 10, 120, 30);
        mainUI.add(refreshButton);

        totalVotesLabel = new JLabel("Total Votes: 0");
        totalVotesLabel.setFont(new Font("Arial", Font.BOLD, 15));
        totalVotesLabel.setBounds(10, 45, 380, 25);
        mainUI.add(totalVotesLabel);

        winnerLabel = new JLabel("");
        winnerLabel.setFont(new Font("Arial", Font.BOLD, 14));
        winnerLabel.setBounds(10, 73, 760, 22);
        mainUI.add(winnerLabel);

        resultsListModel = new DefaultListModel<>();
    
        resultJList = new JList<>(resultsListModel);
        resultJList.setFont(new Font("Arial", Font.PLAIN, 14));

        resultScrollPane = new JScrollPane(resultJList);
        resultScrollPane.setBounds(10, 100, 370, 460);
        mainUI.add(resultScrollPane);

        graphTitleLabel = new JLabel("Votes by Age Group");
        graphTitleLabel.setFont(new Font("Arial", Font.BOLD, 15));
        graphTitleLabel.setBounds(390, 100, 380, 25);
        mainUI.add(graphTitleLabel);

        graphListModel = new DefaultListModel<>();
        graphJList = new JList<>(graphListModel);
        graphJList.setFont(new Font("Monospaced", Font.PLAIN, 14));

        graphScrollPane = new JScrollPane(graphJList);
        graphScrollPane.setBounds(390, 130, 370, 430);
        mainUI.add(graphScrollPane);

        //Add to ActionListener
        btnDashboard.addActionListener(this);
        btnCandidates.addActionListener(this);
        btnElection.addActionListener(this);
        btnLogout.addActionListener(this);
        refreshButton.addActionListener(this);

        loadResults();
        loadGraph();
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnDashboard) {
            dispose();
            new AdminPanel();
        } else if (e.getSource() == btnCandidates) {
            dispose();
            new AdminPanel();
        } else if (e.getSource() == btnElection) {
            dispose();
            new AdminPanel();
        } else if (e.getSource() == btnLogout) {
            dispose();
            UserRegistry.currentUser = null;
            new LogIn();
        } else if (e.getSource() == refreshButton) {
            loadResults();
            loadGraph();
        }
    }

    private void loadResults() {

        
        resultList = new LinkedList<>();
       
        resultsListModel.clear();

        int totalVotes = 0;

        try {
            Connection con = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            PreparedStatement stmt = con.prepareStatement(
                    "SELECT c.name, c.party, COUNT(v.id) AS vote_count "
                    + "FROM candidates c LEFT JOIN votes v ON v.candidate_id = c.id "
                    + "GROUP BY c.id, c.name, c.party");
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String name = rs.getString("name");
                String party = rs.getString("party");
                String votes = rs.getString("vote_count");
                resultList.add(new String[]{name, party, votes}); 
                totalVotes += Integer.parseInt(votes);
            }

            con.close();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Unable to load results. Check database connection.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
            return;
        }

       
        bubbleSort(resultList);

        totalVotesLabel.setText("Total Votes: " + totalVotes);

        if (totalVotes == 0) {
            winnerLabel.setText("No votes have been cast yet.");
        } else {
            if (!resultList.isEmpty()) {
                String[] winner = resultList.getFirst();
                winnerLabel.setText("Winner: " + winner[0] + " (" + winner[2] + " votes)");
            }
        }

        int rank = 1;
        for (String[] row : resultList) {
            String entry = "#" + rank + "  " + row[0] + " - " + row[1] + "  |  " + row[2] + " votes";
            resultsListModel.addElement(entry); 
            rank++;
        }

        if (resultList.isEmpty()) {
            resultsListModel.addElement("No candidates yet.");
        }
    }

    private void loadGraph() {

        graphListModel.clear(); 

        VoterCandidateGraph graph = UserRegistry.graph;

        String[] groups = {"18 - 30", "31 - 45", "46 - 60", "61+"};

        for (String group : groups) {
            int count = graph.getVoteCount(group); 

            String bar = "";
            for (int i = 0; i < count; i++) {
                bar += "#";
            }
            if (bar.isEmpty()) {
                bar = "(no votes)";
            }

            graphListModel.addElement(group + "  " + bar + "  (" + count + ")"); 
        }
    }

    private void bubbleSort(LinkedList<String[]> list) {
        int n = list.size();
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                int votes1 = Integer.parseInt(list.get(j)[2]);
                int votes2 = Integer.parseInt(list.get(j + 1)[2]);
                if (votes1 < votes2) {
                    String[] temp = list.get(j);
                    list.set(j, list.get(j + 1));
                    list.set(j + 1, temp);
                }
            }
        }
    }
}
