package client_package;

import java.nio.file.Files;
import java.util.Hashtable;
import java.util.Map;
import java.util.Set;

import javax.swing.*;

import helpful_components.Message;
import helpful_components.MessageType;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;


public class ClientHelper implements Runnable{
    private client Gui;
    private Hashtable<String,String> chats;

    private JButton backButton;
    private String chatWith;
    private JTextArea privateChatArea;
    private JTextArea privateMessage;
    private JButton sendButton;
    private JScrollPane privateChatAreaPane;
    private JScrollPane privateMessagePane;

    private JButton emojiButton;
    private JButton fileButton;
    private JButton imageButton;
    private JButton audioButton;
    /*
     * define the private chat GUI components
     */
    ClientHelper(client Gui) {
        chatWith = null;
        privateMessage = new JTextArea();
        privateChatAreaPane = new JScrollPane();
        privateMessagePane = new JScrollPane();
        privateMessagePane.setViewportView(privateMessage);
        chats = new Hashtable<String,String>();
        this.Gui = Gui;
    }

    /*
     * the following method runs after the constructor's initialisation owing to the call to Thread's start method
     */
    public void run() {

        /*
         * get all online users from server, asked before starting this thread
         */
        try {
            Message message = (Message)Gui.getIn().readObject();
            for(String name : message.getClients()) {
                if(!name.equals(Gui.getUsername()))
                    chats.put(name, "");
            }
            /*
             * set GUI for showing lists of online users the Event Dispatch Thread
             */
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    setChatsGUI();
                }
            });


            /*
             * keep listening for messages form server
             */
            while(true) {
                message = (Message)Gui.getIn().readObject();

                if(message.getmtype() == MessageType.SEND_CLIENT_LIST) {

                    /*
                     * new client list is sent by server when any new client joins
                     */
                    for(String name : message.getClients()) {
                        if(!chats.containsKey(name) && !name.equals(Gui.getUsername())) {
                            chats.put(name, "");
                        }
                    }


                    /*
                     * if current private chat GUI is of type chat list, update the users
                     */
                    if(chatWith == null) {
                        SwingUtilities.invokeLater(new Runnable() {
                            public void run() {
                                setChatsGUI();
                            }
                        });
                    }
                } else if(message.getmtype() == MessageType.SEND_CLIENT_LIST_LEFT) {
                    chats.remove(message.getMessage());
                    if(chatWith == null) {
                        SwingUtilities.invokeLater(new Runnable() {
                            public void run() {
                                setChatsGUI();
                            }
                        });
                    }
                } else if(message.getmtype() == MessageType.SERVER_PRIVATE_MESSAGE) {
                    /*
                     * server sends a private message from one of the other clients
                     */
                    if(chatWith != null && chatWith == message.getReciever()) {
                        /*
                         * if currently chatting with the corresponding client only update the chat
                         */
                        final Message msg = message;
                        SwingUtilities.invokeLater(new Runnable() {
                            public void run() {
                                if(privateChatArea.getText().equals(""))
                                    privateChatArea.setText(msg.getReciever() + " - " + "\n    " + msg.getMessage() + "\n\n");
                                else
                                    privateChatArea.setText(privateChatArea.getText() + msg.getReciever() + " - " + "\n    " +  msg.getMessage() + "\n");
                            }
                        });

                    } else {
                        /*
                         * if not currently chatting, store in the chats hashtable
                         */
                        String pChat = chats.get(message.getReciever());
                        chats.put(message.getReciever(),pChat + message.getReciever() + " - " + "\n    " + message.getMessage() + "\n\n");
                        if(chatWith == null) {
                            SwingUtilities.invokeLater(new Runnable() {
                                public void run() {
                                    setChatsGUI();
                                }
                            });
                        }
                    }
                } else if(message.getmtype() == MessageType.SERVER_GLOBAL_MESSAGE) {
                    /*
                     * server sends a global message from one of the clients
                     */
                    final Message msg = message;
                    SwingUtilities.invokeLater(new Runnable() {
                        public void run() {
                            if((Gui.getGlobalChatArea().getText().equals("")))
                                Gui.getGlobalChatArea().setText(msg.getReciever() + " - " + "\n    " + msg.getMessage() + "\n\n");
                            else
                                Gui.getGlobalChatArea().setText(Gui.getGlobalChatArea().getText() + msg.getReciever() + " - " + "\n    " + msg.getMessage() + "\n\n");
                        }
                    });
                } else if (message.getmtype() == MessageType.SERVER_FILE_SHARE) {
                    Message receivedMessage = message; // 👈 Make a local copy
                    SwingUtilities.invokeLater(() -> {
                        try {
                            JFileChooser saveChooser = new JFileChooser();
                            saveChooser.setSelectedFile(new File(receivedMessage.getFileName())); // 👈 Use the copy
                            int result = saveChooser.showSaveDialog(Gui.getFrame());
                            if (result == JFileChooser.APPROVE_OPTION) {
                                File saveFile = saveChooser.getSelectedFile();
                                Files.write(saveFile.toPath(), receivedMessage.getFileData()); // 👈 Use copy
                                JOptionPane.showMessageDialog(Gui.getFrame(), "File saved: " + saveFile.getName());
                            }

                            // Show in chat
                            String info = "[" + receivedMessage.getReciever() + " sent file: " + receivedMessage.getFileName() + "]";
                            if (Gui.getGlobalChatArea() != null) {
                                Gui.getGlobalChatArea().append("\n" + info + "\n");
                                Gui.getGlobalChatArea().setCaretPosition(Gui.getGlobalChatArea().getDocument().getLength());
                            }
                        } catch (IOException ex) {
                            JOptionPane.showMessageDialog(Gui.getFrame(), "Failed to save file: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    });
                } else {
                    System.out.println("Error Occured");
                }
            }
//			}
//		}.execute();
        } catch(IOException ioe) {
            System.out.println("Error establishing connection: " + ioe.getMessage());
        } catch(ClassNotFoundException cnfe) {
            System.out.println("Error establishing connection: " + cnfe.getMessage());
        }
    }

    /*
     * update GUI when a user joins for the first time or when back button is pressed from a private chat
     */
    private void setChatsGUI() {

        Gui.getRightPanel().removeAll();
        Gui.getRightPanel().setLayout(new GridLayout());
        Gui.getRightPanel().setBorder(BorderFactory.createTitledBorder("Online Users"));
        JPanel tPanel = new JPanel();

        if(!chats.isEmpty()) {
            tPanel.setLayout(new GridBagLayout());

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridwidth = GridBagConstraints.REMAINDER;
            gbc.weightx = 1;
            gbc.weighty = 1;
            tPanel.add(new JPanel(), gbc);

            Set<Map.Entry<String, String>> entries = chats.entrySet();
            for(Map.Entry<String, String> entry : entries ){
                JLabel chat = new JLabel(entry.getKey());
                JButton open = new JButton(entry.getValue().equals("")?"Start Chat":"Enter Chat");
                open.setMargin(new Insets(1,1,1,1));
                open.addActionListener(new ActionListener() {
                    public void actionPerformed(ActionEvent e) {
                        /*
                         * load a private chat
                         */
                        setPrivateChatGUI(entry.getKey(),entry.getValue());
                    }
                });
                JPanel tPanel_ = new JPanel();
                tPanel_.setLayout(new GridBagLayout());
                addComponent(tPanel_, chat, gbc, GridBagConstraints.HORIZONTAL, GridBagConstraints.NORTH, 1, 0, 0, 0, 1, 1, new Insets(5,5,5,5));
                addComponent(tPanel_, open, gbc, GridBagConstraints.HORIZONTAL, GridBagConstraints.NORTH, 0, 0, 1, 0, 1, 1, new Insets(5,5,5,5));
                tPanel.add(Box.createRigidArea(new Dimension(0,5)));
                gbc = new GridBagConstraints();
                gbc.gridwidth = GridBagConstraints.REMAINDER;
                gbc.weightx = 1;
                gbc.fill = GridBagConstraints.HORIZONTAL;
                tPanel.add(tPanel_, gbc, 0);

            }
        }
        JScrollPane tPane = new JScrollPane();
        tPane.setViewportView(tPanel);

        Gui.getRightPanel().add(tPane);
        Gui.getRightPanel().revalidate();
        Gui.getRightPanel().repaint();


    }

    /*
     * when a users clicks on one of the private chats
     */
    private void setPrivateChatGUI(String name, String chat) {

        Gui.getRightPanel().removeAll();
        Gui.getRightPanel().setLayout(new GridBagLayout());
        Gui.getRightPanel().setBorder(BorderFactory.createTitledBorder("Private Chat"));

        chatWith = name;
        privateChatArea = new JTextArea();
        privateChatArea.setEditable(false);
        privateChatArea.setFont(privateChatArea.getFont().deriveFont(18f));
        privateChatArea.setBackground(new Color(135, 161, 204));
        privateChatArea.setText(chat);
        privateChatAreaPane.setViewportView(privateChatArea);
        final String chatName = name;

        backButton = new JButton("Back");
        backButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if(!privateChatArea.getText().equals("")) {
                    chats.replace(chatName, privateChatArea.getText());
                }
                chatWith = null;
                setChatsGUI();
            }
        });

        sendButton = new JButton("Send");
        sendButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if(!privateMessage.getText().equals("")) {
                    if(privateChatArea.getText().equals(""))
                        privateChatArea.setText(Gui.getUsername() + " - " + "\n    " + privateMessage.getText() + "\n");
                    else
                        privateChatArea.setText(privateChatArea.getText() + Gui.getUsername() + " - " + "\n    " + privateMessage.getText() + "\n");
                    try {
                        Gui.getOut().writeObject(new Message(privateMessage.getText(),name));
                        Gui.getOut().flush();
                    } catch (IOException ioe) {
                        System.out.println("Error establishing connection: " + ioe.getMessage());
                    }
                }
                privateMessage.setText("");
            }
        });

        sendButton.setMargin(new Insets(1,1,1,1));

        // Emoji button
        emojiButton = new JButton("😊");
        emojiButton.setToolTipText("Emoji");
        emojiButton.setMargin(new Insets(2, 4, 2, 4));
        emojiButton.addActionListener(e -> {
            String emoji = EmojiPicker.showEmojiPicker(Gui.getFrame());
            if (emoji != null) {
                privateMessage.append(emoji);
                privateMessage.requestFocusInWindow();
            }
        });

        fileButton = new JButton("📎 File");
        imageButton = new JButton("🖼️ Image");
        audioButton = new JButton("🎵 Audio");

        Insets smallInsets = new Insets(2, 4, 2, 4);
        fileButton.setMargin(smallInsets);
        imageButton.setMargin(smallInsets);
        audioButton.setMargin(smallInsets);

        fileButton.addActionListener(e -> JOptionPane.showMessageDialog(Gui.getFrame(), "Send file (private)"));
        imageButton.addActionListener(e -> JOptionPane.showMessageDialog(Gui.getFrame(), "Send image (private)"));
        audioButton.addActionListener(e -> JOptionPane.showMessageDialog(Gui.getFrame(), "Send audio (private)"));



        backButton.setMargin(new Insets(1,1,1,1));
      // GridBagConstraints gbc = new GridBagConstraints();
      // JPanel extraPanel = new JPanel();
      // extraPanel.setLayout(new GridBagLayout());
      // Insets insets = new Insets(5,5,5,5);
      // JPanel panelB = new JPanel();
      // panelB.setLayout(new GridBagLayout());
      // panelB.setBorder(BorderFactory.createTitledBorder(name));


      // addComponent(Gui.getRightPanel(),backButton, gbc, GridBagConstraints.NONE, GridBagConstraints.LINE_START, 1, 0, 0, 0, 1, 1, insets);
      // addComponent(panelB,privateChatAreaPane, gbc, GridBagConstraints.BOTH, GridBagConstraints.CENTER, 1, 1, 0, 0, 2, 1, insets);
      // addComponent(panelB,privateMessagePane, gbc, GridBagConstraints.BOTH, GridBagConstraints.CENTER, 1, 0, 0, 1, 1, 1, insets);
      // addComponent(panelB,sendButton, gbc, GridBagConstraints.NONE, GridBagConstraints.CENTER, 0, 0, 1, 1, 1, 1, insets);
      // addComponent(Gui.getRightPanel(),panelB, gbc, GridBagConstraints.BOTH, GridBagConstraints.CENTER, 1, 1, 0, 1, 1, 1, insets);

        GridBagConstraints gbc = new GridBagConstraints();
        Insets insets = new Insets(5,5,5,5);


