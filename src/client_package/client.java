package client_package;

import helpful_components.Message;
import helpful_components.MessageType;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetAddress;
import java.net.Socket;
import java.net.UnknownHostException;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.Date;

public class client {
    private Socket socket;
    private ObjectInputStream in;
    private ObjectOutputStream out;
    private String username;

    private JFrame frame;

    private String server;
    private int pNumber;

    private JSplitPane splitPane;
    private JPanel leftPanel;
    private JPanel rightPanel;
    private JScrollPane globalChatPane;
    private JTextArea globalChatArea;

    private JScrollPane messageArea;
    private JTextArea messageText;
    private JButton sendButton;


    private JButton emojiButton;
    private JButton fileButton;
    private JButton imageButton;
    private JButton audioButton;

    public static void main(String args[]) {new client();}

    client(){
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                try {
                    startConnection();
                    startGUI();
                }catch(Exception ioe){
                    System.out.println("Could't connect to server: " + ioe.getMessage());
                }
            }
        });
    }

    public void startConnection() throws UnknownHostException {
        String str = "";
        String message = "enter the host name or local ip address of server machine";
        while(str.isEmpty()){
            str=(JOptionPane.showInputDialog(frame, message, InetAddress.getLocalHost().getHostAddress()));
            message = "Host name cannot be empty!\nEnter Host name of the server machine:";
        }
        str = str.trim();
        server = str;
        System.out.println("let's see, i got the server ip address : " + server);

        String str_ = "";
        message = "Default port is 8080, to change it enter your port.";
        while(str_.isEmpty()){
            str_ = (String)JOptionPane.showInputDialog(frame, message, "8080");
            message = "Port cannot be empty!\nEnter Port number of the server machine:";
        }
        str_=str_.trim();
        pNumber = Integer.parseInt(str_);
        System.out.println("and i got the port number : " + pNumber);

        new SwingWorker<Object,Object>(){
            @Override
            protected Object doInBackground() throws Exception {
                socket = new Socket(server,pNumber);
                System.out.println("now i'm realy connected hhh");
                return null;
            }
        }.execute();
    }

    public void startGUI() throws IOException {
        JFrame.setDefaultLookAndFeelDecorated(true);
        frame = new JFrame();
        String str ="";
        String message = "enter your username to enter the chat.";
        while(str.isEmpty()){
            str=(String)JOptionPane.showInputDialog(frame, message, "username");
            message = "Name cannot be empty!\nEnter your name to enter the chat:";
        }
        this.username=str;
        new SwingWorker<Object,Object>(){
            @Override
            protected Object doInBackground() throws Exception {
                client.this.out = new ObjectOutputStream(socket.getOutputStream());
                client.this.in = new ObjectInputStream(socket.getInputStream());
                out.writeObject(new Message(username, MessageType.SEND_NAME));
                out.flush();
                return null;
            }
        }.execute();


        /*
         * start a helper thread that keeps on reading messages from server and also sets up private chatting GUI
         */
        new Thread(new ClientHelper(this)).start();

        /*
        set global chatting GUI
         */
        splitPane = new JSplitPane();
        leftPanel = new JPanel();
        rightPanel = new JPanel();
        globalChatPane = new JScrollPane();
        globalChatArea = new JTextArea();
        globalChatArea.setEditable(false);
        globalChatArea.setFont(globalChatArea.getFont().deriveFont(18f));
        globalChatArea.setBackground(new Color(135, 161, 204));

        messageArea = new JScrollPane();
        messageText = new JTextArea();
        sendButton = new JButton("Send");
        sendButton.setMargin(new Insets(1,1,1,1));

        // Emoji button (left of input box)
        emojiButton = new JButton("😊"); // or use icon later
        emojiButton.setToolTipText("Emoji");
        emojiButton.setMargin(new Insets(2, 4, 2, 4));
        emojiButton.addActionListener(e -> {
            String emoji = EmojiPicker.showEmojiPicker(frame);
            if (emoji != null) {
                messageText.append(emoji); // Insert at cursor or end
                messageText.requestFocusInWindow(); // Keep focus for typing
            }
        });

// Media buttons (below input box)
        fileButton = new JButton("📎 File");
        imageButton = new JButton("🖼️ Image");
        audioButton = new JButton("🎵 Audio");

// Small margins
        Insets smallInsets = new Insets(2, 4, 2, 4);
        fileButton.setMargin(smallInsets);
        imageButton.setMargin(smallInsets);
        audioButton.setMargin(smallInsets);

// Placeholder actions
        //fileButton.addActionListener(e -> JOptionPane.showMessageDialog(frame, "Send file (placeholder)"));
        fileButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            int result = fileChooser.showOpenDialog(frame);
            if (result == JFileChooser.APPROVE_OPTION) {
                File file = fileChooser.getSelectedFile();
                if (file.length() > 50 * 1024 * 1024) {
                    JOptionPane.showMessageDialog(frame, "File too large! Max 50 MB.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                try {
                    byte[] fileData = Files.readAllBytes(file.toPath());
                    Message fileMsg = new Message(
                            client.this.username,
                            file.getName(),
                            fileData,
                            MessageType.CLIENT_FILE_SHARE
                    );
                    out.writeObject(fileMsg);
                    out.flush();

                    // Optional: show in your own chat (like "You sent file: report.pdf")
                    String timestamp = new SimpleDateFormat("HH:mm").format(new Date());
                    globalChatArea.append("\n[You sent file: " + file.getName() + "] (" + (file.length()/1024) + " KB)\n");
                    globalChatArea.setCaretPosition(globalChatArea.getDocument().getLength());
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(frame, "Failed to read file: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });


        imageButton.addActionListener(e -> JOptionPane.showMessageDialog(frame, "Send image (placeholder)"));
        audioButton.addActionListener(e -> JOptionPane.showMessageDialog(frame, "Send audio (placeholder)"));



        /*
        send the message to all clients
         */
        sendButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if(!messageText.getText().equals("")) {
                    try {
                        out.writeObject(new Message(messageText.getText(),MessageType.CLIENT_GLOBAL_MESSAGE));
                        out.flush();
                    } catch(IOException ioe) {
                        System.out.println("Error establishing connection: " + ioe.getMessage());
                    }
                    messageText.setText("");
                }
            }
        });
        globalChatPane.setViewportView(globalChatArea);
        messageArea.setViewportView(messageText);
        //leftPanel.setLayout(new GridBagLayout());
        //leftPanel.setBorder(BorderFactory.createTitledBorder("Global Chat"));
        //leftPanel.setFont(leftPanel.getFont().deriveFont(18f));
//
        //GridBagConstraints gbc = new GridBagConstraints();
        //Insets insets = new Insets(5,5,5,5);
//
        //addComponent(leftPanel,globalChatPane, gbc, GridBagConstraints.BOTH, GridBagConstraints.CENTER, 1, 1, 0, 1, 2, 1, insets);
        //addComponent(leftPanel,messageArea, gbc, GridBagConstraints.BOTH, GridBagConstraints.CENTER, 1, 0, 0, 2, 1, 1, insets);
        //addComponent(leftPanel,sendButton, gbc, GridBagConstraints.NONE, GridBagConstraints.CENTER, 0, 0, 1, 2, 1, 1, insets);

        leftPanel.setLayout(new GridBagLayout());
        leftPanel.setBorder(BorderFactory.createTitledBorder("Global Chat"));
        leftPanel.setFont(leftPanel.getFont().deriveFont(18f));
        GridBagConstraints gbc = new GridBagConstraints();
        Insets insets = new Insets(5, 5, 5, 5);

// 1. Chat area (top)
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1;
        gbc.weighty = 1;
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 3; // spans emoji + text + send
        gbc.insets = new Insets(5, 5, 5, 5);
        leftPanel.add(globalChatPane, gbc); // ← use chatScrollPane, not globalChat

// 2. Emoji button (left of input)
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        gbc.weighty = 0;
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.insets = new Insets(0, 5, 5, 2);
        leftPanel.add(emojiButton, gbc);

// 3. Message input (center)
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.insets = new Insets(0, 2, 5, 2);
        leftPanel.add(messageArea, gbc);

// 4. Send button (right of input)
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        gbc.gridx = 2;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.insets = new Insets(0, 2, 5, 5);
        leftPanel.add(sendButton, gbc);

// 5. Media buttons row (below input)
        JPanel mediaPanel = new JPanel(new GridLayout(1, 3, 5, 0));
        mediaPanel.add(fileButton);
        mediaPanel.add(imageButton);
        mediaPanel.add(audioButton);

        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 3;
        gbc.insets = new Insets(0, 5, 5, 5);
        leftPanel.add(mediaPanel, gbc);





        splitPane.setOrientation(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(300);
        splitPane.setLeftComponent(leftPanel);
        splitPane.setRightComponent(rightPanel);

        frame.setPreferredSize(new Dimension(600,400));
        frame.setLayout(new GridLayout());
        frame.add(splitPane);
        frame.pack();
        frame.setVisible(true);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        /*
         * request for client list from server initially to show online clients as the client joins chat
         */
        out.writeObject(new Message());
        out.flush();
    }

    /*
     * helper method for adding gridbaglayout constraints
     */
    private void addComponent(Container parent, Component child, GridBagConstraints gbc, int fill, int anchor, double weightx, double weighty, int gridx, int gridy, int gridwidth, int gridheight, Insets insets) {
        gbc.fill = fill;
        gbc.anchor = anchor;
        gbc.weightx = weightx;
        gbc.weighty = weighty;
        gbc.gridx = gridx;
        gbc.gridy = gridy;
        gbc.gridwidth = gridwidth;
        gbc.gridheight = gridheight;
        gbc.insets = insets;
        parent.add(child, gbc);
    }

    public ObjectInputStream getIn() {return in;}
    public ObjectOutputStream getOut() {return out;}
    public String getUsername() {return username;}
    public JPanel getRightPanel() {return rightPanel;}
    public JTextArea getGlobalChatArea() {return globalChatArea;}
    public JFrame getFrame() {return frame;}
}
