package Pages;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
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

public class Vote extends JFrame implements ActionListener {

    private final String loggedInUsername;

    
    private LinkedList<String[]> candidateList;

    private JPanel sideUI, mainUI;
    private JLabel user, title, statusLabel;
    private JButton btnHome, btnVote, btnAccount, refreshButton;

    
    private DefaultListModel<String> candidateListModel;
    private JList<String> candidateJList;
    private JScrollPane scrollPane;
    private JButton castVoteBtn;

    public Vote(String username) {

        this.loggedInUsername = username;

        setTitle("E-VOTE");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setLocationRelativeTo(null);
        setLayout(null);

        sideUI = new JPanel();
        sideUI.setBackground(Color.BLACK);
        sideUI.setLayout(null);
        sideUI.setBounds(0, 0, 300, 600);

        user = new JLabel("Hello " + loggedInUsername + "!", SwingConstants.CENTER);
        user.setFont(new Font("Arial", Font.BOLD, 22));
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

        title = new JLabel("ELECTION VOTING");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setBounds(35, 20, 450, 45);
        mainUI.add(title);

        statusLabel = new JLabel("Checking election status...");
        statusLabel.setFont(new Font("Arial", Font.BOLD, 16));
        statusLabel.setBounds(35, 70, 470, 30);
        mainUI.add(statusLabel);

        refreshButton = new JButton("Refresh");
        refreshButton.setBounds(535, 25, 120, 35);
        mainUI.add(refreshButton);

        
        candidateList = new LinkedList<>();
        
        candidateListModel = new DefaultListModel<>();

        candidateJList = new JList<>(candidateListModel);
        candidateJList.setFont(new Font("Arial", Font.PLAIN, 15));

        scrollPane = new JScrollPane(candidateJList);
        scrollPane.setBounds(35, 110, 620, 380);
        mainUI.add(scrollPane);

        castVoteBtn = new JButton("Vote for Selected");
        castVoteBtn.setFont(new Font("Arial", Font.BOLD, 16));
        castVoteBtn.setBounds(235, 505, 220, 45);
        mainUI.add(castVoteBtn);

        //Add to ActionListener
        btnHome.addActionListener(this);
        btnVote.addActionListener(this);
        btnAccount.addActionListener(this);
        refreshButton.addActionListener(this);
        castVoteBtn.addActionListener(this);

        refreshVotingPage();
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnHome) {
            dispose();
            new UserInterface();
        } else if (e.getSource() == btnVote) {
            refreshVotingPage();
        } else if (e.getSource() == btnAccount) {
            dispose();
            new AccountStatus();
        } else if (e.getSource() == refreshButton) {
            refreshVotingPage();
        } else if (e.getSource() == castVoteBtn) {
            int indexSelected = candidateJList.getSelectedIndex();

            if (indexSelected != -1) {
                
                String[] selected = candidateList.get(indexSelected); 
                castVote(Integer.parseInt(selected[0]), selected[1]);
            } else {
                
                JOptionPane.showMessageDialog(this, "Select a candidate first before voting",
                        "Error Message", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private boolean isVotingStarted() {
        try {
            Connection con = dbconnection.connect();
            PreparedStatement stmt = con.prepareStatement(
                    "SELECT is_started FROM election_settings WHERE id = 1");
            ResultSet rs = stmt.executeQuery();
            boolean started = false;
            if (rs.next()) {
                started = rs.getBoolean("is_started");
            }
            con.close();
            return started;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private void refreshVotingPage() {

        if (!isVotingStarted()) {
            statusLabel.setText("Voting has not started yet.");
            candidateListModel.clear(); 
            candidateListModel.addElement("Voting hasn't started yet. Please wait for the administrator."); 
            castVoteBtn.setEnabled(false);
        } else {
            statusLabel.setText("Voting is currently OPEN.");
            displayCandidates();
        }
    }

    private void displayCandidates() {

        boolean alreadyVoted = hasAlreadyVoted();

        
        candidateList.clear();
        
        candidateListModel.clear();

        try {
            Connection con = dbconnection.connect();
            PreparedStatement stmt = con.prepareStatement(
                    "SELECT id, name, party, position FROM candidates");
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String id = rs.getString("id");
                String name = rs.getString("name");
                String party = rs.getString("party");
                String position = rs.getString("position");

                candidateList.add(new String[]{id, name, party, position}); 
                candidateListModel.addElement(name + " - " + party + " (" + position + ")"); 
            }

            con.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }

        if (candidateList.isEmpty()) {
            candidateListModel.addElement("No candidates have been added yet."); 
        }

        castVoteBtn.setEnabled(!alreadyVoted);

        if (alreadyVoted) {
            statusLabel.setText("You have already voted.");
        }
    }

    private boolean hasAlreadyVoted() {
        try {
            Connection con = dbconnection.connect();
            PreparedStatement stmt = con.prepareStatement(
                    "SELECT id FROM votes WHERE username = ? LIMIT 1");
            stmt.setString(1, loggedInUsername);
            ResultSet rs = stmt.executeQuery();
            boolean voted = rs.next();
            con.close();
            return voted;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private void castVote(int candidateId, String candidateName) {

        if (!UserRegistry.isVerified(loggedInUsername)) {
            JOptionPane.showMessageDialog(this, "Your account is not verified.",
                    "Verification Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to vote for " + candidateName + "?",
                "Confirm Vote", JOptionPane.YES_NO_OPTION);

        if (choice != JOptionPane.YES_OPTION) return;

        String sql = "INSERT INTO votes (username, candidate_id) "
                + "SELECT ?, ? FROM election_settings "
                + "WHERE id = 1 AND is_started = TRUE "
                + "AND EXISTS (SELECT 1 FROM users WHERE username = ? AND is_verified = TRUE)";

        try {
            Connection con = dbconnection.connect();
            PreparedStatement stmt = con.prepareStatement(sql);
            stmt.setString(1, loggedInUsername);
            stmt.setInt(2, candidateId);
            stmt.setString(3, loggedInUsername);
            int rows = stmt.executeUpdate();
            con.close();

            if (rows > 0) {
                
                Voter voter = UserRegistry.getVoter(loggedInUsername);
                int voterAge = 0;
                if (voter != null) {
                    voterAge = voter.getAge();
                }
                UserRegistry.graph.addEdge(voterAge, candidateName); 
                JOptionPane.showMessageDialog(this, "Your vote has been recorded successfully!",
                        "Vote Submitted", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Your vote was not recorded. Voting may have closed or you already voted.",
                        "Vote Unsuccessful", JOptionPane.WARNING_MESSAGE);
            }
            refreshVotingPage();

        } catch (SQLIntegrityConstraintViolationException e) {
            JOptionPane.showMessageDialog(this, "You have already voted.",
                    "Duplicate Vote", JOptionPane.WARNING_MESSAGE);
            refreshVotingPage();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Unable to submit your vote. Please try again.",
                    "Database Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}
