import java.io.Serializable;

public abstract class User implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String id;
    private String nama;
    
    public User(String id, String nama){
        this.id = id;
        this.nama = nama;
    }
    
    public String getId() { return id; }
    public String getNama() { return nama; }
    
    public abstract String getTipe();
    }