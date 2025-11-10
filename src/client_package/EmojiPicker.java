package client_package;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class EmojiPicker {

    public static final String[] EMOJIS = {
            "😀", "😃", "😁", "😆", "😅", "😂", "😊", "😇",
            "🙂", "🙃", "😉", "😌", "😍", "😘", "😗", "😙", "😚",
            "🙂", "😐", "😑", "😶", "🙄", "😏",
            "😣", "😥", "😮", "🤐", "😯", "😪", "😫", "😴", "😌",
    };

    private static String selectedEmoji; // Store result

    /**
     * Shows an emoji picker dialog and returns the selected emoji (or null if none)
     */
    public static String showEmojiPicker(Component parent) {
        selectedEmoji = null; // Reset

        JDialog dialog = new JDialog();
        dialog.setModal(true);
        dialog.setLayout(new BorderLayout());
        JDialog.setDefaultLookAndFeelDecorated(true);
        SwingUtilities.updateComponentTreeUI(dialog);

        // Panel for emojis
        JPanel emojiPanel = new JPanel(new WrapLayout(WrapLayout.LEFT, 5, 5));
        emojiPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        for (String emoji : EMOJIS) {
            JButton btn = new JButton(emoji);
            btn.setFont(btn.getFont().deriveFont(18f));
            btn.setMargin(new Insets(2, 4, 2, 4));
            btn.setFocusPainted(false);

            // Use MouseListener to capture click
            btn.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    selectedEmoji = emoji;
                    dialog.dispose(); // Close dialog
                }
            });

            emojiPanel.add(btn);
        }

        dialog.add(new JScrollPane(emojiPanel), BorderLayout.CENTER);
        dialog.setSize(400, 250);
        dialog.setLocationRelativeTo(parent); // Center over parent
        dialog.setResizable(true);
        dialog.setVisible(true); // Show modal

        return selectedEmoji;
    }

    // Helper layout that wraps components
    private static class WrapLayout extends FlowLayout {
        public WrapLayout(int align, int hGap, int vGap) {
            super(align, hGap, vGap);
        }

        @Override
        public Dimension preferredLayoutSize(Container target) {
            synchronized (target.getTreeLock()) {
                int hGap = getHgap();
                int vGap = getVgap();
                Insets insets = target.getInsets();
                int maxWidth = target.getWidth() - (insets.left + insets.right + hGap * 2);
                int x = 0, y = insets.top, rowHeight = 0;
                for (Component c : target.getComponents()) {
                    if (!c.isVisible()) continue;
                    Dimension d = c.getPreferredSize();
                    if (x == 0 || x + d.width <= maxWidth) {
                        x += d.width + hGap;
                        rowHeight = Math.max(rowHeight, d.height);
                    } else {
                        x = d.width + hGap;
                        y += rowHeight + vGap;
                        rowHeight = d.height;
                    }
                }
                return new Dimension(maxWidth, y + rowHeight + insets.bottom);
            }
        }
    }
}