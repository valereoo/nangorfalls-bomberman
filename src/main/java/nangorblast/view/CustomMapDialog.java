package nangorblast.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FileDialog;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.Arrays;
import java.util.Comparator;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import nangorblast.engine.GameMode;

// Dialog retro pixel-art bertema Blue Resort untuk memilih file map kustom (.txt)
// Bagian : Valereo
public final class CustomMapDialog extends JDialog {

    public record Selection(File file, GameMode mode) {}

    private static final Color BG_DARK = new Color(16, 22, 34);
    private static final Color BG_CARD = new Color(24, 34, 52);
    private static final Color BORDER_OUTLINE = new Color(10, 14, 24);
    private static final Color ACCENT_GOLD = new Color(242, 200, 75);
    private static final Color ACCENT_BLUE = new Color(40, 98, 186);
    private static final Color ACCENT_RED = new Color(175, 42, 54);
    private static final Color ACCENT_TEAL = new Color(34, 130, 108);
    private static final Color ACCENT_MUTED = new Color(58, 66, 84);
    private static final Color TEXT_LIGHT = new Color(230, 238, 248);
    private static final Color TEXT_MUTED = new Color(156, 176, 204);

    private final DefaultListModel<File> listModel = new DefaultListModel<>();
    private final JList<File> fileList = new JList<>(listModel);
    private GameMode selectedMode = GameMode.SINGLE;
    private Selection result;