// 1. Back button (top-left)
        addComponent(Gui.getRightPanel(), backButton, gbc, GridBagConstraints.NONE, GridBagConstraints.LINE_START, 0, 0, 0, 0, 1, 1, new Insets(5,5,5,2));

// 2. Private chat area (below back, spans 3 columns)
        addComponent(Gui.getRightPanel(), privateChatAreaPane, gbc, GridBagConstraints.BOTH, GridBagConstraints.CENTER, 1, 1, 0, 1, 3, 1, new Insets(0,5,5,5));

// 3. Emoji button (left of input)
        addComponent(Gui.getRightPanel(), emojiButton, gbc, GridBagConstraints.NONE, GridBagConstraints.CENTER, 0, 0, 0, 2, 1, 1, new Insets(0,5,5,2));

// 4. Message input
        addComponent(Gui.getRightPanel(), privateMessagePane, gbc, GridBagConstraints.BOTH, GridBagConstraints.CENTER, 1, 0, 1, 2, 1, 1, new Insets(0,2,5,2));

// 5. Send button
        addComponent(Gui.getRightPanel(), sendButton, gbc, GridBagConstraints.NONE, GridBagConstraints.CENTER, 0, 0, 2, 2, 1, 1, new Insets(0,2,5,5));

// 6. Media buttons row
        JPanel mediaPanel = new JPanel(new GridLayout(1, 3, 5, 0));
        mediaPanel.add(fileButton);
        mediaPanel.add(imageButton);
        mediaPanel.add(audioButton);
        addComponent(Gui.getRightPanel(), mediaPanel, gbc, GridBagConstraints.BOTH, GridBagConstraints.CENTER, 1, 0, 0, 3, 3, 1, new Insets(0,5,5,5));


        Gui.getRightPanel().revalidate();
        Gui.getRightPanel().repaint();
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



}
