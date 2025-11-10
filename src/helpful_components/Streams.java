package helpful_components;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public class Streams {
    private ObjectInputStream in;
    private ObjectOutputStream out;

    public Streams(ObjectInputStream in, ObjectOutputStream out){
        this.in=in;
        this.out=out;
    }

    public ObjectInputStream getIn() {
        return this.in;
    }
    public ObjectOutputStream getOut() {
        return this.out;
    }
}
