package helpful_components;

import java.io.Serializable;
import java.util.ArrayList;


/*
class to handle diffrent type of messages
 */
public class Message implements Serializable {
    private String message;
    private String reciever;
    private ArrayList<String> clients;
    private MessageType mtype;

    /*
    for file sharing
     */
    private byte[] fileData;     // File content (for small files)
    private String fileName;     // "report.pdf"
    private long fileSize;       // in bytes

    /*
    request client list
    */
    public Message(){
        this.mtype=MessageType.REQUEST_CLIENT_LIST;
    }

    /*
    for a private message from client
    */
    public Message(String message, String reciever){
        this.mtype=MessageType.CLIENT_PRIVATE_MESSAGE;
        this.message=message;
        this.reciever=reciever;
    }

    /*
    for global messages from client or server
     */
    public Message(String message, MessageType mtype){
        this.mtype=mtype;
        this.message=message;
    }

    /*
    server sending client list
     */
    public Message(ArrayList<String> clients){
        this.mtype=MessageType.SEND_CLIENT_LIST;
        this.clients=clients;
    }

    /*
    server sending a message with sender info
     */
    public Message(String message, String reciever, MessageType mtype){
        this.mtype=mtype;
        this.message=message;
        this.reciever=reciever;
    }

    /*
    when a user wants to share a file
     */
    public Message(String sender, String fileName, byte[] fileData, MessageType type) {
        this.mtype = type;
        this.reciever = sender;
        this.fileName = fileName;
        this.fileData = fileData;
        this.fileSize = fileData.length;
    }

    public String getMessage() {return message;}

    public String getReciever() {return reciever;}

    public ArrayList<String> getClients() {return clients;}

    public MessageType getmtype() {return mtype;}

    public byte[] getFileData() { return fileData; }
    public String getFileName() { return fileName; }
    public long getFileSize() { return fileSize; }


}