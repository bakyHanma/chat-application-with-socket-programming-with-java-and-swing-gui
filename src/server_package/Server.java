package server_package;

import helpful_components.Streams;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.Hashtable;

public class Server {
    private ServerSocket server;
    private JFrame frame;
    private JTextArea serverInfo;
    private JScrollPane serverPane;
    private int pNumber;


    /*
    hashtable to store name(key) and input/output streams(value) for all clients
     */
    private Hashtable<String, Streams> clients = new Hashtable<>();

    public static void main(String[] args) {
        Server server = new Server();
    }

    Server() {
        clients = new Hashtable<String, Streams>();
        String message = "Using port number 8080\nTo listen to clients through a different port, type the port number:\n";
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                String str = (String) JOptionPane.showInputDialog(frame, message, "8080");
                if (str == null) System.exit(0);
                str = str.trim();
                try {
                    pNumber = Integer.parseInt(str);
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(frame, message, "please enter a valid port number", JOptionPane.ERROR_MESSAGE);
                    System.exit(0);
                }
                try {
                    Server.this.server = new ServerSocket(pNumber);
                } catch (IOException ioe) {
                    JOptionPane.showMessageDialog(frame, message, "couldn't create the server.", JOptionPane.ERROR_MESSAGE);
                }
                setGUI();
            }
        });
    }

    /*
    create the surver GUI to show neccessary info
     */
    private void setGUI() {
        JFrame.setDefaultLookAndFeelDecorated(true);
        frame = new JFrame();
        try {
            serverInfo = new JTextArea();
            serverPane = new JScrollPane();
            serverPane.setViewportView(serverInfo);
            serverInfo.setEditable(false);
            serverInfo.setText("Server Listening at: \n" + InetAddress.getLocalHost().getHostAddress() + "\nPort : " + pNumber + "\n\nIf client is on the same machine,\nuse localhost as the IP address\nand port as mentioned above,\nelse if on a different machine,\nuse the above IP address and port number.");
            serverInfo.setLineWrap(true);
        } catch (UnknownHostException e) {
            e.printStackTrace();
        }
        frame.add(serverPane);
        frame.setPreferredSize(new Dimension(255, 200));
        frame.setResizable(false);
        frame.pack();
        frame.setVisible(true);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        startListening();
    }


    /*
    start listening forever for incomming clients request on the specifed port
     */
    private void startListening() {
        new SwingWorker<Object, Object>() {
            @Override
            protected Void doInBackground() throws Exception {
                while (true) {
                    try {
                        Socket socket = server.accept();
                        System.out.println("Accepted connection from " + socket.getInetAddress().getHostAddress()); //for debuggin puposes only bitch
                        new Thread(new ClientHandler(Server.this, socket)).start();
                    } catch (IOException ioe) {
                        System.out.println("Error establishing connection: " + ioe.getMessage());
                    }
                }
            }
        }.execute();
    }

    public Hashtable<String, Streams> getClients(){ return clients; };

    public JTextArea getServerInfo(){ return serverInfo; }

}
