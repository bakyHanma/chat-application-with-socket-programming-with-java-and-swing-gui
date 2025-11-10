package helpful_components;

/* an enum with all possible types of messages in this app, whether private or global.*/
public enum MessageType
{
    SEND_NAME,
    REQUEST_CLIENT_LIST,
    SERVER_PRIVATE_MESSAGE,
    SERVER_GLOBAL_MESSAGE,
    SEND_CLIENT_LIST,
    SEND_CLIENT_LIST_LEFT,
    CLIENT_PRIVATE_MESSAGE,
    CLIENT_GLOBAL_MESSAGE,
    CLIENT_FILE_SHARE,
    SERVER_FILE_SHARE
}