    private CustomMapDialog(Window owner, String title, boolean includeModePicker) {
        super(owner, title, ModalityType.APPLICATION_MODAL);
        setUndecorated(true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);

        // Panel utama dengan bingkai pixel-art emas bergaya retro (senada dengan PauseView & logo)
        JPanel root = new JPanel(new BorderLayout(12, 12)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
                int p = 3;
                int w = getWidth();
                int h = getHeight();
                g2.setColor(BORDER_OUTLINE);
                g2.fillRect(0, 0, w, h);
                g2.setColor(BG_DARK);
                g2.fillRect(p, p, w - 2 * p, h - 2 * p);
                g2.setColor(ACCENT_GOLD);
                g2.fillRect(2 * p, 2 * p, w - 4 * p, p);
                g2.fillRect(2 * p, h - 3 * p, w - 4 * p, p);
                g2.fillRect(2 * p, 2 * p, p, h - 4 * p);
                g2.fillRect(w - 3 * p, 2 * p, p, h - 4 * p);
                g2.dispose();
            }
        };
        root.setOpaque(false);
        root.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));

        // Header judul & subjudul
        JPanel headerPanel = new JPanel(new BorderLayout(0, 6));
        headerPanel.setOpaque(false);

        JLabel header = new JLabel(title.toUpperCase(), SwingConstants.CENTER);
        header.setForeground(ACCENT_GOLD);
        header.setFont(new Font(Font.MONOSPACED, Font.BOLD, 20));
        headerPanel.add(header, BorderLayout.NORTH);

        JLabel hint = new JLabel("Pilih map dari config/custom/ (double-click untuk langsung main):", SwingConstants.CENTER);
        hint.setForeground(TEXT_MUTED);
        hint.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        headerPanel.add(hint, BorderLayout.SOUTH);
        root.add(headerPanel, BorderLayout.NORTH);

        loadCustomFiles();

        fileList.setBackground(BG_CARD);
        fileList.setForeground(TEXT_LIGHT);
        fileList.setSelectionBackground(ACCENT_BLUE);
        fileList.setSelectionForeground(Color.WHITE);
        fileList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        fileList.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
        fileList.setFixedCellHeight(34);
        fileList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof File f) {
                    if (isSelected) {
                        lbl.setText(" > " + f.getName());
                    } else {
                        lbl.setText("   " + f.getName());
                    }
                }
                lbl.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
                lbl.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
                return lbl;
            }
        });
        fileList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && fileList.getSelectedValue() != null) {
                    confirmSelection(fileList.getSelectedValue());
                }
            }
        });

        JScrollPane scroll = new JScrollPane(fileList);
        scroll.setPreferredSize(new Dimension(470, 200));
        scroll.setBorder(BorderFactory.createLineBorder(new Color(62, 84, 120), 2));
        scroll.getViewport().setBackground(BG_CARD);
        root.add(scroll, BorderLayout.CENTER);

        // Bagian bawah: pilihan mode (Single / Co-op) + 3 tombol aksi retro 3D
        JPanel footer = new JPanel(new BorderLayout(0, 12));
        footer.setOpaque(false);

        if (includeModePicker) {
            JPanel modePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
            modePanel.setOpaque(false);

            JButton singleToggle = MainMenuView.createPixelButton("[*] Single Player", ACCENT_BLUE);
            JButton coopToggle = MainMenuView.createPixelButton("[ ] Local Co-op 2P", ACCENT_RED);

            singleToggle.addActionListener(e -> {
                selectedMode = GameMode.SINGLE;
                singleToggle.setText("[*] Single Player");
                coopToggle.setText("[ ] Local Co-op 2P");
            });
            coopToggle.addActionListener(e -> {
                selectedMode = GameMode.COOP;
                singleToggle.setText("[ ] Single Player");
                coopToggle.setText("[*] Local Co-op 2P");
            });

            modePanel.add(singleToggle);
            modePanel.add(coopToggle);
            footer.add(modePanel, BorderLayout.NORTH);
        }

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        actions.setOpaque(false);

        JButton browseBtn = MainMenuView.createPixelButton("Browse File...", ACCENT_TEAL);
        browseBtn.addActionListener(e -> browseNativeFile());

        JButton cancelBtn = MainMenuView.createPixelButton("Batal (ESC)", ACCENT_MUTED);
        cancelBtn.addActionListener(e -> dispose());

        JButton playBtn = MainMenuView.createPixelButton("Mainkan", ACCENT_BLUE);
        playBtn.addActionListener(e -> {
            if (fileList.getSelectedValue() != null) {
                confirmSelection(fileList.getSelectedValue());
            } else {
                browseNativeFile();
            }
        });

        actions.add(browseBtn);
        actions.add(cancelBtn);
        actions.add(playBtn);
        footer.add(actions, BorderLayout.SOUTH);

        root.add(footer, BorderLayout.SOUTH);

        // Shortcut ESC untuk menutup dialog
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "closeDialog");
        root.getActionMap().put("closeDialog", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });

        setContentPane(root);
        pack();
        setLocationRelativeTo(owner);
    }

    private void loadCustomFiles() {
        listModel.clear();
        File customDir = new File("config/custom");
        if (customDir.isDirectory()) {
            File[] files = customDir.listFiles((dir, name) -> name.toLowerCase().endsWith(".txt"));
            if (files != null && files.length > 0) {
                Arrays.sort(files, Comparator.comparing(File::getName, String.CASE_INSENSITIVE_ORDER));
                for (File f : files) {
                    listModel.addElement(f);
                }
                fileList.setSelectedIndex(0);
            }
        }
    }

    private void browseNativeFile() {
        Frame parentFrame = null;
        if (getOwner() instanceof Frame f) {
            parentFrame = f;
        }
        FileDialog fd = new FileDialog(parentFrame, "Pilih File Map (.txt)", FileDialog.LOAD);
        File customDir = new File("config/custom");
        if (customDir.isDirectory()) {
            fd.setDirectory(customDir.getAbsolutePath());
        }
        fd.setFile("*.txt");
        fd.setVisible(true);
        if (fd.getFile() != null) {
            File chosen = new File(fd.getDirectory(), fd.getFile());
            confirmSelection(chosen);
        }
    }

    private void confirmSelection(File file) {
        this.result = new Selection(file, selectedMode);
        dispose();
    }

    public static Selection chooseMapForPlay(Component parent) {
        Window owner = activeWindow();
        if (parent != null) {
            owner = SwingUtilities.getWindowAncestor(parent);
        }
        CustomMapDialog dialog = new CustomMapDialog(owner, "Load Custom Map", true);
        dialog.setVisible(true);
        return dialog.result;
    }

    public static File chooseMapForEditor(Component parent) {
        Window owner = activeWindow();
        if (parent != null) {
            owner = SwingUtilities.getWindowAncestor(parent);
        }
        CustomMapDialog dialog = new CustomMapDialog(owner, "Muat Map ke Editor", false);
        dialog.setVisible(true);
        if (dialog.result != null) {
            return dialog.result.file();
        }
        return null;
    }

    private static Window activeWindow() {
        for (Window w : Window.getWindows()) {
            if (w.isShowing()) {
                return w;
            }
        }
        return null;
    }
}
