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

public class ElectionResults extends JFrame implements ActionListener {

    private final String DB_URL = "jdbc:mysql://localhost:3306/swing_demo";
    private final String DB_USER = "root";
    private final String DB_PASSWORD = "";

 
    private LinkedList<String[]> resultList;

    private JPanel sideUI, mainUI;
    private JLabel user;
    private JButton btnHome, btnVote, btnAccount;

    private JLabel titleLabel, totalVotesLabel, winnerLabel;

   
    private DefaultListModel<String> resultsListModel;
    private JList<String> resultJList;
    private JScrollPane resultScrollPane;

    public ElectionResults() {

        setTitle("E-Vote - Election Results");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 600);
        setResizable(false);
        setLayout(null);
        setLocationRelativeTo(null);

        sideUI = new JPanel();
        sideUI.setBackground(Color.BLACK);
        sideUI.setLayout(null);
        sideUI.setBounds(0, 0, 300, 600);

        String displayName = "user";
        if (UserRegistry.currentUser != null) {
            displayName = UserRegistry.currentUser;
        }
        user = new JLabel("Hello " + displayName + "!", SwingConstants.CENTER);
        user.setFont(new Font("Arial", Font.BOLD, 24));
        user.setForeground(Color.WHITE);
        user.setBounds(0, 0, 300, 120);
        sideUI.add(user);

        btnHome = new JButton("Home");
        btnHome.setFont(new Font("Arial", Font.BOLD, 20));
        btnHome.setBounds(25, 160, 250, 75);
        sideUI.add(btnHome);

        btnVote = new JButton("Vote");
        btnVote.setFont(new Font("Arial", Font.BOLD, 20));
        btnVote.setBounds(25, 260, 250, 75);
        sideUI.add(btnVote);

        btnAccount = new JButton("Account");
        btnAccount.setFont(new Font("Arial", Font.BOLD, 20));
        btnAccount.setBounds(25, 360, 250, 75);
        sideUI.add(btnAccount);

        add(sideUI);

        mainUI = new JPanel();
        mainUI.setLayout(null);
        mainUI.setBounds(300, 0, 700, 600);
        add(mainUI);

        titleLabel = new JLabel("Election Results");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setBounds(20, 15, 450, 35);
        mainUI.add(titleLabel);

        totalVotesLabel = new JLabel("Total Votes: 0");
        totalVotesLabel.setFont(new Font("Arial", Font.BOLD, 16));
        totalVotesLabel.setBounds(20, 55, 400, 25);
        mainUI.add(totalVotesLabel);

        winnerLabel = new JLabel("");
        winnerLabel.setFont(new Font("Arial", Font.BOLD, 15));
        winnerLabel.setBounds(20, 83, 660, 22);
        mainUI.add(winnerLabel);

       
        resultsListModel = new DefaultListModel<>();
     
        resultJList = new JList<>(resultsListModel);
        resultJList.setFont(new Font("Arial", Font.PLAIN, 14));

        resultScrollPane = new JScrollPane(resultJList);
        resultScrollPane.setBounds(20, 115, 650, 455);
        mainUI.add(resultScrollPane);

        //Add to ActionListener
        btnHome.addActionListener(this);
        btnVote.addActionListener(this);
        btnAccount.addActionListener(this);

        loadResults();
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnHome) {
            dispose();
            new UserInterface();
        } else if (e.getSource() == btnVote) {
            dispose();
            new Vote(UserRegistry.currentUser);
        } else if (e.getSource() == btnAccount) {
            dispose();
            new AccountStatus();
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
                winnerLabel.setText("Winner: " + winner[0] + " - " + winner[1] + " (" + winner[2] + " votes)");
            }
        }

        int rank = 1;
        for (String[] row : resultList) {
            String entry = "#" + rank + "  " + row[0] + " - " + row[1] + "  |  " + row[2] + " votes";
            resultsListModel.addElement(entry); 
            rank++;
        }

        if (resultList.isEmpty()) {
            resultsListModel.addElement("No candidates in the election."); 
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
