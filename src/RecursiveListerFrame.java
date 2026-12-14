import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Comparator;

public class RecursiveListerFrame extends JFrame
{
    private int fileCount = 0;
    private int folderCount = 0;
    private StringBuilder listing = new StringBuilder();

    private JPanel mainPanel;
    private JPanel topPanel;
    private JPanel bottomPanel;

    private JLabel titleLabel;
    private JLabel folderLabel;
    private JTextArea fileArea;
    private JLabel statusLabel;

    private JButton startButton;
    private JButton quitButton;

    private Font titleFont = new Font("SansSerif", Font.BOLD, 30);
    private Font labelFont = new Font("SansSerif", Font.BOLD, 15);
    private Font listFont = new Font("Monospaced", Font.PLAIN, 14);

    public RecursiveListerFrame()
    {
        mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        topPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        titleLabel = new JLabel("Recursive File Lister", JLabel.CENTER);
        titleLabel.setFont(titleFont);
        titleLabel.setForeground(new Color(20, 100, 110));
        topPanel.add(titleLabel);

        folderLabel = new JLabel("Click Start to pick a folder", JLabel.CENTER);
        folderLabel.setFont(labelFont);
        topPanel.add(folderLabel);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        fileArea = new JTextArea();
        fileArea.setEditable(false);
        fileArea.setFont(listFont);
        JScrollPane scroller = new JScrollPane(fileArea);
        scroller.setBorder(BorderFactory.createTitledBorder("Files"));
        mainPanel.add(scroller, BorderLayout.CENTER);

        createBottomPanel();
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);

        setSize(900, 750);
        setLocationRelativeTo(null);
    }

    private void createBottomPanel()
    {
        bottomPanel = new JPanel(new BorderLayout(5, 5));

        statusLabel = new JLabel(" ", JLabel.CENTER);
        statusLabel.setFont(labelFont);
        bottomPanel.add(statusLabel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        startButton = new JButton("Start");
        quitButton = new JButton("Quit");
        startButton.setFont(labelFont);
        quitButton.setFont(labelFont);
        startButton.addActionListener(e -> chooseFolder());
        quitButton.addActionListener(e -> confirmQuit());
        buttonPanel.add(startButton);
        buttonPanel.add(quitButton);
        bottomPanel.add(buttonPanel, BorderLayout.CENTER);
    }

    private void chooseFolder()
    {
        JFileChooser chooser = new JFileChooser(new File(System.getProperty("user.dir")));
        chooser.setDialogTitle("Choose a folder to list");
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);

        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION)
        {
            return;
        }

        File folder = chooser.getSelectedFile();
        fileCount = 0;
        folderCount = 0;
        listing = new StringBuilder();

        listing.append(folder.getAbsolutePath()).append("\n");
        listFiles(folder, 1);

        fileArea.setText(listing.toString());
        fileArea.setCaretPosition(0);
        folderLabel.setText("Folder: " + folder.getAbsolutePath());
        statusLabel.setText("Found " + fileCount + " files in " + folderCount + " sub-folders");
    }

    private void listFiles(File folder, int depth)
    {
        File[] contents = folder.listFiles();
        if (contents == null)
        {
            listing.append(indent(depth)).append("(could not open this folder)\n");
            return;
        }

        Arrays.sort(contents, Comparator.comparing(File::getName, String.CASE_INSENSITIVE_ORDER));

        for (File item : contents)
        {
            if (Files.isSymbolicLink(item.toPath()))
            {
                listing.append(indent(depth)).append(item.getName()).append("  (link, skipped)\n");
            }
            else if (item.isDirectory())
            {
                folderCount++;
                listing.append(indent(depth)).append("[").append(item.getName()).append("]\n");
                listFiles(item, depth + 1);
            }
            else
            {
                fileCount++;
                listing.append(indent(depth)).append(item.getName()).append("\n");
            }
        }
    }

    private String indent(int depth)
    {
        return "    ".repeat(depth);
    }

    private void confirmQuit()
    {
        int answer = JOptionPane.showConfirmDialog(this, "Are you sure you want to quit?",
                "Quit", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION)
        {
            System.exit(0);
        }
    }
}
