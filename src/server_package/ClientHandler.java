package server_package;

import helpful_components.Message;
import helpful_components.MessageType;
import helpful_components.Streams;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.net.SocketException;
import java.util.ArrayList;


public class ClientHandler implements Runnable {
    private ObjectInputStream in;
    private ObjectOutputStream out;
    private String name;
    private Socket socket;
    private Server server;

    ClientHandler(Server server, Socket socket) throws SocketException {
        try {
            this.server = server;
            this.socket = socket;
            this.out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            this.in = new ObjectInputStream(socket.getInputStream());
        } catch (IOException ioe) {
            System.out.println("error establishing client connection : " + ioe.getMessage());
        }
    }


    @Override
    public void run() {
        try {
            /*
            to get the client name(first message sent by a client after connexion
             */
            Object obj= in.readObject();
            Message message = (Message) obj;
            String str = message.getMessage();
            name = str;
            /*
            store the client (name and in/out streams) in the hashtable of clients on the server
             */
            server.getClients().put(name,new Streams(in,out));
            System.out.println(name + " at " + socket.getInetAddress().getHostAddress()+" joined the Chat!");
            server.getServerInfo().setText(server.getServerInfo().getText() + "\n\n" + name + " joined the Chat at " + socket.getInetAddress().getHostAddress());
            /*
            if other clients already exist, send them a new updated list of clients
             */
            server.getClients().forEach((n,s)->{
                if(!n.equals(name)){
                    try {
                        s.getOut().writeObject(new Message(new ArrayList<String>(server.getClients().keySet())));
                        s.getOut().flush();
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            });


            /*
            this is where the fun begins, listen to all types of messages this client will sent, private or global, and execute corresponding response
             */
            while(true){
                /*
                 read message
                 */
                message = (Message)in.readObject();
                final Message msg = message;
                //if a client requests the client list
                if(message.getmtype() == MessageType.REQUEST_CLIENT_LIST){
                    out.writeObject(new Message(new ArrayList<String>(server.getClients().keySet())));
                    out.flush();
                }else if(msg.getmtype() == MessageType.CLIENT_GLOBAL_MESSAGE){  //when client sends a global message
                    server.getClients().forEach((n,s)->{
                        try {
                            s.getOut().writeObject(new Message(msg.getMessage(), this.name, MessageType.SERVER_GLOBAL_MESSAGE));
                            s.getOut().flush();
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    });
                }else if(message.getmtype() == MessageType.CLIENT_PRIVATE_MESSAGE) {//when client sends a private message
                    ObjectOutputStream out_ = server.getClients().get(message.getReciever()).getOut();
                    out_.writeObject(new Message(message.getMessage(), this.name, MessageType.SERVER_PRIVATE_MESSAGE));
                    out_.flush();
                }else if (message.getmtype() == MessageType.CLIENT_FILE_SHARE) {
                    // Broadcast file to all (global)
                    Message finalMessage = message;
                    server.getClients().forEach((k, v) -> {
                        try {
                            // Don't send back to sender
                            if (!k.equals(name)) {
                                v.getOut().writeObject(new Message(
                                        name,
                                        finalMessage.getFileName(),
                                        finalMessage.getFileData(),
                                        MessageType.SERVER_FILE_SHARE
                                ));
                                v.getOut().flush();
                            }
                        } catch (IOException ioe) {
                            System.out.println("Error sending file to " + k + ": " + ioe.getMessage());
                        }
                    });
                }
            }
        }catch (SocketException se) {
            System.out.println(name + " at " + socket.getInetAddress().getHostAddress()+" left the Chat!");
            server.getServerInfo().setText(server.getServerInfo().getText() + "\n\n" + name + " at " + socket.getRemoteSocketAddress()+" left the Chat!");
            server.getClients().remove(name);
            server.getClients().forEach((k,v) -> {
                try {
                    v.getOut().writeObject(new Message(name, MessageType.SEND_CLIENT_LIST_LEFT) );
                    v.getOut().flush();
                } catch (IOException ioe) {
                    System.out.println("Error establishing connection: " + ioe.getMessage());
                }
            });
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException(e);
        }



    }
}
